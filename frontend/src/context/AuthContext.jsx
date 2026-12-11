import React, { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { getMe, logout as logoutRequest } from '../services/api.js';

const AuthContext = createContext(null);
const DEMO_MODE = import.meta.env.VITE_DEMO_MODE === 'true';
const DEMO_USER_KEY = 'academic-erp-demo-user';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [authError, setAuthError] = useState('');

  const refresh = async () => {
    if (DEMO_MODE) {
      try {
        const saved = localStorage.getItem(DEMO_USER_KEY);
        setUser(saved ? JSON.parse(saved) : null);
      } catch {
        localStorage.removeItem(DEMO_USER_KEY);
        setUser(null);
      }
      setLoading(false);
      return;
    }
    try { const current = await getMe(); setUser(current); setAuthError(''); }
    catch (error) { setUser(null); if (error.message.includes('Cannot reach')) setAuthError(error.message); }
    finally { setLoading(false); }
  };

  useEffect(() => { refresh(); }, []);

  const previewSignIn = role => {
    const isAdmin = role === 'ADMIN';
    const demoUser = isAdmin
      ? { name: 'Alex Morgan', email: 'alex.morgan@demo.edu', role: 'ROLE_ADMIN' }
      : { name: 'Taylor Jordan', email: 'taylor.jordan@demo.edu', role: 'ROLE_USER' };
    localStorage.setItem(DEMO_USER_KEY, JSON.stringify(demoUser));
    setUser(demoUser);
    setAuthError('');
    window.location.assign('/offers');
  };

  const signOut = async () => {
    if (DEMO_MODE) {
      localStorage.removeItem(DEMO_USER_KEY);
      setUser(null);
      window.location.assign('/login');
      return;
    }
    try { await logoutRequest(); } finally { setUser(null); window.location.assign('/login'); }
  };

  const value = useMemo(() => ({
    user, loading, authError, refresh, signOut, previewSignIn,
    isAdmin: user?.role === 'ROLE_ADMIN', demoMode: DEMO_MODE
  }), [user, loading, authError]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider');
  return context;
}
