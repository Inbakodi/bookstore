import { request } from './apiClient';
import { digitsOnly, detectBrand } from '../utils/cardUtils';

/**
 * MOCK payment gateway.
 * In production, never send raw card data through your own servers/JS state beyond the
 * payment provider's hosted fields. This mock simulates tokenisation and returns only
 * non-sensitive display data (brand + last 4 digits).
 * The raw card object is not stored, logged or persisted anywhere.
 */
export const paymentService = {
  authorize: ({ method, card, amount }) =>
    request(() => {
      const number = digitsOnly(card.number);
      if (number.endsWith('0002')) throw new Error('Your card was declined. Please try a different card.'); // demo failure
      return {
        approved: true,
        amount,
        method, // 'credit' | 'debit'
        brand: detectBrand(number),
        last4: number.slice(-4),
      };
    }, 900),
};
