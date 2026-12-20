import { Link } from 'react-router-dom';
import { cancelDeadline, getCancellationEligibility } from '../../utils/orderUtils';
import { formatCurrency, formatDate, formatDateTime } from '../../utils/format';
import StatusBadge from '../common/StatusBadge';

export default function OrderCard({ order, onCancel }) {
  const { eligible, reason } = getCancellationEligibility(order);
  const itemCount = order.items.reduce((n, i) => n + i.quantity, 0);

  return (
    <div className="card border-0 shadow-sm mb-3">
      <div className="card-header bg-light d-flex flex-wrap justify-content-between gap-2 small">
        <div><div className="text-muted text-uppercase">Placed</div>{formatDate(order.placedAt)}</div>
        <div><div className="text-muted text-uppercase">Total</div>{formatCurrency(order.total)}</div>
        <div><div className="text-muted text-uppercase">Ship to</div>{order.address.fullName}</div>
        <div className="text-md-end"><div className="text-muted text-uppercase">Order #</div>{order.id}</div>
      </div>
      <div className="card-body">
        <div className="d-flex justify-content-between align-items-start mb-2">
          <StatusBadge status={order.status} />
          <span className="small text-muted">{itemCount} item{itemCount !== 1 && 's'}</span>
        </div>
        <ul className="list-unstyled mb-3">
          {order.items.map((i) => (
            <li key={i.bookId} className="d-flex justify-content-between">
              <Link to={`/books/${i.bookId}`}>{i.title}</Link>
              <span className="text-muted">×{i.quantity}</span>
            </li>
          ))}
        </ul>
        <div className="d-flex flex-wrap gap-2 align-items-center">
          <Link to={`/orders/${order.id}`} className="btn btn-outline-primary btn-sm">View details</Link>
          <Link to="/buy-again" className="btn btn-outline-secondary btn-sm"><i className="bi bi-arrow-repeat me-1" />Buy again</Link>
          {onCancel && eligible && (
            <button className="btn btn-outline-danger btn-sm" onClick={() => onCancel(order)}>Cancel order</button>
          )}
        </div>
        {order.status === 'Processing' && eligible && (
          <p className="small text-muted mt-2 mb-0">Free cancellation until {formatDateTime(cancelDeadline(order))}.</p>
        )}
        {order.status !== 'Cancelled' && !eligible && (
          <p className="small text-muted mt-2 mb-0">{reason}</p>
        )}
      </div>
    </div>
  );
}
