'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { useParams, useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { api } from '@/services/api';
import { Assessment, Attempt } from '@/types';
import {
  Award,
  CheckCircle2,
  XCircle,
  Clock,
  ArrowLeft,
  AlertCircle,
  HelpCircle,
  Send,
  RotateCcw,
} from 'lucide-react';

export default function AssessmentPage() {
  const params = useParams();
  const router = useRouter();
  const { user } = useAuth();
  const courseId = Number(params.id);

  const [assessment, setAssessment] = useState<Assessment | null>(null);
  const [attempts, setAttempts] = useState<Attempt[]>([]);
  const [answers, setAnswers] = useState<Record<number, string>>({});
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [latestResult, setLatestResult] = useState<Attempt | null>(null);
  const [error, setError] = useState<string | null>(null);

  const loadAssessmentData = async () => {
    setLoading(true);
    try {
      const data = await api.getAssessment(courseId);
      setAssessment(data);

      if (data && data.id) {
        const myAttempts = await api.getMyAttempts(data.id).catch(() => []);
        setAttempts(myAttempts);
      }
    } catch (err: any) {
      setError(err.message || 'Assessment not found for this course.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!user) {
      router.push('/login');
      return;
    }
    loadAssessmentData();
  }, [courseId, user]);

  const handleSelectOption = (questionId: number, optionKey: string) => {
    setAnswers((prev) => ({
      ...prev,
      [questionId]: optionKey,
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!assessment) return;

    // Check if at least one question is answered
    const questionCount = assessment.questions?.length || 0;
    if (Object.keys(answers).length < questionCount) {
      if (!confirm('You have unanswered questions. Are you sure you want to submit?')) {
        return;
      }
    }

    setSubmitting(true);
    setError(null);
    try {
      const result = await api.submitAttempt(assessment.id, answers);
      setLatestResult(result);
      setAttempts((prev) => [result, ...prev]);
    } catch (err: any) {
      setError(err.message || 'Failed to submit assessment.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleRetake = () => {
    setLatestResult(null);
    setAnswers({});
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  if (error || !assessment) {
    return (
      <div className="min-h-screen bg-slate-950 flex flex-col items-center justify-center text-white px-4">
        <AlertCircle className="w-16 h-16 text-amber-500 mb-4" />
        <h2 className="text-2xl font-bold">No Assessment Available</h2>
        <p className="text-slate-400 mt-2 mb-6">{error || 'This course does not have an active quiz assessment yet.'}</p>
        <Link href={`/courses/${courseId}`} className="px-5 py-2.5 bg-indigo-600 rounded-xl text-white font-medium hover:bg-indigo-500">
          Back to Course
        </Link>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-4xl mx-auto space-y-8">
        {/* Navigation & Header */}
        <div className="flex items-center justify-between border-b border-slate-800 pb-6">
          <Link
            href={`/courses/${courseId}/learn`}
            className="inline-flex items-center space-x-2 text-sm text-slate-400 hover:text-white transition-colors"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Return to Learning Player</span>
          </Link>
          <span className="text-xs bg-indigo-600/20 text-indigo-400 border border-indigo-600/30 px-3 py-1 rounded-full font-semibold">
            Passing Score: {assessment.passingScore}%
          </span>
        </div>

        {/* Assessment Card Header */}
        <div className="bg-slate-900 border border-slate-800 rounded-3xl p-8 shadow-xl space-y-4">
          <div className="flex items-center space-x-3 text-amber-400">
            <Award className="w-8 h-8" />
            <h1 className="text-2xl sm:text-3xl font-extrabold text-white tracking-tight" data-testid="quiz-title">
              {assessment.title}
            </h1>
          </div>
          <p className="text-slate-400 text-sm">
            {assessment.description || 'Test your comprehension of the core modules covered in this course syllabus. Select the best answer for each question.'}
          </p>
          <div className="flex items-center space-x-6 text-xs text-slate-400 pt-2">
            <div className="flex items-center space-x-1.5">
              <HelpCircle className="w-4 h-4 text-indigo-400" />
              <span>{assessment.questions?.length || 0} Questions</span>
            </div>
            <div className="flex items-center space-x-1.5">
              <Clock className="w-4 h-4 text-indigo-400" />
              <span>{assessment.durationMinutes || 30} Minutes Limit</span>
            </div>
          </div>
        </div>

        {/* Result Banner if just submitted */}
        {latestResult && (
          <div
            data-testid="quiz-result-card"
            className={`p-6 rounded-2xl border ${
              latestResult.passed
                ? 'bg-emerald-950/40 border-emerald-500/50 text-emerald-200'
                : 'bg-red-950/40 border-red-500/50 text-red-200'
            } space-y-4`}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-3">
                {latestResult.passed ? (
                  <CheckCircle2 className="w-8 h-8 text-emerald-400" />
                ) : (
                  <XCircle className="w-8 h-8 text-red-400" />
                )}
                <div>
                  <h3 className="text-xl font-bold text-white">
                    {latestResult.passed ? 'Congratulations! You Passed!' : 'Assessment Not Passed'}
                  </h3>
                  <p className="text-xs opacity-80">
                    Your Score: {latestResult.score} / {latestResult.maxScore} ({latestResult.percentage?.toFixed(1)}%)
                  </p>
                </div>
              </div>
              <button
                onClick={handleRetake}
                data-testid="retake-quiz-btn"
                className="inline-flex items-center space-x-2 px-4 py-2 bg-slate-800 hover:bg-slate-700 text-white rounded-xl text-xs font-semibold border border-slate-700 transition-colors"
              >
                <RotateCcw className="w-4 h-4" />
                <span>Retake Quiz</span>
              </button>
            </div>
          </div>
        )}

        {/* Questions Form */}
        {!latestResult && (
          <form onSubmit={handleSubmit} className="space-y-6" data-testid="quiz-form">
            {assessment.questions?.map((q, idx) => {
              const qId = q.id || idx + 1;
              const selected = answers[qId];

              const options = [
                { key: 'A', text: q.optionA },
                { key: 'B', text: q.optionB },
                { key: 'C', text: q.optionC },
                { key: 'D', text: q.optionD },
              ];

              return (
                <div
                  key={qId}
                  className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4 shadow-sm"
                  data-testid={`question-card-${idx}`}
                >
                  <div className="flex items-start justify-between">
                    <h3 className="text-base font-semibold text-white">
                      <span className="text-indigo-400 mr-2">Q{idx + 1}.</span>
                      {q.questionText}
                    </h3>
                    <span className="text-xs text-slate-500 font-mono">{q.points || 1} pt</span>
                  </div>

                  <div className="grid grid-cols-1 gap-2 pt-2">
                    {options.map((opt) => {
                      const isSelected = selected === opt.key;
                      return (
                        <label
                          key={opt.key}
                          onClick={() => handleSelectOption(qId, opt.key)}
                          data-testid={`q-${idx}-opt-${opt.key}`}
                          className={`flex items-center space-x-3 p-3.5 rounded-xl border text-sm transition-all cursor-pointer ${
                            isSelected
                              ? 'bg-indigo-600/20 border-indigo-500 text-white font-medium'
                              : 'bg-slate-800/40 border-slate-800 text-slate-300 hover:bg-slate-800 hover:text-white'
                          }`}
                        >
                          <input
                            type="radio"
                            name={`question-${qId}`}
                            value={opt.key}
                            checked={isSelected}
                            onChange={() => handleSelectOption(qId, opt.key)}
                            className="sr-only"
                          />
                          <span
                            className={`w-6 h-6 rounded-lg flex items-center justify-center text-xs font-bold ${
                              isSelected ? 'bg-indigo-600 text-white' : 'bg-slate-700 text-slate-400'
                            }`}
                          >
                            {opt.key}
                          </span>
                          <span>{opt.text}</span>
                        </label>
                      );
                    })}
                  </div>
                </div>
              );
            })}

            <div className="pt-4">
              <button
                type="submit"
                disabled={submitting}
                data-testid="submit-quiz-btn"
                className="w-full flex items-center justify-center space-x-2 py-3 px-6 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold rounded-xl shadow-lg shadow-indigo-600/30 transition-all text-sm disabled:opacity-50 cursor-pointer"
              >
                <Send className="w-4 h-4" />
                <span>{submitting ? 'Evaluating Responses...' : 'Submit Assessment'}</span>
              </button>
            </div>
          </form>
        )}

        {/* Previous Attempts History */}
        {attempts.length > 0 && (
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
            <h3 className="text-base font-bold text-white flex items-center space-x-2">
              <Clock className="w-4 h-4 text-indigo-400" />
              <span>Previous Attempts History</span>
            </h3>
            <div className="divide-y divide-slate-800">
              {attempts.map((att) => (
                <div key={att.id} className="py-3 flex items-center justify-between text-xs">
                  <div className="space-y-0.5">
                    <div className="flex items-center space-x-2">
                      <span className="font-semibold text-white">Attempt #{att.id}</span>
                      <span
                        className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                          att.passed
                            ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                            : 'bg-red-500/20 text-red-300 border border-red-500/30'
                        }`}
                      >
                        {att.passed ? 'PASSED' : 'FAILED'}
                      </span>
                    </div>
                    <span className="text-slate-500">
                      {att.attemptedAt ? new Date(att.attemptedAt).toLocaleString() : 'Recent'}
                    </span>
                  </div>
                  <div className="text-right">
                    <span className="font-bold text-white text-sm">
                      {att.score}/{att.maxScore}
                    </span>
                    <span className="text-slate-400 ml-1">({att.percentage?.toFixed(1)}%)</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
