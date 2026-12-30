import React, { createContext, useContext, useState } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('ep_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('ep_token'));

  const persistSession = (data) => {
    localStorage.setItem('ep_token', data.token);
    localStorage.setItem('ep_user', JSON.stringify(data.user));
    setToken(data.token);
    setUser(data.user);
    return data.user;
  };

  const login = async (email, password) => {
    const { data } = await api.post('/auth/login', { email, password });
    return persistSession(data);
  };

  const register = async (payload) => {
    const { data } = await api.post('/auth/register', payload);
    return persistSession(data);
  };

  const logout = () => {
    localStorage.removeItem('ep_token');
    localStorage.removeItem('ep_user');
    setToken(null);
    setUser(null);
  };

  const isOrganizer = user?.role === 'ORGANIZER' || user?.role === 'ADMIN';
  const isStaff = user?.role === 'STAFF' || isOrganizer;

  return (
    <AuthContext.Provider value={{ user, token, login, register, logout, isOrganizer, isStaff }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
