import { api } from './apiClient';

// The signed-in user comes from the bearer token, so the `userId` arguments the UI still passes are not sent.
export const orderService = {
  getOrders: () => api('/orders'),

  getOrder: (orderId) => api(`/orders/${encodeURIComponent(orderId)}`),

  /**
   * The server recomputes prices, shipping, points discount and stock, so totals are NOT sent.
   * @param payload.items      basket lines ({ bookId, quantity, ... }; other fields are ignored)
   * @param payload.address    a saved address ({ id, ... })
   * @param payload.pointsUsed gift points to redeem
   * @param payload.payment    Masked summary only: { method, brand, last4 } - or method 'points' when
   *                           gift points cover the whole order. Full card number / expiry / CVV must
   *                           NEVER reach this layer; the API rejects those fields with 400.
   */
  placeOrder: ({ items, address, payment, pointsUsed }) =>
    api('/orders', {
      method: 'POST',
      body: {
        items: items.map(({ bookId, quantity }) => ({ bookId: Number(bookId), quantity })),
        addressId: address.id,
        pointsToRedeem: pointsUsed || 0,
        payment: payment.method === 'points' ? {} : { method: payment.method, brand: payment.brand, last4: payment.last4 },
      },
    }),

  /** Server enforces: still Processing and within 48h. Refunds redeemed points and returns stock. */
  cancelOrder: (orderId) => api(`/orders/${encodeURIComponent(orderId)}/cancel`, { method: 'POST' }),

  /** Distinct books the user has bought before (excluding cancelled orders), most recent first. */
  getBuyAgainBooks: () => api('/me/buy-again'),

  /** @returns {Promise<{books: object[], personalised: boolean}>} */
  getRecommendations: (userId, limit = 4) => api('/me/recommendations', { params: { limit } }),
};
