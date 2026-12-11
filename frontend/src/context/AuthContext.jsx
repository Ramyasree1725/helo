import React, { createContext, useContext, useState } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('mineops_user');
    return raw ? JSON.parse(raw) : null;
  });

  const login = async (email, password) => {
    const { data } = await api.post('/auth/login', { email, password });
    const payload = data.data;
    localStorage.setItem('mineops_token', payload.accessToken);
    localStorage.setItem('mineops_user', JSON.stringify(payload.user));
    setUser(payload.user);
    return payload.user;
  };

  const logout = () => {
    localStorage.removeItem('mineops_token');
    localStorage.removeItem('mineops_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
