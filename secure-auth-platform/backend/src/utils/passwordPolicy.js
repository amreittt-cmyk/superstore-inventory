export const passwordRules = {
  minLength: 12,
  hasLowercase: /[a-z]/,
  hasUppercase: /[A-Z]/,
  hasNumber: /\d/,
  hasSpecial: /[^A-Za-z0-9]/
};

export function getPasswordChecklist(password) {
  return {
    minLength: password.length >= passwordRules.minLength,
    hasLowercase: passwordRules.hasLowercase.test(password),
    hasUppercase: passwordRules.hasUppercase.test(password),
    hasNumber: passwordRules.hasNumber.test(password),
    hasSpecial: passwordRules.hasSpecial.test(password)
  };
}

export function isStrongPassword(password) {
  return Object.values(getPasswordChecklist(password)).every(Boolean);
}

