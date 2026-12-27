
import { Navigate, Outlet, useLocation } from "react-router-dom";
import { isAdminAuthenticated } from "../services/adminAuth";
import AdminSidebar from "./AdminSidebar";
import "../styles/admin.css";

export default function AdminLayout() {
  const location = useLocation();

  if (!isAdminAuthenticated()) {
    return (
      <Navigate
        to="/admin/login"
        state={{ from: location.pathname }}
        replace
      />
    );
  }

  return (
    <div className="admin-layout">
      <AdminSidebar />

      <main className="admin-main">
        <header className="admin-topbar">
          <div>
            <span className="admin-topbar-label">TRANSITFLOW / ADMIN</span>
            <h2>Management Console</h2>
          </div>

          <div className="admin-status">
            <span className="admin-status-dot" />
            System administration
          </div>
        </header>

        <section className="admin-content">
          <Outlet />
        </section>
      </main>
    </div>
  );
}
