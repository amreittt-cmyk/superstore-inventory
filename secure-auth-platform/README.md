# Secure Auth Platform

Full-stack authentication system with:

- React frontend
- Express + PostgreSQL backend
- Argon2 password hashing
- TOTP 2FA with QR code setup
- Encrypted 2FA secret storage
- HttpOnly cookie-based sessions
- CSRF protection
- Rate limiting and account lockout
- Real-time password policy validation
- Optional trusted-device flow for 2FA

## Project Structure

```text
secure-auth-platform/
  backend/
  frontend/
```

## Backend Setup

1. For the quickest local run, use the included `DB_CLIENT=memory` setting in `backend/.env`.
2. For PostgreSQL instead, run `backend/database/schema.sql` and set `DB_CLIENT=postgres`.
3. Install dependencies:

```bash
cd backend
npm install
```

If PowerShell blocks `npm.ps1`, use:

```bash
npm.cmd install
```

4. Start the backend:

```bash
npm run dev
```

## Frontend Setup

1. Install dependencies:

```bash
cd frontend
npm install
```

2. Start the frontend:

```bash
npm run dev
```

If needed on Windows PowerShell:

```bash
npm.cmd run dev
```

The frontend expects the backend at `http://localhost:4000`.

## Useful Secret Generation

Generate a 64-character encryption key:

```bash
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

## Authentication Flow

### Registration

1. User enters username, email, and password.
2. Password must meet all required rules before submit is enabled.
3. Backend validates input again and stores the password with Argon2.

### 2FA Setup

1. Signed-in user requests 2FA setup.
2. Backend generates a TOTP secret and QR code.
3. User scans with Google Authenticator or Microsoft Authenticator.
4. User confirms a valid 6-digit code.
5. Backend encrypts and stores the secret, then enables 2FA.

### Login

1. Backend validates identifier and password first.
2. If credentials are wrong, 2FA is never requested.
3. If credentials are correct and 2FA is enabled, backend asks for TOTP.
4. User submits the OTP.
5. If "Remember this device" is checked, a trusted-device cookie is issued.
6. Backend sets an authenticated session cookie after successful verification.

## API Endpoints

- `GET /api/auth/csrf-token`
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/2fa/verify-login`
- `POST /api/auth/logout`
- `GET /api/auth/me`
- `POST /api/auth/2fa/setup`
- `POST /api/auth/2fa/confirm`
- `POST /api/auth/2fa/disable`

## Security Controls

- Argon2 password hashing
- AES-256-GCM encryption for TOTP secrets
- HttpOnly auth cookie
- SameSite cookie policy
- CSRF token validation for state-changing requests
- `helmet` hardening headers
- Login rate limiting
- Failed-attempt account lockout
- Zod input validation on the backend
- Parameterized SQL queries with `pg`
