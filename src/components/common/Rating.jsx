export default function Rating({ value, count }) {
  const full = Math.floor(value);
  const half = value - full >= 0.5;
  return (
    <span className="rating text-warning" aria-label={`Rated ${value} out of 5`}>
      {[0, 1, 2, 3, 4].map((i) => (
        <i
          key={i}
          className={`bi ${i < full ? 'bi-star-fill' : i === full && half ? 'bi-star-half' : 'bi-star'}`}
        />
      ))}
      <span className="text-muted small ms-1">
        {value.toFixed(1)}
        {count !== undefined && ` (${count.toLocaleString()})`}
      </span>
    </span>
  );
}
