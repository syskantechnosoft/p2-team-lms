'use client';

import React, { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { ShieldAlert, Loader2 } from 'lucide-react';

interface ProtectedRouteProps {
  children: React.ReactNode;
  allowedRoles?: string[];
}

export default function ProtectedRoute({ children, allowedRoles }: ProtectedRouteProps) {
  const { user, role, loading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!loading && !user) {
      router.push('/login');
    }
  }, [user, loading, router]);

  if (loading) {
    return (
      <div className="min-h-[60vh] flex items-center justify-center">
        <Loader2 className="w-8 h-8 text-indigo-500 animate-spin" />
      </div>
    );
  }

  if (!user) {
    return null;
  }

  if (allowedRoles && role && !allowedRoles.includes(role) && !user.roles.some((r) => allowedRoles.includes(r))) {
    return (
      <div className="min-h-[60vh] flex flex-col items-center justify-center text-center px-4">
        <div className="bg-rose-950/40 p-4 rounded-full border border-rose-800/50 mb-4 text-rose-400">
          <ShieldAlert className="w-10 h-10" />
        </div>
        <h2 className="text-xl font-bold text-white mb-2">Access Restricted (HTTP 403)</h2>
        <p className="text-sm text-slate-400 max-w-md mb-6">
          Your current account role <span className="font-mono text-indigo-400">[{role}]</span> does not have authorization to view this enterprise portal section.
        </p>
        <button
          onClick={() => router.push('/')}
          className="text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-white px-4 py-2 rounded-lg transition"
        >
          Return to Home
        </button>
      </div>
    );
  }

  return <>{children}</>;
}
