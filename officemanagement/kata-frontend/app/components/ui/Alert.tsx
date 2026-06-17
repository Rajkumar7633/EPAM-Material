'use client';

import { useEffect, useState, type ReactNode } from 'react';

type AlertVariant = 'success' | 'warning' | 'error' | 'info';

interface AlertProps {
  variant?: AlertVariant;
  children: ReactNode;
  /** If set, the alert auto-dismisses after this many milliseconds. */
  autoDismissMs?: number;
  onDismiss?: () => void;
  className?: string;
}

const styles: Record<AlertVariant, { wrapper: string; icon: string }> = {
  success: {
    wrapper: 'bg-green-50 border-green-200 text-green-800',
    icon: '✓',
  },
  warning: {
    wrapper: 'bg-yellow-50 border-yellow-200 text-yellow-800',
    icon: '⚠',
  },
  error: {
    wrapper: 'bg-red-50 border-red-200 text-red-800',
    icon: '✕',
  },
  info: {
    wrapper: 'bg-blue-50 border-blue-200 text-blue-800',
    icon: 'ℹ',
  },
};

/**
 * Page-level feedback banner.
 *
 * @example
 * <Alert variant="success" autoDismissMs={3000}>Request submitted!</Alert>
 */
export default function Alert({
  variant = 'info',
  children,
  autoDismissMs,
  onDismiss,
  className = '',
}: AlertProps) {
  const [visible, setVisible] = useState(true);
  const { wrapper, icon } = styles[variant];

  useEffect(() => {
    if (!autoDismissMs) return;
    const t = setTimeout(() => {
      setVisible(false);
      onDismiss?.();
    }, autoDismissMs);
    return () => clearTimeout(t);
  }, [autoDismissMs, onDismiss]);

  if (!visible) return null;

  return (
    <div
      role="alert"
      aria-live="polite"
      className={`flex items-start gap-3 p-4 rounded-md border text-sm ${wrapper} ${className}`}
    >
      <span className="font-bold shrink-0 mt-0.5" aria-hidden="true">
        {icon}
      </span>
      <span className="flex-1">{children}</span>
      <button
        type="button"
        onClick={() => {
          setVisible(false);
          onDismiss?.();
        }}
        aria-label="Dismiss"
        className="shrink-0 opacity-60 hover:opacity-100 transition-opacity font-bold"
      >
        ×
      </button>
    </div>
  );
}
