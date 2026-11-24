'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { Notification } from '@/types';
import {
  Bell,
  CheckCircle2,
  Clock,
  Info,
  Check,
  AlertTriangle,
  Award,
  BookOpen,
} from 'lucide-react';

export default function NotificationsPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();

  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [loading, setLoading] = useState(true);

  const fetchNotifications = async () => {
    setLoading(true);
    try {
      const data = await api.getNotifications();
      setNotifications(data || []);
    } catch (err) {
      console.error('Failed to load notifications', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!authLoading) {
      if (!user) {
        router.push('/login');
        return;
      }
      fetchNotifications();
    }
  }, [user, authLoading]);

  const handleMarkRead = async (id: number) => {
    try {
      await api.markNotificationRead(id);
      setNotifications((prev) =>
        prev.map((n) => (n.id === id ? { ...n, read: true } : n))
      );
    } catch (err) {
      console.error('Failed to mark read', err);
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await api.markAllNotificationsRead();
      setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
    } catch (err) {
      console.error('Failed to mark all read', err);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  const unreadCount = notifications.filter((n) => !n.read).length;

  const getIconForType = (type: string) => {
    switch (type) {
      case 'ENROLMENT':
        return <BookOpen className="w-5 h-5 text-indigo-400" />;
      case 'ASSESSMENT':
        return <Award className="w-5 h-5 text-amber-400" />;
      case 'SUCCESS':
        return <CheckCircle2 className="w-5 h-5 text-emerald-400" />;
      case 'WARNING':
        return <AlertTriangle className="w-5 h-5 text-red-400" />;
      default:
        return <Info className="w-5 h-5 text-blue-400" />;
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-4xl mx-auto space-y-8">
        {/* Header */}
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-800 pb-6">
          <div className="space-y-1">
            <h1 className="text-2xl sm:text-3xl font-extrabold text-white tracking-tight flex items-center space-x-3" data-testid="notifications-title">
              <Bell className="w-7 h-7 text-indigo-400" />
              <span>Notification Center</span>
            </h1>
            <p className="text-slate-400 text-xs">
              Stay updated on course milestones, assessment results, and team announcements.
            </p>
          </div>

          {unreadCount > 0 && (
            <button
              onClick={handleMarkAllRead}
              data-testid="mark-all-read-btn"
              className="inline-flex items-center space-x-2 px-4 py-2 bg-slate-800 hover:bg-slate-700 text-indigo-300 rounded-xl text-xs font-semibold border border-slate-700 transition-colors"
            >
              <Check className="w-4 h-4" />
              <span>Mark all as read ({unreadCount})</span>
            </button>
          )}
        </div>

        {/* Notifications List */}
        {notifications.length > 0 ? (
          <div className="space-y-3" data-testid="notifications-list">
            {notifications.map((n) => (
              <div
                key={n.id}
                data-testid={`notification-item-${n.id}`}
                className={`p-5 rounded-2xl border transition-all flex items-start justify-between gap-4 ${
                  n.read
                    ? 'bg-slate-900/40 border-slate-800/80 text-slate-400'
                    : 'bg-slate-900 border-indigo-900/40 shadow-lg text-slate-200'
                }`}
              >
                <div className="flex items-start space-x-4">
                  <div className="p-2.5 bg-slate-800 rounded-xl flex-shrink-0 mt-0.5">
                    {getIconForType(n.type)}
                  </div>
                  <div className="space-y-1">
                    <div className="flex items-center space-x-2">
                      <h3 className={`text-sm font-semibold ${n.read ? 'text-slate-300' : 'text-white'}`}>
                        {n.title}
                      </h3>
                      {!n.read && (
                        <span className="w-2 h-2 rounded-full bg-indigo-500"></span>
                      )}
                    </div>
                    <p className="text-xs text-slate-400 leading-relaxed">{n.message}</p>
                    <div className="flex items-center space-x-1.5 text-[10px] text-slate-500 pt-1">
                      <Clock className="w-3 h-3" />
                      <span>{n.createdAt ? new Date(n.createdAt).toLocaleString() : 'Just now'}</span>
                    </div>
                  </div>
                </div>

                {!n.read && (
                  <button
                    onClick={() => handleMarkRead(n.id)}
                    data-testid={`mark-read-btn-${n.id}`}
                    className="text-xs text-indigo-400 hover:text-indigo-300 p-1 flex-shrink-0 font-medium"
                    title="Mark as read"
                  >
                    Mark read
                  </button>
                )}
              </div>
            ))}
          </div>
        ) : (
          <div className="text-center py-20 bg-slate-900/50 rounded-2xl border border-slate-800" data-testid="no-notifications">
            <Bell className="w-12 h-12 text-slate-600 mx-auto mb-3" />
            <h3 className="text-base font-semibold text-white">No notifications</h3>
            <p className="text-xs text-slate-400 mt-1">You're all caught up with your cohort activity.</p>
          </div>
        )}
      </div>
    </div>
  );
}
