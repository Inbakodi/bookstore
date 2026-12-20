/** Generates a book cover from the mock data's colour pair, so no image assets are needed. */
export default function BookCover({ book, size = 'md', className = '' }) {
  const [from, to] = book.cover || ['#334155', '#64748b'];
  return (
    <div
      className={`book-cover book-cover-${size} ${className}`}
      style={{ background: `linear-gradient(135deg, ${from}, ${to})` }}
      role="img"
      aria-label={`Cover of ${book.title}`}
    >
      <span className="book-cover-spine" />
      <span className="book-cover-title">{book.title}</span>
      <span className="book-cover-author">{book.author}</span>
    </div>
  );
}
