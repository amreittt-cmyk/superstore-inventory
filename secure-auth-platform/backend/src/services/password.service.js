import argon2 from "argon2";
import { getPasswordChecklist, isStrongPassword } from "../utils/passwordPolicy.js";

export async function hashPassword(password) {
  return argon2.hash(password, {
    type: argon2.argon2id,
    memoryCost: 19456,
    timeCost: 2,
    parallelism: 1
  });
}

export async function verifyPassword(hash, password) {
  return argon2.verify(hash, password);
}

export function assertStrongPassword(password) {
  if (!isStrongPassword(password)) {
    const checklist = getPasswordChecklist(password);
    const failedRules = Object.entries(checklist)
      .filter(([, passed]) => !passed)
      .map(([rule]) => rule);

    const error = new Error(`Password does not meet policy: ${failedRules.join(", ")}`);
    error.statusCode = 400;
    throw error;
  }
}

