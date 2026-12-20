export default function QuantityInput({ value, onChange, min = 1, max = 20, size = 'sm' }) {
  return (
    <div className={`input-group input-group-${size} quantity-input`}>
      <button type="button" className="btn btn-outline-secondary" aria-label="Decrease quantity" disabled={value <= min} onClick={() => onChange(value - 1)}>
        <i className="bi bi-dash" />
      </button>
      <input
        type="number"
        className="form-control text-center"
        aria-label="Quantity"
        value={value}
        min={min}
        max={max}
        onChange={(e) => {
          const n = parseInt(e.target.value, 10);
          if (!Number.isNaN(n)) onChange(Math.max(min, Math.min(max, n)));
        }}
      />
      <button type="button" className="btn btn-outline-secondary" aria-label="Increase quantity" disabled={value >= max} onClick={() => onChange(value + 1)}>
        <i className="bi bi-plus" />
      </button>
    </div>
  );
}
