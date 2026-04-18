import { useState } from "react";
import { register } from "../api/client";
import { PasswordChecklist } from "../components/PasswordChecklist";
import { usePasswordChecklist } from "../hooks/usePasswordChecklist";

export function RegisterPage({ onRegistered, onShowLogin }) {
  const [form, setForm] = useState({ username: "", email: "", password: "" });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const checklist = usePasswordChecklist(form.password);
  const canSubmit = Object.values(checklist).every(Boolean) && form.username.trim() && form.email.trim();

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setLoading(true);

    try {
      const result = await register(form);
      onRegistered(result.user);
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="panel">
      <div className="panel-header">
        <p className="eyebrow">Create Account</p>
        <h1>Secure registration with live password validation</h1>
        <p className="muted">Your password is hashed with Argon2 and never stored in plain text.</p>
      </div>

      <form className="form" onSubmit={handleSubmit}>
        <label>
          Username
          <input
            value={form.username}
            onChange={(event) => setForm((current) => ({ ...current, username: event.target.value }))}
            placeholder="amrit_01"
            autoComplete="username"
          />
        </label>

        <label>
          Email
          <input
            type="email"
            value={form.email}
            onChange={(event) => setForm((current) => ({ ...current, email: event.target.value }))}
            placeholder="you@example.com"
            autoComplete="email"
          />
        </label>

        <label>
          Password
          <input
            type="password"
            value={form.password}
            onChange={(event) => setForm((current) => ({ ...current, password: event.target.value }))}
            placeholder="Use a strong password"
            autoComplete="new-password"
          />
        </label>

        <PasswordChecklist checklist={checklist} />

        {error ? <p className="error">{error}</p> : null}

        <button className="button primary" disabled={!canSubmit || loading} type="submit">
          {loading ? "Creating account..." : "Create account"}
        </button>
      </form>

      <button className="link-button" onClick={onShowLogin} type="button">
        Already have an account? Sign in
      </button>
    </section>
  );
}

