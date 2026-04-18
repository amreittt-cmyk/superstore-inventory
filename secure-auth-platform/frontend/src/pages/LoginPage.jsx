import { useState } from "react";
import { login, verifyLoginOtp } from "../api/client";

export function LoginPage({ onLoggedIn, onShowRegister }) {
  const [credentials, setCredentials] = useState({ identifier: "", password: "" });
  const [otp, setOtp] = useState("");
  const [rememberDevice, setRememberDevice] = useState(false);
  const [requiresTwoFactor, setRequiresTwoFactor] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  async function handleCredentialSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError("");
    setMessage("");

    try {
      const result = await login(credentials);
      if (result.requiresTwoFactor) {
        setRequiresTwoFactor(true);
        setMessage(result.message);
        return;
      }

      onLoggedIn(result.user);
    } catch (submitError) {
      setError(submitError.message);
      setRequiresTwoFactor(false);
    } finally {
      setLoading(false);
    }
  }

  async function handleOtpSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError("");

    try {
      const result = await verifyLoginOtp({
        token: otp,
        rememberDevice
      });
      onLoggedIn(result.user);
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="panel">
      <div className="panel-header">
        <p className="eyebrow">Sign In</p>
        <h1>Two-step authentication that only prompts when credentials are valid</h1>
        <p className="muted">Incorrect username or password never triggers a 2FA request.</p>
      </div>

      {!requiresTwoFactor ? (
        <form className="form" onSubmit={handleCredentialSubmit}>
          <label>
            Username or email
            <input
              value={credentials.identifier}
              onChange={(event) =>
                setCredentials((current) => ({ ...current, identifier: event.target.value }))
              }
              autoComplete="username"
            />
          </label>

          <label>
            Password
            <input
              type="password"
              value={credentials.password}
              onChange={(event) =>
                setCredentials((current) => ({ ...current, password: event.target.value }))
              }
              autoComplete="current-password"
            />
          </label>

          {error ? <p className="error">{error}</p> : null}

          <button className="button primary" disabled={loading} type="submit">
            {loading ? "Checking credentials..." : "Continue"}
          </button>
        </form>
      ) : (
        <form className="form" onSubmit={handleOtpSubmit}>
          <label>
            Authenticator code
            <input
              inputMode="numeric"
              maxLength={6}
              value={otp}
              onChange={(event) => setOtp(event.target.value.replace(/\D/g, ""))}
              placeholder="123456"
            />
          </label>

          <label className="checkbox-row">
            <input
              type="checkbox"
              checked={rememberDevice}
              onChange={(event) => setRememberDevice(event.target.checked)}
            />
            <span>Remember this device for 30 days</span>
          </label>

          {message ? <p className="info">{message}</p> : null}
          {error ? <p className="error">{error}</p> : null}

          <button className="button primary" disabled={otp.length !== 6 || loading} type="submit">
            {loading ? "Verifying code..." : "Verify 2FA"}
          </button>
        </form>
      )}

      <button className="link-button" onClick={onShowRegister} type="button">
        Need an account? Register
      </button>
    </section>
  );
}

