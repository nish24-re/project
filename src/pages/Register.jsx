import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Activity, ArrowRight } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import Notice from "../components/Notice";

export default function Register() {
  const [form, setForm] = useState({ username: "", email: "", password: "" });
  const [error, setError] = useState("");
  const { register, loading } = useAuth();
  const navigate = useNavigate();
  const change = e => setForm({ ...form, [e.target.name]: e.target.value });

  async function submit(e) {
    e.preventDefault(); setError("");
    if (form.password.length < 8) return setError("Use a password with at least 8 characters.");
    try { await register(form); navigate("/dashboard"); }
    catch (err) { setError(err.response?.data?.message || err.message || "Registration failed."); }
  }

  return <div className="auth-page"><div className="auth-panel">
    <div className="brand auth-brand"><span className="brand-mark"><Activity size={20} /></span><span>Pulse<span className="brand-light">Poll</span></span></div>
    <div className="eyebrow">GET STARTED</div><h1>Create your<br /><span>account.</span></h1>
    <p className="muted auth-copy">Join the conversation and take part in active polls.</p>
    <Notice>{error}</Notice>
    <form className="form-stack" onSubmit={submit}>
      <label>Full name</label><input className="text-input" name="username" value={form.username} onChange={change} placeholder="Your name" required />
      <label>Email address</label><input className="text-input" type="email" name="email" value={form.email} onChange={change} placeholder="you@example.com" required />
      <label>Password</label><input className="text-input" type="password" name="password" value={form.password} onChange={change} placeholder="At least 8 characters" minLength="8" required />
      <button className="button primary full" disabled={loading}>{loading ? "Creating account..." : "Create account"} <ArrowRight size={17} /></button>
    </form>
    <p className="auth-footer">Already registered? <Link to="/login">Sign in</Link></p>
    <p className="tiny-note">New accounts are created with the standard USER role.</p>
  </div><div className="auth-art"><div className="art-orb orb-one" /><div className="art-orb orb-two" /><div className="art-content"><div className="art-tag">BE PART OF IT</div><h2>Every perspective<br />moves us forward.</h2><p>Share your choice, see the conversation take shape, and help your team move forward together.</p></div></div></div>;
}
