// Client-side card helpers. Card data is only used for validation / display formatting
// and is never persisted (no localStorage, no logging).

export const digitsOnly = (v) => v.replace(/\D/g, '');

export function detectBrand(number) {
  const n = digitsOnly(number);
  if (/^4/.test(n)) return 'Visa';
  if (/^(5[1-5]|2[2-7])/.test(n)) return 'Mastercard';
  if (/^3[47]/.test(n)) return 'Amex';
  if (/^6(011|5)/.test(n)) return 'Discover';
  return 'Card';
}

export function formatCardNumber(value) {
  return digitsOnly(value)
    .slice(0, 19)
    .replace(/(.{4})/g, '$1 ')
    .trim();
}

export function formatExpiry(value) {
  const d = digitsOnly(value).slice(0, 4);
  return d.length > 2 ? `${d.slice(0, 2)}/${d.slice(2)}` : d;
}

export function luhnValid(number) {
  const n = digitsOnly(number);
  if (n.length < 13) return false;
  let sum = 0;
  let alt = false;
  for (let i = n.length - 1; i >= 0; i--) {
    let d = Number(n[i]);
    if (alt) {
      d *= 2;
      if (d > 9) d -= 9;
    }
    sum += d;
    alt = !alt;
  }
  return sum % 10 === 0;
}

export function expiryValid(value) {
  const m = /^(\d{2})\/(\d{2})$/.exec(value);
  if (!m) return false;
  const month = Number(m[1]);
  const year = 2000 + Number(m[2]);
  if (month < 1 || month > 12) return false;
  const endOfMonth = new Date(year, month, 0, 23, 59, 59);
  return endOfMonth >= new Date();
}

export function validateCard({ number, name, expiry, cvv }, brand) {
  const errors = {};
  if (!luhnValid(number)) errors.number = 'Enter a valid card number.';
  if (!name.trim()) errors.name = 'Enter the name on the card.';
  if (!expiryValid(expiry)) errors.expiry = 'Enter a valid, unexpired date (MM/YY).';
  const cvvLen = brand === 'Amex' ? 4 : 3;
  if (digitsOnly(cvv).length !== cvvLen) errors.cvv = `CVV must be ${cvvLen} digits.`;
  return errors;
}
