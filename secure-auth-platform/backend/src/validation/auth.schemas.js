import { z } from "zod";
import { isStrongPassword } from "../utils/passwordPolicy.js";

const usernameRegex = /^[a-zA-Z0-9_]{3,30}$/;

export const registerSchema = z.object({
  username: z
    .string()
    .trim()
    .min(3)
    .max(30)
    .regex(usernameRegex, "Username must be 3-30 characters and contain only letters, numbers, or underscores."),
  email: z.string().trim().email(),
  password: z
    .string()
    .min(12)
    .refine((value) => isStrongPassword(value), "Password does not meet the required strength policy.")
});

export const loginSchema = z.object({
  identifier: z.string().trim().min(3).max(255),
  password: z.string().min(1).max(256)
});

export const verifyLoginTwoFactorSchema = z.object({
  token: z.string().regex(/^\d{6}$/, "OTP must be a 6-digit code."),
  rememberDevice: z.boolean().optional().default(false)
});

export const confirmTwoFactorSchema = z.object({
  token: z.string().regex(/^\d{6}$/, "OTP must be a 6-digit code.")
});

export const disableTwoFactorSchema = z.object({
  password: z.string().min(1).max(256)
});

