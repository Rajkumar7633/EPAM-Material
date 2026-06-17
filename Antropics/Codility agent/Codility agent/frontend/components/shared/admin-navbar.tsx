'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { Button } from '@/components/ui/button';
import { logout } from '@/lib/auth';
import { Menu, LogOut, Settings } from 'lucide-react';
import { useState } from 'react';

export function AdminNavbar() {
  const router = useRouter();
  const [isMenuOpen, setIsMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    router.push('/');
  };

  return (
    <nav className="border-b border-border bg-background">
      <div className="max-w-6xl mx-auto px-4 sm:px-6">
        <div className="flex justify-between items-center h-14">
          <div className="flex items-center gap-2">
            <div className="w-7 h-7 bg-primary rounded flex items-center justify-center">
              <span className="text-primary-foreground font-bold text-xs">CA</span>
            </div>
            <span className="text-sm font-semibold text-foreground hidden sm:inline">Admin</span>
          </div>

          <div className="hidden md:flex items-center gap-6">
            <Link href="/admin" className="text-xs font-medium text-foreground hover:text-primary">
              Dashboard
            </Link>
            <Link href="/admin/questions" className="text-xs font-medium text-foreground hover:text-primary">
              Questions
            </Link>
            <Link href="/admin/assessments" className="text-xs font-medium text-foreground hover:text-primary">
              Assessments
            </Link>
            <Link href="/admin/analytics" className="text-xs font-medium text-foreground hover:text-primary">
              Analytics
            </Link>
          </div>

          <div className="flex items-center gap-3">
            <Button
              variant="ghost"
              size="sm"
              onClick={handleLogout}
              className="hidden sm:flex text-xs"
            >
              <LogOut className="w-3 h-3 mr-1" />
              Logout
            </Button>

            <button
              onClick={() => setIsMenuOpen(!isMenuOpen)}
              className="md:hidden p-1 hover:bg-secondary rounded"
            >
              <Menu className="w-4 h-4" />
            </button>
          </div>
        </div>

        {isMenuOpen && (
          <div className="md:hidden pb-3 space-y-1 border-t border-border pt-3">
            <Link href="/admin" className="block px-3 py-2 rounded text-xs font-medium hover:bg-secondary">
              Dashboard
            </Link>
            <Link href="/admin/questions" className="block px-3 py-2 rounded text-xs font-medium hover:bg-secondary">
              Questions
            </Link>
            <Link href="/admin/assessments" className="block px-3 py-2 rounded text-xs font-medium hover:bg-secondary">
              Assessments
            </Link>
            <Link href="/admin/analytics" className="block px-3 py-2 rounded text-xs font-medium hover:bg-secondary">
              Analytics
            </Link>
            <Button size="xs" onClick={handleLogout} className="w-full text-xs">
              Logout
            </Button>
          </div>
        )}
      </div>
    </nav>
  );
}
