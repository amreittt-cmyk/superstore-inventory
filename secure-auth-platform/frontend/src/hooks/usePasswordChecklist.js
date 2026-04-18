import { useMemo } from "react";

export function usePasswordChecklist(password) {
  return useMemo(
    () => ({
      minLength: password.length >= 12,
      hasLowercase: /[a-z]/.test(password),
      hasUppercase: /[A-Z]/.test(password),
      hasNumber: /\d/.test(password),
      hasSpecial: /[^A-Za-z0-9]/.test(password)
    }),
    [password]
  );
}

