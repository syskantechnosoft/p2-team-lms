'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useParams, useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { CourseContent, CourseModule, Lesson } from '@/types';
import ProgressBar from '@/components/ProgressBar';
import {
  BookOpen,
  CheckCircle2,
  Circle,
  FileText,
  Video,
  ChevronLeft,
  ChevronRight,
  Award,
  ExternalLink,
  AlertCircle,
  Check,
} from 'lucide-react';

export default function CourseLearnPage() {
  const params = useParams();
  const router = useRouter();
  const { user } = useAuth();
  const courseId = Number(params.id);

  const [content, setContent] = useState<CourseContent | null>(null);
  const [activeLesson, setActiveLesson] = useState<Lesson | null>(null);
  const [loading, setLoading] = useState(true);
  const [updating, setUpdating] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [completedLessonIds, setCompletedLessonIds] = useState<Set<number>>(new Set());

  const fetchContent = async () => {
    try {
      const data = await api.getCourseContent(courseId);
      setContent(data);

      // Track completed lessons
      const completed = new Set<number>();
      let firstLesson: Lesson | null = null;

      data.modules?.forEach((m) => {
        m.lessons?.forEach((l) => {
          if (!firstLesson) firstLesson = l;
          if (l.completed) {
            completed.add(l.id);
          }
        });
      });

      setCompletedLessonIds(completed);
      if (!activeLesson && firstLesson) {
        setActiveLesson(firstLesson);
      }
    } catch (err: any) {
      setError(err.message || 'Failed to load course player.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!user) {
      router.push('/login');
      return;
    }
    fetchContent();
  }, [courseId, user]);

  const allLessons: Lesson[] = content?.modules?.flatMap((m) => m.lessons || []) || [];
  const currentIndex = allLessons.findIndex((l) => l.id === activeLesson?.id);
  const prevLesson = currentIndex > 0 ? allLessons[currentIndex - 1] : null;
  const nextLesson = currentIndex < allLessons.length - 1 ? allLessons[currentIndex + 1] : null;

  const handleMarkComplete = async () => {
    if (!activeLesson) return;
    setUpdating(true);
    try {
      await api.updateLessonProgress(activeLesson.id, 'COMPLETED');
      setCompletedLessonIds((prev) => new Set(prev).add(activeLesson.id));
      // Refresh content to update progress percentage
      const updated = await api.getCourseContent(courseId);
      setContent(updated);
    } catch (err: any) {
      setError('Failed to update progress.');
    } finally {
      setUpdating(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  if (error || !content) {
    return (
      <div className="min-h-screen bg-slate-950 flex flex-col items-center justify-center text-white px-4">
        <AlertCircle className="w-16 h-16 text-red-500 mb-4" />
        <h2 className="text-2xl font-bold">Unable to load course content</h2>
        <p className="text-slate-400 mt-2 mb-6">{error || 'Please make sure you are enrolled in this course.'}</p>
        <Link href={`/courses/${courseId}`} className="px-5 py-2.5 bg-indigo-600 rounded-xl text-white font-medium hover:bg-indigo-500">
          Back to Course Overview
        </Link>
      </div>
    );
  }

  const isCurrentCompleted = activeLesson ? completedLessonIds.has(activeLesson.id) : false;

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col">
      {/* Top Bar */}
      <header className="bg-slate-900 border-b border-slate-800 px-6 py-4 flex flex-col sm:flex-row items-center justify-between gap-4 sticky top-16 z-20">
        <div className="flex items-center space-x-4">
          <Link
            href={`/courses/${courseId}`}
            className="flex items-center space-x-1.5 text-slate-400 hover:text-white text-sm transition-colors"
          >
            <ChevronLeft className="w-4 h-4" />
            <span>Course Details</span>
          </Link>
          <span className="text-slate-700">|</span>
          <h1 className="text-base font-bold text-white truncate max-w-md">
            {content.courseTitle}
          </h1>
        </div>

        <div className="flex items-center space-x-6 w-full sm:w-auto justify-between sm:justify-end">
          <div className="w-44">
            <ProgressBar
              progress={content.userProgressPercent || Math.round((completedLessonIds.size / (allLessons.length || 1)) * 100)}
              showPercentage
              size="sm"
            />
          </div>

          <Link
            href={`/courses/${courseId}/assessment`}
            data-testid="goto-quiz-btn"
            className="inline-flex items-center space-x-1.5 px-3.5 py-1.5 bg-amber-500/20 text-amber-300 border border-amber-500/30 rounded-lg text-xs font-semibold hover:bg-amber-500/30 transition-all"
          >
            <Award className="w-3.5 h-3.5" />
            <span>Take Quiz</span>
          </Link>
        </div>
      </header>

      {/* Main Learning Grid */}
      <div className="flex-1 flex flex-col lg:flex-row overflow-hidden">
        {/* Sidebar / Curriculum Navigation */}
        <aside className="w-full lg:w-80 bg-slate-900/60 border-r border-slate-800 lg:h-[calc(100vh-8rem)] overflow-y-auto">
          <div className="p-4 border-b border-slate-800 font-semibold text-xs tracking-wider text-slate-400 uppercase">
            Curriculum Structure ({allLessons.length} Lessons)
          </div>

          <div className="divide-y divide-slate-800/60">
            {content.modules?.map((mod, modIdx) => (
              <div key={mod.id || modIdx} className="py-2">
                <div className="px-4 py-2 text-xs font-semibold text-slate-400">
                  Module {mod.orderIndex || modIdx + 1}: {mod.title}
                </div>
                <div className="space-y-0.5">
                  {mod.lessons?.map((lesson) => {
                    const isActive = activeLesson?.id === lesson.id;
                    const isDone = completedLessonIds.has(lesson.id);

                    return (
                      <button
                        key={lesson.id}
                        onClick={() => setActiveLesson(lesson)}
                        data-testid={`lesson-item-${lesson.id}`}
                        className={`w-full text-left px-4 py-2.5 flex items-center justify-between text-xs transition-colors cursor-pointer ${
                          isActive
                            ? 'bg-indigo-600/20 border-l-4 border-indigo-500 text-white font-medium'
                            : 'text-slate-400 hover:bg-slate-800/40 hover:text-slate-200'
                        }`}
                      >
                        <div className="flex items-center space-x-2.5 truncate pr-2">
                          {isDone ? (
                            <CheckCircle2 className="w-4 h-4 text-emerald-400 flex-shrink-0" />
                          ) : (
                            <Circle className="w-4 h-4 text-slate-600 flex-shrink-0" />
                          )}
                          <span className="truncate">{lesson.title}</span>
                        </div>
                        <span className="text-[10px] text-slate-500 flex-shrink-0">
                          {lesson.durationMinutes}m
                        </span>
                      </button>
                    );
                  })}
                </div>
              </div>
            ))}
          </div>
        </aside>

        {/* Content Viewer Main Pane */}
        <main className="flex-1 overflow-y-auto p-6 lg:p-10 space-y-8">
          {activeLesson ? (
            <div className="max-w-4xl mx-auto space-y-6" data-testid="active-lesson-container">
              {/* Lesson Header */}
              <div className="border-b border-slate-800 pb-6 flex flex-col md:flex-row md:items-center justify-between gap-4">
                <div className="space-y-2">
                  <div className="flex items-center space-x-2">
                    <span className="px-2.5 py-0.5 rounded-full text-[10px] font-semibold bg-indigo-500/20 text-indigo-300 border border-indigo-500/30">
                      {activeLesson.contentType}
                    </span>
                    <span className="text-xs text-slate-400">
                      Duration: {activeLesson.durationMinutes} mins
                    </span>
                    {activeLesson.mandatory && (
                      <span className="text-xs text-amber-400">Required</span>
                    )}
                  </div>
                  <h2 className="text-2xl font-bold text-white tracking-tight" data-testid="active-lesson-title">
                    {activeLesson.title}
                  </h2>
                </div>

                {/* Mark Complete Button */}
                <div>
                  <button
                    onClick={handleMarkComplete}
                    disabled={updating}
                    data-testid="mark-complete-btn"
                    className={`inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl text-xs font-semibold transition-all cursor-pointer ${
                      isCurrentCompleted
                        ? 'bg-emerald-900/40 text-emerald-300 border border-emerald-600/50 hover:bg-emerald-900/60'
                        : 'bg-indigo-600 hover:bg-indigo-500 text-white shadow-lg shadow-indigo-600/30'
                    }`}
                  >
                    {isCurrentCompleted ? (
                      <>
                        <Check className="w-4 h-4 text-emerald-400" />
                        <span>Completed</span>
                      </>
                    ) : (
                      <>
                        <CheckCircle2 className="w-4 h-4" />
                        <span>{updating ? 'Saving...' : 'Mark as Complete'}</span>
                      </>
                    )}
                  </button>
                </div>
              </div>

              {/* Lesson Body */}
              <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 sm:p-8 space-y-6">
                {activeLesson.contentType === 'VIDEO' ? (
                  <div className="aspect-video bg-slate-950 border border-slate-800 rounded-xl flex flex-col items-center justify-center p-6 text-center">
                    <Video className="w-16 h-16 text-indigo-400 mb-4 animate-pulse" />
                    <h3 className="text-lg font-semibold text-white">Video Lecture Stream</h3>
                    <p className="text-xs text-slate-400 max-w-md mt-1">
                      {activeLesson.resourceUrl || 'Interactive stream ready. Follow along with the guided coding demonstrations below.'}
                    </p>
                  </div>
                ) : (
                  <div className="prose prose-invert max-w-none text-slate-300 space-y-4">
                    <div className="p-4 bg-slate-800/40 border-l-4 border-indigo-500 rounded-r-xl text-sm leading-relaxed">
                      {activeLesson.contentBody ||
                        'Welcome to this lesson module. Carefully review the system specifications, architectural diagrams, and sample implementation code below before marking this lesson complete.'}
                    </div>

                    <div className="p-5 bg-slate-950 rounded-xl border border-slate-800 text-sm font-mono text-slate-300 overflow-x-auto">
                      <code>
                        {`// Key Engineering Pattern for ${activeLesson.title}\n`}
                        {`@Service\n@Transactional\npublic class EnterpriseWorkflowHandler {\n    public ExecutionResult executePipeline(String correlationId) {\n        log.info("Processing pipeline event: {}", correlationId);\n        return ExecutionResult.success();\n    }\n}`}
                      </code>
                    </div>
                  </div>
                )}

                {activeLesson.resourceUrl && (
                  <div className="pt-4 border-t border-slate-800">
                    <a
                      href={activeLesson.resourceUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="inline-flex items-center space-x-2 text-xs text-indigo-400 hover:text-indigo-300 font-medium"
                    >
                      <ExternalLink className="w-3.5 h-3.5" />
                      <span>Supplementary Resource Reference</span>
                    </a>
                  </div>
                )}
              </div>

              {/* Navigation Footer */}
              <div className="flex items-center justify-between pt-4">
                {prevLesson ? (
                  <button
                    onClick={() => setActiveLesson(prevLesson)}
                    data-testid="prev-lesson-btn"
                    className="inline-flex items-center space-x-2 px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-medium transition-colors"
                  >
                    <ChevronLeft className="w-4 h-4" />
                    <span>Previous: {prevLesson.title}</span>
                  </button>
                ) : (
                  <div />
                )}

                {nextLesson ? (
                  <button
                    onClick={() => setActiveLesson(nextLesson)}
                    data-testid="next-lesson-btn"
                    className="inline-flex items-center space-x-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-medium transition-colors shadow"
                  >
                    <span>Next: {nextLesson.title}</span>
                    <ChevronRight className="w-4 h-4" />
                  </button>
                ) : (
                  <Link
                    href={`/courses/${courseId}/assessment`}
                    data-testid="finish-to-assessment-btn"
                    className="inline-flex items-center space-x-2 px-5 py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-semibold shadow-lg shadow-emerald-600/30 transition-all"
                  >
                    <Award className="w-4 h-4" />
                    <span>All Lessons Done — Take Assessment!</span>
                  </Link>
                )}
              </div>
            </div>
          ) : (
            <div className="text-center py-20 text-slate-500">
              <BookOpen className="w-12 h-12 mx-auto mb-3" />
              <p>Select a lesson from the curriculum sidebar to begin.</p>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}
