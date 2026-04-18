import jwt from "jsonwebtoken";
import { env } from "../config/env.js";

export function signAuthToken(user) {
  return jwt.sign(
    { sub: user.id, email: user.email, username: user.username, type: "auth" },
    env.jwtSecret,
    { expiresIn: env.jwtExpiresIn }
  );
}

export function signPendingTwoFactorToken(user) {
  return jwt.sign(
    { sub: user.id, type: "pending-2fa" },
    env.jwtSecret,
    { expiresIn: env.pending2faExpiresIn }
  );
}

export function verifyToken(token) {
  return jwt.verify(token, env.jwtSecret);
}

