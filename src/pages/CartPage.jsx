import { Link, useNavigate } from 'react-router-dom';
import CartItem from '../components/cart/CartItem';
import OrderSummary from '../components/cart/OrderSummary';
import EmptyState from '../components/common/EmptyState';
import PageHeader from '../components/common/PageHeader';
import { useCart } from '../context/CartContext';
import { calcTotals } from '../utils/pricing';

export default function CartPage() {
  const { items, itemCount, clearCart } = useCart();
  const navigate = useNavigate();

  if (items.length === 0) {
    return <EmptyState icon="bi-basket" title="Your basket is empty" message="Browse our collection and add some books." actionLabel="Browse books" actionTo="/books" />;
  }

  const totals = calcTotals(items);

  return (
    <>
      <PageHeader title="Shopping basket" subtitle={`${itemCount} item${itemCount !== 1 ? 's' : ''}`}>
        <button className="btn btn-outline-danger btn-sm" onClick={clearCart}>Empty basket</button>
      </PageHeader>
      <div className="row g-4">
        <div className="col-lg-8">
          <div className="card border-0 shadow-sm"><div className="card-body py-0">
            {items.map((i) => <CartItem key={i.bookId} item={i} />)}
          </div></div>
          <Link to="/books" className="btn btn-link mt-2"><i className="bi bi-arrow-left me-1" />Continue shopping</Link>
        </div>
        <div className="col-lg-4">
          <OrderSummary totals={totals}>
            <button className="btn btn-primary w-100" onClick={() => navigate('/checkout')}>Proceed to checkout</button>
          </OrderSummary>
        </div>
      </div>
    </>
  );
}
