'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { Enrolment } from '@/types';
import ProgressBar from '@/components/ProgressBar';
import {
  GraduationCap,
  BookOpen,
  CheckCircle,
  Clock,
  Star,
  Award,
  ArrowRight,
  Sparkles,
  MessageSquare,
  AlertCircle,
  X,
} from 'lucide-react';

export default function LearnerDashboardPage() {
  const router = useRouter();
  const { user, loading: authLoading } = useAuth();

  const [enrolments, setEnrolments] = useState<Enrolment[]>([]);
  const [loading, setLoading] = useState(true);
  const [reviewModalEnrolment, setReviewModalEnrolment] = useState<Enrolment | null>(null);
  const [reviewRating, setReviewRating] = useState(5);
  const [reviewComment, setReviewComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const [reviewFeedback, setReviewFeedback] = useState<string | null>(null);

  const fetchEnrolments = async () => {
    setLoading(true);
    try {
      const data = await api.getMyEnrolments();
      setEnrolments(data || []);
    } catch (err) {
      console.error('Failed to load enrolments', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!authLoading && !user) {
      router.push('/login');
      return;
    }
    if (user) {
      fetchEnrolments();
    }
  }, [user, authLoading]);

  const handleReviewSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!reviewModalEnrolment) return;

    setSubmittingReview(true);
    setReviewFeedback(null);
    try {
      await api.createReview(reviewModalEnrolment.id, {
        rating: reviewRating,
        comment: reviewComment,
      });
      setReviewFeedback('Review submitted successfully! It will appear once approved by an admin.');
      setTimeout(() => {
        setReviewModalEnrolment(null);
        setReviewComment('');
        setReviewFeedback(null);
      }, 2000);
    } catch (err: any) {
      setReviewFeedback(err.message || 'Failed to submit review.');
    } finally {
      setSubmittingReview(false);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  const completedCount = enrolments.filter((e) => e.status === 'COMPLETED').length;
  const activeCount = enrolments.filter((e) => e.status === 'ACTIVE').length;
  const averageProgress =
    enrolments.length > 0
      ? Math.round(enrolments.reduce((acc, curr) => acc + (curr.progressPercent || 0), 0) / enrolments.length)
      : 0;

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-8">
        {/* Header Greeting */}
        <div className="bg-gradient-to-r from-slate-900 via-indigo-950/40 to-slate-900 border border-slate-800 rounded-3xl p-8 sm:p-10 shadow-2xl flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="flex items-center space-x-2 text-indigo-400 text-xs font-semibold uppercase tracking-wider">
              <GraduationCap className="w-4 h-4" />
              <span>Learner Headquarters</span>
            </div>
            <h1 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight" data-testid="learner-greeting">
              Welcome back, {user?.fullName || user?.username}!
            </h1>
            <p className="text-slate-400 text-sm">
              Cohort Team: <span className="text-indigo-300 font-semibold">{user?.teamId}</span> • Track your learning journey, module completions, and quiz performance.
            </p>
          </div>

          <div>
            <Link
              href="/courses"
              className="inline-flex items-center space-x-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white font-medium rounded-xl shadow-lg shadow-indigo-600/30 transition-all text-sm"
            >
              <Sparkles className="w-4 h-4" />
              <span>Explore New Courses</span>
            </Link>
          </div>
        </div>

        {/* Metrics Row */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
            <div className="flex items-center justify-between text-slate-400">
              <span className="text-xs font-semibold uppercase">Enrolled Syllabi</span>
              <BookOpen className="w-5 h-5 text-indigo-400" />
            </div>
            <div className="text-3xl font-extrabold text-white">{enrolments.length}</div>
            <p className="text-xs text-slate-500">Total registered curricula</p>
          </div>

          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
            <div className="flex items-center justify-between text-slate-400">
              <span className="text-xs font-semibold uppercase">Active Courses</span>
              <Clock className="w-5 h-5 text-amber-400" />
            </div>
            <div className="text-3xl font-extrabold text-white">{activeCount}</div>
            <p className="text-xs text-slate-500">Currently in progress</p>
          </div>

          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
            <div className="flex items-center justify-between text-slate-400">
              <span className="text-xs font-semibold uppercase">Completed Courses</span>
              <CheckCircle className="w-5 h-5 text-emerald-400" />
            </div>
            <div className="text-3xl font-extrabold text-white">{completedCount}</div>
            <p className="text-xs text-slate-500">Certifications earned</p>
          </div>

          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
            <div className="flex items-center justify-between text-slate-400">
              <span className="text-xs font-semibold uppercase">Average Progress</span>
              <Award className="w-5 h-5 text-purple-400" />
            </div>
            <div className="text-3xl font-extrabold text-white">{averageProgress}%</div>
            <p className="text-xs text-slate-500">Across all registered tracks</p>
          </div>
        </div>

        {/* Enrolled Courses Grid */}
        <div className="space-y-6">
          <div className="flex items-center justify-between">
            <h2 className="text-xl font-bold text-white flex items-center space-x-2">
              <BookOpen className="w-5 h-5 text-indigo-400" />
              <span>My Enrolled Curricula</span>
            </h2>
            <span className="text-xs text-slate-500">{enrolments.length} Enrolments</span>
          </div>

          {enrolments.length > 0 ? (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6" data-testid="my-enrolments-grid">
              {enrolments.map((enrol) => (
                <div
                  key={enrol.id}
                  className="bg-slate-900 border border-slate-800 rounded-2xl p-6 flex flex-col justify-between space-y-6 shadow-md hover:border-slate-700 transition-all"
                  data-testid={`enrolment-card-${enrol.id}`}
                >
                  <div className="space-y-4">
                    <div className="flex items-center justify-between">
                      <span
                        className={`text-[10px] font-bold px-2.5 py-0.5 rounded-full uppercase ${
                          enrol.status === 'COMPLETED'
                            ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                            : 'bg-indigo-500/20 text-indigo-300 border border-indigo-500/30'
                        }`}
                      >
                        {enrol.status}
                      </span>
                      <span className="text-[10px] text-slate-500">
                        Enrolled {enrol.enrolledAt ? new Date(enrol.enrolledAt).toLocaleDateString() : 'Recent'}
                      </span>
                    </div>

                    <h3 className="text-lg font-bold text-white leading-snug line-clamp-2">
                      {enrol.courseTitle}
                    </h3>

                    <div>
                      <ProgressBar progress={enrol.progressPercent || 0} showPercentage size="md" />
                    </div>
                  </div>

                  <div className="space-y-2 pt-2 border-t border-slate-800">
                    <div className="flex items-center gap-2">
                      <Link
                        href={`/courses/${enrol.courseId}/learn`}
                        data-testid={`learn-btn-${enrol.id}`}
                        className="flex-1 inline-flex items-center justify-center space-x-2 py-2 px-3 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-semibold shadow transition-colors"
                      >
                        <span>Continue</span>
                        <ArrowRight className="w-3.5 h-3.5" />
                      </Link>

                      <Link
                        href={`/courses/${enrol.courseId}/assessment`}
                        data-testid={`quiz-btn-${enrol.id}`}
                        className="p-2 bg-slate-800 hover:bg-slate-700 text-amber-300 rounded-xl text-xs border border-slate-700 transition-colors"
                        title="Take Assessment Quiz"
                      >
                        <Award className="w-4 h-4" />
                      </Link>

                      <button
                        onClick={() => setReviewModalEnrolment(enrol)}
                        data-testid={`review-btn-${enrol.id}`}
                        className="p-2 bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white rounded-xl text-xs border border-slate-700 transition-colors cursor-pointer"
                        title="Submit Course Review"
                      >
                        <MessageSquare className="w-4 h-4" />
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="text-center py-16 bg-slate-900/50 rounded-2xl border border-slate-800" data-testid="no-enrolments">
              <GraduationCap className="w-12 h-12 text-slate-600 mx-auto mb-4" />
              <h3 className="text-lg font-semibold text-white">No enrolled courses yet</h3>
              <p className="text-slate-400 text-sm mt-1 max-w-sm mx-auto mb-6">
                Start advancing your engineering expertise by enrolling in our expert-authored curriculums.
              </p>
              <Link
                href="/courses"
                className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white font-medium rounded-xl text-sm transition-all"
              >
                Browse Curricula
              </Link>
            </div>
          )}
        </div>

        {/* Submit Review Modal */}
        {reviewModalEnrolment && (
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-md w-full p-6 space-y-6 shadow-2xl relative">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-bold text-white flex items-center space-x-2">
                  <Star className="w-5 h-5 text-amber-400 fill-amber-400" />
                  <span>Review {reviewModalEnrolment.courseTitle}</span>
                </h3>
                <button
                  onClick={() => setReviewModalEnrolment(null)}
                  className="text-slate-400 hover:text-white p-1 rounded-lg"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              {reviewFeedback && (
                <div className="p-3 bg-indigo-900/40 border border-indigo-700/50 rounded-xl text-xs text-indigo-200">
                  {reviewFeedback}
                </div>
              )}

              <form onSubmit={handleReviewSubmit} className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-2">Rating (1 to 5 Stars)</label>
                  <div className="flex items-center space-x-2">
                    {[1, 2, 3, 4, 5].map((star) => (
                      <button
                        key={star}
                        type="button"
                        onClick={() => setReviewRating(star)}
                        className="p-1 focus:outline-none"
                      >
                        <Star
                          className={`w-7 h-7 ${
                            star <= reviewRating
                              ? 'text-amber-400 fill-amber-400'
                              : 'text-slate-700 hover:text-slate-500'
                          } transition-colors`}
                        />
                      </button>
                    ))}
                    <span className="text-sm font-bold text-slate-200 ml-2">{reviewRating} / 5</span>
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Your Feedback & Comment</label>
                  <textarea
                    required
                    rows={4}
                    value={reviewComment}
                    onChange={(e) => setReviewComment(e.target.value)}
                    placeholder="Share your experience regarding course depth, labs, and concepts..."
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 text-white placeholder-slate-500 text-xs focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  />
                </div>

                <div className="flex items-center justify-end space-x-3 pt-2">
                  <button
                    type="button"
                    onClick={() => setReviewModalEnrolment(null)}
                    className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs rounded-xl transition-colors"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={submittingReview}
                    className="px-5 py-2 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs rounded-xl shadow transition-all disabled:opacity-50"
                  >
                    {submittingReview ? 'Submitting...' : 'Post Review'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
