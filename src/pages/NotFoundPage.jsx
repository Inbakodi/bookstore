import EmptyState from '../components/common/EmptyState';

export default function NotFoundPage() {
  return <EmptyState icon="bi-compass" title="Page not found" message="The page you're looking for doesn't exist." actionLabel="Back to home" actionTo="/" />;
}
