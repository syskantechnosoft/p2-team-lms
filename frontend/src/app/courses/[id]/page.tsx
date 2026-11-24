'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useParams, useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { Course, CourseContent, Review, CourseRatingSummary, Enrolment } from '@/types';
import {
  BookOpen,
  Clock,
  User,
  Star,
  CheckCircle,
  FileText,
  Video,
  Award,
  ArrowRight,
  ShieldCheck,
  Calendar,
  AlertCircle,
} from 'lucide-react';

export default function CourseDetailsPage() {
  const params = useParams();
  const router = useRouter();
  const { user } = useAuth();
  const courseId = Number(params.id);

  const [course, setCourse] = useState<Course | null>(null);
  const [content, setContent] = useState<CourseContent | null>(null);
  const [reviews, setReviews] = useState<Review[]>([]);
  const [ratingSummary, setRatingSummary] = useState<CourseRatingSummary | null>(null);
  const [enrolment, setEnrolment] = useState<Enrolment | null>(null);
  const [loading, setLoading] = useState(true);
  const [enrolling, setEnrolling] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  useEffect(() => {
    if (!courseId) return;

    const loadData = async () => {
      setLoading(true);
      try {
        const [courseData, contentData, reviewsData, summaryData] = await Promise.all([
          api.getCourseById(courseId).catch(() => null),
          api.getCourseContent(courseId).catch(() => null),
          api.getCourseReviews(courseId).catch(() => []),
          api.getRatingSummary(courseId).catch(() => null),
        ]);

        setCourse(courseData);
        setContent(contentData);
        setReviews(reviewsData || []);
        setRatingSummary(summaryData);

        if (user) {
          const myEnrolments = await api.getMyEnrolments().catch(() => []);
          const existing = myEnrolments.find((e) => e.courseId === courseId);
          setEnrolment(existing || null);
        }
      } catch (err: any) {
        setError('Failed to load course details.');
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [courseId, user]);

  const handleEnrol = async () => {
    if (!user) {
      router.push('/login');
      return;
    }
    setEnrolling(true);
    setError(null);
    try {
      const newEnrolment = await api.enrolCourse(courseId, user.teamId);
      setEnrolment(newEnrolment);
      setSuccessMsg('Successfully enrolled in course!');
      setTimeout(() => {
        router.push(`/courses/${courseId}/learn`);
      }, 1000);
    } catch (err: any) {
      setError(err.message || 'Enrolment failed.');
    } finally {
      setEnrolling(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  if (!course) {
    return (
      <div className="min-h-screen bg-slate-950 flex flex-col items-center justify-center text-white px-4">
        <AlertCircle className="w-16 h-16 text-red-500 mb-4" />
        <h2 className="text-2xl font-bold">Course Not Found</h2>
        <p className="text-slate-400 mt-2 mb-6">The course you are looking for does not exist or has been removed.</p>
        <Link href="/courses" className="px-5 py-2.5 bg-indigo-600 rounded-xl text-white font-medium hover:bg-indigo-500">
          Browse Courses
        </Link>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-10">
        {/* Banner Section */}
        <div className="bg-gradient-to-r from-slate-900 via-indigo-950/40 to-slate-900 border border-slate-800 rounded-3xl p-8 lg:p-12 shadow-2xl relative overflow-hidden">
          <div className="relative z-10 grid grid-cols-1 lg:grid-cols-3 gap-8">
            <div className="lg:col-span-2 space-y-4">
              <div className="flex flex-wrap items-center gap-3">
                <span className="px-3 py-1 bg-indigo-500/20 text-indigo-400 border border-indigo-500/30 text-xs font-semibold rounded-full uppercase tracking-wider">
                  {course.category}
                </span>
                <span className="px-3 py-1 bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 text-xs font-semibold rounded-full uppercase tracking-wider">
                  {course.status}
                </span>
                <span className="text-xs text-slate-400">Team: {course.teamId}</span>
              </div>

              <h1 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight" data-testid="course-detail-title">
                {course.title}
              </h1>

              <p className="text-slate-300 text-base leading-relaxed max-w-3xl">
                {course.description}
              </p>

              <div className="flex flex-wrap items-center gap-6 pt-2 text-sm text-slate-400">
                <div className="flex items-center space-x-2">
                  <User className="w-4 h-4 text-indigo-400" />
                  <span>Trainer: <strong className="text-white">{course.trainerName || `Trainer #${course.trainerId}`}</strong></span>
                </div>
                <div className="flex items-center space-x-1.5">
                  <Star className="w-4 h-4 text-amber-400 fill-amber-400" />
                  <span className="text-white font-semibold">
                    {course.averageRating ? course.averageRating.toFixed(1) : '5.0'}
                  </span>
                  <span>({reviews.length} reviews)</span>
                </div>
                <div className="flex items-center space-x-2">
                  <Calendar className="w-4 h-4 text-slate-500" />
                  <span>Updated: {course.updatedAt ? new Date(course.updatedAt).toLocaleDateString() : 'Recent'}</span>
                </div>
              </div>
            </div>

            {/* Action Card */}
            <div className="bg-slate-900/90 border border-slate-800 rounded-2xl p-6 flex flex-col justify-between space-y-6 shadow-xl">
              <div className="space-y-4">
                <div className="flex items-center justify-between text-sm text-slate-300">
                  <span className="flex items-center space-x-2">
                    <BookOpen className="w-4 h-4 text-indigo-400" />
                    <span>Modules</span>
                  </span>
                  <span className="font-semibold text-white">{content?.totalModules || course.totalModules || 0}</span>
                </div>
                <div className="flex items-center justify-between text-sm text-slate-300">
                  <span className="flex items-center space-x-2">
                    <FileText className="w-4 h-4 text-indigo-400" />
                    <span>Lessons</span>
                  </span>
                  <span className="font-semibold text-white">{content?.totalLessons || course.totalLessons || 0}</span>
                </div>
                <div className="flex items-center justify-between text-sm text-slate-300">
                  <span className="flex items-center space-x-2">
                    <Award className="w-4 h-4 text-indigo-400" />
                    <span>Certification</span>
                  </span>
                  <span className="font-semibold text-emerald-400">Included</span>
                </div>
              </div>

              {error && (
                <div className="p-3 bg-red-900/30 border border-red-700/50 rounded-xl text-xs text-red-200">
                  {error}
                </div>
              )}

              {successMsg && (
                <div className="p-3 bg-emerald-900/30 border border-emerald-700/50 rounded-xl text-xs text-emerald-200">
                  {successMsg}
                </div>
              )}

              <div className="space-y-3">
                {enrolment ? (
                  <div className="space-y-2">
                    <div className="text-xs text-emerald-400 font-semibold flex items-center space-x-1.5">
                      <CheckCircle className="w-4 h-4" />
                      <span>Enrolled • {enrolment.progressPercent}% Completed</span>
                    </div>
                    <Link
                      href={`/courses/${courseId}/learn`}
                      data-testid="continue-learning-btn"
                      className="w-full flex items-center justify-center space-x-2 py-3 px-4 bg-indigo-600 hover:bg-indigo-500 text-white font-medium rounded-xl shadow-lg shadow-indigo-600/30 transition-all text-sm"
                    >
                      <span>Continue Learning</span>
                      <ArrowRight className="w-4 h-4" />
                    </Link>
                  </div>
                ) : (
                  <button
                    onClick={handleEnrol}
                    disabled={enrolling}
                    data-testid="enrol-btn"
                    className="w-full flex items-center justify-center space-x-2 py-3 px-4 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold rounded-xl shadow-lg shadow-indigo-600/30 transition-all text-sm disabled:opacity-50 cursor-pointer"
                  >
                    <span>{enrolling ? 'Enrolling...' : user ? 'Enrol in Course' : 'Sign In to Enrol'}</span>
                    <ArrowRight className="w-4 h-4" />
                  </button>
                )}

                <Link
                  href={`/courses/${courseId}/assessment`}
                  data-testid="view-assessment-btn"
                  className="w-full flex items-center justify-center space-x-2 py-2.5 px-4 bg-slate-800 hover:bg-slate-700 text-slate-200 font-medium rounded-xl border border-slate-700 text-xs transition-colors"
                >
                  <Award className="w-4 h-4 text-amber-400" />
                  <span>Take Course Assessment</span>
                </Link>
              </div>
            </div>
          </div>
        </div>

        {/* Course Details Grid */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Syllabus / Content (2 cols) */}
          <div className="lg:col-span-2 space-y-8">
            {/* Objectives & Prerequisites */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
              <h2 className="text-xl font-bold text-white flex items-center space-x-2">
                <ShieldCheck className="w-5 h-5 text-indigo-400" />
                <span>Course Prerequisites & Objectives</span>
              </h2>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-2">
                <div className="p-4 bg-slate-800/60 rounded-xl border border-slate-700/50">
                  <h3 className="text-sm font-semibold text-indigo-300 mb-2">Prerequisites</h3>
                  <p className="text-sm text-slate-300">
                    {course.prerequisites || 'Basic understanding of programming, object-oriented concepts, and relational databases.'}
                  </p>
                </div>
                <div className="p-4 bg-slate-800/60 rounded-xl border border-slate-700/50">
                  <h3 className="text-sm font-semibold text-emerald-300 mb-2">Target Objectives</h3>
                  <p className="text-sm text-slate-300">
                    {course.objectives || 'Master production-grade enterprise system design, microservices, testing, and modern cloud deployment.'}
                  </p>
                </div>
              </div>
            </div>

            {/* Curriculum Structure */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-6">
              <div className="flex items-center justify-between">
                <h2 className="text-xl font-bold text-white flex items-center space-x-2">
                  <BookOpen className="w-5 h-5 text-indigo-400" />
                  <span>Curriculum Syllabus</span>
                </h2>
                <span className="text-xs text-slate-400">
                  {content?.modules?.length || 0} Modules • {content?.totalLessons || 0} Lessons
                </span>
              </div>

              {content?.modules && content.modules.length > 0 ? (
                <div className="space-y-4" data-testid="course-modules-list">
                  {content.modules.map((mod, idx) => (
                    <div key={mod.id || idx} className="border border-slate-800 rounded-xl overflow-hidden bg-slate-800/30">
                      <div className="bg-slate-800/70 px-5 py-3.5 flex items-center justify-between border-b border-slate-700/50">
                        <span className="font-semibold text-white text-sm">
                          Module {mod.orderIndex || idx + 1}: {mod.title}
                        </span>
                        <span className="text-xs text-slate-400">{mod.lessons?.length || 0} lessons</span>
                      </div>
                      <div className="divide-y divide-slate-800/50">
                        {mod.lessons?.map((lesson, lIdx) => (
                          <div key={lesson.id || lIdx} className="px-5 py-3 flex items-center justify-between text-sm hover:bg-slate-800/40 transition-colors">
                            <div className="flex items-center space-x-3">
                              {lesson.contentType === 'VIDEO' ? (
                                <Video className="w-4 h-4 text-indigo-400" />
                              ) : (
                                <FileText className="w-4 h-4 text-emerald-400" />
                              )}
                              <span className="text-slate-300">{lesson.title}</span>
                              {lesson.mandatory && (
                                <span className="text-[10px] bg-amber-500/10 text-amber-400 px-1.5 py-0.5 rounded border border-amber-500/20">
                                  Required
                                </span>
                              )}
                            </div>
                            <div className="flex items-center space-x-2 text-xs text-slate-500">
                              <Clock className="w-3.5 h-3.5" />
                              <span>{lesson.durationMinutes} mins</span>
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-slate-400 py-4">No modules published for this course yet.</p>
              )}
            </div>
          </div>

          {/* Reviews Sidebar (1 col) */}
          <div className="space-y-6">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-6">
              <h2 className="text-lg font-bold text-white flex items-center space-x-2">
                <Star className="w-5 h-5 text-amber-400 fill-amber-400" />
                <span>Learner Reviews</span>
              </h2>

              {ratingSummary && (
                <div className="text-center p-4 bg-slate-800/50 rounded-xl border border-slate-700/50">
                  <div className="text-3xl font-extrabold text-white">
                    {ratingSummary.averageRating?.toFixed(1) || '5.0'}
                  </div>
                  <div className="flex justify-center items-center space-x-1 my-1">
                    {[1, 2, 3, 4, 5].map((star) => (
                      <Star key={star} className="w-4 h-4 text-amber-400 fill-amber-400" />
                    ))}
                  </div>
                  <p className="text-xs text-slate-400">Based on {ratingSummary.totalReviews} verified ratings</p>
                </div>
              )}

              <div className="space-y-4 max-h-96 overflow-y-auto pr-2 divide-y divide-slate-800">
                {reviews.length > 0 ? (
                  reviews.map((rev) => (
                    <div key={rev.id} className="pt-3 first:pt-0 space-y-1">
                      <div className="flex items-center justify-between text-xs">
                        <span className="font-semibold text-slate-300">{rev.learnerName || `Learner #${rev.learnerId}`}</span>
                        <div className="flex items-center text-amber-400">
                          {Array.from({ length: rev.rating }).map((_, i) => (
                            <Star key={i} className="w-3 h-3 fill-amber-400" />
                          ))}
                        </div>
                      </div>
                      <p className="text-xs text-slate-400">{rev.comment}</p>
                    </div>
                  ))
                ) : (
                  <p className="text-xs text-slate-500 py-2">No approved reviews yet. Enrol and be the first to review!</p>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
