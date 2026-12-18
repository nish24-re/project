import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function ProtectedRoute({ role }) {
  const { user } = useAuth();
  if (!localStorage.getItem("poll_token") || !user) return <Navigate to="/login" replace />;
  const userRole = String(user.role || "").replace("ROLE_", "").toUpperCase();
  if (role && userRole !== role) return <Navigate to="/unauthorized" replace />;
  return <Outlet />;
}
