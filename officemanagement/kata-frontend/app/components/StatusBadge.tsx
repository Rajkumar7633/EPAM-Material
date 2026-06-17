import type { RequestStatus } from '../lib/types';

interface StatusBadgeProps {
  status: RequestStatus;
}

const statusConfig: Record<RequestStatus, { label: string; dot: string; className: string }> = {
  PENDING: {
    label: 'Pending',
    dot: 'bg-amber-400',
    className: 'bg-amber-50 text-amber-700 ring-1 ring-amber-200',
  },
  APPROVED: {
    label: 'Approved',
    dot: 'bg-emerald-500',
    className: 'bg-emerald-50 text-emerald-700 ring-1 ring-emerald-200',
  },
  REJECTED: {
    label: 'Rejected',
    dot: 'bg-rose-500',
    className: 'bg-rose-50 text-rose-700 ring-1 ring-rose-200',
  },
};

export default function StatusBadge({ status }: StatusBadgeProps) {
  const { label, dot, className } = statusConfig[status];
  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium ${className}`}
    >
      <span className={`w-1.5 h-1.5 rounded-full ${dot}`} aria-hidden="true" />
      {label}
    </span>
  );
}
