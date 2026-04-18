import { randomToken } from "../services/crypto.service.js";
import { setCsrfCookie } from "../utils/cookies.js";

const unsafeMethods = new Set(["POST", "PUT", "PATCH", "DELETE"]);

export function issueCsrfToken(req, res) {
  const existing = req.cookies.csrf_token;
  const token = existing || randomToken(24);
  setCsrfCookie(res, token);
  res.json({ csrfToken: token });
}

export function requireCsrf(req, res, next) {
  if (!unsafeMethods.has(req.method)) {
    return next();
  }

  // Double-submit cookie pattern for SPA requests made with credentials.
  const cookieToken = req.cookies.csrf_token;
  const headerToken = req.headers["x-csrf-token"];

  if (!cookieToken || !headerToken || cookieToken !== headerToken) {
    return res.status(403).json({ message: "Invalid CSRF token." });
  }

  next();
}
