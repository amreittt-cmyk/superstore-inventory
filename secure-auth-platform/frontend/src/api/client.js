const apiHost = window.location.hostname === "127.0.0.1" ? "127.0.0.1" : "localhost";
const API_BASE_URL = `http://${apiHost}:4000/api`;

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    credentials: "include",
    headers: {
      "Content-Type": "application/json",
      ...(window.__csrfToken ? { "x-csrf-token": window.__csrfToken } : {}),
      ...(options.headers || {})
    },
    ...options
  });

  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(data.message || "Request failed.");
  }

  return data;
}

export async function fetchCsrfToken() {
  const data = await request("/auth/csrf-token", { method: "GET" });
  window.__csrfToken = data.csrfToken;
  return data;
}

export function register(payload) {
  return request("/auth/register", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function login(payload) {
  return request("/auth/login", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function verifyLoginOtp(payload) {
  return request("/auth/2fa/verify-login", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function fetchCurrentUser() {
  return request("/auth/me");
}

export function logout() {
  return request("/auth/logout", { method: "POST" });
}

export function startTwoFactorSetup() {
  return request("/auth/2fa/setup", { method: "POST", body: JSON.stringify({}) });
}

export function confirmTwoFactorSetup(payload) {
  return request("/auth/2fa/confirm", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function disableTwoFactor(payload) {
  return request("/auth/2fa/disable", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}
