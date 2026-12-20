import { FREE_SHIPPING_THRESHOLD } from '../../utils/constants';
import { formatCurrency } from '../../utils/format';

/** Reusable price breakdown. `totals` comes from calcTotals(). Pass children for action buttons. */
export default function OrderSummary({ totals, pointsUsed = 0, children }) {
  const toFree = FREE_SHIPPING_THRESHOLD - totals.subtotal;
  return (
    <div className="card border-0 shadow-sm">
      <div className="card-body">
        <h2 className="h5 mb-3">Order summary</h2>
        <dl className="row mb-0">
          <dt className="col-7 fw-normal">Subtotal</dt>
          <dd className="col-5 text-end">{formatCurrency(totals.subtotal)}</dd>
          <dt className="col-7 fw-normal">Shipping</dt>
          <dd className="col-5 text-end">{totals.shipping === 0 ? 'Free' : formatCurrency(totals.shipping)}</dd>
          {totals.pointsDiscount > 0 && (
            <>
              <dt className="col-7 fw-normal text-success">Gift points ({pointsUsed.toLocaleString()})</dt>
              <dd className="col-5 text-end text-success">−{formatCurrency(totals.pointsDiscount)}</dd>
            </>
          )}
          <dt className="col-7 fs-5 border-top pt-2 mt-1">Total</dt>
          <dd className="col-5 fs-5 fw-bold text-end border-top pt-2 mt-1">{formatCurrency(totals.total)}</dd>
        </dl>
        {totals.shipping > 0 && toFree > 0 && (
          <p className="small text-muted mt-2 mb-0">Add {formatCurrency(toFree)} more for free shipping.</p>
        )}
        {children && <div className="mt-3">{children}</div>}
      </div>
    </div>
  );
}
