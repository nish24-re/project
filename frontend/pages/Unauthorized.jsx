import { Link } from "react-router-dom";
export default function Unauthorized() {
  return <div className="empty-state"><div className="eyebrow">ACCESS DENIED</div><h1>You don't have permission to view this page.</h1><p className="muted">Your account does not have the required role.</p><Link className="button primary" to="/">Go to your dashboard</Link></div>;
}
