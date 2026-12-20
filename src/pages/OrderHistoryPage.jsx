import { useState } from 'react';
import ConfirmModal from '../components/common/ConfirmModal';
import EmptyState from '../components/common/EmptyState';
import ErrorMessage from '../components/common/ErrorMessage';
import PageHeader from '../components/common/PageHeader';
import Spinner from '../components/common/Spinner';
import OrderCard from '../components/orders/OrderCard';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { useAsync } from '../hooks/useAsync';
import { orderService } from '../services';

export default function OrderHistoryPage() {
  const { user, updateUser } = useAuth();
  const { notify } = useToast();
  const { data: orders, loading, error, reload } = useAsync(() => orderService.getOrders(user.id), [user.id]);
  const [target, setTarget] = useState(null);
  const [busy, setBusy] = useState(false);

  const confirmCancel = async () => {
    setBusy(true);
    try {
      await orderService.cancelOrder(target.id, user.id);
      if (target.pointsUsed > 0) await updateUser({ giftPoints: user.giftPoints + target.pointsUsed });
      notify(`Order ${target.id} was cancelled.`);
      setTarget(null);
      reload();
    } catch (err) {
      notify(err.message, 'danger');
      setTarget(null);
      reload();
    } finally {
      setBusy(false);
    }
  };

  return (
    <>
      <PageHeader title="Your orders" subtitle="Track, cancel or reorder your purchases." />
      {loading ? <Spinner /> : error ? <ErrorMessage error={error} onRetry={reload} /> : orders.length === 0 ? (
        <EmptyState icon="bi-receipt" title="No orders yet" message="When you place an order it will appear here." actionLabel="Start shopping" actionTo="/books" />
      ) : (
        orders.map((o) => <OrderCard key={o.id} order={o} onCancel={setTarget} />)
      )}

      <ConfirmModal
        show={!!target}
        title="Cancel this order?"
        confirmLabel="Yes, cancel order"
        cancelLabel="Keep order"
        busy={busy}
        onConfirm={confirmCancel}
        onCancel={() => setTarget(null)}
      >
        <p className="mb-0">Order <strong>{target?.id}</strong> will be cancelled and any gift points or payment will be refunded. This cannot be undone.</p>
      </ConfirmModal>
    </>
  );
}
