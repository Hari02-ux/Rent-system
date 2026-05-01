import { useState } from "react";

const demoAccounts = [
  { label: "Admin", email: "admin@trustrent.io", password: "Admin@123" },
  { label: "Owner", email: "owner@trustrent.io", password: "Owner@123" },
  { label: "Renter", email: "renter@trustrent.io", password: "Renter@123" }
];

export default function LoginPage({ onLogin }) {
  const [email, setEmail] = useState("renter@trustrent.io");
  const [password, setPassword] = useState("Renter@123");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitting(true);
    setError("");
    try {
      await onLogin(email, password);
    } catch {
      setError("Login failed. Check the email and password, then try again.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="login-shell">
      <div className="login-card">
        <p className="eyebrow">Secure Sign In</p>
        <h2>Access TrustRent</h2>
        <p className="login-copy">
          Sign in to manage bookings, review trust signals, and track rental history.
        </p>

        <form className="login-form" onSubmit={handleSubmit}>
          <label>
            Email
            <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" required />
          </label>
          <label>
            Password
            <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" required />
          </label>
          <button className="primary-button" type="submit" disabled={submitting}>
            {submitting ? "Signing in..." : "Sign In"}
          </button>
        </form>

        {error ? <p className="error-text">{error}</p> : null}

        <div className="panel demo-panel">
          <h3>Demo Accounts</h3>
          {demoAccounts.map((account) => (
            <button
              key={account.email}
              type="button"
              className="demo-account"
              onClick={() => {
                setEmail(account.email);
                setPassword(account.password);
              }}
            >
              <strong>{account.label}</strong>
              <span>{account.email}</span>
            </button>
          ))}
        </div>
      </div>
    </section>
  );
}
