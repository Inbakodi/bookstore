const VARIANTS = {
  Processing: 'warning text-dark',
  Shipped: 'info text-dark',
  Delivered: 'success',
  Cancelled: 'secondary',
};

export default function StatusBadge({ status }) {
  return <span className={`badge bg-${VARIANTS[status] || 'secondary'}`}>{status}</span>;
}
