import { digitsOnly, detectBrand } from '../utils/cardUtils';

const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

/**
 * MOCK payment gateway (the only mock left in the app).
 * In production, never send raw card data through your own servers/JS state beyond the
 * payment provider's hosted fields. This mock simulates tokenisation and returns only
 * non-sensitive display data (brand + last 4 digits). The backend never receives the card
 * number, expiry or CVV: it accepts only { method, brand, last4 } and rejects anything else.
 * The raw card object is not stored, logged or persisted anywhere.
 */
export const paymentService = {
  authorize: async ({ method, card, amount }) => {
    await wait(900); // simulated gateway latency
    const number = digitsOnly(card.number);
    if (number.endsWith('0002')) throw new Error('Your card was declined. Please try a different card.'); // demo failure
    return {
      approved: true,
      amount,
      method, // 'credit' | 'debit'
      brand: detectBrand(number),
      last4: number.slice(-4),
    };
  },
};
