import dotenv from "dotenv";

dotenv.config();

const dbClient = process.env.DB_CLIENT || "memory";
const required = ["JWT_SECRET", "ENCRYPTION_KEY"];

if (dbClient === "postgres") {
  required.push("DATABASE_URL");
}

for (const key of required) {
  if (!process.env[key]) {
    throw new Error(`Missing required environment variable: ${key}`);
  }
}

if (!/^[a-fA-F0-9]{64}$/.test(process.env.ENCRYPTION_KEY)) {
  throw new Error("ENCRYPTION_KEY must be a 64-character hex string.");
}

export const env = {
  dbClient,
  port: Number(process.env.PORT || 4000),
  nodeEnv: process.env.NODE_ENV || "development",
  clientOrigin: process.env.CLIENT_ORIGIN || "http://localhost:5173",
  clientOrigins: (process.env.CLIENT_ORIGINS || process.env.CLIENT_ORIGIN || "http://localhost:5173")
    .split(",")
    .map((value) => value.trim())
    .filter(Boolean),
  databaseUrl: process.env.DATABASE_URL,
  jwtSecret: process.env.JWT_SECRET,
  jwtExpiresIn: process.env.JWT_EXPIRES_IN || "8h",
  pending2faExpiresIn: process.env.PENDING_2FA_EXPIRES_IN || "10m",
  trustDeviceExpiresDays: Number(process.env.TRUST_DEVICE_EXPIRES_DAYS || 30),
  encryptionKey: process.env.ENCRYPTION_KEY,
  cookieSecure: process.env.COOKIE_SECURE === "true",
  maxLoginAttempts: Number(process.env.MAX_LOGIN_ATTEMPTS || 5),
  accountLockMinutes: Number(process.env.ACCOUNT_LOCK_MINUTES || 15),
  isProduction: (process.env.NODE_ENV || "development") === "production"
};
