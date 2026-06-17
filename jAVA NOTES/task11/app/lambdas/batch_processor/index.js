const { Client } = require("pg");
const { S3Client, GetObjectCommand } = require("@aws-sdk/client-s3");
const {
  SecretsManagerClient,
  GetSecretValueCommand
} = require("@aws-sdk/client-secrets-manager");

const s3 = new S3Client();
const secretsClient = new SecretsManagerClient();

let client;
let isConnected = false;
let cachedCreds = null;

// 🔐 Get DB credentials
async function getDBCredentials() {
  if (cachedCreds) return cachedCreds;

  const command = new GetSecretValueCommand({
    SecretId: process.env.SECRET_NAME
  });

  const response = await secretsClient.send(command);
  const secret = JSON.parse(response.SecretString);

  cachedCreds = {
    username: secret.username,
    password: secret.password
  };

  return cachedCreds;
}

// 🔌 Connect DB
async function connectDB() {
  if (isConnected) return;

  const creds = await getDBCredentials();

  client = new Client({
    host: process.env.DB_HOST,
    user: creds.username,
    password: creds.password,
    database: "logisticdb",
    port: 5432,
    ssl: { rejectUnauthorized: false }
  });

  await client.connect();
  isConnected = true;
}

// 🔁 Convert stream → string
const streamToString = (stream) =>
  new Promise((resolve, reject) => {
    const chunks = [];
    stream.on("data", chunk => chunks.push(chunk));
    stream.on("end", () =>
      resolve(Buffer.concat(chunks).toString("utf-8"))
    );
    stream.on("error", reject);
  });

// 📄 CSV parser
function parseCSV(data) {
  const lines = data.split("\n").filter(l => l.trim());
  const headers = lines[0].split(",");

  return lines.slice(1).map(line => {
    const values = line.split(",");
    let obj = {};
    headers.forEach((h, i) => (obj[h.trim()] = values[i]?.trim()));
    return obj;
  });
}

// ✅ ENUM VALIDATION
const VALID_STATUS = [
  "CREATED",
  "IN_TRANSIT",
  "DELAYED",
  "DELIVERED",
  "CANCELLED"
];

exports.handler = async (event) => {
  try {
    await connectDB();

    for (const record of event.Records) {
      const bucket = record.s3.bucket.name;
      const key = decodeURIComponent(record.s3.object.key);

      const command = new GetObjectCommand({
        Bucket: bucket,
        Key: key
      });

      const res = await s3.send(command);
      const content = await streamToString(res.Body);

      const rows = parseCSV(content);

      // ================= SHIPMENTS =================
      if (key.includes("shipments")) {
        for (const r of rows) {
          await client.query(
            `INSERT INTO shipments 
            (shipment_id, order_id, origin, destination, weight_kg, created_at)
            VALUES ($1,$2,$3,$4,$5,NOW())
            ON CONFLICT (shipment_id) DO NOTHING`,
            [
              r.shipment_id,
              r.order_id,
              r.origin,
              r.destination,
              Number(r.weight_kg) || 0
            ]
          );
        }
      }

      // ================= CARRIERS =================
      else if (key.includes("carriers")) {
        for (const r of rows) {
          await client.query(
            `INSERT INTO carriers 
            (carrier_id, name, email, phone, is_active)
            VALUES ($1,$2,$3,$4,$5)
            ON CONFLICT (carrier_id) DO NOTHING`,
            [
              r.carrier_id,
              r.name,
              r.email,
              r.phone,
              r.is_active === "true"
            ]
          );
        }
      }

      // ================= STATUS UPDATES =================
      else if (key.includes("status_updates")) {
        for (const r of rows) {

          // 🔒 Ensure valid ENUM value
          const status = VALID_STATUS.includes(r.status)
            ? r.status
            : "CREATED";

          await client.query(
            `INSERT INTO status_updates 
            (shipment_id, carrier_id, status, location, notes, timestamp)
            VALUES ($1,$2,$3,$4,$5,NOW())`,
            [
              r.shipment_id,
              r.carrier_id,
              status,
              r.location,
              r.notes
            ]
          );
        }
      }
    }

    return {
      statusCode: 200,
      body: JSON.stringify({ message: "ETL processing completed" })
    };

  } catch (err) {
    console.error("ETL ERROR:", err);
    return {
      statusCode: 500,
      body: JSON.stringify({ error: err.message })
    };
  }
};