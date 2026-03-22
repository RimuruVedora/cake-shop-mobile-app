const path = require("path");
const crypto = require("crypto");
const express = require("express");
const bcrypt = require("bcryptjs");
const Database = require("better-sqlite3");
const nodemailer = require("nodemailer");

const PORT = parseInt(process.env.PORT || "8080", 10);
const MAIL_USERNAME = process.env.MAIL_USERNAME || "";
const MAIL_PASSWORD = process.env.MAIL_PASSWORD || "";

const dbPath = path.join(__dirname, "data.sqlite");
const db = new Database(dbPath);
db.pragma("journal_mode = WAL");

db.exec(`
  CREATE TABLE IF NOT EXISTS sellers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name TEXT NOT NULL,
    middle_initial TEXT,
    last_name TEXT NOT NULL,
    age INTEGER NOT NULL,
    gender TEXT NOT NULL,
    contact_number TEXT NOT NULL,
    government_id TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    created_at TEXT NOT NULL
  );

  CREATE TABLE IF NOT EXISTS otps (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    email TEXT NOT NULL,
    purpose TEXT NOT NULL,
    otp_hash TEXT NOT NULL,
    expires_at INTEGER NOT NULL,
    consumed_at INTEGER,
    created_at INTEGER NOT NULL
  );

  CREATE INDEX IF NOT EXISTS idx_otps_email_purpose_created_at
    ON otps(email, purpose, created_at);
`);

const app = express();
app.use(express.json({ limit: "256kb" }));

const transporter = MAIL_USERNAME && MAIL_PASSWORD
  ? nodemailer.createTransport({
      service: "gmail",
      auth: {
        user: MAIL_USERNAME,
        pass: MAIL_PASSWORD
      }
    })
  : null;

function nowMs() {
  return Date.now();
}

function normalizeEmail(email) {
  return String(email || "").trim().toLowerCase();
}

function ok(res, data) {
  res.json(Object.assign({ ok: true }, data || {}));
}

function bad(res, message, status) {
  res.status(status || 400).json({ ok: false, error: message });
}

function randomOtp() {
  const n = 100000 + Math.floor(Math.random() * 900000);
  return String(n);
}

function otpHash(email, otp) {
  const salt = process.env.OTP_SALT || "dev_salt_change_me";
  return crypto.createHash("sha256").update(`${salt}|${normalizeEmail(email)}|${otp}`).digest("hex");
}

async function sendOtpEmail(email, otp, purpose) {
  if (!transporter) {
    throw new Error("MAIL_NOT_CONFIGURED");
  }
  const subject = purpose === "register" ? "Your registration OTP code" : "Your login OTP code";
  const text = `Your OTP code is: ${otp}\n\nThis code expires in 10 minutes.`;

  await transporter.sendMail({
    from: MAIL_USERNAME,
    to: email,
    subject,
    text
  });
}

app.get("/health", (req, res) => ok(res, { service: "jomer-backend" }));

app.post("/api/otp/request", async (req, res) => {
  const email = normalizeEmail(req.body && req.body.email);
  const purpose = String((req.body && req.body.purpose) || "").trim().toLowerCase();

  if (!email || !email.includes("@") || !email.includes(".")) {
    return bad(res, "Invalid email.");
  }
  if (purpose !== "register" && purpose !== "login") {
    return bad(res, "Invalid purpose.");
  }

  const otp = randomOtp();
  const expiresAt = nowMs() + 10 * 60 * 1000;
  const createdAt = nowMs();

  db.prepare(
    "INSERT INTO otps(email, purpose, otp_hash, expires_at, created_at) VALUES (?, ?, ?, ?, ?)"
  ).run(email, purpose, otpHash(email, otp), expiresAt, createdAt);

  try {
    await sendOtpEmail(email, otp, purpose);
  } catch (e) {
    if (String(e && e.message) === "MAIL_NOT_CONFIGURED") {
      return bad(res, "Email service is not configured on the server.", 500);
    }
    if (process.env.DEV_RETURN_OTP === "1") {
      return ok(res, { otp });
    }
    return bad(res, "Failed to send OTP email.", 500);
  }

  return ok(res, {});
});

function consumeOtpOrNull(email, purpose, otp) {
  const row = db.prepare(
    "SELECT id, otp_hash, expires_at, consumed_at FROM otps WHERE email = ? AND purpose = ? ORDER BY created_at DESC LIMIT 1"
  ).get(email, purpose);

  if (!row) {
    return null;
  }
  if (row.consumed_at) {
    return null;
  }
  if (nowMs() > row.expires_at) {
    return null;
  }
  if (row.otp_hash !== otpHash(email, otp)) {
    return null;
  }
  db.prepare("UPDATE otps SET consumed_at = ? WHERE id = ?").run(nowMs(), row.id);
  return row.id;
}

app.post("/api/auth/register", (req, res) => {
  const body = req.body || {};

  const firstName = String(body.firstName || "").trim();
  const middleInitial = String(body.middleInitial || "").trim();
  const lastName = String(body.lastName || "").trim();
  const age = parseInt(String(body.age || ""), 10);
  const gender = String(body.gender || "").trim();
  const contactNumber = String(body.contactNumber || "").trim();
  const governmentId = String(body.governmentId || "").trim();
  const email = normalizeEmail(body.email);
  const password = String(body.password || "");
  const otp = String(body.otp || "").trim();

  if (!firstName || !lastName || !Number.isFinite(age) || age < 1 || age > 120) {
    return bad(res, "Invalid name or age.");
  }
  if (!gender || !contactNumber || !governmentId) {
    return bad(res, "Missing required fields.");
  }
  if (!email || !email.includes("@") || !email.includes(".")) {
    return bad(res, "Invalid email.");
  }
  if (!password || password.length < 6) {
    return bad(res, "Password too short.");
  }
  if (!otp) {
    return bad(res, "OTP required.");
  }

  const used = consumeOtpOrNull(email, "register", otp);
  if (!used) {
    return bad(res, "Invalid or expired OTP.");
  }

  const existing = db.prepare("SELECT id FROM sellers WHERE email = ?").get(email);
  if (existing) {
    return bad(res, "Email already registered.");
  }

  const passwordHash = bcrypt.hashSync(password, 10);
  const createdAt = new Date().toISOString();

  const info = db.prepare(
    `INSERT INTO sellers(
      first_name, middle_initial, last_name, age, gender,
      contact_number, government_id, email, password_hash, created_at
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`
  ).run(
    firstName,
    middleInitial || null,
    lastName,
    age,
    gender,
    contactNumber,
    governmentId,
    email,
    passwordHash,
    createdAt
  );

  return ok(res, {
    seller: {
      id: info.lastInsertRowid,
      email,
      displayName: middleInitial
        ? `${firstName} ${middleInitial.toUpperCase().slice(0, 1)}. ${lastName}`
        : `${firstName} ${lastName}`
    }
  });
});

app.post("/api/auth/login", (req, res) => {
  const body = req.body || {};
  const email = normalizeEmail(body.email);
  const password = String(body.password || "");
  const otp = String(body.otp || "").trim();

  if (!email || !password || !otp) {
    return bad(res, "Email, password, and OTP are required.");
  }

  const used = consumeOtpOrNull(email, "login", otp);
  if (!used) {
    return bad(res, "Invalid or expired OTP.");
  }

  const seller = db.prepare(
    "SELECT id, first_name, middle_initial, last_name, email, password_hash FROM sellers WHERE email = ?"
  ).get(email);
  if (!seller) {
    return bad(res, "Invalid email or password.", 401);
  }

  const okPass = bcrypt.compareSync(password, seller.password_hash);
  if (!okPass) {
    return bad(res, "Invalid email or password.", 401);
  }

  const displayName = seller.middle_initial
    ? `${seller.first_name} ${String(seller.middle_initial).toUpperCase().slice(0, 1)}. ${seller.last_name}`
    : `${seller.first_name} ${seller.last_name}`;

  return ok(res, {
    seller: {
      id: seller.id,
      email: seller.email,
      displayName
    }
  });
});

app.listen(PORT, () => {
  console.log(`Jomer backend running on http://localhost:${PORT}`);
});
