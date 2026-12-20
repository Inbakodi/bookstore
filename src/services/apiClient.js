// Thin wrapper that simulates network latency.
// When a real backend exists, replace the body of `request` with fetch()/axios calls
// (using VITE_API_BASE_URL) and keep the service function signatures unchanged,
// so no UI component needs to change.

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

export const request = (handler, delay = 250) =>
  new Promise((resolve, reject) => {
    setTimeout(() => {
      try {
        resolve(handler());
      } catch (err) {
        reject(err);
      }
    }, delay);
  });

// Non-sensitive mock persistence (users, orders). NEVER put card data here.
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
