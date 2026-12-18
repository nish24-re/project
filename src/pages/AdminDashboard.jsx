import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { ArrowUpRight, BarChart3, Plus, Radio, Users } from "lucide-react";
import api from "../services/api";
import Notice from "../components/Notice";

export default function AdminDashboard() {
  const [polls, setPolls] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  async function load() {
    try { const { data } = await api.get("/polls"); setPolls(Array.isArray(data) ? data : data.polls || []); }
    catch (err) { setError(err.response?.data?.message || "Could not load polls. Ensure your account has ADMIN access."); }
    finally { setLoading(false); }
  }
  useEffect(() => { load(); }, []);

  async function toggle(poll) {
    try {
      await api.patch(`/polls/${poll.id || poll._id}/status`, { isActive: !poll.isActive });
      load();
    } catch (err) { setError(err.response?.data?.message || "Could not update poll status."); }
  }

  return <><div className="page-heading"><div><div className="eyebrow">ADMINISTRATION</div><h1>Admin overview</h1><p className="muted">Create polls, manage participation and review results.</p></div><Link to="/admin/polls/new" className="button primary"><Plus size={17} /> Create poll</Link></div>
    <Notice>{error}</Notice>
    <div className="stat-row"><div className="stat-card"><span className="stat-icon purple"><BarChart3 size={19} /></span><div><strong>{polls.length}</strong><span>Total polls</span></div></div><div className="stat-card"><span className="stat-icon green"><Radio size={19} /></span><div><strong>{polls.filter(p => p.isActive).length}</strong><span>Active polls</span></div></div><div className="stat-card"><span className="stat-icon orange"><Users size={19} /></span><div><strong>{polls.reduce((n,p) => n + Number(p.totalVotes || 0), 0)}</strong><span>Total votes reported</span></div></div></div>
    <div className="section-title"><div><h2>Manage polls</h2><p className="muted">All polls in your system</p></div></div>
    {loading ? <div className="loading">Loading polls...</div> : <div className="table-card"><div className="poll-table-head"><span>Poll</span><span>Status</span><span>Votes</span><span>Actions</span></div>{polls.map(p => <div className="poll-table-row" key={p.id || p._id}><div className="table-poll-name"><strong>{p.question}</strong><small>{(p.options || []).length} options</small></div><span className={`table-status ${p.isActive ? "active" : "inactive"}`}>{p.isActive ? "Active" : "Inactive"}</span><span>{p.totalVotes ?? "—"}</span><div className="table-actions"><Link to={`/admin/polls/${p.id || p._id}/results`} className="small-link">Results <ArrowUpRight size={14} /></Link><button className="link-button" onClick={() => toggle(p)}>{p.isActive ? "Deactivate" : "Activate"}</button></div></div>)}</div>}
  </>;
}
