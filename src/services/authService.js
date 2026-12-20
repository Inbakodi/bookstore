import { api, storage, tokenStore } from './apiClient';

const SESSION_KEY = 'bk_session'; // cached, non-sensitive profile so the UI can render before /me returns

const startSession = ({ token, user }) => {
  tokenStore.set(token);
  storage.set(SESSION_KEY, user);
  return user;
};

export const authService = {
  /** Cached profile, or null when there is no token. */
  getSession: () => (tokenStore.get() ? storage.get(SESSION_KEY, null) : null),

  login: async ({ email, password }) =>
    startSession(await api('/auth/login', { method: 'POST', auth: false, body: { email: email.trim(), password } })),

  register: async ({ name, email, password }) =>
    startSession(
      await api('/auth/register', { method: 'POST', auth: false, body: { name: name.trim(), email: email.trim(), password } }),
    ),

  // JWTs are stateless: signing out means discarding the token (the server cannot revoke it early).
  logout: () => {
    tokenStore.clear();
    storage.remove(SESSION_KEY);
  },

  /** Re-fetch the profile (name, gift points, addresses). The server is the source of truth. */
  refresh: async () => {
    const user = await api('/me');
    storage.set(SESSION_KEY, user);
    return user;
  },

  /** @param address  AddressSelector form values; any client-made `id` is dropped, the server assigns it. */
  addAddress: ({ id, ...address }) => api('/me/addresses', { method: 'POST', body: address }),
};
