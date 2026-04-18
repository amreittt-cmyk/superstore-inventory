import { env } from "../config/env.js";
import { decryptText, encryptText, randomToken } from "../services/crypto.service.js";
import { hashPassword, verifyPassword, assertStrongPassword } from "../services/password.service.js";
import { signAuthToken, signPendingTwoFactorToken, verifyToken } from "../services/token.service.js";
import { generateTotpSetup, verifyTotpToken } from "../services/totp.service.js";
import {
  createUser,
  disableTwoFactor,
  enableTwoFactor,
  findUserByEmailOrUsername,
  findUserById,
  incrementFailedLogin,
  isAccountLocked,
  isTrustedDevice,
  purgeExpiredTrustedDevices,
  resetFailedLogin,
  saveTrustedDevice,
  storeEncryptedTwoFactorSecret
} from "../services/user.service.js";
import {
  clearAuthCookie,
  clearPendingTwoFactorCookie,
  clearTrustedDeviceCookie,
  setAuthCookie,
  setPendingTwoFactorCookie,
  setTrustedDeviceCookie
} from "../utils/cookies.js";
import {
  confirmTwoFactorSchema,
  disableTwoFactorSchema,
  loginSchema,
  registerSchema,
  verifyLoginTwoFactorSchema
} from "../validation/auth.schemas.js";

function serializeUser(user) {
  return {
    id: user.id,
    username: user.username,
    email: user.email,
    twoFactorEnabled: user.two_factor_enabled ?? user.twoFactorEnabled ?? false
  };
}

export async function register(req, res) {
  const parsed = registerSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({ message: parsed.error.issues[0].message });
  }

  const { username, email, password } = parsed.data;
  assertStrongPassword(password);

  const existingUser =
    (await findUserByEmailOrUsername(email)) || (await findUserByEmailOrUsername(username));
  if (existingUser) {
    return res.status(409).json({ message: "An account with that email or username already exists." });
  }

  const passwordHash = await hashPassword(password);
  const user = await createUser({ username, email, passwordHash });

  const authToken = signAuthToken(user);
  setAuthCookie(res, authToken);

  res.status(201).json({
    message: "Registration successful.",
    user: serializeUser(user)
  });
}

export async function login(req, res) {
  const parsed = loginSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({ message: parsed.error.issues[0].message });
  }

  const { identifier, password } = parsed.data;
  const user = await findUserByEmailOrUsername(identifier);

  if (!user) {
    return res.status(401).json({ message: "Invalid credentials." });
  }

  if (isAccountLocked(user)) {
    return res.status(423).json({
      message: "Account temporarily locked after repeated failed attempts. Please try again later."
    });
  }

  const passwordMatches = await verifyPassword(user.password_hash, password);
  if (!passwordMatches) {
    await incrementFailedLogin(user.id);
    return res.status(401).json({ message: "Invalid credentials." });
  }

  await resetFailedLogin(user.id);
  await purgeExpiredTrustedDevices();

  const trustedDeviceToken = req.cookies.trusted_device;
  const shouldBypassTwoFactor =
    user.two_factor_enabled &&
    trustedDeviceToken &&
    (await isTrustedDevice(user.id, trustedDeviceToken));

  // 2FA is only requested after the password is proven correct.
  if (user.two_factor_enabled && !shouldBypassTwoFactor) {
    const pendingToken = signPendingTwoFactorToken(user);
    setPendingTwoFactorCookie(res, pendingToken);

    return res.status(200).json({
      requiresTwoFactor: true,
      message: "Password verified. Enter your authenticator code to continue."
    });
  }

  const authToken = signAuthToken(user);
  setAuthCookie(res, authToken);
  clearPendingTwoFactorCookie(res);

  return res.status(200).json({
    requiresTwoFactor: false,
    message: "Login successful.",
    user: serializeUser(user)
  });
}

export async function verifyLoginTwoFactor(req, res) {
  const parsed = verifyLoginTwoFactorSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({ message: parsed.error.issues[0].message });
  }

  const pendingToken = req.cookies.pending_2fa_token;
  if (!pendingToken) {
    return res.status(401).json({ message: "Two-factor session expired. Please sign in again." });
  }

  let payload;
  try {
    payload = verifyToken(pendingToken);
  } catch (error) {
    return res.status(401).json({ message: "Two-factor session expired. Please sign in again." });
  }

  if (payload.type !== "pending-2fa") {
    return res.status(401).json({ message: "Invalid two-factor session." });
  }

  const user = await findUserById(payload.sub);
  const { token, rememberDevice } = parsed.data;
  const secret = user?.two_factor_secret_encrypted ? decryptText(user.two_factor_secret_encrypted) : null;

  if (!user || !secret || !verifyTotpToken(secret, token)) {
    return res.status(401).json({ message: "Invalid authenticator code." });
  }

  const authToken = signAuthToken(user);
  setAuthCookie(res, authToken);
  clearPendingTwoFactorCookie(res);

  if (rememberDevice) {
    const rawToken = randomToken(32);
    const expiresAt = new Date(Date.now() + env.trustDeviceExpiresDays * 24 * 60 * 60 * 1000);
    await saveTrustedDevice({
      userId: user.id,
      rawToken,
      userAgent: req.get("user-agent"),
      expiresAt
    });
    setTrustedDeviceCookie(res, rawToken);
  }

  return res.status(200).json({
    message: "Two-factor verification successful.",
    user: serializeUser(user)
  });
}

export async function me(req, res) {
  res.json({ user: serializeUser(req.user) });
}

export async function logout(req, res) {
  clearAuthCookie(res);
  clearPendingTwoFactorCookie(res);
  clearTrustedDeviceCookie(res);
  res.json({ message: "Logged out successfully." });
}

export async function beginTwoFactorSetup(req, res) {
  const setup = await generateTotpSetup(req.user.email);
  const encryptedSecret = encryptText(setup.base32);
  await storeEncryptedTwoFactorSecret(req.user.id, encryptedSecret);

  res.json({
    secret: setup.base32,
    qrCodeDataUrl: setup.qrCodeDataUrl,
    manualEntryKey: setup.base32
  });
}

export async function confirmTwoFactorSetup(req, res) {
  const parsed = confirmTwoFactorSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({ message: parsed.error.issues[0].message });
  }

  const secretEncrypted = req.user.two_factor_secret_encrypted;
  if (!secretEncrypted) {
    return res.status(400).json({ message: "Two-factor setup has not been started." });
  }

  const secret = decryptText(secretEncrypted);
  if (!verifyTotpToken(secret, parsed.data.token)) {
    return res.status(401).json({ message: "Invalid authenticator code." });
  }

  await enableTwoFactor(req.user.id, secretEncrypted);
  res.json({ message: "Two-factor authentication enabled successfully." });
}

export async function disableTwoFactorForUser(req, res) {
  const parsed = disableTwoFactorSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({ message: parsed.error.issues[0].message });
  }

  const passwordMatches = await verifyPassword(req.user.password_hash, parsed.data.password);
  if (!passwordMatches) {
    return res.status(401).json({ message: "Password is incorrect." });
  }

  await disableTwoFactor(req.user.id);
  clearTrustedDeviceCookie(res);
  res.json({ message: "Two-factor authentication disabled." });
}
