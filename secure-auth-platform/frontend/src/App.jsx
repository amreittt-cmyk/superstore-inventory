import { useEffect, useState } from "react";
import { fetchCsrfToken, fetchCurrentUser } from "./api/client";
import { DashboardPage } from "./pages/DashboardPage";
import { LoginPage } from "./pages/LoginPage";
import { RegisterPage } from "./pages/RegisterPage";

export default function App() {
  const [view, setView] = useState("login");
  const [user, setUser] = useState(null);
  const [booting, setBooting] = useState(true);

  useEffect(() => {
    async function bootstrap() {
      try {
        await fetchCsrfToken();
        const result = await fetchCurrentUser();
        setUser(result.user);
        setView("dashboard");
      } catch (error) {
        setView("login");
      } finally {
        setBooting(false);
      }
    }

    bootstrap();
  }, []);

  if (booting) {
    return <main className="shell"><section className="panel">Loading secure workspace...</section></main>;
  }

  return (
    <main className="shell">
      <div className="hero-copy">
        <p className="eyebrow">Production-minded Auth Starter</p>
        <h1>Secure sessions, stronger passwords, and authenticator-based 2FA.</h1>
        <p>
          This starter app demonstrates a full-stack authentication flow with CSRF protection,
          HttpOnly cookies, rate limiting, account lockout, and trusted-device support.
        </p>
      </div>

      {user ? (
        <DashboardPage
          user={user}
          onLoggedOut={() => {
            setUser(null);
            setView("login");
          }}
          onUserUpdated={setUser}
        />
      ) : view === "register" ? (
        <RegisterPage
          onRegistered={(nextUser) => {
            setUser(nextUser);
            setView("dashboard");
          }}
          onShowLogin={() => setView("login")}
        />
      ) : (
        <LoginPage
          onLoggedIn={(nextUser) => {
            setUser(nextUser);
            setView("dashboard");
          }}
          onShowRegister={() => setView("register")}
        />
      )}
    </main>
  );
}

