import { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import BookGrid from '../components/books/BookGrid';
import FilterPanel from '../components/books/FilterPanel';
import EmptyState from '../components/common/EmptyState';
import ErrorMessage from '../components/common/ErrorMessage';
import PageHeader from '../components/common/PageHeader';
import Spinner from '../components/common/Spinner';
import { useAsync } from '../hooks/useAsync';
import { catalogService } from '../services';

// Filters are mirrored into the URL so that links from the home page / navbar search and
// browser back-button all work, and results are shareable.
function filtersFromParams(p) {
  return {
    category: p.getAll('category'),
    brand: p.getAll('brand'),
    minPrice: p.get('minPrice') || '',
    maxPrice: p.get('maxPrice') || '',
    minRating: Number(p.get('minRating') || 0),
    sort: p.get('sort') || 'relevance',
  };
}

function paramsFromFilters(q, f) {
  const p = new URLSearchParams();
  if (q) p.set('q', q);
  f.category.forEach((c) => p.append('category', c));
  f.brand.forEach((b) => p.append('brand', b));
  if (f.minPrice !== '') p.set('minPrice', f.minPrice);
  if (f.maxPrice !== '') p.set('maxPrice', f.maxPrice);
  if (f.minRating) p.set('minRating', f.minRating);
  if (f.sort !== 'relevance') p.set('sort', f.sort);
  return p;
}

export default function BookListPage() {
  const categories = useAsync(() => catalogService.getCategories(), []).data || [];
  const [params, setParams] = useSearchParams();
  const q = params.get('q') || '';
  const filters = useMemo(() => filtersFromParams(params), [params]);
  const [showFilters, setShowFilters] = useState(false);
  const [searchText, setSearchText] = useState(q);

  useEffect(() => setSearchText(q), [q]);

  const apply = (nextFilters, nextQ = q) => setParams(paramsFromFilters(nextQ, nextFilters));

  const { data: books, loading, error, reload } = useAsync(
    () => catalogService.searchBooks({ q, ...filters }),
    [params.toString()],
  );

  const activeCategory = filters.category.length === 1 ? categories.find((c) => c.id === filters.category[0]) : null;
  const title = q ? `Results for “${q}”` : activeCategory ? activeCategory.name : 'All books';

  return (
    <>
      <PageHeader title={title} subtitle={books ? `${books.length} book${books.length !== 1 ? 's' : ''} found` : ' '}>
        <div className="d-flex gap-2">
          <button className="btn btn-outline-secondary d-lg-none" onClick={() => setShowFilters((s) => !s)} aria-expanded={showFilters}>
            <i className="bi bi-funnel me-1" />Filters
          </button>
          <select className="form-select" aria-label="Sort books" value={filters.sort} onChange={(e) => apply({ ...filters, sort: e.target.value })}>
            <option value="relevance">Sort: Featured</option>
            <option value="price-asc">Price: low to high</option>
            <option value="price-desc">Price: high to low</option>
            <option value="rating">Top rated</option>
            <option value="title-asc">Title A–Z</option>
          </select>
        </div>
      </PageHeader>

      <form
        className="input-group mb-4"
        role="search"
        onSubmit={(e) => {
          e.preventDefault();
          apply(filters, searchText.trim());
        }}
      >
        <input className="form-control" type="search" placeholder="Search by title, author or brand" aria-label="Search within results" value={searchText} onChange={(e) => setSearchText(e.target.value)} />
        <button className="btn btn-primary"><i className="bi bi-search me-1" />Search</button>
      </form>

      <div className="row g-4">
        <aside className={`col-lg-3 ${showFilters ? '' : 'd-none'} d-lg-block`}>
          <FilterPanel filters={filters} onChange={(f) => apply(f)} onReset={() => setParams(q ? { q } : {})} />
        </aside>
        <div className="col-lg-9">
          {loading ? <Spinner /> : error ? <ErrorMessage error={error} onRetry={reload} /> : books.length === 0 ? (
            <EmptyState icon="bi-search" title="No books match your search" message="Try removing a filter or searching for something else." actionLabel="Clear filters" actionTo="/books" />
          ) : (
            <BookGrid books={books} />
          )}
        </div>
      </div>
    </>
  );
}
