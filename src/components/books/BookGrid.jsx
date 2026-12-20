import BookCard from './BookCard';

export default function BookGrid({ books, showBuyAgain }) {
  return (
    <div className="row g-3 row-cols-2 row-cols-md-3 row-cols-xl-4">
      {books.map((b) => (
        <div className="col" key={b.id}>
          <BookCard book={b} showBuyAgain={showBuyAgain} />
        </div>
      ))}
    </div>
  );
}
