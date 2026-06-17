import type { TextareaHTMLAttributes } from 'react';

interface TextareaProps extends TextareaHTMLAttributes<HTMLTextAreaElement> {
  label?: string;
  error?: string;
}

export default function Textarea({
  label,
  error,
  id,
  className = '',
  required,
  ...props
}: TextareaProps) {
  const errorId = id ? `${id}-error` : undefined;

  return (
    <div className="flex flex-col gap-1.5">
      {label && (
        <label htmlFor={id} className="text-sm font-medium text-slate-700">
          {label}
          {required && (
            <span className="text-rose-500 ml-0.5" aria-hidden="true">*</span>
          )}
        </label>
      )}
      <textarea
        id={id}
        rows={4}
        required={required}
        aria-required={required}
        aria-invalid={!!error}
        aria-describedby={error && errorId ? errorId : undefined}
        className={`block w-full rounded-lg border px-3 py-2.5 text-sm text-slate-900 placeholder-slate-400 bg-white transition-colors focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-1 focus:border-indigo-500 resize-none ${
          error
            ? 'border-rose-400 bg-rose-50/30'
            : 'border-slate-200 hover:border-slate-300'
        } ${className}`}
        {...props}
      />
      {error && (
        <p id={errorId} role="alert" className="text-xs text-rose-600">
          {error}
        </p>
      )}
    </div>
  );
}
