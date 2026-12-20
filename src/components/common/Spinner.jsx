export default function Spinner({ label = 'Loading…', className = 'py-5' }) {
  return (
    <div className={`text-center ${className}`} role="status">
      <div className="spinner-border text-primary" />
      <div className="text-muted mt-2 small">{label}</div>
    </div>
  );
}
