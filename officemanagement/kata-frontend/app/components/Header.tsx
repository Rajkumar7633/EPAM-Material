'use client';

import { useRouter } from 'next/navigation';
import { useUser } from '../context/UserContext';
import Badge from './ui/Badge';
import type { UserRole } from '../lib/types';

const roleBadgeVariant: Record<UserRole, 'indigo' | 'gray'> = {
  admin: 'indigo',
  employee: 'gray',
};

const roleLabel: Record<UserRole, string> = {
  admin: 'Admin',
  employee: 'Employee',
};

interface HeaderProps {
  onMenuClick?: () => void;
}

export default function Header({ onMenuClick }: HeaderProps) {
  const { currentUser, logout } = useUser();
  const router = useRouter();

  const handleLogout = () => {
    logout();
    router.push('/');
  };

  const initials = currentUser?.name
    ? currentUser.name.split(' ').map((n) => n[0]).join('').toUpperCase().slice(0, 2)
    : currentUser?.email?.slice(0, 2).toUpperCase() ?? 'U';

  return (
    <header className="bg-white border-b border-slate-200 px-4 sm:px-6 h-16 flex items-center justify-between shrink-0 z-10">
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={onMenuClick}
          aria-label="Open navigation menu"
          className="lg:hidden w-9 h-9 flex items-center justify-center rounded-lg text-slate-500 hover:text-slate-700 hover:bg-slate-100 transition-colors focus-visible:ring-2 focus-visible:ring-indigo-500"
        >
          <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" aria-hidden="true">
            <line x1="2" y1="4.5" x2="16" y2="4.5"/>
            <line x1="2" y1="9" x2="16" y2="9"/>
            <line x1="2" y1="13.5" x2="16" y2="13.5"/>
          </svg>
        </button>

        <div className="flex items-center gap-2 lg:hidden">
          <div className="w-7 h-7 bg-indigo-600 rounded-lg flex items-center justify-center shrink-0">
            <svg className="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/>
            </svg>
          </div>
          <span className="font-bold text-slate-900 text-sm">OfficeSupply</span>
        </div>
      </div>

      <div className="flex items-center gap-3">
        {currentUser && (
          <>
            <span className="hidden sm:inline text-sm text-slate-500">
              {currentUser.name || currentUser.email}
            </span>
            <Badge variant={roleBadgeVariant[currentUser.role]}>
              {roleLabel[currentUser.role]}
            </Badge>
            <div
              className="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center text-xs font-bold text-indigo-700 select-none"
              aria-hidden="true"
            >
              {initials}
            </div>
          </>
        )}
        <button
          type="button"
          onClick={handleLogout}
          className="text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors px-3 py-1.5 rounded-lg hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-indigo-500"
        >
          Logout
        </button>
      </div>
    </header>
  );
}
