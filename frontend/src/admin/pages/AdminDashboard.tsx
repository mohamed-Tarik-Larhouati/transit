
import { Link } from "react-router-dom";
import {useQuery} from "@tanstack/react-query";
import {apiClient,errorText} from "../../core/api/api-client";

const managementModules = [
  {
    title: "Drivers",
    description: "Manage driver accounts and their status.",
    path: "/admin/drivers",
    symbol: "♙",
  },
  {
    title: "Vehicles",
    description: "Manage the fleet and vehicle availability.",
    path: "/admin/vehicles",
    symbol: "▣",
  },
  {
    title: "Lines",
    description: "Configure transport lines and their routes.",
    path: "/admin/lines",
    symbol: "↔",
  },
  {
    title: "Stations",
    description: "Manage stations across the network.",
    path: "/admin/stations",
    symbol: "⌖",
  },
  {
    title: "Schedules",
    description: "Configure transport schedules.",
    path: "/admin/schedules",
    symbol: "◷",
  },
  {
    title: "Trips",
    description: "Create and manage scheduled trips.",
    path: "/admin/trips",
    symbol: "⇢",
  },
  {
    title: "Assignments",
    description: "Assign drivers and vehicles to trips.",
    path: "/admin/assignments",
    symbol: "▤",
  },
];

export default function AdminDashboard() {
 const stats=useQuery({queryKey:["admin-summary"],queryFn:async()=>Promise.all([["Vehicles","/api/v1/vehicles"],["Drivers","/api/auth/drivers"],["Trips","/api/v1/trips"],["Assignments","/api/v1/assignments"]].map(async([label,path])=>({label,total:(await apiClient.get<unknown[]>(path)).data.length})))});

  return (
    <div className="admin-dashboard">
      <div className="admin-page-heading">
        <div>
          <span className="admin-eyebrow">OVERVIEW</span>
          <h1>Dashboard</h1>
          <p>Manage your transport network from one place.</p>
        </div>
      </div>

      <div className="admin-welcome-panel">
        <div>
          <span>TRANSITFLOW MANAGEMENT</span>
          <h2>Your transport network, under control.</h2>
          <p>
            Manage resources, organize trips and coordinate
            your transport operations.
          </p>
        </div>
        <div className="admin-welcome-symbol">T.</div>
      </div>

      {stats.error&&<p className="tf-error">{errorText(stats.error)}</p>}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 my-5">{stats.data?.map(s=><div className="tf-panel" key={s.label}><p className="text-slate-500">{s.label}</p><p className="text-3xl font-bold">{s.total}</p></div>)}</div>
      <div className="admin-section-heading">
        <div>
          <h2>Management modules</h2>
          <p>Choose an area to manage.</p>
        </div>
      </div>

      <div className="admin-module-grid">
        {managementModules.map((module) => (
          <Link
            key={module.path}
            to={module.path}
            className="admin-module-card"
          >
            <div className="admin-module-icon">{module.symbol}</div>
            <h3>{module.title}</h3>
            <p>{module.description}</p>
            <span className="admin-module-link">Manage module ↗</span>
          </Link>
        ))}
      </div>
    </div>
  );
}
