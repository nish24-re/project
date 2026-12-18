import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { ArrowLeft, CheckCircle2, Vote } from "lucide-react";
import api from "../services/api";
import Notice from "../components/Notice";

export default function PollDetail() {
  const { id } = useParams();
  const [poll, setPoll] = useState(null);
  const [selected, setSelected] = useState("");
  const [voted, setVoted] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api.get(`/polls/${id}`).then(({ data }) => setPoll(data.poll || data))
      .catch(err => setError(err.response?.data?.message || "Could not load this poll."));
    api.get(`/polls/${id}/my-vote`).then(({ data }) => {
      if (data.hasVoted || data.voted || data.vote) setVoted(true);
    }).catch(() => {});
  }, [id]);

  async function castVote(e) {
    e.preventDefault(); if (!selected) return;
    setBusy(true); setError(""); setMessage("");
    try {
      await api.post(`/polls/${id}/vote`, { selectedOption: selected });
      setVoted(true); setMessage("Your vote has been recorded successfully.");
    } catch (err) {
      setError(err.response?.data?.message || (err.response?.status === 409 ? "You have already voted in this poll." : "Unable to submit your vote."));
    } finally { setBusy(false); }
  }

  if (error && !poll) return <><Link to="/dashboard" className="back-link"><ArrowLeft size={16} /> Back to polls</Link><Notice>{error}</Notice></>;
  if (!poll) return <div className="loading">Loading poll...</div>;

  return <><Link to="/dashboard" className="back-link"><ArrowLeft size={16} /> Back to polls</Link><div className="detail-wrap">
    <div className="eyebrow">POLL DETAILS</div><span className="status-pill"><i /> {poll.isActive ? "Active" : "Inactive"}</span><h1 className="detail-title">{poll.question}</h1><p className="muted">Select one option below. You can submit only one vote for this poll.</p>
    <Notice type="success">{message}</Notice><Notice>{error}</Notice>
    {voted ? <div className="voted-state"><CheckCircle2 size={27} /><div><strong>Vote recorded</strong><p>You have already submitted your response for this poll.</p></div></div> :
      <form onSubmit={castVote} className="vote-form"><div className="option-list">{(poll.options || []).map((option, index) => {
        const value = typeof option === "string" ? option : (option.text || option.name || option.label);
        return <label className={`option-choice ${selected === value ? "selected" : ""}`} key={index}><input type="radio" name="poll-option" value={value} checked={selected === value} onChange={e => setSelected(e.target.value)} /><span className="radio-custom" /><span>{value}</span></label>;
      })}</div><button className="button primary" disabled={!selected || busy || !poll.isActive}><Vote size={17} /> {busy ? "Submitting..." : "Submit vote"}</button></form>}
  </div></>;
}
