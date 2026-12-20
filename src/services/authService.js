import { demoUser } from '../data/mockData';
import { request, storage } from './apiClient';

const USERS_KEY = 'bk_users';
const SESSION_KEY = 'bk_session';

const getUsers = () => storage.get(USERS_KEY, [demoUser]);
const sanitize = ({ password, ...user }) => user; // never hand the password back to the UI

export const authService = {
  getSession: () => storage.get(SESSION_KEY, null),

  login: ({ email, password }) =>
    request(() => {
      const user = getUsers().find((u) => u.email.toLowerCase() === email.trim().toLowerCase());
      if (!user || user.password !== password) throw new Error('Invalid email or password.');
      const safe = sanitize(user);
      storage.set(SESSION_KEY, safe);
      return safe;
    }),

  register: ({ name, email, password }) =>
    request(() => {
      const users = getUsers();
      if (users.some((u) => u.email.toLowerCase() === email.trim().toLowerCase())) {
        throw new Error('An account with this email already exists.');
      }
      const user = {
        id: `u${Date.now()}`,
        name: name.trim(),
        email: email.trim(),
        password,
        giftPoints: 200, // welcome bonus
        addresses: [],
      };
      storage.set(USERS_KEY, [...users, user]);
      const safe = sanitize(user);
      storage.set(SESSION_KEY, safe);
      return safe;
    }),

  logout: () => storage.remove(SESSION_KEY),

  /** Persist a modified (non-sensitive) user profile, e.g. updated gift points or addresses. */
  updateUser: (user) =>
    request(() => {
      const users = getUsers().map((u) => (u.id === user.id ? { ...u, ...user } : u));
      storage.set(USERS_KEY, users);
      storage.set(SESSION_KEY, user);
      return user;
    }, 100),
};
