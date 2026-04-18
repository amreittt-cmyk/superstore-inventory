import { Router } from "express";
import {
  beginTwoFactorSetup,
  confirmTwoFactorSetup,
  disableTwoFactorForUser,
  login,
  logout,
  me,
  register,
  verifyLoginTwoFactor
} from "../controllers/auth.controller.js";
import { requireAuth } from "../middleware/auth.middleware.js";
import { issueCsrfToken } from "../middleware/csrf.middleware.js";
import { authLimiter } from "../middleware/rateLimit.middleware.js";
import { asyncHandler } from "../utils/asyncHandler.js";

export const authRouter = Router();

authRouter.get("/csrf-token", issueCsrfToken);
authRouter.post("/register", authLimiter, asyncHandler(register));
authRouter.post("/login", authLimiter, asyncHandler(login));
authRouter.post("/2fa/verify-login", authLimiter, asyncHandler(verifyLoginTwoFactor));
authRouter.post("/logout", asyncHandler(logout));
authRouter.get("/me", requireAuth, asyncHandler(me));
authRouter.post("/2fa/setup", requireAuth, asyncHandler(beginTwoFactorSetup));
authRouter.post("/2fa/confirm", requireAuth, asyncHandler(confirmTwoFactorSetup));
authRouter.post("/2fa/disable", requireAuth, asyncHandler(disableTwoFactorForUser));

