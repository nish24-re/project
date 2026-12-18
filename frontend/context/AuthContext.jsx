import { createContext, useContext, useEffect, useState } from "react";
import api from "../services/api";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem("poll_user")) || null; }
    catch { return null; }
  });
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const token = localStorage.getItem("poll_token");
    if (!token) return;
    api.get("/auth/me")
      .then(({ data }) => {
        const current = data.user || data;
        setUser(current);
        localStorage.setItem("poll_user", JSON.stringify(current));
      })
      .catch(() => {
        localStorage.removeItem("poll_token");
        localStorage.removeItem("poll_user");
        setUser(null);
      });
  }, []);

  async function login(email, password) {
    setLoading(true);
    try {
      const { data } = await api.post("/auth/login", { email, password });
      const token = data.token || data.accessToken;
      const current = data.user || data;
      if (!token) throw new Error("Login response did not include a JWT token.");
      localStorage.setItem("poll_token", token);
      localStorage.setItem("poll_user", JSON.stringify(current));
      setUser(current);
      return current;
    } finally { setLoading(false); }
  }

  async function register(payload) {
    setLoading(true);
    try {
      await api.post("/auth/register", payload);
      return await login(payload.email, payload.password);
    } finally { setLoading(false); }
  }

  function logout() {
    localStorage.removeItem("poll_token");
    localStorage.removeItem("poll_user");
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
