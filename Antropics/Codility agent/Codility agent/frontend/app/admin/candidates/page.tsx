'use client';

import { useState, useEffect } from 'react';
import { AdminNavbar } from '@/components/shared/admin-navbar';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Plus, Search, Mail, Trash2, MessageSquare } from 'lucide-react';
import { getStoredUser, isAuthenticated } from '@/lib/auth';
import { useRouter } from 'next/navigation';

interface Candidate {
  id: string;
  name: string;
  email: string;
  status: 'Invited' | 'In Progress' | 'Completed';
  testsCompleted: number;
  averageScore: number;
  joinedAt: string;
}

export default function CandidatesPage() {
  const router = useRouter();
  const user = getStoredUser();
  const [candidates, setCandidates] = useState<Candidate[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!isAuthenticated() || user?.role !== 'admin') {
      router.push('/login');
      return;
    }

    // TODO: Fetch candidates from API
    // Mock data for now
    setCandidates([
      {
        id: '1',
        name: 'John Doe',
        email: 'john.doe@example.com',
        status: 'Completed',
        testsCompleted: 3,
        averageScore: 85,
        joinedAt: '2024-03-15',
      },
      {
        id: '2',
        name: 'Jane Smith',
        email: 'jane.smith@example.com',
        status: 'In Progress',
        testsCompleted: 1,
        averageScore: 78,
        joinedAt: '2024-04-01',
      },
      {
        id: '3',
        name: 'Mike Johnson',
        email: 'mike.j@example.com',
        status: 'Invited',
        testsCompleted: 0,
        averageScore: 0,
        joinedAt: '2024-04-20',
      },
      {
        id: '4',
        name: 'Sarah Williams',
        email: 'sarah.w@example.com',
        status: 'Completed',
        testsCompleted: 2,
        averageScore: 92,
        joinedAt: '2024-03-22',
      },
    ]);
    setIsLoading(false);
  }, [router, user]);

  const filteredCandidates = candidates.filter(
    (candidate) =>
      candidate.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      candidate.email.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'Completed':
        return 'bg-accent/20 text-accent-foreground';
      case 'In Progress':
        return 'bg-blue-100 text-blue-800';
      case 'Invited':
        return 'bg-secondary text-foreground';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <AdminNavbar />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="flex justify-between items-start mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Candidates</h1>
            <p className="text-muted-foreground mt-1">
              Manage test candidates and track their progress
            </p>
          </div>
          <Button>
            <Plus className="w-4 h-4 mr-2" />
            Invite Candidate
          </Button>
        </div>

        {/* Search */}
        <div className="mb-6">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-muted-foreground" />
            <Input
              type="text"
              placeholder="Search by name or email..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-10"
            />
          </div>
        </div>

        {/* Candidates Table */}
        {isLoading ? (
          <div className="flex items-center justify-center h-96">
            <p className="text-muted-foreground">Loading candidates...</p>
          </div>
        ) : (
          <Card>
            <CardContent className="pt-6">
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="border-b border-border">
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Candidate
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Status
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Tests Completed
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Avg Score
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Joined
                      </th>
                      <th className="text-right text-sm font-medium text-muted-foreground py-3 px-4">
                        Actions
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredCandidates.map((candidate) => (
                      <tr key={candidate.id} className="border-b border-border hover:bg-secondary/50">
                        <td className="py-4 px-4">
                          <div>
                            <p className="font-medium text-foreground">{candidate.name}</p>
                            <p className="text-sm text-muted-foreground">{candidate.email}</p>
                          </div>
                        </td>
                        <td className="py-4 px-4">
                          <span
                            className={`px-3 py-1 rounded-full text-xs font-medium ${getStatusColor(
                              candidate.status
                            )}`}
                          >
                            {candidate.status}
                          </span>
                        </td>
                        <td className="py-4 px-4 text-sm text-foreground">
                          {candidate.testsCompleted}
                        </td>
                        <td className="py-4 px-4 text-sm text-foreground">
                          {candidate.averageScore > 0 ? `${candidate.averageScore}%` : '—'}
                        </td>
                        <td className="py-4 px-4 text-sm text-muted-foreground">
                          {candidate.joinedAt}
                        </td>
                        <td className="py-4 px-4 text-right">
                          <div className="flex items-center justify-end gap-2">
                            <Button variant="ghost" size="sm">
                              <Mail className="w-4 h-4" />
                            </Button>
                            <Button variant="ghost" size="sm">
                              <MessageSquare className="w-4 h-4" />
                            </Button>
                            <Button
                              variant="ghost"
                              size="sm"
                              className="text-destructive hover:text-destructive"
                            >
                              <Trash2 className="w-4 h-4" />
                            </Button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>

                {filteredCandidates.length === 0 && (
                  <div className="text-center py-12">
                    <p className="text-muted-foreground">
                      {searchTerm ? 'No candidates found' : 'No candidates yet'}
                    </p>
                  </div>
                )}
              </div>
            </CardContent>
          </Card>
        )}
      </main>
    </div>
  );
}
