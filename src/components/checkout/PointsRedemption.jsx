import { POINT_VALUE } from '../../utils/constants';
import { formatCurrency } from '../../utils/format';
import { maxRedeemablePoints } from '../../utils/pricing';

/** Lets the customer apply some or all of their gift points as a discount. */
export default function PointsRedemption({ balance, payableBeforePoints, value, onChange }) {
  const max = maxRedeemablePoints(balance, payableBeforePoints);
  const clamp = (n) => Math.max(0, Math.min(max, Number.isNaN(n) ? 0 : n));

  return (
    <div>
      <p className="mb-2">
        Available balance: <strong>{balance.toLocaleString()} points</strong>
        <span className="text-muted"> ({formatCurrency(balance * POINT_VALUE)} value · 100 points = $1)</span>
      </p>
      {balance === 0 ? (
        <p className="text-muted small mb-0">You have no points to redeem. Points are earned on every order.</p>
      ) : (
        <>
          <div className="row g-2 align-items-center">
            <div className="col-sm-5">
              <div className="input-group">
                <input
                  type="number"
                  className="form-control"
                  aria-label="Points to redeem"
                  min="0"
                  max={max}
                  step="100"
                  value={value}
                  onChange={(e) => onChange(clamp(parseInt(e.target.value, 10)))}
                />
                <span className="input-group-text">pts</span>
              </div>
            </div>
            <div className="col-sm-7 d-flex gap-2 flex-wrap">
              <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => onChange(max)}>Use maximum</button>
              <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => onChange(0)}>Don't use points</button>
            </div>
          </div>
          <input type="range" className="form-range mt-2" aria-label="Points slider" min="0" max={max} step="10" value={value} onChange={(e) => onChange(clamp(Number(e.target.value)))} />
          <p className="small text-success mb-0">
            {value > 0 ? `Saving ${formatCurrency(value * POINT_VALUE)} on this order.` : 'Move the slider or enter an amount to redeem.'}
          </p>
        </>
      )}
    </div>
  );
}
