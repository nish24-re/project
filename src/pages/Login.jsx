import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Activity, ArrowRight, LockKeyhole, Mail } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import Notice from "../components/Notice";

export default function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const { login, loading } = useAuth();
  const navigate = useNavigate();

  async function submit(e) {
    e.preventDefault(); setError("");
    try {
      const user = await login(email, password);
      const role = String(user.role || "USER").replace("ROLE_", "").toUpperCase();
      navigate(role === "ADMIN" ? "/admin" : "/dashboard");
    } catch (err) { setError(err.response?.data?.message || err.message || "Unable to sign in. Check your details."); }
  }

  return <div className="auth-page"><div className="auth-panel">
    <div className="brand auth-brand"><span className="brand-mark"><Activity size={20} /></span><span>Pulse<span className="brand-light">Poll</span></span></div>
    <div className="eyebrow">WELCOME BACK</div><h1>Make your voice<br /><span>count.</span></h1>
    <p className="muted auth-copy">Sign in to participate in your organisation's polls.</p>
    <Notice>{error}</Notice>
    <form className="form-stack" onSubmit={submit}>
      <label>Email address</label><div className="input-wrap"><Mail size={17} /><input type="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com" required /></div>
      <label>Password</label><div className="input-wrap"><LockKeyhole size={17} /><input type="password" value={password} onChange={e => setPassword(e.target.value)} placeholder="Enter your password" required /></div>
      <button className="button primary full" disabled={loading}>{loading ? "Signing in..." : "Sign in"} <ArrowRight size={17} /></button>
    </form>
    <p className="auth-footer">New here? <Link to="/register">Create an account</Link></p>
  </div><div className="auth-art"><div className="art-orb orb-one" /><div className="art-orb orb-two" /><div className="art-content"><div className="art-tag">YOUR TEAM. YOUR VOICE.</div><h2>Better decisions<br />start with listening.</h2><p>A simple space for everyone to share opinions and help shape what comes next.</p><div className="art-stat"><strong>One voice</strong><span>can make a difference.</span></div></div></div></div>;
}
