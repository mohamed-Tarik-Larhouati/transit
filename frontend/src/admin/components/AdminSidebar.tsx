
import { NavLink, useNavigate } from "react-router-dom";
import {useQueryClient} from "@tanstack/react-query";
import { session } from "../../core/api/api-client";
import { logoutAdmin } from "../services/adminAuth";

const navigation = [
  { label: "Overview", path: "/admin", icon: "◫", end: true },
  { label: "Drivers", path: "/admin/drivers", icon: "♙" },
  { label: "Vehicles", path: "/admin/vehicles", icon: "▣" },
  { label: "Lines", path: "/admin/lines", icon: "↔" },
  { label: "Stations", path: "/admin/stations", icon: "⌖" },
  { label: "Schedules", path: "/admin/schedules", icon: "◷" },
  { label: "Trips", path: "/admin/trips", icon: "⇢" },
  { label: "Assignments", path: "/admin/assignments", icon: "▤" },
];

export default function AdminSidebar() {
  const navigate = useNavigate();
  const queryClient=useQueryClient();

  async function handleLogout() {
    try { await logoutAdmin(); } catch { /* local session is cleared even on server failure */ }
    queryClient.clear();
    navigate("/admin/login", { replace: true });
  }

  return (
    <aside className="admin-sidebar">
      <div className="admin-sidebar-brand">
        <span className="admin-brand-mark">T</span>
        <span>TransitFlow</span>
      </div>

      <div className="admin-sidebar-label">MANAGEMENT</div>

      <nav className="admin-navigation">
        {navigation.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            end={item.end}
            className={({ isActive }) =>
              `admin-nav-link ${isActive ? "active" : ""}`
            }
          >
            <span className="admin-nav-icon">{item.icon}</span>
            {item.label}
          </NavLink>
        ))}
      </nav>

      <div className="admin-sidebar-bottom">
        <div className="admin-user-info">
          <div className="admin-avatar">A</div>
          <div>
            <strong>Administrator</strong>
            <span>{session()?.email}</span>
          </div>
        </div>

        <button className="admin-logout-button" onClick={handleLogout}>
          ↪ Sign out
        </button>
      </div>
    </aside>
  );
}
