import { api } from './apiClient';

// Categories and brands rarely change and are needed by several components (filters, footer,
// breadcrumbs), so each is fetched once per page load. A failed fetch is not cached.
let categoriesCache;
let brandsCache;
const once = (load, reset) => load().catch((err) => {
  reset();
  throw err;
});

const PAGE_SIZE = 100; // API maximum; the catalogue is small enough that one page covers it

export const catalogService = {
  getCategories: () => (categoriesCache ??= once(() => api('/categories', { auth: false }), () => (categoriesCache = undefined))),

  /** Brand (publisher) names. */
  getBrands: () =>
    (brandsCache ??= once(
      () => api('/brands', { auth: false }).then((list) => list.map((b) => b.name)),
      () => (brandsCache = undefined),
    )),

  /**
   * @param {{q?:string, category?:string[], brand?:string[], minPrice?:number|string, maxPrice?:number|string,
   *          minRating?:number, sort?:string}} params
   * @returns {Promise<object[]>} matching books (first page of up to 100)
   */
  searchBooks: async ({ q, category, brand, minPrice, maxPrice, minRating, sort } = {}) => {
    const page = await api('/books', {
      auth: false,
      params: { q: q?.trim(), category, brand, minPrice, maxPrice, minRating: minRating || undefined, sort, size: PAGE_SIZE },
    });
    return page.items;
  },

  getBook: (id) => api(`/books/${encodeURIComponent(id)}`, { auth: false }),

  /** Keeps the order of `ids`; unknown ids are skipped. */
  getBooksByIds: (ids) => (ids.length ? api('/books/by-ids', { auth: false, params: { ids: ids.join(',') } }) : Promise.resolve([])),

  getRelatedBooks: (id, limit = 4) => api(`/books/${encodeURIComponent(id)}/related`, { auth: false, params: { limit } }),

  /** Highest-rated books; used as the recommendation fallback for visitors with no order history. */
  getTopRated: (limit = 4) => api('/books/top-rated', { auth: false, params: { limit } }),

  /** @returns {Promise<{bestsellers: object[], newArrivals: object[]}>} */
  getFeatured: () => api('/books/featured', { auth: false }),
};
