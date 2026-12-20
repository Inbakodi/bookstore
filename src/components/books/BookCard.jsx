import { Link } from 'react-router-dom';
import { useCart } from '../../context/CartContext';
import { useToast } from '../../context/ToastContext';
import { formatCurrency } from '../../utils/format';
import BookCover from '../common/BookCover';
import Rating from '../common/Rating';

export default function BookCard({ book, showBuyAgain = false }) {
  const { addItem } = useCart();
  const { notify } = useToast();

  const add = () => {
    addItem(book, 1);
    notify(`"${book.title}" added to your basket.`);
  };

  return (
    <div className="card book-card h-100 border-0 shadow-sm">
      <Link to={`/books/${book.id}`} className="text-decoration-none p-3 pb-0" aria-label={`View ${book.title}`}>
        <div className="position-relative">
          <BookCover book={book} />
          {book.bestseller && <span className="badge bg-danger position-absolute top-0 start-0 m-2">Bestseller</span>}
          {book.isNew && !book.bestseller && <span className="badge bg-success position-absolute top-0 start-0 m-2">New</span>}
        </div>
      </Link>
      <div className="card-body d-flex flex-column">
        <Link to={`/books/${book.id}`} className="text-decoration-none text-dark">
          <h3 className="h6 card-title mb-1 text-truncate-2">{book.title}</h3>
        </Link>
        <p className="text-muted small mb-1">{book.author}</p>
        <Rating value={book.rating} count={book.reviews} />
        <div className="mt-auto pt-2 d-flex justify-content-between align-items-center">
          <span className="fw-bold fs-5">{formatCurrency(book.price)}</span>
          <button className="btn btn-sm btn-primary" onClick={add} aria-label={`Add ${book.title} to basket`}>
            <i className="bi bi-basket me-1" />
            {showBuyAgain ? 'Buy again' : 'Add'}
          </button>
        </div>
      </div>
    </div>
  );
}
