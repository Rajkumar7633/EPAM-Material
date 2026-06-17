'use client';

import { useState, useEffect } from 'react';
import { AdminNavbar } from '@/components/shared/admin-navbar';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Search, Download, Eye, Award } from 'lucide-react';
import { getStoredUser, isAuthenticated } from '@/lib/auth';
import { useRouter } from 'next/navigation';

interface TestResult {
  id: string;
  candidateName: string;
  testTitle: string;
  score: number;
  maxScore: number;
  percentage: number;
  completedAt: string;
  timeSpent: number;
  status: 'Graded' | 'Pending' | 'In Review';
}

export default function ResultsPage() {
  const router = useRouter();
  const user = getStoredUser();
  const [results, setResults] = useState<TestResult[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!isAuthenticated() || user?.role !== 'admin') {
      router.push('/login');
      return;
    }

    // TODO: Fetch results from API
    // Mock data for now
    setResults([
      {
        id: '1',
        candidateName: 'John Doe',
        testTitle: 'React Fundamentals',
        score: 85,
        maxScore: 100,
        percentage: 85,
        completedAt: '2024-04-28',
        timeSpent: 65,
        status: 'Graded',
      },
      {
        id: '2',
        candidateName: 'Jane Smith',
        testTitle: 'React Fundamentals',
        score: 78,
        maxScore: 100,
        percentage: 78,
        completedAt: '2024-04-27',
        timeSpent: 72,
        status: 'Graded',
      },
      {
        id: '3',
        candidateName: 'Mike Johnson',
        testTitle: 'Advanced JavaScript',
        score: 92,
        maxScore: 100,
        percentage: 92,
        completedAt: '2024-04-26',
        timeSpent: 110,
        status: 'In Review',
      },
      {
        id: '4',
        candidateName: 'Sarah Williams',
        testTitle: 'Python Fundamentals',
        score: 0,
        maxScore: 100,
        percentage: 0,
        completedAt: '2024-04-25',
        timeSpent: 45,
        status: 'Pending',
      },
    ]);
    setIsLoading(false);
  }, [router, user]);

  const filteredResults = results.filter(
    (result) =>
      result.candidateName.toLowerCase().includes(searchTerm.toLowerCase()) ||
      result.testTitle.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'Graded':
        return 'bg-accent/20 text-accent-foreground';
      case 'In Review':
        return 'bg-blue-100 text-blue-800';
      case 'Pending':
        return 'bg-yellow-100 text-yellow-800';
      default:
        return 'bg-secondary text-foreground';
    }
  };

  const getScoreColor = (percentage: number) => {
    if (percentage >= 80) return 'text-accent';
    if (percentage >= 60) return 'text-blue-500';
    if (percentage >= 40) return 'text-yellow-600';
    return 'text-destructive';
  };

  return (
    <div className="min-h-screen bg-background">
      <AdminNavbar />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="flex justify-between items-start mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Test Results</h1>
            <p className="text-muted-foreground mt-1">
              View and manage candidate test submissions
            </p>
          </div>
          <Button variant="outline">
            <Download className="w-4 h-4 mr-2" />
            Export Results
          </Button>
        </div>

        {/* Search */}
        <div className="mb-6">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-muted-foreground" />
            <Input
              type="text"
              placeholder="Search by candidate name or test..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-10"
            />
          </div>
        </div>

        {/* Results Table */}
        {isLoading ? (
          <div className="flex items-center justify-center h-96">
            <p className="text-muted-foreground">Loading results...</p>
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
                        Test
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Score
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Time Spent
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Completed
                      </th>
                      <th className="text-left text-sm font-medium text-muted-foreground py-3 px-4">
                        Status
                      </th>
                      <th className="text-right text-sm font-medium text-muted-foreground py-3 px-4">
                        Actions
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredResults.map((result) => (
                      <tr key={result.id} className="border-b border-border hover:bg-secondary/50">
                        <td className="py-4 px-4">
                          <p className="font-medium text-foreground">{result.candidateName}</p>
                        </td>
                        <td className="py-4 px-4">
                          <p className="text-sm text-foreground">{result.testTitle}</p>
                        </td>
                        <td className="py-4 px-4">
                          <div className="flex items-center gap-2">
                            <div className="flex-1">
                              <div className="h-2 bg-secondary rounded-full overflow-hidden">
                                <div
                                  className="h-full bg-primary transition-all"
                                  style={{ width: `${result.percentage}%` }}
                                />
                              </div>
                            </div>
                            <span
                              className={`text-sm font-semibold w-12 text-right ${getScoreColor(
                                result.percentage
                              )}`}
                            >
                              {result.percentage}%
                            </span>
                          </div>
                        </td>
                        <td className="py-4 px-4 text-sm text-muted-foreground">
                          {result.timeSpent} min
                        </td>
                        <td className="py-4 px-4 text-sm text-muted-foreground">
                          {result.completedAt}
                        </td>
                        <td className="py-4 px-4">
                          <span
                            className={`px-3 py-1 rounded-full text-xs font-medium ${getStatusColor(
                              result.status
                            )}`}
                          >
                            {result.status}
                          </span>
                        </td>
                        <td className="py-4 px-4 text-right">
                          <div className="flex items-center justify-end gap-2">
                            <Button variant="ghost" size="sm">
                              <Eye className="w-4 h-4" />
                            </Button>
                            <Button variant="ghost" size="sm">
                              <Award className="w-4 h-4" />
                            </Button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>

                {filteredResults.length === 0 && (
                  <div className="text-center py-12">
                    <p className="text-muted-foreground">
                      {searchTerm ? 'No results found' : 'No test results yet'}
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
