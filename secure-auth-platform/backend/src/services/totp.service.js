import QRCode from "qrcode";
import speakeasy from "speakeasy";

export async function generateTotpSetup(email) {
  const secret = speakeasy.generateSecret({
    name: `Secure Auth Platform (${email})`,
    issuer: "Secure Auth Platform",
    length: 20
  });

  const qrCodeDataUrl = await QRCode.toDataURL(secret.otpauth_url);

  return {
    base32: secret.base32,
    otpauthUrl: secret.otpauth_url,
    qrCodeDataUrl
  };
}

export function verifyTotpToken(secret, token) {
  return speakeasy.totp.verify({
    secret,
    encoding: "base32",
    token,
    window: 1
  });
}

