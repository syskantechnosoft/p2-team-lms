'use client';

import React, { createContext, useContext, useState, useEffect } from 'react';
import { User, AuthResponse } from '@/types';
import { api } from '@/services/api';

interface AuthContextType {
  user: User | null;
  token: string | null;
  role: string | null;
  isAdmin: boolean;
  isTrainer: boolean;
  isLearner: boolean;
  loading: boolean;
  login: (credentials: any) => Promise<void>;
  register: (data: any) => Promise<void>;
  logout: () => void;
  refreshProfile: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    const savedToken = localStorage.getItem('lms_token');
    const savedUser = localStorage.getItem('lms_user');

    if (savedToken && savedUser) {
      setToken(savedToken);
      try {
        setUser(JSON.parse(savedUser));
      } catch (e) {
        localStorage.removeItem('lms_user');
      }
    }
    setLoading(false);
  }, []);

  const login = async (credentials: any) => {
    const data: AuthResponse = await api.login(credentials);
    const loggedInUser: User = {
      id: data.id,
      username: data.username,
      email: data.email,
      fullName: data.fullName,
      roles: data.roles,
      teamId: data.teamId,
      status: 'ACTIVE',
    };

    localStorage.setItem('lms_token', data.token);
    localStorage.setItem('lms_user', JSON.stringify(loggedInUser));

    setToken(data.token);
    setUser(loggedInUser);
  };

  const register = async (userData: any) => {
    const data: AuthResponse = await api.register(userData);
    const registeredUser: User = {
      id: data.id,
      username: data.username,
      email: data.email,
      fullName: data.fullName,
      roles: data.roles,
      teamId: data.teamId,
      status: 'ACTIVE',
    };

    localStorage.setItem('lms_token', data.token);
    localStorage.setItem('lms_user', JSON.stringify(registeredUser));

    setToken(data.token);
    setUser(registeredUser);
  };

  const logout = () => {
    localStorage.removeItem('lms_token');
    localStorage.removeItem('lms_user');
    setToken(null);
    setUser(null);
  };

  const refreshProfile = async () => {
    try {
      const profile = await api.getCurrentProfile();
      setUser(profile);
      localStorage.setItem('lms_user', JSON.stringify(profile));
    } catch (e) {
      console.error('Failed to refresh profile', e);
    }
  };

  const roles = user?.roles || [];
  const isAdmin = roles.some((r) => r.includes('ADMIN'));
  const isTrainer = roles.some((r) => r.includes('TRAINER'));
  const isLearner = roles.some((r) => r.includes('LEARNER')) || (!isAdmin && !isTrainer);

  let primaryRole: string | null = null;
  if (isAdmin) primaryRole = 'ADMIN';
  else if (isTrainer) primaryRole = 'TRAINER';
  else if (isLearner && user) primaryRole = 'LEARNER';

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        role: primaryRole,
        isAdmin,
        isTrainer,
        isLearner,
        loading,
        login,
        register,
        logout,
        refreshProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
