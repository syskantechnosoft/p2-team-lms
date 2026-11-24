import React from 'react';
import Link from 'next/link';
import { Course } from '@/types';
import { Star, User, BookOpen, Clock } from 'lucide-react';

interface CourseCardProps {
  course: Course;
}

export default function CourseCard({ course }: CourseCardProps) {
  const rating = course.averageRating || 5.0;
  const reviewCount = course.reviewCount || 0;

  return (
    <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden shadow-lg hover:border-indigo-500/50 hover:shadow-indigo-500/10 transition flex flex-col justify-between group">
      <div className="p-5">
        {/* Category & Status */}
        <div className="flex items-center justify-between mb-3">
          <span className="text-xs font-semibold px-2.5 py-1 rounded-full bg-indigo-950 text-indigo-400 border border-indigo-800/50">
            {course.category}
          </span>
          <span className="text-[11px] font-mono text-slate-500 bg-slate-800 px-2 py-0.5 rounded">
            {course.teamId}
          </span>
        </div>

        {/* Title */}
        <Link href={`/courses/${course.id}`}>
          <h3 className="text-lg font-bold text-slate-100 group-hover:text-indigo-400 transition line-clamp-2 mb-2">
            {course.title}
          </h3>
        </Link>

        {/* Description */}
        <p className="text-xs text-slate-400 line-clamp-3 mb-4 leading-relaxed">
          {course.description || 'No description provided.'}
        </p>

        {/* Trainer Info */}
        <div className="flex items-center space-x-2 text-xs text-slate-400 mb-3">
          <User className="w-3.5 h-3.5 text-indigo-400" />
          <span>{course.trainerName || 'Lead Trainer'}</span>
        </div>
      </div>

      <div className="px-5 pb-5 pt-3 border-t border-slate-800/60 bg-slate-900/50 flex items-center justify-between">
        {/* Rating */}
        <div className="flex items-center space-x-1.5 text-xs text-amber-400">
          <Star className="w-4 h-4 fill-amber-400" />
          <span className="font-bold text-slate-200">{rating.toFixed(1)}</span>
          <span className="text-slate-500">({reviewCount})</span>
        </div>

        {/* Action Link */}
        <Link
          href={`/courses/${course.id}`}
          className="text-xs font-semibold bg-indigo-600 hover:bg-indigo-500 text-white px-3.5 py-1.5 rounded-lg shadow-sm transition"
        >
          View Course
        </Link>
      </div>
    </div>
  );
}
