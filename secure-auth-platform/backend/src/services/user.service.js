import { env } from "../config/env.js";
import { pool } from "../db/pool.js";
import { randomToken, sha256 } from "./crypto.service.js";

function nowIso() {
  return new Date().toISOString();
}

export async function findUserByEmailOrUsername(identifier) {
  const normalizedEmail = identifier.trim().toLowerCase();
  const normalizedUsername = identifier.trim();

  const { rows } = await pool.query(
    `SELECT * FROM users WHERE email = $1 OR username = $2 LIMIT 1`,
    [normalizedEmail, normalizedUsername]
  );

  return rows[0] || null;
}

export async function findUserById(id) {
  const { rows } = await pool.query(`SELECT * FROM users WHERE id = $1 LIMIT 1`, [id]);
  return rows[0] || null;
}

export async function createUser({ username, email, passwordHash }) {
  const createdAt = nowIso();
  const { rows } = await pool.query(
    `INSERT INTO users (id, username, email, password_hash, created_at, updated_at)
     VALUES (gen_random_uuid(), $1, $2, $3, $4, $4)
     RETURNING id, username, email, two_factor_enabled AS "twoFactorEnabled", created_at`,
    [username.trim(), email.trim().toLowerCase(), passwordHash, createdAt]
  );

  return rows[0];
}

export async function incrementFailedLogin(userId) {
  const lockUntil = new Date(Date.now() + env.accountLockMinutes * 60 * 1000).toISOString();
  const { rows } = await pool.query(
    `UPDATE users
     SET failed_login_attempts = failed_login_attempts + 1,
         lock_until = CASE
           WHEN failed_login_attempts + 1 >= $2 THEN $3
           ELSE lock_until
         END
     WHERE id = $1
     RETURNING failed_login_attempts, lock_until`,
    [userId, env.maxLoginAttempts, lockUntil]
  );

  return rows[0];
}

export async function resetFailedLogin(userId) {
  await pool.query(
    `UPDATE users
     SET failed_login_attempts = 0,
         lock_until = NULL,
         last_login_at = $2,
         updated_at = $2
     WHERE id = $1`,
    [userId, nowIso()]
  );
}

export function isAccountLocked(user) {
  return Boolean(user.lock_until && new Date(user.lock_until) > new Date());
}

export async function storeEncryptedTwoFactorSecret(userId, encryptedSecret) {
  await pool.query(
    `UPDATE users
     SET two_factor_secret_encrypted = $2
       , updated_at = $3
     WHERE id = $1`,
    [userId, encryptedSecret, nowIso()]
  );
}

export async function enableTwoFactor(userId, encryptedSecret) {
  await pool.query(
    `UPDATE users
     SET two_factor_enabled = TRUE,
         two_factor_secret_encrypted = $2,
         updated_at = $3
     WHERE id = $1`,
    [userId, encryptedSecret, nowIso()]
  );
}

export async function disableTwoFactor(userId) {
  await pool.query(
    `UPDATE users
     SET two_factor_enabled = FALSE,
         two_factor_secret_encrypted = NULL,
         updated_at = $2
     WHERE id = $1`,
    [userId, nowIso()]
  );
}

export async function saveTrustedDevice({ userId, rawToken, userAgent, expiresAt }) {
  await pool.query(
    `INSERT INTO trusted_devices (id, user_id, token_hash, user_agent, expires_at, created_at)
     VALUES ($1, $2, $3, $4, $5, $6)`,
    [randomToken(16), userId, sha256(rawToken), userAgent || "", expiresAt.toISOString(), nowIso()]
  );
}

export async function isTrustedDevice(userId, rawToken) {
  const { rows } = await pool.query(
    `SELECT id
     FROM trusted_devices
     WHERE user_id = $1
       AND token_hash = $2
       AND expires_at > $3
     LIMIT 1`,
    [userId, sha256(rawToken), nowIso()]
  );

  return Boolean(rows[0]);
}

export async function purgeExpiredTrustedDevices() {
  await pool.query(`DELETE FROM trusted_devices WHERE expires_at <= $1`, [nowIso()]);
}
