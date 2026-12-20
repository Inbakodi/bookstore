import { Link } from 'react-router-dom';
import { useCart } from '../../context/CartContext';
import { formatCurrency } from '../../utils/format';
import BookCover from '../common/BookCover';
import QuantityInput from '../common/QuantityInput';

export default function CartItem({ item }) {
  const { setQuantity, removeItem, maxQuantity } = useCart();
  return (
    <div className="d-flex gap-3 py-3 border-bottom">
      <div className="cart-thumb flex-shrink-0">
        <BookCover book={item} size="sm" />
      </div>
      <div className="flex-grow-1">
        <div className="d-flex justify-content-between">
          <div>
            <Link to={`/books/${item.bookId}`} className="fw-semibold text-decoration-none text-dark">{item.title}</Link>
            <div className="text-muted small">{item.author}</div>
          </div>
          <div className="fw-bold">{formatCurrency(item.price * item.quantity)}</div>
        </div>
        <div className="d-flex align-items-center gap-3 mt-2 flex-wrap">
          <QuantityInput value={item.quantity} max={maxQuantity} onChange={(q) => setQuantity(item.bookId, q)} />
          <span className="text-muted small">{formatCurrency(item.price)} each</span>
          <button className="btn btn-link btn-sm text-danger p-0 ms-auto" onClick={() => removeItem(item.bookId)}>
            <i className="bi bi-trash me-1" />Remove
          </button>
        </div>
      </div>
    </div>
  );
}
