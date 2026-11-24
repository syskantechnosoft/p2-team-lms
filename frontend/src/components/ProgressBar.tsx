import React from 'react';

interface ProgressBarProps {
  progress: number;
  showText?: boolean;
  showPercentage?: boolean;
  size?: 'sm' | 'md' | 'lg';
}

export default function ProgressBar({
  progress,
  showText = true,
  showPercentage,
  size = 'md',
}: ProgressBarProps) {
  const clamped = Math.min(100, Math.max(0, Math.round(progress)));
  const displayLabel = showPercentage !== undefined ? showPercentage : showText;

  const heightClasses = {
    sm: 'h-1.5',
    md: 'h-2.5',
    lg: 'h-4',
  }[size];

  return (
    <div className="w-full">
      {displayLabel && (
        <div className="flex justify-between items-center text-xs font-semibold mb-1">
          <span className="text-slate-400">Progress</span>
          <span className={clamped === 100 ? 'text-emerald-400' : 'text-indigo-400'}>
            {clamped}%
          </span>
        </div>
      )}
      <div className={`w-full bg-slate-800 rounded-full overflow-hidden ${heightClasses}`}>
        <div
          className={`h-full transition-all duration-500 rounded-full ${
            clamped === 100 ? 'bg-emerald-500' : 'bg-gradient-to-r from-indigo-500 to-cyan-400'
          }`}
          style={{ width: `${clamped}%` }}
        />
      </div>
    </div>
  );
}
