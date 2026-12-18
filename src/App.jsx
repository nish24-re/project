import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./context/AuthContext";
import ProtectedRoute from "./components/ProtectedRoute";
import Layout from "./components/Layout";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import PollDetail from "./pages/PollDetail";
import AdminDashboard from "./pages/AdminDashboard";
import CreatePoll from "./pages/CreatePoll";
import Results from "./pages/Results";
import Unauthorized from "./pages/Unauthorized";

function HomeRedirect() {
  const { user } = useAuth();
  const role = String(user?.role || "USER").replace("ROLE_", "").toUpperCase();
  return <Navigate to={localStorage.getItem("poll_token") ? (role === "ADMIN" ? "/admin" : "/dashboard") : "/login"} replace />;
}

export default function App() {
  return <Routes>
    <Route path="/" element={<HomeRedirect />} />
    <Route path="/login" element={<Login />} />
    <Route path="/register" element={<Register />} />
    <Route path="/unauthorized" element={<Unauthorized />} />
    <Route element={<ProtectedRoute />}><Route element={<Layout />}>
      <Route path="/dashboard" element={<Dashboard />} />
      <Route path="/polls/:id" element={<PollDetail />} />
    </Route></Route>
    <Route element={<ProtectedRoute role="ADMIN" />}><Route element={<Layout />}>
      <Route path="/admin" element={<AdminDashboard />} />
      <Route path="/admin/polls/new" element={<CreatePoll />} />
      <Route path="/admin/polls/:id/results" element={<Results />} />
    </Route></Route>
    <Route path="*" element={<HomeRedirect />} />
  </Routes>;
}
