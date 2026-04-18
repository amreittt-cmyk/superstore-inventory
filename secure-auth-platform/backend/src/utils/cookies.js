import { env } from "../config/env.js";

const baseCookieOptions = {
  httpOnly: true,
  sameSite: "strict",
  secure: env.isProduction || env.cookieSecure,
  path: "/"
};

export function setAuthCookie(res, token) {
  res.cookie("auth_token", token, {
    ...baseCookieOptions,
    maxAge: 8 * 60 * 60 * 1000
  });
}

export function clearAuthCookie(res) {
  res.clearCookie("auth_token", baseCookieOptions);
}

export function setPendingTwoFactorCookie(res, token) {
  res.cookie("pending_2fa_token", token, {
    ...baseCookieOptions,
    maxAge: 10 * 60 * 1000
  });
}

export function clearPendingTwoFactorCookie(res) {
  res.clearCookie("pending_2fa_token", baseCookieOptions);
}

export function setTrustedDeviceCookie(res, token) {
  res.cookie("trusted_device", token, {
    ...baseCookieOptions,
    maxAge: env.trustDeviceExpiresDays * 24 * 60 * 60 * 1000
  });
}

export function clearTrustedDeviceCookie(res) {
  res.clearCookie("trusted_device", baseCookieOptions);
}

export function setCsrfCookie(res, token) {
  res.cookie("csrf_token", token, {
    httpOnly: false,
    sameSite: "strict",
    secure: env.isProduction || env.cookieSecure,
    path: "/"
  });
}

