'use client';

import {
  createContext,
  useContext,
  useState,
  useEffect,
  type ReactNode,
} from 'react';
import type { User, UserRole } from '../lib/types';

interface UserContextType {
  currentUser: User | null;
  setRole: (role: UserRole) => void;
  loginUser: (email: string, password: string) => Promise<void>;
  signupUser: (email: string, password: string, role: string) => Promise<void>;
  logout: () => void;
  error: string | null;
  loading: boolean;
}

const UserContext = createContext<UserContextType | null>(null);

export function UserProvider({ children }: { children: ReactNode }) {
  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  // Restore session from localStorage on mount
  useEffect(() => {
    const stored = localStorage.getItem('user');
    if (stored) {
      try {
        setCurrentUser(JSON.parse(stored));
      } catch {
        localStorage.removeItem('user');
        localStorage.removeItem('token');
      }
    }
  }, []);

  const loginUser = async (email: string, password: string) => {
    setError(null);
    setLoading(true);
    try {
      const { login } = await import('../lib/api');
      const data = await login(email, password);
      const role: UserRole = data.role.toLowerCase() === 'admin' ? 'admin' : 'employee';
      const user: User = {
        id: data.email,
        name: data.email.split('@')[0],
        email: data.email,
        role,
        token: data.token,
      };
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(user));
      setCurrentUser(user);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Login failed';
      setError(msg);
      throw err;
    } finally {
      setLoading(false);
    }
  };

  const signupUser = async (email: string, password: string, role: string) => {
    setError(null);
    setLoading(true);
    try {
      const { signup } = await import('../lib/api');
      await signup(email, password, role);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Signup failed';
      setError(msg);
      throw err;
    } finally {
      setLoading(false);
    }
  };

  const setRole = (role: UserRole) => {
    if (currentUser) {
      const updated = { ...currentUser, role };
      setCurrentUser(updated);
      localStorage.setItem('user', JSON.stringify(updated));
    }
  };

  const logout = () => {
    setCurrentUser(null);
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  };

  return (
    <UserContext.Provider value={{ currentUser, setRole, loginUser, signupUser, logout, error, loading }}>
      {children}
    </UserContext.Provider>
  );
}

export function useUser(): UserContextType {
  const ctx = useContext(UserContext);
  if (!ctx) throw new Error('useUser must be used inside <UserProvider>');
  return ctx;
}

/** Returns true if there is an authenticated user. */
export function useIsAuthenticated(): boolean {
  const ctx = useContext(UserContext);
  return !!ctx?.currentUser;
}
