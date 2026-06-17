import { readFileSync, existsSync } from 'fs';
import { fileURLToPath } from 'url';
import { dirname, join } from 'path';
import puppeteer from 'puppeteer';

const __dirname = dirname(fileURLToPath(import.meta.url));
const htmlPath = join(__dirname, 'SOLID-and-OOP-Guide.html');
const pdfPath = join(__dirname, 'SOLID-and-OOP-Guide.pdf');

function findBrowserExecutable() {
  const candidates = [
    process.env.PUPPETEER_EXECUTABLE_PATH,
    join(process.env.LOCALAPPDATA || '', 'Google', 'Chrome', 'Application', 'chrome.exe'),
    'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
    'C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe',
    'C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe',
    'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
  ].filter(Boolean);

  for (const path of candidates) {
    if (existsSync(path)) {
      return path;
    }
  }
  return null;
}

const html = readFileSync(htmlPath, 'utf8');
const executablePath = findBrowserExecutable();

const launchOptions = {
  headless: true,
  args: ['--no-sandbox', '--disable-setuid-sandbox'],
};

if (executablePath) {
  launchOptions.executablePath = executablePath;
  console.log('Using browser:', executablePath);
} else {
  console.log('No local Chrome/Edge found. Trying Puppeteer bundled browser...');
  console.log('If this fails, run: npx puppeteer browsers install chrome');
}

const browser = await puppeteer.launch(launchOptions);

try {
  const page = await browser.newPage();
  await page.setContent(html, { waitUntil: 'networkidle0' });
  await page.pdf({
    path: pdfPath,
    format: 'A4',
    printBackground: true,
    margin: { top: '15mm', right: '12mm', bottom: '15mm', left: '12mm' },
  });
  console.log('PDF created:', pdfPath);
} finally {
  await browser.close();
}
