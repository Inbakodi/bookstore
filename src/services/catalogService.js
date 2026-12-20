import { books, brands, categories } from '../data/mockData';
import { request } from './apiClient';

const sortFns = {
  relevance: () => 0,
  'price-asc': (a, b) => a.price - b.price,
  'price-desc': (a, b) => b.price - a.price,
  rating: (a, b) => b.rating - a.rating,
  'title-asc': (a, b) => a.title.localeCompare(b.title),
};

export const catalogService = {
  getCategories: () => request(() => categories, 100),
  getBrands: () => request(() => brands, 100),

  /**
   * @param {{q?:string, category?:string[], brand?:string[], minPrice?:number, maxPrice?:number,
   *          minRating?:number, sort?:string}} params
   */
  searchBooks(params = {}) {
    return request(() => {
      const { q = '', category = [], brand = [], minPrice, maxPrice, minRating = 0, sort = 'relevance' } = params;
      const term = q.trim().toLowerCase();
      return books
        .filter((bk) => {
          if (term && !`${bk.title} ${bk.author} ${bk.brand}`.toLowerCase().includes(term)) return false;
          if (category.length && !category.includes(bk.category)) return false;
          if (brand.length && !brand.includes(bk.brand)) return false;
          if (minPrice !== undefined && minPrice !== '' && bk.price < Number(minPrice)) return false;
          if (maxPrice !== undefined && maxPrice !== '' && bk.price > Number(maxPrice)) return false;
          if (bk.rating < minRating) return false;
          return true;
        })
        .sort(sortFns[sort] || sortFns.relevance);
    });
  },

  getBook: (id) =>
    request(() => {
      const book = books.find((bk) => bk.id === id);
      if (!book) throw new Error('Book not found');
      return book;
    }),

  getBooksByIds: (ids) => request(() => ids.map((id) => books.find((bk) => bk.id === id)).filter(Boolean), 100),

  getRelatedBooks: (id, limit = 4) =>
    request(() => {
      const book = books.find((bk) => bk.id === id);
      if (!book) return [];
      return books
        .filter((bk) => bk.id !== id)
        .map((bk) => ({
          bk,
          score: (bk.category === book.category ? 2 : 0) + (bk.brand === book.brand ? 1 : 0) + (bk.author === book.author ? 3 : 0),
        }))
        .filter((x) => x.score > 0)
        .sort((a, b) => b.score - a.score || b.bk.rating - a.bk.rating)
        .slice(0, limit)
        .map((x) => x.bk);
    }),

  /** Highest-rated books; used as the recommendation fallback for visitors with no order history. */
  getTopRated: (limit = 4) =>
    request(() => [...books].sort((a, b) => b.rating - a.rating || b.reviews - a.reviews).slice(0, limit), 100),

  getFeatured: () =>
    request(() => ({
      bestsellers: books.filter((bk) => bk.bestseller),
      newArrivals: books.filter((bk) => bk.isNew),
    })),
};
