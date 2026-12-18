import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { Activity, ClipboardList, LayoutDashboard, LogOut, PlusCircle, UserRound } from "lucide-react";
import { useAuth } from "../context/AuthContext";

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const role = String(user?.role || "USER").replace("ROLE_", "").toUpperCase();
  const admin = role === "ADMIN";

  function signOut() {
    logout();
    navigate("/login");
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><span className="brand-mark"><Activity size={20} /></span><span>Pulse<span className="brand-light">Poll</span></span></div>
        <div className="side-label">WORKSPACE</div>
        <nav className="side-nav">
          <NavLink to={admin ? "/admin" : "/dashboard"} end><LayoutDashboard size={18} /> Overview</NavLink>
          {!admin && <NavLink to="/dashboard"><ClipboardList size={18} /> Active polls</NavLink>}
          {admin && <NavLink to="/admin/polls/new"><PlusCircle size={18} /> Create poll</NavLink>}
        </nav>
        <div className="sidebar-bottom">
          <div className="profile-mini"><div className="avatar">{(user?.username || user?.email || "U").charAt(0).toUpperCase()}</div><div className="profile-text"><strong>{user?.username || user?.email || "Account"}</strong><span>{role}</span></div></div>
          <button className="logout-button" onClick={signOut}><LogOut size={17} /> Sign out</button>
        </div>
      </aside>
      <main className="main-area">
        <header className="topbar"><div className="topbar-kicker">INTERNAL POLLING PLATFORM</div><div className="topbar-user"><UserRound size={16} /> {user?.email || "Signed in"}</div></header>
        <div className="page-content"><Outlet /></div>
      </main>
    </div>
  );
}
