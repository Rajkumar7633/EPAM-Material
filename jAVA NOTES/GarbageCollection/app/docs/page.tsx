'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import Link from 'next/link'
import { ChevronRight } from 'lucide-react'

export default function Docs() {
  const sections = [
    {
      title: 'Getting Started',
      icon: '🚀',
      subsections: [
        { name: 'Introduction to Java', link: '/fundamentals' },
        { name: 'Understanding Memory', link: '/memory-analyzer' },
        { name: 'Your First Program', link: '/code-playground' }
      ]
    },
    {
      title: 'Java Fundamentals',
      icon: '📚',
      subsections: [
        { name: 'Data Types & Variables', link: '/fundamentals#data-types' },
        { name: 'Control Structures', link: '/fundamentals#control-flow' },
        { name: 'Arrays & Collections', link: '/fundamentals#arrays' },
        { name: 'Strings', link: '/fundamentals#strings' },
        { name: 'Object-Oriented Programming', link: '/fundamentals#oop' },
        { name: 'Exception Handling', link: '/fundamentals#exceptions' }
      ]
    },
    {
      title: 'JVM & Environment',
      icon: '⚙️',
      subsections: [
        { name: 'JVM Architecture', link: '/jvm-guide' },
        { name: 'JDK vs JRE', link: '/jvm-guide' },
        { name: 'Bytecode & Compilation', link: '/jvm-guide' },
        { name: 'Class Loading', link: '/jvm-guide' }
      ]
    },
    {
      title: 'Memory Management',
      icon: '💾',
      subsections: [
        { name: 'Stack vs Heap', link: '/memory-analyzer' },
        { name: 'Heap Structure', link: '/memory-analyzer' },
        { name: 'Garbage Collection Basics', link: '/gc-simulator' },
        { name: 'Memory Leaks', link: '/memory-analyzer' },
        { name: 'Metaspace', link: '/memory-analyzer' }
      ]
    },
    {
      title: 'Garbage Collection',
      icon: '🗑️',
      subsections: [
        { name: 'GC Fundamentals', link: '/gc-simulator' },
        { name: 'Young Generation GC', link: '/gc-simulator' },
        { name: 'Old Generation GC', link: '/gc-simulator' },
        { name: 'GC Algorithms', link: '/gc-comparison' },
        { name: 'Generational Hypothesis', link: '/memory-analyzer' },
        { name: 'Pause Time Analysis', link: '/gc-simulator' }
      ]
    },
    {
      title: 'Advanced Topics',
      icon: '🔬',
      subsections: [
        { name: 'Mark-Sweep Algorithm', link: '/gc-comparison' },
        { name: 'G1 Garbage Collector', link: '/gc-comparison' },
        { name: 'ZGC (Low Latency)', link: '/gc-comparison' },
        { name: 'Performance Tuning', link: '/gc-comparison' },
        { name: 'JVM Flags & Options', link: '/jvm-guide' }
      ]
    }
  ]

  const faqItems = [
    {
      q: 'What is the difference between JVM, JDK, and JRE?',
      a: 'JVM (Java Virtual Machine) is the runtime that executes bytecode. JRE (Java Runtime Environment) includes the JVM and standard libraries for running Java programs. JDK (Java Development Kit) includes the JRE plus development tools like the compiler (javac) and debugger.'
    },
    {
      q: 'When does garbage collection happen?',
      a: 'GC runs automatically when the JVM detects that memory is running low or when certain thresholds are met. You can suggest GC with System.gc(), but the JVM may ignore it. Modern GC algorithms run concurrently with application threads to minimize pauses.'
    },
    {
      q: 'What is the difference between Stack and Heap?',
      a: 'Stack stores primitive values and references, with automatic memory management via scope. Heap stores objects and is managed by garbage collection. Stack is per-thread, while heap is shared. Stack operations are faster but limited in size.'
    },
    {
      q: 'What causes memory leaks in Java?',
      a: 'Memory leaks occur when objects are no longer needed but remain reachable from GC roots. Common causes: static collections holding references, listeners not being unregistered, circular references, and thread-local variables in thread pools.'
    },
    {
      q: 'What is generational garbage collection?',
      a: 'The generational hypothesis assumes most objects die young. The heap is divided into young and old generations. Young generation GC runs frequently and is fast. Old generation GC is rare but slower. This approach optimizes overall GC performance.'
    },
    {
      q: 'What JVM flags should I use for tuning GC?',
      a: 'Common flags: -Xmx (max heap), -Xms (initial heap), -XX:+UseG1GC (use G1), -XX:MaxGCPauseMillis (target pause), -XX:NewRatio (young:old size ratio). Start with defaults and tune only if performance is an issue.'
    },
    {
      q: 'How can I monitor garbage collection?',
      a: 'Use tools like jstat, jconsole, JProfiler, or YourKit to monitor GC activity. Enable GC logs with -Xlog:gc* (Java 9+) or -XX:+PrintGCDetails (older versions). Watch for frequent pauses or high heap usage.'
    },
    {
      q: 'What is the difference between String, StringBuilder, and StringBuffer?',
      a: 'String is immutable - each modification creates a new object. StringBuilder is mutable and fast, but not thread-safe. StringBuffer is mutable and thread-safe but slower. Use StringBuilder for most cases unless you need thread safety.'
    }
  ]

  const quickStart = [
    {
      step: 1,
      title: 'Explore the Basics',
      desc: 'Start with Java Fundamentals to understand data types, control flow, and OOP concepts.',
      action: 'Go to Fundamentals',
      link: '/fundamentals'
    },
    {
      step: 2,
      title: 'Understand Memory',
      desc: 'Learn about Stack vs Heap, heap structure, and how memory is organized.',
      action: 'Visit Memory Analyzer',
      link: '/memory-analyzer'
    },
    {
      step: 3,
      title: 'See GC in Action',
      desc: 'Use the GC Simulator to watch garbage collection in real-time with visualizations.',
      action: 'Launch GC Simulator',
      link: '/gc-simulator'
    },
    {
      step: 4,
      title: 'Compare Algorithms',
      desc: 'Study different GC algorithms and understand their trade-offs and best use cases.',
      action: 'Compare Algorithms',
      link: '/gc-comparison'
    },
    {
      step: 5,
      title: 'Practice Coding',
      desc: 'Write Java code in the playground and observe memory allocation patterns.',
      action: 'Open Playground',
      link: '/code-playground'
    },
    {
      step: 6,
      title: 'Master the JVM',
      desc: 'Deep dive into JVM architecture, JDK tools, and advanced optimization techniques.',
      action: 'Read JVM Guide',
      link: '/jvm-guide'
    }
  ]

  return (
    <div className="min-h-screen bg-background dark:bg-background">
      {/* Navigation */}
      <nav className="sticky top-0 z-50 bg-background/95 dark:bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <Link href="/" className="text-primary dark:text-accent hover:opacity-80">
            ← Back to Home
          </Link>
        </div>
      </nav>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        {/* Header */}
        <div className="mb-16">
          <h1 className="text-5xl font-bold text-foreground dark:text-foreground mb-4">Documentation</h1>
          <p className="text-xl text-muted-foreground dark:text-muted-foreground">
            Complete guide to Java, Garbage Collection, and JVM internals
          </p>
        </div>

        {/* NEW: Theory Pages Alert */}
        <section className="mb-16">
          <Card className="p-6 bg-primary/10 dark:bg-accent/10 border-2 border-primary dark:border-accent">
            <h2 className="text-2xl font-bold text-primary dark:text-accent mb-3">NEW: Comprehensive Theory Pages</h2>
            <p className="text-sm text-foreground dark:text-foreground mb-4">
              We've added detailed theory explanations covering every concept with edge cases, real-world examples, and debugging tips:
            </p>
            <div className="grid md:grid-cols-2 gap-4">
              <Link href="/gc-deep-dive" className="flex items-center gap-2 text-primary dark:text-accent hover:opacity-80 font-semibold">
                <ChevronRight className="w-4 h-4" />
                GC Deep Dive (Complete Theory + Edge Cases)
              </Link>
              <Link href="/java-theory" className="flex items-center gap-2 text-primary dark:text-accent hover:opacity-80 font-semibold">
                <ChevronRight className="w-4 h-4" />
                Java Theory & Fundamentals (All Topics)
              </Link>
              <Link href="/edge-cases" className="flex items-center gap-2 text-primary dark:text-accent hover:opacity-80 font-semibold">
                <ChevronRight className="w-4 h-4" />
                Edge Cases & Debugging (Real Problems)
              </Link>
              <Link href="/content-map" className="flex items-center gap-2 text-primary dark:text-accent hover:opacity-80 font-semibold">
                <ChevronRight className="w-4 h-4" />
                Complete Content Map (All Resources)
              </Link>
            </div>
          </Card>
        </section>

        {/* Quick Start Path */}
        <section className="mb-16">
          <h2 className="text-3xl font-bold text-foreground dark:text-foreground mb-8">Quick Start Learning Path</h2>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
            {quickStart.map((item) => (
              <Link key={item.step} href={item.link}>
                <Card className="p-6 bg-card dark:bg-card border-border hover:border-primary dark:hover:border-accent transition-colors h-full group cursor-pointer">
                  <div className="flex items-start justify-between mb-4">
                    <div className="w-10 h-10 rounded-lg bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground flex items-center justify-center font-bold">
                      {item.step}
                    </div>
                    <ChevronRight className="w-5 h-5 text-muted-foreground dark:text-muted-foreground group-hover:text-primary dark:group-hover:text-accent opacity-0 group-hover:opacity-100 transition-all" />
                  </div>
                  <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-2">{item.title}</h3>
                  <p className="text-sm text-muted-foreground dark:text-muted-foreground mb-4">{item.desc}</p>
                  <Badge className="bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground text-xs">
                    {item.action}
                  </Badge>
                </Card>
              </Link>
            ))}
          </div>
        </section>

        {/* Documentation Sections */}
        <section className="mb-16">
          <h2 className="text-3xl font-bold text-foreground dark:text-foreground mb-8">Documentation</h2>
          <div className="grid md:grid-cols-2 gap-8">
            {sections.map((section, idx) => (
              <Card key={idx} className="p-6 bg-card dark:bg-card border-border">
                <div className="flex items-center gap-3 mb-4">
                  <span className="text-3xl">{section.icon}</span>
                  <h3 className="text-xl font-bold text-foreground dark:text-foreground">{section.title}</h3>
                </div>
                <ul className="space-y-2">
                  {section.subsections.map((sub, subIdx) => (
                    <li key={subIdx}>
                      <Link 
                        href={sub.link}
                        className="text-primary dark:text-accent hover:opacity-80 flex items-center gap-2 text-sm"
                      >
                        <ChevronRight className="w-4 h-4" />
                        {sub.name}
                      </Link>
                    </li>
                  ))}
                </ul>
              </Card>
            ))}
          </div>
        </section>

        {/* FAQ */}
        <section className="mb-16">
          <h2 className="text-3xl font-bold text-foreground dark:text-foreground mb-8">Frequently Asked Questions</h2>
          <div className="space-y-4">
            {faqItems.map((item, idx) => (
              <Card key={idx} className="p-6 bg-card dark:bg-card border-border">
                <h4 className="font-semibold text-foreground dark:text-foreground mb-3 text-lg">{item.q}</h4>
                <p className="text-muted-foreground dark:text-muted-foreground leading-relaxed">{item.a}</p>
              </Card>
            ))}
          </div>
        </section>

        {/* Resources Summary */}
        <Card className="p-8 bg-secondary/50 dark:bg-secondary/30 border-border">
          <h2 className="text-2xl font-bold text-foreground dark:text-foreground mb-4">Learning Resources Summary</h2>
          <div className="grid md:grid-cols-2 gap-6">
            <div>
              <h3 className="font-semibold text-foreground dark:text-foreground mb-3">Interactive Tools</h3>
              <ul className="space-y-2 text-sm text-muted-foreground dark:text-muted-foreground">
                <li>• GC Simulator - Real-time garbage collection visualization</li>
                <li>• Memory Analyzer - Heap structure and memory patterns</li>
                <li>• Code Playground - Execute Java code and track memory</li>
                <li>• GC Comparison - Algorithm comparison with visualizations</li>
              </ul>
            </div>
            <div>
              <h3 className="font-semibold text-foreground dark:text-foreground mb-3">Learning Modules</h3>
              <ul className="space-y-2 text-sm text-muted-foreground dark:text-muted-foreground">
                <li>• Java Fundamentals - Core language concepts</li>
                <li>• JVM Guide - Deep dive into JVM/JDK/JRE</li>
                <li>• Memory Model - Stack, heap, generational structure</li>
                <li>• Dashboard - Track your learning progress</li>
              </ul>
            </div>
          </div>
        </Card>
      </div>
    </div>
  )
}
