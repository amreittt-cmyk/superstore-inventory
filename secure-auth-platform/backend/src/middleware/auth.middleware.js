import { findUserById } from "../services/user.service.js";
import { verifyToken } from "../services/token.service.js";

export async function requireAuth(req, res, next) {
  try {
    const token = req.cookies.auth_token;
    if (!token) {
      return res.status(401).json({ message: "Authentication required." });
    }

    const payload = verifyToken(token);
    if (payload.type !== "auth") {
      return res.status(401).json({ message: "Invalid session token." });
    }

    const user = await findUserById(payload.sub);
    if (!user) {
      return res.status(401).json({ message: "User not found." });
    }

    req.user = user;
    next();
  } catch (error) {
    return res.status(401).json({ message: "Session expired. Please sign in again." });
  }
}

