import { useState } from "react";
import {
  confirmTwoFactorSetup,
  disableTwoFactor,
  logout,
  startTwoFactorSetup
} from "../api/client";

export function DashboardPage({ user, onLoggedOut, onUserUpdated }) {
  const [setupData, setSetupData] = useState(null);
  const [token, setToken] = useState("");
  const [disablePassword, setDisablePassword] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleStartSetup() {
    setLoading(true);
    setError("");
    setMessage("");

    try {
      const result = await startTwoFactorSetup();
      setSetupData(result);
      setMessage("Scan the QR code with your authenticator app, then confirm using a 6-digit code.");
    } catch (actionError) {
      setError(actionError.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleConfirmSetup(event) {
    event.preventDefault();
    setLoading(true);
    setError("");

    try {
      await confirmTwoFactorSetup({ token });
      setSetupData(null);
      setToken("");
      setMessage("Two-factor authentication is now enabled.");
      onUserUpdated({ ...user, twoFactorEnabled: true });
    } catch (actionError) {
      setError(actionError.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleDisable(event) {
    event.preventDefault();
    setLoading(true);
    setError("");

    try {
      await disableTwoFactor({ password: disablePassword });
      setDisablePassword("");
      setMessage("Two-factor authentication has been disabled.");
      onUserUpdated({ ...user, twoFactorEnabled: false });
    } catch (actionError) {
      setError(actionError.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleLogout() {
    await logout();
    onLoggedOut();
  }

  return (
    <section className="panel">
      <div className="panel-header">
        <p className="eyebrow">Dashboard</p>
        <h1>Welcome, {user.username}</h1>
        <p className="muted">{user.email}</p>
      </div>

      <div className="status-card">
        <strong>2FA status:</strong> {user.twoFactorEnabled ? "Enabled" : "Not enabled"}
      </div>

      {!user.twoFactorEnabled ? (
        <div className="stack">
          <button className="button primary" onClick={handleStartSetup} type="button" disabled={loading}>
            {loading ? "Preparing 2FA..." : "Set up authenticator app"}
          </button>

          {setupData ? (
            <div className="qr-card">
              <img alt="2FA QR code" src={setupData.qrCodeDataUrl} className="qr-image" />
              <p className="muted">Manual key: {setupData.manualEntryKey}</p>

              <form className="form" onSubmit={handleConfirmSetup}>
                <label>
                  Enter 6-digit code
                  <input
                    inputMode="numeric"
                    maxLength={6}
                    value={token}
                    onChange={(event) => setToken(event.target.value.replace(/\D/g, ""))}
                  />
                </label>

                <button className="button primary" disabled={token.length !== 6 || loading} type="submit">
                  Confirm 2FA
                </button>
              </form>
            </div>
          ) : null}
        </div>
      ) : (
        <form className="form" onSubmit={handleDisable}>
          <label>
            Enter password to disable 2FA
            <input
              type="password"
              value={disablePassword}
              onChange={(event) => setDisablePassword(event.target.value)}
              autoComplete="current-password"
            />
          </label>

          <button className="button danger" disabled={!disablePassword || loading} type="submit">
            Disable 2FA
          </button>
        </form>
      )}

      {message ? <p className="info">{message}</p> : null}
      {error ? <p className="error">{error}</p> : null}

      <button className="button secondary" onClick={handleLogout} type="button">
        Logout
      </button>
    </section>
  );
}

