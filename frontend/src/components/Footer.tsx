import React from 'react';
import Link from 'next/link';
import { BookOpen, Shield, Code, Server, Database } from 'lucide-react';

export default function Footer() {
  return (
    <footer className="bg-slate-950 text-slate-400 border-t border-slate-900 py-12">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 grid grid-cols-1 md:grid-cols-4 gap-8">
        {/* Brand */}
        <div className="space-y-3">
          <div className="flex items-center space-x-2 text-white font-bold text-lg">
            <div className="bg-indigo-600 text-white p-1.5 rounded-lg">
              <BookOpen className="w-4 h-4" />
            </div>
            <span>Enterprise LMS</span>
          </div>
          <p className="text-xs text-slate-500 leading-relaxed">
            Enterprise Modular Monolith Learning Management System adhering to Project P2 HLD & LLD blueprints.
          </p>
          <div className="text-xs text-slate-600">
            6 Teams × 6 Associates Model • Single Relational Database
          </div>
        </div>

        {/* Architecture */}
        <div>
          <h3 className="text-sm font-semibold text-slate-200 uppercase tracking-wider mb-3">6 Core Modules</h3>
          <ul className="text-xs space-y-2">
            <li>M1: Identity, Users & Roles</li>
            <li>M2: Course & Curriculum</li>
            <li>M3: Learning Content & Delivery</li>
            <li>M4: Enrolment & Assessment</li>
            <li>M5: Reviews & Learner Feedback</li>
            <li>M6: Notifications & Reporting</li>
          </ul>
        </div>

        {/* Stack & DBs */}
        <div>
          <h3 className="text-sm font-semibold text-slate-200 uppercase tracking-wider mb-3">Multi-DB Support</h3>
          <ul className="text-xs space-y-2">
            <li className="flex items-center space-x-1.5">
              <Database className="w-3.5 h-3.5 text-indigo-400" />
              <span>H2 In-Memory (Test)</span>
            </li>
            <li className="flex items-center space-x-1.5">
              <Database className="w-3.5 h-3.5 text-emerald-400" />
              <span>SQLite JDBC (Dev)</span>
            </li>
            <li className="flex items-center space-x-1.5">
              <Database className="w-3.5 h-3.5 text-sky-400" />
              <span>PostgreSQL (Stage/Prod)</span>
            </li>
            <li className="flex items-center space-x-1.5">
              <Database className="w-3.5 h-3.5 text-amber-400" />
              <span>MySQL 8.x Compatible</span>
            </li>
          </ul>
        </div>

        {/* Quality & Security */}
        <div>
          <h3 className="text-sm font-semibold text-slate-200 uppercase tracking-wider mb-3">Standards & Quality</h3>
          <ul className="text-xs space-y-2">
            <li className="flex items-center space-x-1.5">
              <Shield className="w-3.5 h-3.5 text-rose-400" />
              <span>JWT & Role-Based Access Control</span>
            </li>
            <li className="flex items-center space-x-1.5">
              <Code className="w-3.5 h-3.5 text-violet-400" />
              <span>96%+ Test Coverage (JUnit 5/Mockito)</span>
            </li>
            <li className="flex items-center space-x-1.5">
              <Server className="w-3.5 h-3.5 text-teal-400" />
              <span>Actuator & Swagger UI OpenAPI 3</span>
            </li>
          </ul>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-8 pt-8 border-t border-slate-900 flex flex-col sm:flex-row justify-between items-center text-xs text-slate-600">
        <p>&copy; {new Date().getFullYear()} LMS Enterprise Monolith. Released for Project P2 Cohort Delivery.</p>
        <div className="flex space-x-4 mt-4 sm:mt-0">
          <a href="http://localhost:8080/swagger-ui.html" target="_blank" rel="noopener noreferrer" className="hover:text-slate-400">
            Swagger Docs
          </a>
          <a href="http://localhost:8080/actuator/health" target="_blank" rel="noopener noreferrer" className="hover:text-slate-400">
            Actuator Health
          </a>
        </div>
      </div>
    </footer>
  );
}
