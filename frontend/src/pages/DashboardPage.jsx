function MetricCard({ label, value, accent }) {
  return (
    <div className="metric-card">
      <span>{label}</span>
      <strong style={{ color: accent }}>{value}</strong>
    </div>
  );
}

export default function DashboardPage({ dashboard }) {
  const trust = dashboard?.trust;

  return (
    <section>
      <div className="hero-card">
        <div>
          <p className="eyebrow">Trust Intelligence</p>
          <h2>Operational trust built into every booking.</h2>
          <p>
            Track punctual returns, disputes, ratings, and cancellations in one risk-aware profile.
          </p>
        </div>
        <div className="trust-pill">{trust ? `${trust.score}/100 ${trust.level}` : "Login to load trust data"}</div>
      </div>

      <div className="metric-grid">
        <MetricCard label="Owned Assets" value={dashboard?.ownedAssets ?? "--"} accent="#0f766e" />
        <MetricCard label="Active Bookings" value={dashboard?.activeBookings ?? "--"} accent="#b45309" />
        <MetricCard label="Total Bookings" value={dashboard?.totalBookings ?? "--"} accent="#1d4ed8" />
        <MetricCard label="Disputes" value={dashboard?.disputes ?? "--"} accent="#b91c1c" />
      </div>

      <div className="panel">
        <h3>Trust Score Model</h3>
        <p>
          Score range is 0 to 100. High trust is at least 80, medium trust is 55 to 79, and low trust is below 55.
        </p>
        <div className="stats-row">
          <span>Average rating: {trust?.averageRating?.toFixed?.(1) ?? "--"}</span>
          <span>Completed returns: {trust?.completedReturns ?? "--"}</span>
          <span>Late returns: {trust?.lateReturns ?? "--"}</span>
          <span>Cancellations: {trust?.cancellations ?? "--"}</span>
        </div>
      </div>
    </section>
  );
}
