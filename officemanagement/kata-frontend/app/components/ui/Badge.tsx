import type { ReactNode } from 'react';

type BadgeVariant = 'gray' | 'blue' | 'green' | 'red' | 'yellow' | 'purple' | 'indigo';

interface BadgeProps {
  variant?: BadgeVariant;
  children: ReactNode;
}

const variantStyles: Record<BadgeVariant, string> = {
  gray:   'bg-slate-100 text-slate-600 ring-1 ring-slate-200',
  blue:   'bg-blue-50 text-blue-700 ring-1 ring-blue-200',
  green:  'bg-emerald-50 text-emerald-700 ring-1 ring-emerald-200',
  red:    'bg-rose-50 text-rose-700 ring-1 ring-rose-200',
  yellow: 'bg-amber-50 text-amber-700 ring-1 ring-amber-200',
  purple: 'bg-purple-50 text-purple-700 ring-1 ring-purple-200',
  indigo: 'bg-indigo-50 text-indigo-700 ring-1 ring-indigo-200',
};

export default function Badge({ variant = 'gray', children }: BadgeProps) {
  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${variantStyles[variant]}`}
    >
      {children}
    </span>
  );
}
