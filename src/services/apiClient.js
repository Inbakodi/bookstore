// HTTP client for the Pageturner backend (Spring Boot, see /backend).
// In dev, Vite proxies /api to http://localhost:8081 (vite.config.js). For another host set
// VITE_API_BASE_URL, e.g. https://api.example.com/api (the backend must then allow this origin via CORS).

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

/** Fired when the server rejects our token (expired / invalid) so the UI can sign the user out. */
export const UNAUTHORIZED_EVENT = 'bk:unauthorized';

const TOKEN_KEY = 'bk_token';

// Non-sensitive persistence (cart, cached profile). NEVER put card data here.
export const storage = {
  get(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  },
  set(key, value) {
    localStorage.setItem(key, JSON.stringify(value));
  },
  remove(key) {
    localStorage.removeItem(key);
  },
};

// The JWT lives in localStorage so a refresh keeps you signed in. Trade-off: any XSS on this origin
// could read it. Acceptable for this demo; for production prefer an httpOnly cookie.
export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

// Backend errors are RFC 7807 problem+json: { detail, errors?: { field: message } }.
function messageFrom(problem, status) {
  if (problem?.errors && Object.keys(problem.errors).length) return Object.values(problem.errors).join(' ');
  if (problem?.detail) return problem.detail;
  if (status === 401) return 'Please sign in to continue.';
  if (status >= 500) return 'Something went wrong on our side. Please try again.';
  return `Request failed (${status}).`;
}

function queryString(params) {
  const qs = new URLSearchParams();
  Object.entries(params || {}).forEach(([key, value]) => {
    (Array.isArray(value) ? value : [value]).forEach((v) => {
      if (v !== undefined && v !== null && v !== '') qs.append(key, v);
    });
  });
  const s = qs.toString();
  return s ? `?${s}` : '';
}

/**
 * @param {string} path  e.g. '/books'
 * @param {{method?:string, body?:object, params?:object, auth?:boolean}} options
 *   auth=false -> never send the token (public catalogue / login / register). A stale token sent to a
 *   public endpoint would otherwise be rejected with 401.
 */
export async function api(path, { method = 'GET', body, params, auth = true } = {}) {
  const token = auth ? tokenStore.get() : null;
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(`${API_BASE_URL}${path}${queryString(params)}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError('Cannot reach the server. Please check your connection and try again.', 0);
  }

  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = null;
  }

  if (!res.ok) {
    if (res.status === 401 && token) {
      tokenStore.clear();
      storage.remove('bk_session');
      window.dispatchEvent(new Event(UNAUTHORIZED_EVENT));
    }
    throw new ApiError(messageFrom(data, res.status), res.status);
  }
  return data;
}

// One-time cleanup of data written by the old mock-backed version: mock users/orders, and basket
// lines whose ids were 'b9'-style strings (the API uses numeric book ids).
(function dropLegacyMockData() {
  storage.remove('bk_users');
  storage.remove('bk_orders');
  const cart = storage.get('bk_cart', []);
  const valid = cart.filter((i) => /^\d+$/.test(String(i.bookId)));
  if (valid.length !== cart.length) storage.set('bk_cart', valid.map((i) => ({ ...i, bookId: Number(i.bookId) })));
})();
