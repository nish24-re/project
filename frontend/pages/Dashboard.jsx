import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { ArrowUpRight, CheckCircle2, Clock3, Vote } from "lucide-react";
import api from "../services/api";
import Notice from "../components/Notice";

export default function Dashboard() {
  const [polls, setPolls] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get("/polls/active")
      .then(({ data }) => setPolls(Array.isArray(data) ? data : data.polls || []))
      .catch(err => setError(err.response?.data?.message || "Could not load polls. Check that the backend is running."))
      .finally(() => setLoading(false));
  }, []);

  return <><div className="page-heading"><div><div className="eyebrow">YOUR WORKSPACE</div><h1>Active polls</h1><p className="muted">Choose a poll and make your voice count.</p></div><div className="heading-icon"><Vote size={23} /></div></div>
    <Notice>{error}</Notice>
    <div className="stat-row"><div className="stat-card"><span className="stat-icon purple"><Vote size={19} /></span><div><strong>{polls.length}</strong><span>Active polls</span></div></div><div className="stat-card"><span className="stat-icon green"><CheckCircle2 size={19} /></span><div><strong>One vote</strong><span>Per poll, per user</span></div></div></div>
    <div className="section-title"><div><h2>Available to you</h2><p className="muted">Polls currently open for voting</p></div></div>
    {loading ? <div className="loading">Loading polls...</div> : polls.length === 0 ? <div className="empty-state"><div className="empty-icon"><Clock3 size={25} /></div><h3>No active polls right now</h3><p className="muted">Check back later when an administrator publishes a poll.</p></div> :
      <div className="poll-grid">{polls.map(poll => <article className="poll-card" key={poll.id || poll._id}><div className="poll-card-top"><span className="status-pill"><i /> Active</span><span className="poll-date">{poll.createdAt ? new Date(poll.createdAt).toLocaleDateString() : "Open now"}</span></div><h3>{poll.question}</h3><p className="muted">{(poll.options || []).length} options to choose from</p><Link className="text-link" to={`/polls/${poll.id || poll._id}`}>Open poll <ArrowUpRight size={17} /></Link></article>)}</div>}
  </>;
}
