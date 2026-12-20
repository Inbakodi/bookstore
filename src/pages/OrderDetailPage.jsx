import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import ConfirmModal from '../components/common/ConfirmModal';
import ErrorMessage from '../components/common/ErrorMessage';
import Spinner from '../components/common/Spinner';
import StatusBadge from '../components/common/StatusBadge';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { useToast } from '../context/ToastContext';
import { useAsync } from '../hooks/useAsync';
import { catalogService, orderService } from '../services';
import { formatCurrency, formatDateTime } from '../utils/format';
import { cancelDeadline, getCancellationEligibility } from '../utils/orderUtils';

export default function OrderDetailPage() {
  const { orderId } = useParams();
  const { user, updateUser } = useAuth();
  const { addItem } = useCart();
  const { notify } = useToast();
  const { data: order, loading, error, reload } = useAsync(() => orderService.getOrder(orderId, user.id), [orderId, user.id]);
  const [confirm, setConfirm] = useState(false);
  const [busy, setBusy] = useState(false);

  if (loading) return <Spinner />;
  if (error) return (<><ErrorMessage error={error} /><Link to="/orders" className="btn btn-primary">Back to orders</Link></>);

  const { eligible, reason } = getCancellationEligibility(order);

  const cancel = async () => {
    setBusy(true);
    try {
      await orderService.cancelOrder(order.id, user.id);
      if (order.pointsUsed > 0) await updateUser({ giftPoints: user.giftPoints + order.pointsUsed });
      notify(`Order ${order.id} was cancelled.`);
    } catch (err) {
      notify(err.message, 'danger');
    } finally {
      setBusy(false);
      setConfirm(false);
      reload();
    }
  };

  const reorderAll = async () => {
    const books = await catalogService.getBooksByIds(order.items.map((i) => i.bookId));
    books.forEach((b) => addItem(b, order.items.find((i) => i.bookId === b.id).quantity));
    notify('Items from this order were added to your basket.');
  };

  return (
    <>
      <nav aria-label="breadcrumb">
        <ol className="breadcrumb">
          <li className="breadcrumb-item"><Link to="/orders">Orders</Link></li>
          <li className="breadcrumb-item active">{order.id}</li>
        </ol>
      </nav>

      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <h1 className="h3 mb-0">Order {order.id} <StatusBadge status={order.status} /></h1>
        <div className="d-flex gap-2">
          <button className="btn btn-outline-primary btn-sm" onClick={reorderAll}><i className="bi bi-arrow-repeat me-1" />Buy again</button>
          {eligible && <button className="btn btn-outline-danger btn-sm" onClick={() => setConfirm(true)}>Cancel order</button>}
        </div>
      </div>

      <div className="row g-3">
        <div className="col-lg-8">
          <div className="card border-0 shadow-sm">
            <div className="card-body">
              <h2 className="h6 text-uppercase text-muted">Items</h2>
              <ul className="list-group list-group-flush">
                {order.items.map((i) => (
                  <li key={i.bookId} className="list-group-item d-flex justify-content-between px-0">
                    <span><Link to={`/books/${i.bookId}`}>{i.title}</Link> <span className="text-muted">×{i.quantity}</span></span>
                    <span>{formatCurrency(i.price * i.quantity)}</span>
                  </li>
                ))}
              </ul>
            </div>
          </div>
        </div>
        <div className="col-lg-4">
          <div className="card border-0 shadow-sm mb-3"><div className="card-body small">
            <h2 className="h6 text-uppercase text-muted">Summary</h2>
            <div className="d-flex justify-content-between"><span>Placed</span><span>{formatDateTime(order.placedAt)}</span></div>
            <div className="d-flex justify-content-between"><span>Subtotal</span><span>{formatCurrency(order.subtotal)}</span></div>
            <div className="d-flex justify-content-between"><span>Shipping</span><span>{order.shipping ? formatCurrency(order.shipping) : 'Free'}</span></div>
            {order.pointsDiscount > 0 && <div className="d-flex justify-content-between text-success"><span>Gift points</span><span>−{formatCurrency(order.pointsDiscount)}</span></div>}
            <div className="d-flex justify-content-between fw-bold border-top mt-2 pt-2"><span>Total</span><span>{formatCurrency(order.total)}</span></div>
          </div></div>
          <div className="card border-0 shadow-sm mb-3"><div className="card-body small">
            <h2 className="h6 text-uppercase text-muted">Delivery</h2>
            <address className="mb-0">{order.address.fullName}<br />{order.address.line1}<br />{order.address.city}, {order.address.state} {order.address.postalCode}</address>
          </div></div>
          <div className="card border-0 shadow-sm"><div className="card-body small">
            <h2 className="h6 text-uppercase text-muted">Payment</h2>
            {order.payment.method === 'points' ? 'Gift points' : `${order.payment.brand} ${order.payment.method} ending ${order.payment.last4}`}
          </div></div>
        </div>
      </div>

      {order.status === 'Processing' && eligible && (
        <p className="text-muted small mt-3">You can cancel until {formatDateTime(cancelDeadline(order))}.</p>
      )}
      {order.status !== 'Cancelled' && !eligible && <p className="text-muted small mt-3">Cancellation unavailable: {reason}</p>}

      <ConfirmModal show={confirm} title="Cancel this order?" confirmLabel="Yes, cancel order" cancelLabel="Keep order" busy={busy} onConfirm={cancel} onCancel={() => setConfirm(false)}>
        <p className="mb-0">Order <strong>{order.id}</strong> will be cancelled and refunded. This cannot be undone.</p>
      </ConfirmModal>
    </>
  );
}
