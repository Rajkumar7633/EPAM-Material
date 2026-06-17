'use client';

import { useState, useEffect } from 'react';
import { AdminNavbar } from '@/components/shared/admin-navbar';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Plus, Search, Edit2, Trash2, Eye } from 'lucide-react';
import Link from 'next/link';
import { getStoredUser, isAuthenticated } from '@/lib/auth';
import { useRouter } from 'next/navigation';

interface TestItem {
  id: string;
  title: string;
  description: string;
  difficulty: 'Easy' | 'Medium' | 'Hard';
  questionCount: number;
  duration: number;
  createdAt: string;
  status: 'Active' | 'Draft' | 'Archived';
}

export default function TestsPage() {
  const router = useRouter();
  const user = getStoredUser();
  const [tests, setTests] = useState<TestItem[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!isAuthenticated() || user?.role !== 'admin') {
      router.push('/login');
      return;
    }

    // TODO: Fetch tests from API
    // Mock data for now
    setTests([
      {
        id: '1',
        title: 'React Fundamentals',
        description: 'Test candidates on React basics',
        difficulty: 'Medium',
        questionCount: 10,
        duration: 90,
        createdAt: '2024-04-15',
        status: 'Active',
      },
      {
        id: '2',
        title: 'Advanced JavaScript',
        description: 'Deep dive into ES6+ features',
        difficulty: 'Hard',
        questionCount: 15,
        duration: 120,
        createdAt: '2024-04-10',
        status: 'Active',
      },
      {
        id: '3',
        title: 'Python Fundamentals',
        description: 'Basic Python programming',
        difficulty: 'Easy',
        questionCount: 8,
        duration: 60,
        createdAt: '2024-04-05',
        status: 'Active',
      },
    ]);
    setIsLoading(false);
  }, [router, user]);

  const filteredTests = tests.filter(
    (test) =>
      test.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
      test.description.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const getDifficultyColor = (difficulty: string) => {
    switch (difficulty) {
      case 'Easy':
        return 'bg-green-100 text-green-800';
      case 'Medium':
        return 'bg-yellow-100 text-yellow-800';
      case 'Hard':
        return 'bg-red-100 text-red-800';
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
            <h1 className="text-3xl font-bold text-foreground">Tests</h1>
            <p className="text-muted-foreground mt-1">
              Create and manage coding assessments
            </p>
          </div>
          <Link href="/admin/tests/new">
            <Button>
              <Plus className="w-4 h-4 mr-2" />
              New Test
            </Button>
          </Link>
        </div>

        {/* Search */}
        <div className="mb-6">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-muted-foreground" />
            <Input
              type="text"
              placeholder="Search tests..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-10"
            />
          </div>
        </div>

        {/* Tests List */}
        {isLoading ? (
          <div className="flex items-center justify-center h-96">
            <p className="text-muted-foreground">Loading tests...</p>
          </div>
        ) : filteredTests.length === 0 ? (
          <Card>
            <CardContent className="pt-12 pb-12 text-center">
              <p className="text-muted-foreground mb-4">
                {searchTerm ? 'No tests found matching your search' : 'No tests created yet'}
              </p>
              <Link href="/admin/tests/new">
                <Button>Create First Test</Button>
              </Link>
            </CardContent>
          </Card>
        ) : (
          <div className="space-y-4">
            {filteredTests.map((test) => (
              <Card key={test.id} className="hover:shadow-lg transition-shadow">
                <CardContent className="pt-6">
                  <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-3 mb-2">
                        <h3 className="text-lg font-semibold text-foreground">{test.title}</h3>
                        <span
                          className={`px-2 py-1 rounded text-xs font-medium ${getDifficultyColor(
                            test.difficulty
                          )}`}
                        >
                          {test.difficulty}
                        </span>
                        <span
                          className={`px-2 py-1 rounded text-xs font-medium ${
                            test.status === 'Active'
                              ? 'bg-accent/20 text-accent-foreground'
                              : 'bg-secondary text-foreground'
                          }`}
                        >
                          {test.status}
                        </span>
                      </div>
                      <p className="text-sm text-muted-foreground mb-2">{test.description}</p>
                      <div className="flex gap-6 text-sm text-muted-foreground">
                        <span>
                          <strong>{test.questionCount}</strong> Questions
                        </span>
                        <span>
                          <strong>{test.duration}</strong> Minutes
                        </span>
                        <span>Created {test.createdAt}</span>
                      </div>
                    </div>

                    <div className="flex items-center gap-2">
                      <Link href={`/admin/tests/${test.id}`}>
                        <Button variant="outline" size="sm">
                          <Edit2 className="w-4 h-4 mr-1" />
                          Edit
                        </Button>
                      </Link>
                      <Button variant="outline" size="sm">
                        <Eye className="w-4 h-4 mr-1" />
                        Preview
                      </Button>
                      <Button variant="ghost" size="sm" className="text-destructive hover:text-destructive">
                        <Trash2 className="w-4 h-4" />
                      </Button>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
