'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import {
  BookOpen,
  Bell,
  User,
  LogOut,
  LayoutDashboard,
  Shield,
  GraduationCap,
  Menu,
  X,
} from 'lucide-react';

export default function Navbar() {
  const { user, role, logout, isAdmin, isTrainer } = useAuth();
  const [unreadCount, setUnreadCount] = useState<number>(0);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const pathname = usePathname();
  const router = useRouter();

  useEffect(() => {
    if (user) {
      api.getUnreadNotificationCount()
        .then((res) => setUnreadCount(res.unreadCount || 0))
        .catch(() => {});
    }
  }, [user, pathname]);

  const handleLogout = () => {
    logout();
    router.push('/login');
  };

  return (
    <nav className="bg-slate-900 border-b border-slate-800 text-white sticky top-0 z-50 shadow-md">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          {/* Brand Logo */}
          <div className="flex items-center space-x-3">
            <Link href="/" className="flex items-center space-x-2 text-indigo-400 font-bold text-xl tracking-tight hover:text-indigo-300">
              <div className="bg-indigo-600 text-white p-2 rounded-lg shadow-inner">
                <BookOpen className="w-5 h-5" />
              </div>
              <span className="text-white">LMS<span className="text-indigo-400">Enterprise</span></span>
            </Link>
            <span className="text-xs bg-slate-800 text-slate-400 px-2 py-0.5 rounded border border-slate-700">
              {user?.teamId || 'team-1'}
            </span>
          </div>

          {/* Desktop Navigation Links */}
          <div className="hidden md:flex items-center space-x-6">
            <Link
              href="/courses"
              className={`text-sm font-medium transition-colors hover:text-indigo-400 ${
                pathname === '/courses' ? 'text-indigo-400' : 'text-slate-300'
              }`}
            >
              Catalogue
            </Link>

            {user && (
              <>
                <Link
                  href="/dashboard/learner"
                  className={`text-sm font-medium flex items-center space-x-1 transition-colors hover:text-indigo-400 ${
                    pathname === '/dashboard/learner' ? 'text-indigo-400' : 'text-slate-300'
                  }`}
                >
                  <GraduationCap className="w-4 h-4" />
                  <span>My Learning</span>
                </Link>

                {(isTrainer || isAdmin) && (
                  <Link
                    href="/dashboard/trainer"
                    className={`text-sm font-medium flex items-center space-x-1 transition-colors hover:text-indigo-400 ${
                      pathname === '/dashboard/trainer' ? 'text-indigo-400' : 'text-slate-300'
                    }`}
                  >
                    <LayoutDashboard className="w-4 h-4" />
                    <span>Trainer Studio</span>
                  </Link>
                )}

                {isAdmin && (
                  <Link
                    href="/dashboard/admin"
                    className={`text-sm font-medium flex items-center space-x-1 transition-colors hover:text-indigo-400 ${
                      pathname === '/dashboard/admin' ? 'text-indigo-400' : 'text-slate-300'
                    }`}
                  >
                    <Shield className="w-4 h-4" />
                    <span>Administration</span>
                  </Link>
                )}
              </>
            )}
          </div>

          {/* Right Action Buttons */}
          <div className="hidden md:flex items-center space-x-4">
            {user ? (
              <div className="flex items-center space-x-4">
                {/* Notification Bell */}
                <Link
                  href="/notifications"
                  className="relative p-2 text-slate-300 hover:text-white rounded-lg hover:bg-slate-800 transition"
                  title="Notifications"
                >
                  <Bell className="w-5 h-5" />
                  {unreadCount > 0 && (
                    <span className="absolute top-1 right-1 bg-rose-500 text-white text-[10px] font-bold px-1.5 py-0.2 rounded-full animate-pulse">
                      {unreadCount}
                    </span>
                  )}
                </Link>

                {/* Profile Badge */}
                <div className="flex items-center space-x-2 pl-2 border-l border-slate-700">
                  <div className="w-8 h-8 rounded-full bg-indigo-700 text-white flex items-center justify-center font-bold text-xs uppercase shadow">
                    {user.username.slice(0, 2)}
                  </div>
                  <div className="flex flex-col">
                    <span className="text-xs font-semibold text-slate-200">{user.fullName || user.username}</span>
                    <span className="text-[10px] text-indigo-400 uppercase font-medium">{role}</span>
                  </div>
                </div>

                {/* Logout Button */}
                <button
                  onClick={handleLogout}
                  className="text-slate-400 hover:text-rose-400 p-2 rounded-lg hover:bg-slate-800 transition"
                  title="Sign out"
                >
                  <LogOut className="w-4 h-4" />
                </button>
              </div>
            ) : (
              <div className="flex items-center space-x-3">
                <Link
                  href="/login"
                  className="text-sm font-medium text-slate-200 hover:text-white px-3 py-1.5 rounded-lg hover:bg-slate-800 transition"
                >
                  Sign in
                </Link>
                <Link
                  href="/register"
                  className="text-sm font-medium bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-1.5 rounded-lg shadow-sm transition"
                >
                  Get Started
                </Link>
              </div>
            )}
          </div>

          {/* Mobile menu button */}
          <div className="md:hidden flex items-center">
            <button
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              className="p-2 text-slate-400 hover:text-white focus:outline-none"
            >
              {mobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
            </button>
          </div>
        </div>
      </div>

      {/* Mobile Menu */}
      {mobileMenuOpen && (
        <div className="md:hidden bg-slate-900 border-b border-slate-800 px-4 pt-2 pb-4 space-y-2">
          <Link
            href="/courses"
            onClick={() => setMobileMenuOpen(false)}
            className="block text-slate-300 hover:text-white py-2"
          >
            Course Catalogue
          </Link>
          {user ? (
            <>
              <Link
                href="/dashboard/learner"
                onClick={() => setMobileMenuOpen(false)}
                className="block text-slate-300 hover:text-white py-2"
              >
                My Learning
              </Link>
              {(isTrainer || isAdmin) && (
                <Link
                  href="/dashboard/trainer"
                  onClick={() => setMobileMenuOpen(false)}
                  className="block text-slate-300 hover:text-white py-2"
                >
                  Trainer Studio
                </Link>
              )}
              {isAdmin && (
                <Link
                  href="/dashboard/admin"
                  onClick={() => setMobileMenuOpen(false)}
                  className="block text-slate-300 hover:text-white py-2"
                >
                  Admin Dashboard
                </Link>
              )}
              <Link
                href="/notifications"
                onClick={() => setMobileMenuOpen(false)}
                className="block text-slate-300 hover:text-white py-2"
              >
                Notifications ({unreadCount})
              </Link>
              <button
                onClick={() => {
                  setMobileMenuOpen(false);
                  handleLogout();
                }}
                className="w-full text-left text-rose-400 hover:text-rose-300 py-2 border-t border-slate-800"
              >
                Sign out
              </button>
            </>
          ) : (
            <>
              <Link
                href="/login"
                onClick={() => setMobileMenuOpen(false)}
                className="block text-slate-300 hover:text-white py-2"
              >
                Sign in
              </Link>
              <Link
                href="/register"
                onClick={() => setMobileMenuOpen(false)}
                className="block text-indigo-400 hover:text-indigo-300 py-2"
              >
                Register
              </Link>
            </>
          )}
        </div>
      )}
    </nav>
  );
}
