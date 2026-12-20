import { Link } from 'react-router-dom';
import BookCard from './BookCard';

/** A titled horizontal-ish row of book cards (4-up on desktop). */
export default function BookSection({ title, subtitle, books, viewAllTo, showBuyAgain }) {
  if (!books?.length) return null;
  return (
    <section className="mb-5">
      <div className="d-flex justify-content-between align-items-end mb-3">
        <div>
          <h2 className="h4 mb-0">{title}</h2>
          {subtitle && <p className="text-muted small mb-0">{subtitle}</p>}
        </div>
        {viewAllTo && <Link to={viewAllTo} className="small">View all <i className="bi bi-arrow-right" /></Link>}
      </div>
      <div className="row g-3 row-cols-2 row-cols-md-4">
        {books.map((b) => (
          <div className="col" key={b.id}>
            <BookCard book={b} showBuyAgain={showBuyAgain} />
          </div>
        ))}
      </div>
    </section>
  );
}
