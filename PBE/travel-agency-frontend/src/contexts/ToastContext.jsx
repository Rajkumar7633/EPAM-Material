import React, { createContext, useCallback, useState } from 'react';
import Toast from '../components/Toast';

export const ToastContext = createContext({
  showToast: () => {},
});

export function ToastProvider({ children }) {
  const [toast, setToast] = useState({ visible: false, title: '', message: '', duration: 4000, type: 'success' });

  const showToast = useCallback(({ title = '', message = '', duration = 4000, type = 'success' }) => {
    setToast({ visible: true, title, message, duration, type });
  }, []);

  const hideToast = useCallback(() => {
    setToast((t) => ({ ...t, visible: false }));
  }, []);

  return (
    <ToastContext.Provider value={{ showToast }}>
      {children}
      <Toast
        visible={toast.visible}
        title={toast.title}
        message={toast.message}
        duration={toast.duration}
        type={toast.type}
        onClose={hideToast}
      />
    </ToastContext.Provider>
  );
}
