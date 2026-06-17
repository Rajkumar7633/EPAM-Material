'use client'

import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import Link from 'next/link'
import { ArrowRight, Zap, BookOpen, Code, Cpu, Trash2, BarChart3, Bug } from 'lucide-react'

export default function Home() {
  const features = [
    {
      icon: Trash2,
      title: 'Garbage Collection Deep Dive',
      description: 'Complete theory: fundamentals, generational GC, algorithms, edge cases with real examples',
      href: '/gc-deep-dive',
      badge: 'THEORY'
    },
    {
      icon: Trash2,
      title: 'GC Visualizer (Interactive)',
      description: 'Watch memory allocation and deallocation in real-time with animated visualizations',
      href: '/gc-simulator',
      badge: 'INTERACTIVE'
    },
    {
      icon: Cpu,
      title: 'JVM/JDK/JRE Guide',
      description: 'Deep dive into Java Virtual Machine, Development Kit, and Runtime Environment',
      href: '/jvm-guide',
      badge: 'GUIDE'
    },
    {
      icon: BarChart3,
      title: 'Memory Analysis',
      description: 'Analyze heap structure, generations, and memory usage patterns',
      href: '/memory-analyzer',
      badge: 'VISUALIZATION'
    },
    {
      icon: Code,
      title: 'Java Theory & Fundamentals',
      description: 'Complete deep dive: data types, memory, strings, exceptions, edge cases, advanced topics',
      href: '/java-theory',
      badge: 'THEORY'
    },
    {
      icon: Code,
      title: 'Code Playground',
      description: 'Write Java code and see memory allocation in real-time',
      href: '/code-playground',
      badge: 'INTERACTIVE'
    },
    {
      icon: BookOpen,
      title: 'Java Fundamentals (Quick)',
      description: 'Quick reference: data types, control flow, strings, arrays, and more',
      href: '/fundamentals',
      badge: 'QUICK'
    },
    {
      icon: Zap,
      title: 'GC Algorithm Comparison',
      description: 'Compare Mark-Sweep, Generational, G1, and ZGC algorithms',
      href: '/gc-comparison',
      badge: 'COMPARISON'
    },
    {
      icon: Bug,
      title: 'Edge Cases & Debugging',
      description: 'Real-world gotchas, pitfalls, memory leaks, concurrency issues, and debugging tools',
      href: '/edge-cases',
      badge: 'ADVANCED'
    }
  ]

  return (
    <div className="min-h-screen bg-background dark:bg-background">
      {/* Navigation */}
      <nav className="sticky top-0 z-50 bg-background/95 dark:bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4 flex justify-between items-center">
          <div className="flex items-center gap-2">
            <div className="w-10 h-10 rounded-lg bg-primary dark:bg-accent flex items-center justify-center">
              <Code className="w-6 h-6 text-primary-foreground dark:text-accent-foreground" />
            </div>
            <h1 className="text-2xl font-bold text-foreground dark:text-foreground">JavaLearn Pro</h1>
          </div>
          <div className="flex gap-4">
            <Link href="/dashboard">
              <Button variant="ghost" className="text-foreground dark:text-foreground">Dashboard</Button>
            </Link>
            <Link href="/docs">
              <Button variant="ghost" className="text-foreground dark:text-foreground">Docs</Button>
            </Link>
          </div>
        </div>
      </nav>

      {/* Hero Section */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
        <div className="text-center space-y-8">
          <div className="space-y-4">
            <h2 className="text-5xl md:text-6xl font-bold text-foreground dark:text-foreground text-balance">
              Master Java & Garbage Collection
            </h2>
            <p className="text-xl text-muted-foreground dark:text-muted-foreground max-w-2xl mx-auto">
              Learn Java fundamentals, JVM internals, and garbage collection through interactive visualizations, real-time code execution, and hands-on experiments.
            </p>
          </div>
          <div className="flex gap-4 justify-center">
            <Link href="/gc-simulator">
              <Button size="lg" className="bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground hover:opacity-90">
                Start Learning <ArrowRight className="ml-2 w-4 h-4" />
              </Button>
            </Link>
            <Link href="/docs">
              <Button size="lg" variant="outline" className="text-foreground dark:text-foreground border-border dark:border-border">
                Read Documentation
              </Button>
            </Link>
          </div>
        </div>
      </section>

      {/* Stats Section */}
      <section className="bg-secondary dark:bg-secondary/30 border-y border-border py-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-3 gap-8 text-center">
            <div>
              <div className="text-3xl font-bold text-primary dark:text-accent">50+</div>
              <div className="text-muted-foreground dark:text-muted-foreground">Learning Concepts</div>
            </div>
            <div>
              <div className="text-3xl font-bold text-primary dark:text-accent">12</div>
              <div className="text-muted-foreground dark:text-muted-foreground">Interactive Tools</div>
            </div>
            <div>
              <div className="text-3xl font-bold text-primary dark:text-accent">100+</div>
              <div className="text-muted-foreground dark:text-muted-foreground">Code Examples</div>
            </div>
          </div>
        </div>
      </section>

      {/* Features Grid */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
        <div className="mb-12">
          <h3 className="text-4xl font-bold text-foreground dark:text-foreground mb-4">Learning Tools</h3>
          <p className="text-muted-foreground dark:text-muted-foreground text-lg">
            Interactive tools designed for deep learning and practical understanding
          </p>
        </div>
        
        <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
          {features.map((feature) => {
            const Icon = feature.icon
            return (
              <Link key={feature.href} href={feature.href}>
                <Card className="h-full p-6 bg-card dark:bg-card border-border dark:border-border hover:border-primary dark:hover:border-accent transition-colors cursor-pointer group">
                  <div className="flex items-start justify-between mb-4">
                    <div className="w-12 h-12 rounded-lg bg-primary/10 dark:bg-accent/10 flex items-center justify-center group-hover:bg-primary/20 dark:group-hover:bg-accent/20 transition-colors">
                      <Icon className="w-6 h-6 text-primary dark:text-accent" />
                    </div>
                    <div className="flex items-center gap-2">
                      {feature.badge && (
                        <span className="text-xs font-bold px-2 py-1 rounded bg-primary/20 dark:bg-accent/20 text-primary dark:text-accent whitespace-nowrap">
                          {feature.badge}
                        </span>
                      )}
                      <ArrowRight className="w-5 h-5 text-muted-foreground dark:text-muted-foreground group-hover:text-primary dark:group-hover:text-accent opacity-0 group-hover:opacity-100 transition-all" />
                    </div>
                  </div>
                  <h4 className="text-xl font-semibold text-foreground dark:text-foreground mb-2">{feature.title}</h4>
                  <p className="text-muted-foreground dark:text-muted-foreground text-sm">{feature.description}</p>
                </Card>
              </Link>
            )
          })}
        </div>
      </section>

      {/* CTA Section */}
      <section className="bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
          <div className="text-center space-y-6">
            <h3 className="text-4xl font-bold">Ready to Master Java?</h3>
            <p className="text-lg opacity-90">
              Start with our GC visualizer or dive into any learning module
            </p>
            <Link href="/gc-simulator">
              <Button size="lg" className="bg-primary-foreground dark:bg-accent-foreground text-primary dark:text-accent hover:opacity-90">
                Launch Visualizer <Zap className="ml-2 w-4 h-4" />
              </Button>
            </Link>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-card dark:bg-card border-t border-border py-8">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center text-muted-foreground dark:text-muted-foreground">
          <p>JavaLearn Pro © 2025 - Master Java & Garbage Collection</p>
        </div>
      </footer>
    </div>
  )
}
