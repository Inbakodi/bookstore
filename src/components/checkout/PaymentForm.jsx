import { detectBrand, formatCardNumber, formatExpiry, digitsOnly } from '../../utils/cardUtils';

const BRAND_ICON = { Visa: 'bi-credit-card-2-front', Mastercard: 'bi-credit-card', Amex: 'bi-credit-card-2-back', Discover: 'bi-credit-card', Card: 'bi-credit-card' };

/**
 * Fully controlled card form. State lives in the parent's memory only —
 * it is never written to storage, URLs or logs, and the parent clears it after submission.
 * Inputs use standard autocomplete tokens so the browser/password manager can assist safely.
 */
export default function PaymentForm({ method, onMethodChange, card, onCardChange, errors }) {
  const brand = detectBrand(card.number);
  const set = (k, fmt = (v) => v) => (e) => onCardChange({ ...card, [k]: fmt(e.target.value) });

  return (
    <div>
      <div className="btn-group mb-3 w-100" role="group" aria-label="Payment method">
        {[['credit', 'Credit card'], ['debit', 'Debit card']].map(([val, label]) => (
          <span key={val} className="flex-fill">
            <input type="radio" className="btn-check" name="payMethod" id={`pm-${val}`} checked={method === val} onChange={() => onMethodChange(val)} />
            <label className="btn btn-outline-primary w-100" htmlFor={`pm-${val}`}>
              <i className={`bi ${val === 'credit' ? 'bi-credit-card' : 'bi-credit-card-2-front'} me-2`} />{label}
            </label>
          </span>
        ))}
      </div>

      <div className="row g-3">
        <div className="col-12">
          <label className="form-label" htmlFor="cc-number">Card number</label>
          <div className="input-group has-validation">
            <span className="input-group-text"><i className={`bi ${BRAND_ICON[brand]}`} /></span>
            <input id="cc-number" className={`form-control ${errors.number ? 'is-invalid' : ''}`} inputMode="numeric" autoComplete="cc-number" placeholder="1234 5678 9012 3456" value={card.number} onChange={set('number', formatCardNumber)} />
            <span className="input-group-text small">{brand !== 'Card' ? brand : ''}</span>
            {errors.number && <div className="invalid-feedback">{errors.number}</div>}
          </div>
        </div>
        <div className="col-12">
          <label className="form-label" htmlFor="cc-name">Name on card</label>
          <input id="cc-name" className={`form-control ${errors.name ? 'is-invalid' : ''}`} autoComplete="cc-name" value={card.name} onChange={set('name')} />
          {errors.name && <div className="invalid-feedback">{errors.name}</div>}
        </div>
        <div className="col-6">
          <label className="form-label" htmlFor="cc-exp">Expiry (MM/YY)</label>
          <input id="cc-exp" className={`form-control ${errors.expiry ? 'is-invalid' : ''}`} inputMode="numeric" autoComplete="cc-exp" placeholder="MM/YY" value={card.expiry} onChange={set('expiry', formatExpiry)} />
          {errors.expiry && <div className="invalid-feedback">{errors.expiry}</div>}
        </div>
        <div className="col-6">
          <label className="form-label" htmlFor="cc-cvv">CVV</label>
          <input id="cc-cvv" type="password" className={`form-control ${errors.cvv ? 'is-invalid' : ''}`} inputMode="numeric" autoComplete="cc-csc" maxLength={4} value={card.cvv} onChange={set('cvv', (v) => digitsOnly(v).slice(0, 4))} />
          {errors.cvv && <div className="invalid-feedback">{errors.cvv}</div>}
        </div>
      </div>

      <p className="small text-muted mt-3 mb-0">
        <i className="bi bi-shield-lock me-1" />
        Your card details are used only to process this payment. We never store your card number, expiry or CVV.
      </p>
      <p className="small text-muted mb-0">Demo tip: use test number 4242 4242 4242 4242 with any future expiry. A number ending 0002 simulates a decline.</p>
    </div>
  );
}
