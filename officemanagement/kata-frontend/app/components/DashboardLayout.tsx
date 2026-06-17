'use client';

import { useEffect, useState, type ReactNode } from 'react';
import { useRouter, usePathname } from 'next/navigation';
import { useUser } from '../context/UserContext';
import Header from './Header';
import Sidebar from './Sidebar';

interface DashboardLayoutProps {
  children: ReactNode;
  adminOnly?: boolean;
}

export default function DashboardLayout({ children, adminOnly }: DashboardLayoutProps) {
  const { currentUser } = useUser();
  const router = useRouter();
  const pathname = usePathname();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  useEffect(() => {
    if (!currentUser) {
      router.replace('/');
      return;
    }
    if (currentUser.role !== 'admin' && pathname.startsWith('/admin')) {
      router.replace('/dashboard');
    }
  }, [currentUser, router, pathname]);

  if (!currentUser) return null;
  if (currentUser.role !== 'admin' && pathname.startsWith('/admin')) return null;

  return (
    <div className="flex flex-col min-h-screen bg-slate-50">
      <Header onMenuClick={() => setSidebarOpen(true)} />
      <div className="flex flex-1 overflow-hidden">
        <Sidebar isOpen={sidebarOpen} onClose={() => setSidebarOpen(false)} />
        <main className="flex-1 p-5 sm:p-7 overflow-auto">
          {children}
        </main>
      </div>
    </div>
  );
}
