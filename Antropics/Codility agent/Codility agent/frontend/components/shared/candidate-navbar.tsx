'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { Button } from '@/components/ui/button';
import { logout, getStoredUser } from '@/lib/auth';
import { Menu, LogOut, Clock } from 'lucide-react';
import { useState } from 'react';

interface CandidateNavbarProps {
  timeRemaining?: number;
  isTestActive?: boolean;
}

export function CandidateNavbar({ timeRemaining, isTestActive }: CandidateNavbarProps) {
  const router = useRouter();
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const user = getStoredUser();

  const handleLogout = () => {
    logout();
    router.push('/');
  };

  const formatTime = (seconds: number) => {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const secs = seconds % 60;
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
  };

  return (
    <nav className="border-b border-border bg-background sticky top-0 z-50">
      <div className="max-w-6xl mx-auto px-4 sm:px-6">
        <div className="flex justify-between items-center h-14">
          <div className="flex items-center gap-2">
            <div className="w-7 h-7 bg-primary rounded flex items-center justify-center">
              <span className="text-primary-foreground font-bold text-xs">CA</span>
            </div>
            <span className="text-sm font-semibold text-foreground hidden sm:inline">
              {isTestActive ? 'Test' : 'Portal'}
            </span>
          </div>

          {isTestActive && timeRemaining !== undefined && (
            <div className="hidden sm:flex items-center gap-1 px-3 py-1 bg-secondary rounded text-xs">
              <Clock className="w-3 h-3 text-primary" />
              <span className="font-mono font-semibold">{formatTime(timeRemaining)}</span>
            </div>
          )}

          <div className="flex items-center gap-3">
            {user && <span className="text-xs text-muted-foreground hidden sm:inline">{user.name}</span>}
            <Button size="sm" variant="ghost" onClick={handleLogout} className="hidden sm:flex text-xs">
              <LogOut className="w-3 h-3 mr-1" />
              Exit
            </Button>

            <button onClick={() => setIsMenuOpen(!isMenuOpen)} className="md:hidden p-1 hover:bg-secondary rounded">
              <Menu className="w-4 h-4" />
            </button>
          </div>
        </div>

        {isMenuOpen && (
          <div className="md:hidden pb-3 space-y-1 border-t border-border pt-3">
            {isTestActive && timeRemaining !== undefined && (
              <div className="px-3 py-2 bg-secondary rounded text-xs flex items-center gap-2">
                <Clock className="w-3 h-3" />
                <span className="font-mono">{formatTime(timeRemaining)}</span>
              </div>
            )}
            {user && <div className="px-3 py-1 text-xs text-muted-foreground">{user.name}</div>}
            <Button size="xs" onClick={handleLogout} className="w-full text-xs">
              Exit
            </Button>
          </div>
        )}
      </div>
    </nav>
  );
}
