import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { authService } from '../services';
import { UNAUTHORIZED_EVENT } from '../services/apiClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => authService.getSession());

  // The cached profile may be stale (points/addresses) or the token may have expired: re-sync on load.
  // An expired token makes the API client fire UNAUTHORIZED_EVENT, handled below.
  useEffect(() => {
    if (authService.getSession()) {
      authService.refresh().then(setUser).catch(() => {});
    }
  }, []);

  useEffect(() => {
    const onUnauthorized = () => setUser(null);
    window.addEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
  }, []);

  const login = useCallback(async (credentials) => {
    const u = await authService.login(credentials);
    setUser(u);
    return u;
  }, []);

  const register = useCallback(async (details) => {
    const u = await authService.register(details);
    setUser(u);
    return u;
  }, []);

  const logout = useCallback(() => {
    authService.logout();
    setUser(null);
  }, []);

  /** Re-read the profile from the server (gift points change after orders and cancellations). */
  const refreshUser = useCallback(async () => {
    const fresh = await authService.refresh();
    setUser(fresh);
    return fresh;
  }, []);

  /** Saves a delivery address on the server; resolves with the saved address (server-assigned id). */
  const addAddress = useCallback(async (address) => {
    const saved = await authService.addAddress(address);
    setUser((u) => ({ ...u, addresses: [...u.addresses, saved] }));
    return saved;
  }, []);

  const value = useMemo(
    () => ({ user, isAuthenticated: !!user, login, register, logout, refreshUser, addAddress }),
    [user, login, register, logout, refreshUser, addAddress],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};
