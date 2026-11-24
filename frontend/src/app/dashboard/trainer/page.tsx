'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { Course, CourseContent, Enrolment } from '@/types';
import {
  BookOpen,
  Plus,
  Send,
  Archive,
  Layers,
  Award,
  Users,
  Eye,
  CheckCircle,
  AlertCircle,
  X,
  FileText,
  Video,
} from 'lucide-react';

export default function TrainerDashboardPage() {
  const router = useRouter();
  const { user, isTrainer, isAdmin, loading: authLoading } = useAuth();

  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<string | null>(null);

  // Modals state
  const [showCreateCourseModal, setShowCreateCourseModal] = useState(false);
  const [newCourse, setNewCourse] = useState({
    title: '',
    description: '',
    category: 'Software Engineering',
    prerequisites: '',
    objectives: '',
  });

  const [selectedCourseForModule, setSelectedCourseForModule] = useState<Course | null>(null);
  const [moduleTitle, setModuleTitle] = useState('');
  const [moduleDescription, setModuleDescription] = useState('');

  const [selectedCourseForLesson, setSelectedCourseForLesson] = useState<{ course: Course; content: CourseContent } | null>(null);
  const [selectedModuleId, setSelectedModuleId] = useState<number | null>(null);
  const [newLesson, setNewLesson] = useState({
    title: '',
    contentType: 'ARTICLE',
    contentBody: '',
    resourceUrl: '',
    durationMinutes: 15,
    mandatory: true,
  });

  const [rosterCourse, setRosterCourse] = useState<{ course: Course; enrolments: Enrolment[] } | null>(null);

  const fetchTrainerCourses = async () => {
    setLoading(true);
    try {
      const data = await api.getMyCourses();
      setCourses(data || []);
    } catch (err) {
      console.error('Failed to load courses', err);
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
      if (!isTrainer && !isAdmin) {
        router.push('/dashboard/learner');
        return;
      }
      fetchTrainerCourses();
    }
  }, [user, isTrainer, isAdmin, authLoading]);

  const handleCreateCourse = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.createCourse(newCourse);
      setMessage('Course created successfully as DRAFT.');
      setShowCreateCourseModal(false);
      setNewCourse({
        title: '',
        description: '',
        category: 'Software Engineering',
        prerequisites: '',
        objectives: '',
      });
      fetchTrainerCourses();
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  const handlePublish = async (id: number) => {
    try {
      await api.publishCourse(id);
      setMessage('Course published successfully!');
      fetchTrainerCourses();
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  const handleArchive = async (id: number) => {
    try {
      await api.archiveCourse(id);
      setMessage('Course archived.');
      fetchTrainerCourses();
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  const handleAddModule = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedCourseForModule) return;
    try {
      await api.createModule(selectedCourseForModule.id, {
        title: moduleTitle,
        description: moduleDescription,
        orderIndex: (selectedCourseForModule.totalModules || 0) + 1,
      });
      setMessage('Module added successfully!');
      setSelectedCourseForModule(null);
      setModuleTitle('');
      setModuleDescription('');
      fetchTrainerCourses();
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  const handleOpenLessonModal = async (course: Course) => {
    try {
      const content = await api.getCourseContent(course.id);
      setSelectedCourseForLesson({ course, content });
      if (content.modules && content.modules.length > 0) {
        setSelectedModuleId(content.modules[0].id);
      }
    } catch (err: any) {
      setMessage(`Could not load modules: ${err.message}`);
    }
  };

  const handleAddLesson = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedModuleId) return;
    try {
      await api.addLesson(selectedModuleId, newLesson);
      setMessage('Lesson added successfully!');
      setSelectedCourseForLesson(null);
      setNewLesson({
        title: '',
        contentType: 'ARTICLE',
        contentBody: '',
        resourceUrl: '',
        durationMinutes: 15,
        mandatory: true,
      });
      fetchTrainerCourses();
    } catch (err: any) {
      setMessage(`Error: ${err.message}`);
    }
  };

  const handleViewRoster = async (course: Course) => {
    try {
      const enrolments = await api.getCourseEnrolments(course.id);
      setRosterCourse({ course, enrolments });
    } catch (err: any) {
      setMessage(`Could not fetch roster: ${err.message}`);
    }
  };

  if (authLoading || loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  const publishedCount = courses.filter((c) => c.status === 'PUBLISHED').length;
  const draftCount = courses.filter((c) => c.status === 'DRAFT').length;

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-8">
        {/* Header */}
        <div className="bg-gradient-to-r from-slate-900 via-indigo-950/40 to-slate-900 border border-slate-800 rounded-3xl p-8 sm:p-10 shadow-2xl flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="flex items-center space-x-2 text-indigo-400 text-xs font-semibold uppercase tracking-wider">
              <Layers className="w-4 h-4" />
              <span>Trainer Studio & Curriculum Management</span>
            </div>
            <h1 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight" data-testid="trainer-studio-title">
              Trainer Studio
            </h1>
            <p className="text-slate-400 text-sm">
              Logged in as <span className="text-white font-medium">{user?.fullName}</span> • Team:{' '}
              <span className="text-indigo-400 font-semibold">{user?.teamId}</span>
            </p>
          </div>

          <div>
            <button
              onClick={() => setShowCreateCourseModal(true)}
              data-testid="trainer-add-course-btn"
              className="inline-flex items-center space-x-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white font-medium rounded-xl shadow-lg shadow-indigo-600/30 transition-all text-sm cursor-pointer"
            >
              <Plus className="w-4 h-4" />
              <span>Author New Course</span>
            </button>
          </div>
        </div>

        {/* Notification feedback */}
        {message && (
          <div className="p-4 rounded-xl bg-slate-900 border border-slate-700 flex items-center justify-between text-xs text-slate-200">
            <span>{message}</span>
            <button onClick={() => setMessage(null)} className="text-slate-400 hover:text-white">
              <X className="w-4 h-4" />
            </button>
          </div>
        )}

        {/* Stats Row */}
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-6">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
            <span className="text-xs font-semibold uppercase text-slate-400">Total Courses</span>
            <div className="text-3xl font-extrabold text-white">{courses.length}</div>
            <p className="text-xs text-slate-500">Authored under your profile</p>
          </div>

          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
            <span className="text-xs font-semibold uppercase text-slate-400">Published Live</span>
            <div className="text-3xl font-extrabold text-emerald-400">{publishedCount}</div>
            <p className="text-xs text-slate-500">Accessible by enrolled learners</p>
          </div>

          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-2 shadow-sm">
            <span className="text-xs font-semibold uppercase text-slate-400">Draft Workspaces</span>
            <div className="text-3xl font-extrabold text-amber-400">{draftCount}</div>
            <p className="text-xs text-slate-500">Ready for syllabus editing</p>
          </div>
        </div>

        {/* Course Catalog Table */}
        <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-xl">
          <div className="p-6 border-b border-slate-800 flex items-center justify-between">
            <h2 className="text-lg font-bold text-white flex items-center space-x-2">
              <BookOpen className="w-5 h-5 text-indigo-400" />
              <span>Your Authored Curricula</span>
            </h2>
            <span className="text-xs text-slate-500">{courses.length} Courses Found</span>
          </div>

          {courses.length > 0 ? (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs text-slate-300" data-testid="trainer-courses-table">
                <thead className="bg-slate-800/60 uppercase font-semibold text-slate-400 text-[11px] tracking-wider">
                  <tr>
                    <th className="px-6 py-4">Title & Category</th>
                    <th className="px-6 py-4">Status</th>
                    <th className="px-6 py-4">Modules/Lessons</th>
                    <th className="px-6 py-4">Rating</th>
                    <th className="px-6 py-4 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {courses.map((course) => (
                    <tr key={course.id} className="hover:bg-slate-800/30 transition-colors">
                      <td className="px-6 py-4">
                        <div className="font-semibold text-white text-sm">{course.title}</div>
                        <span className="text-indigo-400 text-[11px]">{course.category}</span>
                      </td>
                      <td className="px-6 py-4">
                        <span
                          className={`px-2.5 py-1 rounded-full text-[10px] font-bold ${
                            course.status === 'PUBLISHED'
                              ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                              : course.status === 'DRAFT'
                              ? 'bg-amber-500/20 text-amber-400 border border-amber-500/30'
                              : 'bg-slate-700/50 text-slate-400 border border-slate-600'
                          }`}
                        >
                          {course.status}
                        </span>
                      </td>
                      <td className="px-6 py-4">
                        {course.totalModules || 0} mods • {course.totalLessons || 0} lessons
                      </td>
                      <td className="px-6 py-4">
                        ★ {course.averageRating ? course.averageRating.toFixed(1) : '5.0'}
                      </td>
                      <td className="px-6 py-4 text-right space-x-2">
                        {course.status === 'DRAFT' && (
                          <button
                            onClick={() => handlePublish(course.id)}
                            className="px-2.5 py-1 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-xs font-medium"
                          >
                            Publish
                          </button>
                        )}
                        {course.status === 'PUBLISHED' && (
                          <button
                            onClick={() => handleArchive(course.id)}
                            className="px-2.5 py-1 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-lg text-xs font-medium border border-slate-700"
                          >
                            Archive
                          </button>
                        )}
                        <button
                          onClick={() => setSelectedCourseForModule(course)}
                          className="px-2.5 py-1 bg-indigo-600/30 hover:bg-indigo-600 text-indigo-200 hover:text-white rounded-lg text-xs font-medium transition-colors"
                        >
                          + Module
                        </button>
                        <button
                          onClick={() => handleOpenLessonModal(course)}
                          className="px-2.5 py-1 bg-indigo-600/30 hover:bg-indigo-600 text-indigo-200 hover:text-white rounded-lg text-xs font-medium transition-colors"
                        >
                          + Lesson
                        </button>
                        <button
                          onClick={() => handleViewRoster(course)}
                          className="px-2.5 py-1 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-lg text-xs font-medium border border-slate-700"
                        >
                          Roster
                        </button>
                        <Link
                          href={`/courses/${course.id}`}
                          className="px-2.5 py-1 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-lg text-xs font-medium border border-slate-700 inline-block"
                        >
                          Preview
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="p-12 text-center text-slate-400">
              <BookOpen className="w-12 h-12 mx-auto text-slate-600 mb-3" />
              <p>No courses authored yet. Click "Author New Course" above to build your first curriculum!</p>
            </div>
          )}
        </div>

        {/* Create Course Modal */}
        {showCreateCourseModal && (
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-lg w-full p-6 space-y-6 shadow-2xl">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-bold text-white">Create New Curriculum</h3>
                <button onClick={() => setShowCreateCourseModal(false)} className="text-slate-400 hover:text-white">
                  <X className="w-5 h-5" />
                </button>
              </div>

              <form onSubmit={handleCreateCourse} className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Course Title</label>
                  <input
                    type="text"
                    required
                    value={newCourse.title}
                    onChange={(e) => setNewCourse({ ...newCourse, title: e.target.value })}
                    placeholder="e.g. Advanced Event-Driven Microservices"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs focus:ring-2 focus:ring-indigo-500"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Category</label>
                  <select
                    value={newCourse.category}
                    onChange={(e) => setNewCourse({ ...newCourse, category: e.target.value })}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                  >
                    <option value="Software Engineering">Software Engineering</option>
                    <option value="Cloud & DevOps">Cloud & DevOps</option>
                    <option value="Data & AI">Data & AI</option>
                    <option value="Cybersecurity">Cybersecurity</option>
                    <option value="System Design">System Design</option>
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Description</label>
                  <textarea
                    required
                    rows={3}
                    value={newCourse.description}
                    onChange={(e) => setNewCourse({ ...newCourse, description: e.target.value })}
                    placeholder="Comprehensive overview of syllabus topics, hands-on projects, and tech stacks..."
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs focus:ring-2 focus:ring-indigo-500"
                  />
                </div>

                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-semibold text-slate-300 mb-1">Prerequisites</label>
                    <input
                      type="text"
                      value={newCourse.prerequisites}
                      onChange={(e) => setNewCourse({ ...newCourse, prerequisites: e.target.value })}
                      placeholder="e.g. Java 17+, Spring Core"
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold text-slate-300 mb-1">Target Objectives</label>
                    <input
                      type="text"
                      value={newCourse.objectives}
                      onChange={(e) => setNewCourse({ ...newCourse, objectives: e.target.value })}
                      placeholder="e.g. Build production pipelines"
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                    />
                  </div>
                </div>

                <div className="flex justify-end space-x-3 pt-2">
                  <button
                    type="button"
                    onClick={() => setShowCreateCourseModal(false)}
                    className="px-4 py-2 bg-slate-800 text-slate-300 text-xs rounded-xl"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="px-5 py-2 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs rounded-xl shadow"
                  >
                    Save Course
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* Add Module Modal */}
        {selectedCourseForModule && (
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-md w-full p-6 space-y-4 shadow-2xl">
              <div className="flex items-center justify-between">
                <h3 className="text-base font-bold text-white">
                  Add Module to: {selectedCourseForModule.title}
                </h3>
                <button onClick={() => setSelectedCourseForModule(null)} className="text-slate-400 hover:text-white">
                  <X className="w-5 h-5" />
                </button>
              </div>

              <form onSubmit={handleAddModule} className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Module Title</label>
                  <input
                    type="text"
                    required
                    value={moduleTitle}
                    onChange={(e) => setModuleTitle(e.target.value)}
                    placeholder="e.g. Foundations & System Architecture"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Description (Optional)</label>
                  <textarea
                    rows={2}
                    value={moduleDescription}
                    onChange={(e) => setModuleDescription(e.target.value)}
                    placeholder="Scope and deliverables for this module..."
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                  />
                </div>
                <div className="flex justify-end space-x-3">
                  <button
                    type="button"
                    onClick={() => setSelectedCourseForModule(null)}
                    className="px-4 py-2 bg-slate-800 text-slate-300 text-xs rounded-xl"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="px-5 py-2 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs rounded-xl shadow"
                  >
                    Create Module
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* Add Lesson Modal */}
        {selectedCourseForLesson && (
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-2xl">
              <div className="flex items-center justify-between">
                <h3 className="text-base font-bold text-white">
                  Add Lesson to: {selectedCourseForLesson.course.title}
                </h3>
                <button onClick={() => setSelectedCourseForLesson(null)} className="text-slate-400 hover:text-white">
                  <X className="w-5 h-5" />
                </button>
              </div>

              <form onSubmit={handleAddLesson} className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Select Target Module</label>
                  <select
                    value={selectedModuleId || ''}
                    onChange={(e) => setSelectedModuleId(Number(e.target.value))}
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                  >
                    {selectedCourseForLesson.content.modules?.map((m) => (
                      <option key={m.id} value={m.id}>
                        Module {m.orderIndex}: {m.title}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Lesson Title</label>
                  <input
                    type="text"
                    required
                    value={newLesson.title}
                    onChange={(e) => setNewLesson({ ...newLesson, title: e.target.value })}
                    placeholder="e.g. Kafka Consumer Groups & Partition Offsets"
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                  />
                </div>

                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-semibold text-slate-300 mb-1">Content Type</label>
                    <select
                      value={newLesson.contentType}
                      onChange={(e) => setNewLesson({ ...newLesson, contentType: e.target.value })}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                    >
                      <option value="ARTICLE">Article / Text</option>
                      <option value="VIDEO">Video Lecture</option>
                      <option value="QUIZ">Quiz Checkpoint</option>
                      <option value="LINK">External Link</option>
                    </select>
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-300 mb-1">Duration (Mins)</label>
                    <input
                      type="number"
                      value={newLesson.durationMinutes}
                      onChange={(e) => setNewLesson({ ...newLesson, durationMinutes: Number(e.target.value) })}
                      className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1">Content Body / Summary</label>
                  <textarea
                    rows={3}
                    value={newLesson.contentBody}
                    onChange={(e) => setNewLesson({ ...newLesson, contentBody: e.target.value })}
                    placeholder="Lecture notes, instructions, architectural details..."
                    className="w-full bg-slate-800 border border-slate-700 rounded-xl p-2.5 text-white text-xs"
                  />
                </div>

                <div className="flex justify-end space-x-3">
                  <button
                    type="button"
                    onClick={() => setSelectedCourseForLesson(null)}
                    className="px-4 py-2 bg-slate-800 text-slate-300 text-xs rounded-xl"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="px-5 py-2 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs rounded-xl shadow"
                  >
                    Save Lesson
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        {/* Roster Modal */}
        {rosterCourse && (
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-2xl w-full p-6 space-y-4 shadow-2xl">
              <div className="flex items-center justify-between">
                <h3 className="text-base font-bold text-white flex items-center space-x-2">
                  <Users className="w-5 h-5 text-indigo-400" />
                  <span>Enrolment Roster: {rosterCourse.course.title}</span>
                </h3>
                <button onClick={() => setRosterCourse(null)} className="text-slate-400 hover:text-white">
                  <X className="w-5 h-5" />
                </button>
              </div>

              <div className="max-h-80 overflow-y-auto divide-y divide-slate-800">
                {rosterCourse.enrolments.length > 0 ? (
                  rosterCourse.enrolments.map((e) => (
                    <div key={e.id} className="py-3 flex items-center justify-between text-xs">
                      <div>
                        <span className="font-semibold text-white">{e.learnerName || `Learner #${e.learnerId}`}</span>
                        <div className="text-slate-500 text-[11px]">Enrolled: {new Date(e.enrolledAt).toLocaleDateString()}</div>
                      </div>
                      <div className="flex items-center space-x-4">
                        <span className="text-indigo-400 font-bold">{e.progressPercent}%</span>
                        <span className="px-2 py-0.5 rounded text-[10px] bg-slate-800 text-slate-300 border border-slate-700">
                          {e.status}
                        </span>
                      </div>
                    </div>
                  ))
                ) : (
                  <p className="py-6 text-center text-slate-500 text-xs">No learners enrolled in this course yet.</p>
                )}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
