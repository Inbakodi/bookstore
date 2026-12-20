import { Link } from 'react-router-dom';

export default function EmptyState({ icon = 'bi-inbox', title, message, actionLabel, actionTo }) {
  return (
    <div className="text-center py-5 px-3">
      <i className={`bi ${icon} display-3 text-muted`} />
      <h2 className="h4 mt-3">{title}</h2>
      {message && <p className="text-muted">{message}</p>}
      {actionLabel && actionTo && (
        <Link to={actionTo} className="btn btn-primary">
          {actionLabel}
        </Link>
      )}
    </div>
  );
}
