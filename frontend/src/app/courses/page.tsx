'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { Course } from '@/types';
import CourseCard from '@/components/CourseCard';
import { Search, Filter, Plus, BookOpen, Sparkles } from 'lucide-react';

const CATEGORIES = [
  'All',
  'Software Engineering',
  'Cloud & DevOps',
  'Data & AI',
  'Cybersecurity',
  'System Design',
];

export default function CoursesPage() {
  const { user, isTrainer, isAdmin } = useAuth();
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [selectedStatus, setSelectedStatus] = useState<string>('PUBLISHED');

  const fetchCourses = async () => {
    setLoading(true);
    try {
      const cat = selectedCategory === 'All' ? undefined : selectedCategory;
      const status = isAdmin || isTrainer ? (selectedStatus === 'ALL' ? undefined : selectedStatus) : 'PUBLISHED';
      const data = await api.getCourses(searchQuery || undefined, cat, status);
      setCourses(data);
    } catch (err) {
      console.error('Failed to load courses', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCourses();
  }, [selectedCategory, selectedStatus]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    fetchCourses();
  };

  return (
    <div className="min-h-screen bg-slate-950 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-8">
        {/* Header section */}
        <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4 border-b border-slate-800 pb-8">
          <div>
            <div className="inline-flex items-center space-x-2 text-indigo-400 text-sm font-semibold mb-2">
              <Sparkles className="w-4 h-4" />
              <span>Explore Top-Tier Tech Syllabi</span>
            </div>
            <h1 className="text-3xl font-extrabold text-white tracking-tight sm:text-4xl">
              Course Catalogue
            </h1>
            <p className="mt-2 text-base text-slate-400">
              Discover rigorous enterprise engineering curricula tailored for modern cloud, microservices, and AI stacks.
            </p>
          </div>

          {(isTrainer || isAdmin) && (
            <div>
              <Link
                href="/dashboard/trainer"
                data-testid="create-course-btn"
                className="inline-flex items-center space-x-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white font-medium rounded-xl shadow-lg shadow-indigo-600/30 transition-all text-sm"
              >
                <Plus className="w-4 h-4" />
                <span>Manage & Create Courses</span>
              </Link>
            </div>
          )}
        </div>

        {/* Search and Filters Bar */}
        <div className="bg-slate-900/80 p-4 rounded-2xl border border-slate-800 backdrop-blur-sm flex flex-col md:flex-row gap-4 items-center justify-between">
          <form onSubmit={handleSearchSubmit} className="relative w-full md:w-96" data-testid="course-search-form">
            <input
              type="text"
              placeholder="Search by title, topic, or keyword..."
              data-testid="course-search-input"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white placeholder-slate-400 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
            />
            <Search className="absolute left-3.5 top-3 w-4 h-4 text-slate-400 pointer-events-none" />
          </form>

          {/* Category Chips */}
          <div className="flex flex-wrap items-center gap-2 w-full md:w-auto">
            {CATEGORIES.map((cat) => (
              <button
                key={cat}
                type="button"
                onClick={() => setSelectedCategory(cat)}
                data-testid={`category-filter-${cat.toLowerCase().replace(/[^a-z0-9]/g, '-')}`}
                className={`px-3.5 py-1.5 rounded-lg text-xs font-medium transition-all ${
                  selectedCategory === cat
                    ? 'bg-indigo-600 text-white shadow-md'
                    : 'bg-slate-800 text-slate-400 hover:text-white hover:bg-slate-700'
                }`}
              >
                {cat}
              </button>
            ))}
          </div>

          {(isAdmin || isTrainer) && (
            <div className="flex items-center space-x-2">
              <span className="text-xs text-slate-400">Status:</span>
              <select
                value={selectedStatus}
                onChange={(e) => setSelectedStatus(e.target.value)}
                data-testid="status-filter"
                className="bg-slate-800 border border-slate-700 text-slate-200 text-xs rounded-lg px-2.5 py-1.5 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              >
                <option value="ALL">All Statuses</option>
                <option value="PUBLISHED">Published</option>
                <option value="DRAFT">Draft</option>
                <option value="ARCHIVED">Archived</option>
              </select>
            </div>
          )}
        </div>

        {/* Course Grid */}
        {loading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 animate-pulse" data-testid="courses-loading">
            {[1, 2, 3, 4, 5, 6].map((i) => (
              <div key={i} className="h-72 bg-slate-900 rounded-2xl border border-slate-800"></div>
            ))}
          </div>
        ) : courses.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6" data-testid="courses-grid">
            {courses.map((course) => (
              <CourseCard key={course.id} course={course} />
            ))}
          </div>
        ) : (
          <div className="text-center py-16 bg-slate-900/50 rounded-2xl border border-slate-800" data-testid="courses-empty">
            <BookOpen className="w-12 h-12 text-slate-600 mx-auto mb-4" />
            <h3 className="text-lg font-semibold text-white">No courses found</h3>
            <p className="text-slate-400 text-sm mt-1 max-w-sm mx-auto">
              We couldn't find any courses matching your filter criteria. Try adjusting your search query or category filter.
            </p>
          </div>
        )}
      </div>
    </div>
  );
}
