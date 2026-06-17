import React, { useEffect } from 'react';

export default function Toast({ visible, title, message, onClose, duration = 4000, type = 'success' }) {
  useEffect(() => {
    if (!visible) return;
    const t = setTimeout(() => {
      if (onClose) onClose();
    }, duration);
    return () => clearTimeout(t);
  }, [visible, duration, onClose]);

  if (!visible) return null;

  const isError = type === 'error';

  const wrapperCls = isError
    ? 'bg-red-50 border border-red-100'
    : 'bg-green-50 border border-green-100';
  const iconBgCls = isError ? 'bg-red-600' : 'bg-green-600';
  const textCls = isError ? 'text-red-800' : 'text-green-800';
  const btnCls = isError ? 'text-red-800 hover:text-red-900' : 'text-green-800 hover:text-green-900';

  const icon = isError ? (
    // X icon for error
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
    </svg>
  ) : (
    // Checkmark icon for success
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M5 13l4 4L19 7" />
    </svg>
  );

  return (
    <div className="fixed top-6 right-6 z-50 max-w-md">
      <div className={`flex items-start gap-3 ${wrapperCls} rounded-lg p-4 shadow-md`}>
        <div className="flex-shrink-0">
          <div className={`${iconBgCls} text-white rounded-full w-7 h-7 flex items-center justify-center`}>
            {icon}
          </div>
        </div>

        <div className="flex-1">
          <p className={`font-semibold ${textCls}`}>{title}</p>
          <p className={`text-sm ${textCls} mt-1`}>{message}</p>
        </div>

        <button
          onClick={() => onClose && onClose()}
          aria-label="Close notification"
          className={`ml-3 ${btnCls}`}
        >
          <svg xmlns="http://www.w3.org/2000/svg" className="w-5 h-5" viewBox="0 0 20 20" fill="currentColor">
            <path fillRule="evenodd" d="M10 8.586L4.293 2.88 2.88 4.293 8.586 10l-5.706 5.707 1.414 1.414L10 11.414l5.707 5.707 1.414-1.414L11.414 10l5.707-5.707-1.414-1.414L10 8.586z" clipRule="evenodd" />
          </svg>
        </button>
      </div>
    </div>
  );
}
