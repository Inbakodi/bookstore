import { Link } from 'react-router-dom';
import BookSection from '../components/books/BookSection';
import CategoryCard from '../components/books/CategoryCard';
import ErrorMessage from '../components/common/ErrorMessage';
import Spinner from '../components/common/Spinner';
import { useAuth } from '../context/AuthContext';
import { useAsync } from '../hooks/useAsync';
import { catalogService, orderService } from '../services';

export default function HomePage() {
  const { user, isAuthenticated } = useAuth();
  const cats = useAsync(() => catalogService.getCategories(), []);
  const featured = useAsync(() => catalogService.getFeatured(), []);
  const recs = useAsync(
    () => (isAuthenticated ? orderService.getRecommendations(user.id, 4) : Promise.resolve(null)),
    [isAuthenticated, user?.id],
  );
  const topRated = useAsync(() => catalogService.getTopRated(4), []);

  // "Related products": books similar to the first bestseller
  const spotlight = featured.data?.bestsellers?.[0];
  const related = useAsync(
    () => (spotlight ? catalogService.getRelatedBooks(spotlight.id, 4) : Promise.resolve([])),
    [spotlight?.id],
  );

  return (
    <>
      <section className="hero rounded-4 p-4 p-md-5 mb-5 text-white">
        <div className="row align-items-center">
          <div className="col-lg-7">
            <h1 className="display-5 fw-bold">Find your next great read.</h1>
            <p className="lead">Thousands of stories, ideas and adventures — delivered to your door. Free shipping over $35.</p>
            <div className="d-flex flex-wrap gap-2">
              <Link to="/books" className="btn btn-accent btn-lg">Browse all books</Link>
              {!isAuthenticated && <Link to="/register" className="btn btn-outline-light btn-lg">Join &amp; get 200 points</Link>}
            </div>
          </div>
        </div>
      </section>

      <section className="mb-5">
        <h2 className="h4 mb-3">Shop by category</h2>
        {cats.loading ? <Spinner /> : cats.error ? <ErrorMessage error={cats.error} onRetry={cats.reload} /> : (
          <div className="row g-3 row-cols-2 row-cols-md-3 row-cols-lg-6">
            {cats.data.map((c) => <div className="col" key={c.id}><CategoryCard category={c} /></div>)}
          </div>
        )}
      </section>

      {recs.data?.personalised ? (
        <BookSection title={`Recommended for you, ${user.name.split(' ')[0]}`} subtitle="Based on your order history" books={recs.data.books} />
      ) : (
        <BookSection
          title="Recommended for you"
          subtitle={isAuthenticated ? 'Top-rated picks — order a book to get personalised suggestions' : 'Top-rated picks — sign in for suggestions based on your orders'}
          books={topRated.data}
        />
      )}

      {featured.loading ? <Spinner /> : featured.error ? <ErrorMessage error={featured.error} onRetry={featured.reload} /> : (
        <>
          <BookSection title="Bestsellers" books={featured.data.bestsellers} viewAllTo="/books" />
          <BookSection title="New arrivals" books={featured.data.newArrivals} viewAllTo="/books" />
          {spotlight && (
            <BookSection title="Related products" subtitle={`Readers who liked “${spotlight.title}” also enjoy`} books={related.data} />
          )}
        </>
      )}
    </>
  );
}
