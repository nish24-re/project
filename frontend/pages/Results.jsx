import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { ArrowLeft, BarChart3 } from "lucide-react";
import api from "../services/api";
import Notice from "../components/Notice";

export default function Results() {
  const { id } = useParams();
  const [results, setResults] = useState(null);
  const [error, setError] = useState("");
  useEffect(() => {
    api.get(`/polls/${id}/results`).then(({ data }) => setResults(data.results || data))
      .catch(err => setError(err.response?.data?.message || "Could not load poll results."));
  }, [id]);

  const options = results?.options || results?.results || [];
  const total = Number(results?.totalVotes ?? options.reduce((n, o) => n + Number(o.votes ?? o.voteCount ?? 0), 0));
  return <><Link to="/admin" className="back-link"><ArrowLeft size={16} /> Back to dashboard</Link><div className="page-heading"><div><div className="eyebrow">POLL ANALYTICS</div><h1>Poll results</h1><p className="muted">{results?.question || "Live results calculated from recorded votes."}</p></div><div className="heading-icon"><BarChart3 size={23} /></div></div><Notice>{error}</Notice>
    {!results ? !error && <div className="loading">Loading results...</div> : <div className="results-card"><div className="results-total"><span>Total votes</span><strong>{total}</strong></div>{options.map((o, i) => { const count = Number(o.votes ?? o.voteCount ?? o.count ?? 0); const percent = total ? Math.round(count / total * 100) : 0; return <div className="result-item" key={o.option || o.text || i}><div className="result-label"><strong>{o.option || o.text || o.name || `Option ${i+1}`}</strong><span>{count} votes · {percent}%</span></div><div className="bar-track"><div className="bar-fill" style={{ width: `${percent}%` }} /></div></div>; })}</div>}
  </>;
}
