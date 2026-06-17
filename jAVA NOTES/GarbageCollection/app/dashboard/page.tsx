'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import Link from 'next/link'
import { ArrowRight, CheckCircle, Circle, Lock } from 'lucide-react'

export default function Dashboard() {
  const learningPaths = [
    {
      id: 1,
      title: 'Beginner Path',
      description: 'Start with Java fundamentals and memory management basics',
      modules: [
        { name: 'Data Types & Variables', completed: true },
        { name: 'Control Structures', completed: true },
        { name: 'Arrays & Collections', completed: false },
        { name: 'String Operations', completed: false }
      ]
    },
    {
      id: 2,
      title: 'Intermediate Path',
      description: 'Deep dive into OOP and memory management',
      modules: [
        { name: 'Object-Oriented Programming', completed: false },
        { name: 'Exception Handling', completed: false },
        { name: 'Memory Model Basics', completed: false },
        { name: 'GC Fundamentals', completed: false }
      ]
    },
    {
      id: 3,
      title: 'Advanced Path',
      description: 'Master garbage collection and JVM internals',
      modules: [
        { name: 'Heap Structure Analysis', completed: false },
        { name: 'GC Algorithm Comparison', completed: false },
        { name: 'JVM/JDK/JRE Architecture', completed: false },
        { name: 'Performance Optimization', completed: false }
      ]
    }
  ]

  const recentActivity = [
    { date: 'Today', action: 'Started GC Simulator', icon: '🚀' },
    { date: 'Yesterday', action: 'Completed JVM Guide', icon: '✓' },
    { date: '2 days ago', action: 'Explored Memory Analyzer', icon: '📊' },
    { date: '3 days ago', action: 'Reviewed Fundamentals', icon: '📚' }
  ]

  const resources = [
    {
      title: 'GC Simulator',
      desc: 'Real-time garbage collection visualization',
      href: '/gc-simulator',
      category: 'Interactive Tool'
    },
    {
      title: 'JVM Guide',
      desc: 'Deep dive into JVM, JDK, and JRE',
      href: '/jvm-guide',
      category: 'Reference'
    },
    {
      title: 'Memory Analyzer',
      desc: 'Heap structure and memory patterns',
      href: '/memory-analyzer',
      category: 'Analysis'
    },
    {
      title: 'GC Comparison',
      desc: 'Compare GC algorithms and trade-offs',
      href: '/gc-comparison',
      category: 'Comparison'
    },
    {
      title: 'Code Playground',
      desc: 'Write and execute Java code',
      href: '/code-playground',
      category: 'Practice'
    },
    {
      title: 'Java Fundamentals',
      desc: 'Core Java concepts and patterns',
      href: '/fundamentals',
      category: 'Learning'
    }
  ]

  const stats = [
    { label: 'Topics Learned', value: '24', icon: '📚' },
    { label: 'Code Examples', value: '100+', icon: '💻' },
    { label: 'Time Spent', value: '8h 30m', icon: '⏱️' },
    { label: 'Days Streak', value: '5', icon: '🔥' }
  ]

  return (
    <div className="min-h-screen bg-background dark:bg-background">
      {/* Navigation */}
      <nav className="sticky top-0 z-50 bg-background/95 dark:bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4 flex justify-between items-center">
          <Link href="/" className="flex items-center gap-2 text-foreground dark:text-foreground hover:opacity-80">
            <div className="w-8 h-8 rounded-lg bg-primary dark:bg-accent flex items-center justify-center text-sm font-bold text-primary-foreground dark:text-accent-foreground">
              JL
            </div>
            <span className="font-bold">Learning Dashboard</span>
          </Link>
          <Link href="/" className="text-primary dark:text-accent hover:opacity-80">
            ← Back to Home
          </Link>
        </div>
      </nav>

      {/* Main Content */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="mb-12">
          <h1 className="text-5xl font-bold text-foreground dark:text-foreground mb-2">Welcome Back!</h1>
          <p className="text-xl text-muted-foreground dark:text-muted-foreground">Continue your Java learning journey</p>
        </div>

        {/* Stats Grid */}
        <div className="grid md:grid-cols-4 gap-4 mb-12">
          {stats.map((stat, idx) => (
            <Card key={idx} className="p-6 bg-card dark:bg-card border-border">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-muted-foreground dark:text-muted-foreground text-sm">{stat.label}</p>
                  <p className="text-3xl font-bold text-foreground dark:text-foreground mt-2">{stat.value}</p>
                </div>
                <span className="text-4xl">{stat.icon}</span>
              </div>
            </Card>
          ))}
        </div>

        <div className="grid lg:grid-cols-3 gap-8 mb-12">
          {/* Learning Paths */}
          <div className="lg:col-span-2">
            <h2 className="text-2xl font-bold text-foreground dark:text-foreground mb-6">Learning Paths</h2>
            <div className="space-y-6">
              {learningPaths.map((path) => {
                const completed = path.modules.filter(m => m.completed).length
                const total = path.modules.length
                const progress = (completed / total) * 100

                return (
                  <Card key={path.id} className="p-6 bg-card dark:bg-card border-border">
                    <div className="mb-4">
                      <h3 className="text-lg font-bold text-foreground dark:text-foreground mb-1">{path.title}</h3>
                      <p className="text-sm text-muted-foreground dark:text-muted-foreground">{path.description}</p>
                    </div>

                    <div className="mb-4">
                      <div className="flex justify-between items-center mb-2">
                        <span className="text-xs font-semibold text-muted-foreground dark:text-muted-foreground">
                          Progress: {completed}/{total}
                        </span>
                        <span className="text-xs font-semibold text-primary dark:text-accent">
                          {Math.round(progress)}%
                        </span>
                      </div>
                      <Progress value={progress} className="h-2" />
                    </div>

                    <div className="space-y-2">
                      {path.modules.map((module, idx) => (
                        <div key={idx} className="flex items-center gap-3 text-sm">
                          {module.completed ? (
                            <CheckCircle className="w-5 h-5 text-green-600 dark:text-green-400 flex-shrink-0" />
                          ) : (
                            <Circle className="w-5 h-5 text-muted-foreground dark:text-muted-foreground flex-shrink-0" />
                          )}
                          <span className={module.completed ? 'line-through text-muted-foreground dark:text-muted-foreground' : 'text-foreground dark:text-foreground'}>
                            {module.name}
                          </span>
                        </div>
                      ))}
                    </div>
                  </Card>
                )
              })}
            </div>
          </div>

          {/* Recent Activity */}
          <div>
            <h2 className="text-2xl font-bold text-foreground dark:text-foreground mb-6">Recent Activity</h2>
            <Card className="p-6 bg-card dark:bg-card border-border">
              <div className="space-y-4">
                {recentActivity.map((activity, idx) => (
                  <div key={idx} className="flex items-start gap-3 pb-4 border-b border-border last:border-0 last:pb-0">
                    <span className="text-2xl">{activity.icon}</span>
                    <div className="flex-1">
                      <p className="text-sm font-semibold text-foreground dark:text-foreground">{activity.action}</p>
                      <p className="text-xs text-muted-foreground dark:text-muted-foreground">{activity.date}</p>
                    </div>
                  </div>
                ))}
              </div>
            </Card>
          </div>
        </div>

        {/* Resources */}
        <div>
          <h2 className="text-2xl font-bold text-foreground dark:text-foreground mb-6">Learning Resources</h2>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
            {resources.map((resource, idx) => (
              <Link key={idx} href={resource.href}>
                <Card className="h-full p-6 bg-card dark:bg-card border-border hover:border-primary dark:hover:border-accent transition-colors cursor-pointer group">
                  <div className="flex justify-between items-start mb-3">
                    <Badge variant="outline" className="border-primary dark:border-accent text-xs">
                      {resource.category}
                    </Badge>
                    <ArrowRight className="w-5 h-5 text-muted-foreground dark:text-muted-foreground group-hover:text-primary dark:group-hover:text-accent opacity-0 group-hover:opacity-100 transition-all" />
                  </div>
                  <h3 className="font-semibold text-foreground dark:text-foreground mb-2">{resource.title}</h3>
                  <p className="text-sm text-muted-foreground dark:text-muted-foreground">{resource.desc}</p>
                </Card>
              </Link>
            ))}
          </div>
        </div>

        {/* Next Steps */}
        <Card className="mt-12 p-8 bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground">
          <h2 className="text-2xl font-bold mb-4">Ready to Continue Learning?</h2>
          <p className="mb-6 opacity-90">
            You&apos;re making great progress! Continue with the GC Simulator to see garbage collection in action, or explore the JVM Guide to understand the architecture deeper.
          </p>
          <div className="flex gap-4">
            <Link href="/gc-simulator">
              <button className="px-6 py-2 bg-primary-foreground dark:bg-accent-foreground text-primary dark:text-accent rounded-lg font-semibold hover:opacity-90 transition-opacity">
                Launch GC Simulator
              </button>
            </Link>
            <Link href="/jvm-guide">
              <button className="px-6 py-2 border border-primary-foreground dark:border-accent-foreground text-primary-foreground dark:text-accent-foreground rounded-lg font-semibold hover:bg-primary-foreground/20 dark:hover:bg-accent-foreground/20 transition-colors">
                Read JVM Guide
              </button>
            </Link>
          </div>
        </Card>
      </div>
    </div>
  )
}
