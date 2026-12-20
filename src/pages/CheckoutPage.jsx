import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import OrderSummary from '../components/cart/OrderSummary';
import AddressSelector from '../components/checkout/AddressSelector';
import PaymentForm from '../components/checkout/PaymentForm';
import PointsRedemption from '../components/checkout/PointsRedemption';
import EmptyState from '../components/common/EmptyState';
import PageHeader from '../components/common/PageHeader';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { useToast } from '../context/ToastContext';
import { orderService, paymentService } from '../services';
import { detectBrand, validateCard } from '../utils/cardUtils';
import { calcSubtotal, calcShipping, calcTotals, maxRedeemablePoints } from '../utils/pricing';

const EMPTY_CARD = { number: '', name: '', expiry: '', cvv: '' };

function Step({ n, title, children }) {
  return (
    <section className="card border-0 shadow-sm mb-3">
      <div className="card-body">
        <h2 className="h5 mb-3"><span className="step-num me-2">{n}</span>{title}</h2>
        {children}
      </div>
    </section>
  );
}

export default function CheckoutPage() {
  const { user, addAddress: saveAddress, refreshUser } = useAuth();
  const { items, clearCart } = useCart();
  const { notify } = useToast();
  const navigate = useNavigate();

  const [addressId, setAddressId] = useState(user.addresses[0]?.id || null);
  const [points, setPoints] = useState(0);
  const [method, setMethod] = useState('credit');
  const [card, setCard] = useState(EMPTY_CARD);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [busy, setBusy] = useState(false);

  const subtotal = calcSubtotal(items);
  const payableBeforePoints = subtotal + calcShipping(subtotal);
  const totals = calcTotals(items, points);

  // keep redeemed points valid if the basket changes
  useEffect(() => {
    const max = maxRedeemablePoints(user.giftPoints, payableBeforePoints);
    if (points > max) setPoints(max);
  }, [payableBeforePoints, points, user.giftPoints]);

  if (items.length === 0) {
    return <EmptyState icon="bi-basket" title="Nothing to check out" message="Your basket is empty." actionLabel="Browse books" actionTo="/books" />;
  }

  const addAddress = async (addr) => {
    try {
      const saved = await saveAddress(addr); // the server assigns the real id
      setAddressId(saved.id);
    } catch (err) {
      notify(err.message, 'danger');
      throw err; // keeps the form open so nothing typed is lost
    }
  };

  const placeOrder = async () => {
    setFormError('');
    const address = user.addresses.find((a) => a.id === addressId);
    if (!address) {
      setFormError('Please select or add a delivery address.');
      return;
    }
    // Skip card entry when points cover the entire order
    const needsCard = totals.total > 0;
    if (needsCard) {
      const errs = validateCard(card, detectBrand(card.number));
      setErrors(errs);
      if (Object.keys(errs).length) {
        setFormError('Please correct the highlighted payment details.');
        return;
      }
    }

    setBusy(true);
    try {
      let payment = { method: 'points', brand: 'Gift points', last4: '' };
      if (needsCard) {
        payment = await paymentService.authorize({ method, card, amount: totals.total });
      }
      const order = await orderService.placeOrder({
        items,
        address,
        payment, // masked summary only; the server recomputes all totals
        pointsUsed: points,
      });
      clearCart();
      refreshUser().catch(() => {}); // new gift-points balance; the order is already placed either way
      setCard(EMPTY_CARD); // discard card details from memory
      navigate(`/order-confirmation/${order.id}`, { replace: true });
    } catch (err) {
      setFormError(err.message);
      notify(err.message, 'danger');
    } finally {
      setBusy(false);
    }
  };

  return (
    <>
      <PageHeader title="Checkout" subtitle="Review your delivery, points and payment details." />
      <div className="row g-4">
        <div className="col-lg-8">
          <Step n={1} title="Delivery address">
            <AddressSelector addresses={user.addresses} selectedId={addressId} onSelect={setAddressId} onAdd={addAddress} />
          </Step>

          <Step n={2} title="Gift points">
            <PointsRedemption balance={user.giftPoints} payableBeforePoints={payableBeforePoints} value={points} onChange={setPoints} />
          </Step>

          <Step n={3} title="Payment">
            {totals.total === 0 ? (
              <p className="mb-0 text-success"><i className="bi bi-check-circle me-1" />Your gift points cover this order. No card needed.</p>
            ) : (
              <PaymentForm method={method} onMethodChange={setMethod} card={card} onCardChange={setCard} errors={errors} />
            )}
          </Step>

          <Step n={4} title="Review items">
            <ul className="list-unstyled mb-0">
              {items.map((i) => (
                <li key={i.bookId} className="d-flex justify-content-between py-1">
                  <span>{i.title} <span className="text-muted">×{i.quantity}</span></span>
                  <span>${(i.price * i.quantity).toFixed(2)}</span>
                </li>
              ))}
            </ul>
          </Step>
        </div>

        <div className="col-lg-4">
          <div className="sticky-lg-top" style={{ top: '5.5rem' }}>
            <OrderSummary totals={totals} pointsUsed={points}>
              {formError && <div className="alert alert-danger py-2 small" role="alert">{formError}</div>}
              <button className="btn btn-primary w-100" onClick={placeOrder} disabled={busy}>
                {busy && <span className="spinner-border spinner-border-sm me-2" />}
                Place order
              </button>
              <p className="small text-muted text-center mt-2 mb-0">You can cancel within 48 hours while the order is still processing.</p>
            </OrderSummary>
          </div>
        </div>
      </div>
    </>
  );
}
