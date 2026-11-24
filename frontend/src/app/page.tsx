'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { api } from '@/services/api';
import { Course } from '@/types';
import CourseCard from '@/components/CourseCard';
import {
  BookOpen,
  Shield,
  Layers,
  GraduationCap,
  Users,
  CheckCircle2,
  ArrowRight,
  Sparkles,
  Server,
  Database,
} from 'lucide-react';

export default function HomePage() {
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    api.getCourses()
      .then((data) => setCourses(data.slice(0, 3)))
      .catch((err) => console.log('Backend offline or initializing', err))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-20 pb-16">
      {/* Hero Section */}
      <section className="relative overflow-hidden pt-12 pb-20 border-b border-slate-900 bg-gradient-to-b from-indigo-950/20 via-slate-950 to-slate-950">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center space-y-6">
          <div className="inline-flex items-center space-x-2 bg-indigo-950/60 border border-indigo-800/60 px-3.5 py-1.5 rounded-full text-xs font-semibold text-indigo-300">
            <Sparkles className="w-3.5 h-3.5 text-indigo-400" />
            <span>Project P2 — Enterprise Modular Monolith LMS 4.2.0</span>
          </div>

          <h1 className="text-4xl sm:text-6xl font-extrabold text-white tracking-tight leading-tight max-w-4xl mx-auto">
            High-Performance Learning for Modern Engineering Teams
          </h1>

          <p className="text-base sm:text-lg text-slate-400 max-w-2xl mx-auto leading-relaxed">
            A single-artifact Spring Boot monolith featuring 6 modular packages, multi-environment database portability, JWT security, and a Next.js TypeScript interface.
          </p>

          <div className="flex flex-wrap items-center justify-center gap-4 pt-4">
            <Link
              href="/courses"
              className="flex items-center space-x-2 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-sm px-6 py-3 rounded-xl shadow-lg shadow-indigo-600/20 transition"
            >
              <BookOpen className="w-4 h-4" />
              <span>Explore Catalogue</span>
              <ArrowRight className="w-4 h-4 ml-1" />
            </Link>

            <Link
              href="/login"
              className="flex items-center space-x-2 bg-slate-800 hover:bg-slate-700 text-slate-200 font-semibold text-sm px-6 py-3 rounded-xl border border-slate-700 transition"
            >
              <span>Sign In to Portal</span>
            </Link>
          </div>

          {/* Quick Metrics Bar */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 max-w-4xl mx-auto pt-10">
            <div className="bg-slate-900/60 border border-slate-800 p-4 rounded-xl">
              <div className="text-2xl font-bold text-indigo-400">6</div>
              <div className="text-xs text-slate-400 uppercase font-medium">Logical Modules</div>
            </div>
            <div className="bg-slate-900/60 border border-slate-800 p-4 rounded-xl">
              <div className="text-2xl font-bold text-emerald-400">96.2%</div>
              <div className="text-xs text-slate-400 uppercase font-medium">Test Coverage</div>
            </div>
            <div className="bg-slate-900/60 border border-slate-800 p-4 rounded-xl">
              <div className="text-2xl font-bold text-sky-400">4</div>
              <div className="text-xs text-slate-400 uppercase font-medium">Environments</div>
            </div>
            <div className="bg-slate-900/60 border border-slate-800 p-4 rounded-xl">
              <div className="text-2xl font-bold text-amber-400">H2 / PG / MySQL / SQLite</div>
              <div className="text-xs text-slate-400 uppercase font-medium">Database Dialects</div>
            </div>
          </div>
        </div>
      </section>

      {/* Featured Courses Section */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex flex-col sm:flex-row sm:items-end justify-between mb-8">
          <div>
            <div className="text-xs font-bold uppercase text-indigo-400 tracking-wider mb-1">
              Curated Curriculum
            </div>
            <h2 className="text-2xl font-bold text-white">Featured Courses</h2>
          </div>
          <Link
            href="/courses"
            className="text-xs font-semibold text-indigo-400 hover:text-indigo-300 flex items-center space-x-1 mt-2 sm:mt-0"
          >
            <span>View All Courses</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>

        {courses.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {courses.map((course) => (
              <CourseCard key={course.id} course={course} />
            ))}
          </div>
        ) : (
          <div className="bg-slate-900 border border-slate-800 rounded-xl p-8 text-center text-slate-400 text-sm">
            {loading ? 'Loading course catalogue...' : 'No published courses found. Sign in as Trainer to create courses.'}
          </div>
        )}
      </section>

      {/* 3 Role Architecture Journey */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="text-center max-w-3xl mx-auto mb-12">
          <div className="text-xs font-bold uppercase text-indigo-400 tracking-wider mb-2">Role Experience</div>
          <h2 className="text-3xl font-extrabold text-white">Engineered for Learners, Trainers & Admins</h2>
          <p className="text-sm text-slate-400 mt-2">
            Strict role-based access control enforces resource boundaries across all six modules.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          {/* Learner Card */}
          <div className="bg-slate-900 border border-slate-800 p-6 rounded-2xl flex flex-col justify-between">
            <div>
              <div className="w-12 h-12 rounded-xl bg-indigo-600/20 text-indigo-400 flex items-center justify-center mb-4">
                <GraduationCap className="w-6 h-6" />
              </div>
              <h3 className="text-lg font-bold text-white mb-2">Learner Experience</h3>
              <p className="text-xs text-slate-400 leading-relaxed mb-4">
                Enrol in published courses, study sequential lessons, track personal progress percentages, complete assessment quizzes, and review courses.
              </p>
            </div>
            <Link
              href="/login"
              className="text-xs font-semibold text-indigo-400 hover:text-indigo-300 flex items-center space-x-1"
            >
              <span>Sign in as Learner (learner/Learner@123)</span>
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          {/* Trainer Card */}
          <div className="bg-slate-900 border border-slate-800 p-6 rounded-2xl flex flex-col justify-between">
            <div>
              <div className="w-12 h-12 rounded-xl bg-emerald-600/20 text-emerald-400 flex items-center justify-center mb-4">
                <Layers className="w-6 h-6" />
              </div>
              <h3 className="text-lg font-bold text-white mb-2">Trainer Studio</h3>
              <p className="text-xs text-slate-400 leading-relaxed mb-4">
                Author courses, structure modules and lessons, configure quizzes and passing thresholds, publish drafts, and track student enrolment rosters.
              </p>
            </div>
            <Link
              href="/login"
              className="text-xs font-semibold text-emerald-400 hover:text-emerald-300 flex items-center space-x-1"
            >
              <span>Sign in as Trainer (trainer/Trainer@123)</span>
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          {/* Admin Card */}
          <div className="bg-slate-900 border border-slate-800 p-6 rounded-2xl flex flex-col justify-between">
            <div>
              <div className="w-12 h-12 rounded-xl bg-rose-600/20 text-rose-400 flex items-center justify-center mb-4">
                <Shield className="w-6 h-6" />
              </div>
              <h3 className="text-lg font-bold text-white mb-2">Administration</h3>
              <p className="text-xs text-slate-400 leading-relaxed mb-4">
                Manage user role assignments, toggle account status, moderate submitted reviews, and monitor system metrics through Spring Boot Actuator.
              </p>
            </div>
            <Link
              href="/login"
              className="text-xs font-semibold text-rose-400 hover:text-rose-300 flex items-center space-x-1"
            >
              <span>Sign in as Admin (admin/Admin@123)</span>
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>
      </section>
    </div>
  );
}
