import BookGrid from '../components/books/BookGrid';
import BookSection from '../components/books/BookSection';
import EmptyState from '../components/common/EmptyState';
import ErrorMessage from '../components/common/ErrorMessage';
import PageHeader from '../components/common/PageHeader';
import Spinner from '../components/common/Spinner';
import { useAuth } from '../context/AuthContext';
import { useAsync } from '../hooks/useAsync';
import { catalogService, orderService } from '../services';

export default function BuyAgainPage() {
  const { user } = useAuth();
  const purchased = useAsync(async () => {
    const ids = await orderService.getPurchasedBookIds(user.id);
    return catalogService.getBooksByIds(ids);
  }, [user.id]);
  const recs = useAsync(() => orderService.getRecommendations(user.id, 4), [user.id]);

  return (
    <>
      <PageHeader title="Buy again" subtitle="Books you've purchased before, ready to reorder in one click." />
      {purchased.loading ? <Spinner /> : purchased.error ? <ErrorMessage error={purchased.error} onRetry={purchased.reload} /> : purchased.data.length === 0 ? (
        <EmptyState icon="bi-arrow-repeat" title="Nothing to buy again yet" message="Books from your past orders will show up here." actionLabel="Browse books" actionTo="/books" />
      ) : (
        <div className="mb-5"><BookGrid books={purchased.data} showBuyAgain /></div>
      )}
      {recs.data?.personalised && (
        <BookSection title="Recommended for you" subtitle="Based on your order history" books={recs.data.books} />
      )}
    </>
  );
}
