'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { AdminDashboardSummary, User, Review } from '@/types';
import {
  Shield,
  Users,
  BookOpen,
  Award,
  Star,
  CheckCircle,
  XCircle,
  Activity,
  Layers,
  Building,
  RefreshCw,
  ExternalLink,
} from 'lucide-react';

export default function AdminDashboardPage() {
  const router = useRouter();
  const { user, isAdmin, loading: authLoading } = useAuth();

  const [teamFilter, setTeamFilter] = useState('team-1');
  const [summary, setSummary] = useState<AdminDashboardSummary | null>(null);
  const [usersList, setUsersList] = useState<User[]>([]);
  const [pendingReviews, setPendingReviews] = useState<Review[]>([]);
  const [activeTab, setActiveTab] = useState<'metrics' | 'users' | 'reviews'>('metrics');
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<string | null>(null);

  const loadData = async () => {
    setLoading(true);
    try {
      const [sum, usr, rev] = await Promise.all([
        api.getAdminDashboardSummary(teamFilter).catch(() => null),
        api.getAllUsers(teamFilter).catch(() => []),
        api.getPendingReviews().catch(() => []),
      ]);
      setSummary(sum);
      setUsersList(usr || []);
      setPendingReviews(rev || []);
    } catch (err) {
      console.error('Failed to load admin data', err);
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
      if (!isAdmin) {
        router.push('/dashboard/learner');
        return;
      }
      loadData();
    }
  }, [user, isAdmin, authLoading, teamFilter]);

  const handleModerateReview = async (reviewId: number, status: 'APPROVED' | 'REJECTED') => {
    try {
      await api.moderateReview(reviewId, status);
      setMessage(`Review #${reviewId} has been marked as ${status}.`);
      setPendingReviews((prev) => prev.filter((r) => r.id !== reviewId));
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  const handleToggleUserStatus = async (userId: number, currentStatus: string) => {
    const nextStatus = currentStatus === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    try {
      await api.changeStatus(userId, nextStatus);
      setMessage(`User #${userId} status changed to ${nextStatus}.`);
      loadData();
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  const handleAssignRole = async (userId: number, role: string) => {
    try {
      await api.assignRole(userId, role);
      setMessage(`Role ${role} assigned to User #${userId}.`);
      loadData();
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-8">
        {/* Admin Header */}
        <div className="bg-gradient-to-r from-slate-900 via-indigo-950/40 to-slate-900 border border-slate-800 rounded-3xl p-8 sm:p-10 shadow-2xl flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="flex items-center space-x-2 text-indigo-400 text-xs font-semibold uppercase tracking-wider">
              <Shield className="w-4 h-4" />
              <span>Enterprise Admin Command Center</span>
            </div>
            <h1 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight" data-testid="admin-panel-title">
              System Administration
            </h1>
            <p className="text-slate-400 text-sm">
              Manage cohort team boundaries, audit RBAC policies, oversee platform metrics and moderate reviews.
            </p>
          </div>

          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
            <div className="flex items-center space-x-2 bg-slate-900 border border-slate-800 rounded-xl px-3 py-2">
              <Building className="w-4 h-4 text-indigo-400" />
              <span className="text-xs text-slate-400">Cohort Team:</span>
              <select
                value={teamFilter}
                onChange={(e) => setTeamFilter(e.target.value)}
                data-testid="admin-team-selector"
                className="bg-transparent text-white text-xs font-semibold focus:outline-none"
              >
                <option value="team-1">team-1</option>
                <option value="team-2">team-2</option>
                <option value="team-3">team-3</option>
                <option value="team-4">team-4</option>
              </select>
            </div>

            <button
              onClick={loadData}
              data-testid="admin-refresh-btn"
              className="p-2.5 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl border border-slate-700 transition-colors flex items-center justify-center"
              title="Refresh Analytics"
            >
              <RefreshCw className="w-4 h-4" />
            </button>
          </div>
        </div>

        {message && (
          <div className="p-4 rounded-xl bg-slate-900 border border-slate-700 text-xs text-slate-200">
            {message}
          </div>
        )}

        {/* Navigation Tabs */}
        <div className="flex border-b border-slate-800 space-x-8">
          <button
            onClick={() => setActiveTab('metrics')}
            data-testid="tab-metrics"
            className={`pb-4 text-sm font-semibold transition-all border-b-2 cursor-pointer ${
              activeTab === 'metrics'
                ? 'border-indigo-500 text-indigo-400'
                : 'border-transparent text-slate-400 hover:text-white'
            }`}
          >
            System Metrics & Health
          </button>
          <button
            onClick={() => setActiveTab('users')}
            data-testid="tab-users"
            className={`pb-4 text-sm font-semibold transition-all border-b-2 cursor-pointer ${
              activeTab === 'users'
                ? 'border-indigo-500 text-indigo-400'
                : 'border-transparent text-slate-400 hover:text-white'
            }`}
          >
            User Management ({usersList.length})
          </button>
          <button
            onClick={() => setActiveTab('reviews')}
            data-testid="tab-reviews"
            className={`pb-4 text-sm font-semibold transition-all border-b-2 cursor-pointer flex items-center space-x-2 ${
              activeTab === 'reviews'
                ? 'border-indigo-500 text-indigo-400'
                : 'border-transparent text-slate-400 hover:text-white'
            }`}
          >
            <span>Review Moderation</span>
            {pendingReviews.length > 0 && (
              <span className="px-2 py-0.5 rounded-full text-[10px] bg-amber-500/20 text-amber-300 border border-amber-500/30">
                {pendingReviews.length}
              </span>
            )}
          </button>
        </div>

        {/* Tab 1: Metrics */}
        {activeTab === 'metrics' && summary && (
          <div className="space-y-8" data-testid="admin-metrics-view">
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
              <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
                <div className="flex items-center justify-between text-slate-400">
                  <span className="text-xs font-semibold uppercase">Total Users</span>
                  <Users className="w-5 h-5 text-indigo-400" />
                </div>
                <div className="text-3xl font-extrabold text-white">{summary.totalUsers}</div>
                <p className="text-xs text-slate-500">Registered in {summary.teamId}</p>
              </div>

              <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
                <div className="flex items-center justify-between text-slate-400">
                  <span className="text-xs font-semibold uppercase">Courses Breakdown</span>
                  <BookOpen className="w-5 h-5 text-emerald-400" />
                </div>
                <div className="text-3xl font-extrabold text-white">{summary.totalCourses}</div>
                <p className="text-xs text-slate-500">
                  {summary.publishedCourses} Published • {summary.draftCourses} Drafts
                </p>
              </div>

              <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
                <div className="flex items-center justify-between text-slate-400">
                  <span className="text-xs font-semibold uppercase">Total Enrolments</span>
                  <Award className="w-5 h-5 text-purple-400" />
                </div>
                <div className="text-3xl font-extrabold text-white">{summary.totalEnrolments}</div>
                <p className="text-xs text-slate-500">
                  {summary.activeEnrolments} Active • {summary.completedEnrolments} Completed
                </p>
              </div>

              <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
                <div className="flex items-center justify-between text-slate-400">
                  <span className="text-xs font-semibold uppercase">Average Rating</span>
                  <Star className="w-5 h-5 text-amber-400" />
                </div>
                <div className="text-3xl font-extrabold text-white">
                  {summary.overallAverageRating ? summary.overallAverageRating.toFixed(1) : '5.0'}
                </div>
                <p className="text-xs text-slate-500">
                  Across {summary.totalReviews} total reviews ({summary.pendingReviews} pending)
                </p>
              </div>
            </div>

            {/* Infrastructure & Actuator Links */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
              <h3 className="text-base font-bold text-white flex items-center space-x-2">
                <Activity className="w-5 h-5 text-indigo-400" />
                <span>Enterprise Observability & Actuator Health</span>
              </h3>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <a
                  href="http://localhost:8080/actuator/health"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-4 bg-slate-800/60 hover:bg-slate-800 rounded-xl border border-slate-700/60 flex items-center justify-between transition-colors"
                >
                  <div>
                    <div className="font-semibold text-white text-sm">Spring Boot Actuator Health</div>
                    <span className="text-xs text-emerald-400">Liveness & Readiness Probes</span>
                  </div>
                  <ExternalLink className="w-4 h-4 text-slate-400" />
                </a>

                <a
                  href="http://localhost:8080/actuator/prometheus"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-4 bg-slate-800/60 hover:bg-slate-800 rounded-xl border border-slate-700/60 flex items-center justify-between transition-colors"
                >
                  <div>
                    <div className="font-semibold text-white text-sm">Prometheus Metrics Engine</div>
                    <span className="text-xs text-purple-400">JVM & HTTP Metrics Scraping</span>
                  </div>
                  <ExternalLink className="w-4 h-4 text-slate-400" />
                </a>

                <a
                  href="http://localhost:8080/swagger-ui.html"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-4 bg-slate-800/60 hover:bg-slate-800 rounded-xl border border-slate-700/60 flex items-center justify-between transition-colors"
                >
                  <div>
                    <div className="font-semibold text-white text-sm">OpenAPI 3.0 Swagger UI</div>
                    <span className="text-xs text-indigo-400">Interactive REST API Docs</span>
                  </div>
                  <ExternalLink className="w-4 h-4 text-slate-400" />
                </a>
              </div>
            </div>
          </div>
        )}

        {/* Tab 2: Users Management */}
        {activeTab === 'users' && (
          <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-xl" data-testid="admin-users-table">
            <div className="p-6 border-b border-slate-800 flex items-center justify-between">
              <h2 className="text-lg font-bold text-white flex items-center space-x-2">
                <Users className="w-5 h-5 text-indigo-400" />
                <span>All Registered Users for {teamFilter}</span>
              </h2>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs text-slate-300">
                <thead className="bg-slate-800/60 uppercase font-semibold text-slate-400 text-[11px] tracking-wider">
                  <tr>
                    <th className="px-6 py-4">User</th>
                    <th className="px-6 py-4">Roles</th>
                    <th className="px-6 py-4">Status</th>
                    <th className="px-6 py-4 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {usersList.map((u) => (
                    <tr key={u.id} className="hover:bg-slate-800/30 transition-colors">
                      <td className="px-6 py-4">
                        <div className="font-semibold text-white">{u.fullName}</div>
                        <span className="text-slate-500 text-[11px]">@{u.username} • {u.email}</span>
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex flex-wrap gap-1">
                          {u.roles?.map((r) => (
                            <span key={r} className="px-2 py-0.5 rounded text-[10px] bg-slate-800 text-indigo-300 border border-indigo-800/40 font-mono">
                              {r}
                            </span>
                          ))}
                        </div>
                      </td>
                      <td className="px-6 py-4">
                        <span
                          className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                            u.status === 'ACTIVE'
                              ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                              : 'bg-red-500/20 text-red-300 border border-red-500/30'
                          }`}
                        >
                          {u.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-right space-x-2">
                        <button
                          onClick={() => handleToggleUserStatus(u.id, u.status)}
                          className="px-2.5 py-1 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-lg text-xs border border-slate-700"
                        >
                          {u.status === 'ACTIVE' ? 'Suspend' : 'Activate'}
                        </button>
                        <button
                          onClick={() => handleAssignRole(u.id, 'ROLE_TRAINER')}
                          className="px-2.5 py-1 bg-indigo-600/30 hover:bg-indigo-600 text-indigo-300 hover:text-white rounded-lg text-xs"
                        >
                          + Trainer
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Tab 3: Review Moderation */}
        {activeTab === 'reviews' && (
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-6 shadow-xl" data-testid="admin-reviews-table">
            <h2 className="text-lg font-bold text-white flex items-center space-x-2">
              <Star className="w-5 h-5 text-amber-400 fill-amber-400" />
              <span>Pending Reviews Moderation Queue</span>
            </h2>

            {pendingReviews.length > 0 ? (
              <div className="divide-y divide-slate-800">
                {pendingReviews.map((rev) => (
                  <div key={rev.id} className="py-4 flex flex-col md:flex-row md:items-center justify-between gap-4">
                    <div className="space-y-1">
                      <div className="flex items-center space-x-3 text-xs">
                        <span className="font-semibold text-white">{rev.learnerName || `Learner #${rev.learnerId}`}</span>
                        <div className="flex items-center text-amber-400">
                          {Array.from({ length: rev.rating }).map((_, i) => (
                            <Star key={i} className="w-3.5 h-3.5 fill-amber-400" />
                          ))}
                        </div>
                        <span className="text-slate-500">Course #{rev.courseId}</span>
                      </div>
                      <p className="text-sm text-slate-300 italic">"{rev.comment}"</p>
                    </div>

                    <div className="flex items-center space-x-2">
                      <button
                        onClick={() => handleModerateReview(rev.id, 'APPROVED')}
                        className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-xs font-semibold shadow"
                      >
                        <CheckCircle className="w-3.5 h-3.5" />
                        <span>Approve</span>
                      </button>
                      <button
                        onClick={() => handleModerateReview(rev.id, 'REJECTED')}
                        className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-red-600/30 hover:bg-red-600 text-red-200 hover:text-white rounded-lg text-xs font-semibold border border-red-500/30"
                      >
                        <XCircle className="w-3.5 h-3.5" />
                        <span>Reject</span>
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-xs text-slate-500 py-6 text-center">
                No reviews currently awaiting moderation. All caught up!
              </p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
