import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";
import {
  UserCircle,
  ShoppingBag,
  Settings,
  LogOut,
  LayoutDashboard,
  Mail,
  CalendarDays,
  ShieldCheck,
  ArrowLeft,
} from "lucide-react";

export default function UserDashboard() {
  const navigate = useNavigate();

  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("shopsphereUser")) || null;
    } catch {
      return null;
    }
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchProfile = async () => {
      const token = localStorage.getItem("shopsphereToken");

      if (!token) {
        navigate("/login");
        return;
      }

      try {
        const response = await axios.get(
          "http://localhost:5000/api/auth/profile",
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );

        const profile = response.data.user || response.data;

        setUser(profile);

        localStorage.setItem(
          "shopsphereUser",
          JSON.stringify(profile)
        );
      } catch (err) {
        console.error("Profile loading error:", err);

        if (err.response?.status === 401) {
          localStorage.removeItem("shopsphereToken");
          localStorage.removeItem("shopsphereUser");
          navigate("/login");
          return;
        }

        setError("Unable to load your profile information.");
      } finally {
        setLoading(false);
      }
    };

    fetchProfile();
  }, [navigate]);

  const handleLogout = () => {
    localStorage.removeItem("shopsphereToken");
    localStorage.removeItem("shopsphereUser");

    window.dispatchEvent(
      new Event("shopsphere-auth-change")
    );

    navigate("/login");
  };

  if (loading) {
    return (
      <div className="dashboard-loading">
        Loading your dashboard...
      </div>
    );
  }

  return (
    <div className="dashboard-page">
      <header className="dashboard-header">
        <Link to="/" className="dashboard-brand">
          Shop<span>Sphere</span>
        </Link>

        <Link to="/" className="dashboard-back">
          <ArrowLeft size={17} />
          Back to Shop
        </Link>
      </header>

      <div className="dashboard-layout">

        <aside className="dashboard-sidebar">
          <div className="dashboard-user">
            <UserCircle size={48} />

            <h3>{user?.name || "Customer"}</h3>

            <p>{user?.email || ""}</p>
          </div>

          <nav>
            <a href="#overview" className="dashboard-nav-active">
              <LayoutDashboard size={18} />
              Overview
            </a>

            <a href="#profile">
              <UserCircle size={18} />
              My Profile
            </a>

            <a href="#orders">
              <ShoppingBag size={18} />
              My Orders
            </a>

            <a href="#settings">
              <Settings size={18} />
              Account Settings
            </a>
          </nav>

          <button
            className="dashboard-logout"
            onClick={handleLogout}
          >
            <LogOut size={18} />
            Logout
          </button>
        </aside>

        <main className="dashboard-main">

          <section id="overview">
            <p className="dashboard-eyebrow">
              CUSTOMER ACCOUNT
            </p>

            <h1>
              Welcome back, {user?.name || "Customer"}!
            </h1>

            <p className="dashboard-description">
              Manage your account and keep track of your shopping
              activities.
            </p>
          </section>

          {error && (
            <div className="dashboard-error">
              {error}
            </div>
          )}

          <section className="dashboard-cards">

            <div className="dashboard-card">
              <div className="dashboard-card-icon">
                <UserCircle size={25} />
              </div>

              <h3>My Account</h3>

              <p>Manage your personal information.</p>
            </div>

            <div className="dashboard-card">
              <div className="dashboard-card-icon">
                <ShoppingBag size={25} />
              </div>

              <h3>My Orders</h3>

              <p>View your shopping history.</p>
            </div>

            <div className="dashboard-card">
              <div className="dashboard-card-icon">
                <ShieldCheck size={25} />
              </div>

              <h3>Account Security</h3>

              <p>Your account is protected by authentication.</p>
            </div>

          </section>

          <section className="dashboard-panel" id="profile">
            <div className="dashboard-panel-heading">
              <h2>Personal Information</h2>
              <UserCircle size={22} />
            </div>

            <div className="profile-information">

              <div className="profile-field">
                <span>Full Name</span>
                <strong>{user?.name || "Not available"}</strong>
              </div>

              <div className="profile-field">
                <span>Email Address</span>
                <strong>
                  <Mail size={16} />
                  {user?.email || "Not available"}
                </strong>
              </div>

              <div className="profile-field">
                <span>Account Role</span>
                <strong>
                  {user?.role || "Customer"}
                </strong>
              </div>

              <div className="profile-field">
                <span>Member Since</span>
                <strong>
                  <CalendarDays size={16} />
                  {user?.createdAt
                    ? new Date(user.createdAt).toLocaleDateString()
                    : "Not available"}
                </strong>
              </div>

            </div>
          </section>

          <section className="dashboard-panel" id="orders">
            <div className="dashboard-panel-heading">
              <h2>My Orders</h2>
              <ShoppingBag size={22} />
            </div>

            <div className="dashboard-empty">
              <ShoppingBag size={38} />

              <h3>Your orders will appear here</h3>

              <p>
                Start shopping to see your purchases and order
                information.
              </p>

              <Link to="/" className="dashboard-shop-button">
                Explore Products
              </Link>
            </div>
          </section>

          <section className="dashboard-panel" id="settings">
            <div className="dashboard-panel-heading">
              <h2>Account Settings</h2>
              <Settings size={22} />
            </div>

            <p>
              Your account is currently connected to ShopSphere.
            </p>

            <button
              className="dashboard-settings-button"
              onClick={handleLogout}
            >
              <LogOut size={17} />
              Sign Out
            </button>
          </section>

        </main>
      </div>
    </div>
  );
}