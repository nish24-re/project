import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ArrowLeft, Plus, Trash2 } from "lucide-react";
import api from "../services/api";
import Notice from "../components/Notice";

export default function CreatePoll() {
  const [question, setQuestion] = useState("");
  const [options, setOptions] = useState(["", ""]);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();

  function updateOption(i, value) { setOptions(old => old.map((v, index) => index === i ? value : v)); }
  function addOption() { if (options.length < 10) setOptions([...options, ""]); }
  function removeOption(i) { if (options.length > 2) setOptions(options.filter((_, index) => index !== i)); }

  async function submit(e) {
    e.preventDefault(); setError("");
    const cleaned = options.map(x => x.trim()).filter(Boolean);
    if (cleaned.length < 2) return setError("A poll needs at least two non-empty options.");
    if (new Set(cleaned.map(x => x.toLowerCase())).size !== cleaned.length) return setError("Poll options must be unique.");
    setBusy(true);
    try { await api.post("/polls", { question: question.trim(), options: cleaned, isActive: true }); navigate("/admin"); }
    catch (err) { setError(err.response?.data?.message || "Could not create poll. Check your admin permissions."); }
    finally { setBusy(false); }
  }

  return <><Link to="/admin" className="back-link"><ArrowLeft size={16} /> Back to dashboard</Link><div className="form-page"><div className="eyebrow">NEW POLL</div><h1>Create a poll</h1><p className="muted">Write a clear question and provide at least two answer options.</p><Notice>{error}</Notice>
    <form className="create-form" onSubmit={submit}><label>Poll question</label><textarea value={question} onChange={e => setQuestion(e.target.value)} placeholder="What would you like to ask your team?" rows="3" maxLength="300" required /><div className="option-heading"><label>Answer options</label><span>{options.length}/10</span></div>
      {options.map((option, i) => <div className="option-input-row" key={i}><span className="option-number">{String(i + 1).padStart(2, "0")}</span><input value={option} onChange={e => updateOption(i, e.target.value)} placeholder={`Option ${i + 1}`} required /><button type="button" className="icon-button" onClick={() => removeOption(i)} disabled={options.length <= 2} aria-label="Remove option"><Trash2 size={17} /></button></div>)}
      <button type="button" className="add-option" onClick={addOption} disabled={options.length >= 10}><Plus size={16} /> Add another option</button><div className="form-actions"><button className="button primary" disabled={busy}>{busy ? "Publishing..." : "Publish poll"}</button><Link className="button secondary" to="/admin">Cancel</Link></div>
    </form></div></>;
}
