import { Link, useParams } from 'react-router-dom';
import ErrorMessage from '../components/common/ErrorMessage';
import Spinner from '../components/common/Spinner';
import { useAuth } from '../context/AuthContext';
import { useAsync } from '../hooks/useAsync';
import { orderService } from '../services';
import { formatCurrency, formatDate, formatDateTime } from '../utils/format';
import { cancelDeadline } from '../utils/orderUtils';

export default function OrderConfirmationPage() {
  const { orderId } = useParams();
  const { user } = useAuth();
  const { data: order, loading, error } = useAsync(() => orderService.getOrder(orderId), [orderId]);

  if (loading) return <Spinner />;
  if (error) return <ErrorMessage error={error} />;

  const earned = order.pointsEarned; // calculated by the server

  return (
    <div className="row justify-content-center">
      <div className="col-lg-8">
        <div className="text-center mb-4">
          <i className="bi bi-check-circle-fill text-success display-1" />
          <h1 className="h2 mt-2">Thank you, {user.name.split(' ')[0]}!</h1>
          <p className="text-muted mb-0">Your order <strong>{order.id}</strong> has been placed on {formatDate(order.placedAt)}.</p>
        </div>

        <div className="card border-0 shadow-sm mb-3">
          <div className="card-body">
            <div className="row g-3">
              <div className="col-md-6">
                <h2 className="h6 text-uppercase text-muted">Delivering to</h2>
                <address className="mb-0">
                  {order.address.fullName}<br />{order.address.line1}<br />
                  {order.address.city}, {order.address.state} {order.address.postalCode}
                </address>
              </div>
              <div className="col-md-6">
                <h2 className="h6 text-uppercase text-muted">Payment</h2>
                <p className="mb-0">
                  {order.payment.method === 'points'
                    ? 'Paid with gift points'
                    : <>{order.payment.brand} {order.payment.method} card ending in <strong>{order.payment.last4}</strong></>}
                </p>
              </div>
            </div>
            <hr />
            <ul className="list-unstyled mb-3">
              {order.items.map((i) => (
                <li key={i.bookId} className="d-flex justify-content-between">
                  <span>{i.title} <span className="text-muted">×{i.quantity}</span></span>
                  <span>{formatCurrency(i.price * i.quantity)}</span>
                </li>
              ))}
            </ul>
            <dl className="row mb-0 small">
              <dt className="col-8 fw-normal">Subtotal</dt><dd className="col-4 text-end">{formatCurrency(order.subtotal)}</dd>
              <dt className="col-8 fw-normal">Shipping</dt><dd className="col-4 text-end">{order.shipping ? formatCurrency(order.shipping) : 'Free'}</dd>
              {order.pointsDiscount > 0 && (<><dt className="col-8 fw-normal text-success">Gift points ({order.pointsUsed.toLocaleString()})</dt><dd className="col-4 text-end text-success">−{formatCurrency(order.pointsDiscount)}</dd></>)}
              <dt className="col-8 fs-6">Total</dt><dd className="col-4 text-end fs-6 fw-bold">{formatCurrency(order.total)}</dd>
            </dl>
          </div>
        </div>

        <div className="alert alert-info">
          <i className="bi bi-gift me-2" />You earned <strong>{earned}</strong> gift points with this order.
          <br />
          <i className="bi bi-clock me-2" />You can cancel this order until <strong>{formatDateTime(cancelDeadline(order))}</strong> if it hasn't shipped.
        </div>

        <div className="d-flex flex-wrap gap-2 justify-content-center">
          <Link to={`/orders/${order.id}`} className="btn btn-primary">View order</Link>
          <Link to="/orders" className="btn btn-outline-primary">Order history</Link>
          <Link to="/books" className="btn btn-outline-secondary">Continue shopping</Link>
        </div>
      </div>
    </div>
  );
}
