import { Routes, Route, NavLink } from "react-router-dom";
import { useEffect, useState } from "react";
import DashboardPage from "./pages/DashboardPage";
import AssetsPage from "./pages/AssetsPage";
import BookingsPage from "./pages/BookingsPage";
import ReviewsPage from "./pages/ReviewsPage";
import LoginPage from "./pages/LoginPage";
import { getAssets, getDashboard, getStoredUser, login, logout } from "./services/api";

export default function App() {
  const [user, setUser] = useState(() => getStoredUser());
  const [dashboard, setDashboard] = useState(null);
  const [assets, setAssets] = useState([]);

  useEffect(() => {
    if (!user) {
      getAssets().then(setAssets).catch(() => setAssets([]));
      setDashboard(null);
      return;
    }
    Promise.all([getDashboard().catch(() => null), getAssets().catch(() => [])]).then(([dash, assetsData]) => {
      setDashboard(dash);
      setAssets(assetsData);
    });
  }, [user]);

  function refreshAssets() {
    return getAssets().then(setAssets).catch(() => setAssets([]));
  }

  async function handleLogin(email, password) {
    const authUser = await login(email, password);
    setUser(authUser);
  }

  function handleLogout() {
    logout();
    setUser(null);
    setDashboard(null);
  }

  if (!user) {
    return <LoginPage onLogin={handleLogin} />;
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div>
          <p className="eyebrow">Secure P2P Rentals</p>
          <h1>TrustRent</h1>
          <p className="sidebar-copy">
            Rent tools, cameras, and specialized equipment with conflict-aware scheduling,
            auditability, and trust-first controls.
          </p>
          <div className="user-badge">
            <strong>{user.fullName}</strong>
            <span>{user.roles.join(", ")}</span>
            <button type="button" className="ghost-button" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </div>
        <nav>
          <NavLink to="/">Dashboard</NavLink>
          <NavLink to="/assets">Assets</NavLink>
          <NavLink to="/bookings">Bookings</NavLink>
          <NavLink to="/reviews">Reviews</NavLink>
        </nav>
      </aside>

      <main className="content">
        <Routes>
          <Route path="/" element={<DashboardPage dashboard={dashboard} />} />
          <Route path="/assets" element={<AssetsPage assets={assets} user={user} onAssetsChanged={refreshAssets} />} />
          <Route path="/bookings" element={<BookingsPage assets={assets} user={user} />} />
          <Route path="/reviews" element={<ReviewsPage assets={assets} />} />
        </Routes>
      </main>
    </div>
  );
}
