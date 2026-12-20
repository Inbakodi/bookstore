import { books, seedOrders } from '../data/mockData';
import { ORDER_STATUS } from '../utils/constants';
import { getCancellationEligibility } from '../utils/orderUtils';
import { request, storage } from './apiClient';

const ORDERS_KEY = 'bk_orders';

const getAllOrders = () => storage.get(ORDERS_KEY, seedOrders);
const saveAllOrders = (orders) => storage.set(ORDERS_KEY, orders);

export const orderService = {
  getOrders: (userId) =>
    request(() =>
      getAllOrders()
        .filter((o) => o.userId === userId)
        .sort((a, b) => new Date(b.placedAt) - new Date(a.placedAt)),
    ),

  getOrder: (orderId, userId) =>
    request(() => {
      const order = getAllOrders().find((o) => o.id === orderId && o.userId === userId);
      if (!order) throw new Error('Order not found');
      return order;
    }),

  /**
   * @param payload.payment  Masked summary only: { method, brand, last4 }.
   *                         Full card number / expiry / CVV must NEVER reach this layer.
   *                         In production the card is tokenised by the payment provider's
   *                         hosted fields (e.g. Stripe Elements) and only a token is sent.
   */
  placeOrder: ({ userId, items, address, payment, totals, pointsUsed }) =>
    request(() => {
      const order = {
        id: `BK-${Math.floor(100000 + Math.random() * 900000)}`,
        userId,
        placedAt: new Date().toISOString(),
        status: ORDER_STATUS.PROCESSING,
        items: items.map(({ bookId, title, price, quantity }) => ({ bookId, title, price, quantity })),
        subtotal: totals.subtotal,
        shipping: totals.shipping,
        pointsUsed,
        pointsDiscount: totals.pointsDiscount,
        total: totals.total,
        address,
        payment: { method: payment.method, brand: payment.brand, last4: payment.last4 },
      };
      saveAllOrders([order, ...getAllOrders()]);
      return order;
    }, 700),

  cancelOrder: (orderId, userId) =>
    request(() => {
      const orders = getAllOrders();
      const order = orders.find((o) => o.id === orderId && o.userId === userId);
      if (!order) throw new Error('Order not found');
      const { eligible, reason } = getCancellationEligibility(order);
      if (!eligible) throw new Error(reason);
      const updated = { ...order, status: ORDER_STATUS.CANCELLED, cancelledAt: new Date().toISOString() };
      saveAllOrders(orders.map((o) => (o.id === orderId ? updated : o)));
      return updated;
    }, 500),

  /** Distinct books the user has bought before (excluding cancelled orders), most recent first. */
  getPurchasedBookIds: (userId) =>
    request(() => {
      const seen = new Set();
      getAllOrders()
        .filter((o) => o.userId === userId && o.status !== ORDER_STATUS.CANCELLED)
        .sort((a, b) => new Date(b.placedAt) - new Date(a.placedAt))
        .forEach((o) => o.items.forEach((i) => seen.add(i.bookId)));
      return [...seen];
    }, 100),

  /**
   * Simple content-based recommendations: score unpurchased books by how often
   * the user bought the same category / author / brand.
   */
  getRecommendations: (userId, limit = 4) =>
    request(() => {
      const orders = getAllOrders().filter((o) => o.userId === userId && o.status !== ORDER_STATUS.CANCELLED);
      const purchasedIds = new Set(orders.flatMap((o) => o.items.map((i) => i.bookId)));
      const purchased = books.filter((b) => purchasedIds.has(b.id));
      if (!purchased.length) return { books: [], personalised: false };

      const tally = (key) =>
        purchased.reduce((acc, b) => ({ ...acc, [b[key]]: (acc[b[key]] || 0) + 1 }), {});
      const cat = tally('category');
      const author = tally('author');
      const brand = tally('brand');

      const recommended = books
        .filter((b) => !purchasedIds.has(b.id))
        .map((b) => ({
          b,
          score: (cat[b.category] || 0) * 3 + (author[b.author] || 0) * 4 + (brand[b.brand] || 0) + b.rating / 5,
        }))
        .sort((x, y) => y.score - x.score)
        .slice(0, limit)
        .map((x) => x.b);
      return { books: recommended, personalised: true };
    }),
};
