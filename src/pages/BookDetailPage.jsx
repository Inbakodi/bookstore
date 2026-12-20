import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import BookSection from '../components/books/BookSection';
import BookCover from '../components/common/BookCover';
import ErrorMessage from '../components/common/ErrorMessage';
import QuantityInput from '../components/common/QuantityInput';
import Rating from '../components/common/Rating';
import Spinner from '../components/common/Spinner';
import { useCart } from '../context/CartContext';
import { useToast } from '../context/ToastContext';
import { useAsync } from '../hooks/useAsync';
import { catalogService } from '../services';
import { formatCurrency } from '../utils/format';

export default function BookDetailPage() {
  const { bookId } = useParams();
  const navigate = useNavigate();
  const { addItem } = useCart();
  const { notify } = useToast();
  const [qty, setQty] = useState(1);

  const categories = useAsync(() => catalogService.getCategories(), []).data || [];
  const book = useAsync(() => catalogService.getBook(bookId), [bookId]);
  const related = useAsync(() => catalogService.getRelatedBooks(bookId, 4), [bookId]);

  if (book.loading) return <Spinner />;
  if (book.error) {
    return (
      <>
        <ErrorMessage error={book.error} />
        <Link to="/books" className="btn btn-primary">Back to books</Link>
      </>
    );
  }

  const b = book.data;
  const category = categories.find((c) => c.id === b.category);

  const add = () => {
    addItem(b, qty);
    notify(`${qty} × "${b.title}" added to your basket.`);
  };

  return (
    <>
      <nav aria-label="breadcrumb">
        <ol className="breadcrumb">
          <li className="breadcrumb-item"><Link to="/">Home</Link></li>
          <li className="breadcrumb-item"><Link to={`/books?category=${b.category}`}>{category?.name}</Link></li>
          <li className="breadcrumb-item active" aria-current="page">{b.title}</li>
        </ol>
      </nav>

      <div className="row g-4 mb-5">
        <div className="col-md-4 col-lg-3">
          <BookCover book={b} size="lg" />
        </div>
        <div className="col-md-8 col-lg-9">
          <h1 className="h2">{b.title}</h1>
          <p className="mb-1">by <strong>{b.author}</strong></p>
          <Rating value={b.rating} count={b.reviews} />
          <p className="display-6 fw-bold my-3">{formatCurrency(b.price)}</p>
          <p>{b.description}</p>

          <dl className="row small text-muted mb-4">
            <dt className="col-4 col-md-3">Publisher</dt>
            <dd className="col-8 col-md-9"><Link to={`/books?brand=${encodeURIComponent(b.brand)}`}>{b.brand}</Link></dd>
            <dt className="col-4 col-md-3">Category</dt>
            <dd className="col-8 col-md-9">{category?.name}</dd>
            <dt className="col-4 col-md-3">Pages</dt>
            <dd className="col-8 col-md-9">{b.pages}</dd>
            <dt className="col-4 col-md-3">Published</dt>
            <dd className="col-8 col-md-9">{b.year}</dd>
            <dt className="col-4 col-md-3">Availability</dt>
            <dd className="col-8 col-md-9 text-success">{b.stock > 0 ? 'In stock' : 'Out of stock'}</dd>
          </dl>

          <div className="d-flex flex-wrap gap-3 align-items-center">
            <div style={{ width: 140 }}><QuantityInput value={qty} onChange={setQty} size="md" /></div>
            <button className="btn btn-primary btn-lg" onClick={add} disabled={b.stock === 0}>
              <i className="bi bi-basket me-2" />Add to basket
            </button>
            <button
              className="btn btn-outline-primary btn-lg"
              onClick={() => {
                addItem(b, qty);
                navigate('/checkout');
              }}
              disabled={b.stock === 0}
            >
              Buy now
            </button>
          </div>
        </div>
      </div>

      {related.data && <BookSection title="Related books" subtitle="Same category, publisher or author" books={related.data} />}
    </>
  );
}
