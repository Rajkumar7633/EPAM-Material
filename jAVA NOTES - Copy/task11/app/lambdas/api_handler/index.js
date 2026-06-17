const { Client } = require("pg");
const {
  SecretsManagerClient,
  GetSecretValueCommand
} = require("@aws-sdk/client-secrets-manager");

const secretsClient = new SecretsManagerClient();

let client;
let isConnected = false;
let cachedCreds = null;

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

const response = (status, data) => ({
  statusCode: status,
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(data)
});

exports.handler = async (event) => {
  try {
    await connectDB();

    const method = event.httpMethod;
    const path = event.resource;
    const body = event.body ? JSON.parse(event.body) : null;

    // ================= INIT DB =================
    if (method === "POST" && path === "/initdb") {
      await client.query(`
        DROP TABLE IF EXISTS status_updates;
        DROP TABLE IF EXISTS shipments;
        DROP TABLE IF EXISTS carriers;
        DROP TYPE IF EXISTS shipment_status;

        CREATE TYPE shipment_status AS ENUM (
          'CREATED',
          'IN_TRANSIT',
          'DELAYED',
          'DELIVERED',
          'CANCELLED'
        );

        CREATE TABLE shipments (
          shipment_id VARCHAR(50) PRIMARY KEY,
          order_id VARCHAR(50),
          origin VARCHAR(100),
          destination VARCHAR(100),
          weight_kg NUMERIC,
          created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
        );

        CREATE TABLE carriers (
          carrier_id VARCHAR(50) PRIMARY KEY,
          name VARCHAR(100),
          email VARCHAR(100),
          phone VARCHAR(20),
          is_active BOOLEAN
        );

        CREATE TABLE status_updates (
          update_id SERIAL PRIMARY KEY,
          shipment_id VARCHAR(50),
          carrier_id VARCHAR(50),
          status shipment_status,
          location VARCHAR(100),
          notes TEXT,
          timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,

          CONSTRAINT fk_shipment
            FOREIGN KEY (shipment_id)
            REFERENCES shipments(shipment_id),

          CONSTRAINT fk_carrier
            FOREIGN KEY (carrier_id)
            REFERENCES carriers(carrier_id)
        );
      `);

      return response(200, { message: "DB Initialized" });
    }

    // ================= SHIPMENTS =================
    if (method === "POST" && path === "/shipments") {
      await client.query(
        `INSERT INTO shipments 
        (shipment_id, order_id, origin, destination, weight_kg, created_at)
        VALUES ($1,$2,$3,$4,$5,NOW())`,
        [
          body.shipment_id,
          body.order_id,
          body.origin,
          body.destination,
          body.weight_kg
        ]
      );
      return response(201, { message: "Shipment created" });
    }

if (method === "GET" && path === "/shipments/{shipmentId}") {
  const id = event.pathParameters.shipmentId;

  const res = await client.query(
    "SELECT * FROM shipments WHERE shipment_id=$1",
    [id]
  );

  if (res.rows.length === 0)
    return response(404, { message: "Not found" });

  const shipment = res.rows[0];

  shipment.weight_kg = Number(shipment.weight_kg);

  return response(200, shipment);
}

    if (method === "PATCH" && path === "/shipments/{shipmentId}") {
      const id = event.pathParameters.shipmentId;

      await client.query(
        `UPDATE shipments 
         SET order_id=$1, origin=$2, destination=$3, weight_kg=$4 
         WHERE shipment_id=$5`,
        [
          body.order_id,
          body.origin,
          body.destination,
          body.weight_kg,
          id
        ]
      );

      return response(200, { message: "Shipment updated" });
    }

    if (method === "DELETE" && path === "/shipments/{shipmentId}") {
      const id = event.pathParameters.shipmentId;

      await client.query(
        "DELETE FROM shipments WHERE shipment_id=$1",
        [id]
      );

      return response(200, { message: "Shipment deleted" });
    }

    // ================= CARRIERS =================
    if (method === "POST" && path === "/carriers") {
      await client.query(
        `INSERT INTO carriers (carrier_id, name, email, phone, is_active)
         VALUES ($1,$2,$3,$4,$5)`,
        [
          body.carrier_id,
          body.name,
          body.email,
          body.phone,
          body.is_active
        ]
      );

      return response(201, { message: "Carrier created" });
    }

    if (method === "GET" && path === "/carriers/{carrierId}") {
      const id = event.pathParameters.carrierId;

      const res = await client.query(
        "SELECT * FROM carriers WHERE carrier_id=$1",
        [id]
      );

      if (res.rows.length === 0)
        return response(404, { message: "Not found" });

      return response(200, res.rows[0]);
    }

    if (method === "PATCH" && path === "/carriers/{carrierId}") {
      const id = event.pathParameters.carrierId;

      await client.query(
        `UPDATE carriers 
         SET name=$1, email=$2, phone=$3, is_active=$4 
         WHERE carrier_id=$5`,
        [body.name, body.email, body.phone, body.is_active, id]
      );

      return response(200, { message: "Carrier updated" });
    }

    if (method === "DELETE" && path === "/carriers/{carrierId}") {
      const id = event.pathParameters.carrierId;

      await client.query(
        "DELETE FROM carriers WHERE carrier_id=$1",
        [id]
      );

      return response(200, { message: "Carrier deleted" });
    }

    // ================= STATUS UPDATES =================
    if (method === "POST" && path === "/statusupdates") {
      await client.query(
        `INSERT INTO status_updates 
        (shipment_id, carrier_id, status, location, notes, timestamp)
        VALUES ($1,$2,$3,$4,$5,NOW())`,
        [
          body.shipment_id,
          body.carrier_id,
          body.status,
          body.location,
          body.notes
        ]
      );

      return response(201, { message: "Status added" });
    }

    if (method === "GET" && path === "/statusupdates/{shipmentId}") {
      const id = event.pathParameters.shipmentId;

      const res = await client.query(
        "SELECT * FROM status_updates WHERE shipment_id=$1",
        [id]
      );

      return response(200, res.rows);
    }

    return response(404, { message: "Route not found" });

  } catch (err) {
    console.error("ERROR:", err);
    return response(500, { error: err.message });
  }
};