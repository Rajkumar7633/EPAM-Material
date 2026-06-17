'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { ArrowLeft, CheckCircle, Clock, Zap } from 'lucide-react'
import Link from 'next/link'

export default function LearningPath() {
  const paths = [
    {
      title: 'Complete Beginner',
      duration: '4-6 weeks',
      description: 'Start from zero with Java fundamentals and gradually understand GC',
      modules: [
        {
          week: 1,
          title: 'Java Fundamentals Basics',
          topics: [
            'Data Types & Variables',
            'Primitive vs Reference Types',
            'Type Casting & Autoboxing',
            'Basic Operators'
          ],
          resources: [
            { name: 'Java Theory & Fundamentals', link: '/java-theory', type: 'THEORY' },
            { name: 'Java Fundamentals (Quick)', link: '/fundamentals', type: 'QUICK' }
          ]
        },
        {
          week: 2,
          title: 'Control Flow & Memory Basics',
          topics: [
            'Control Structures (if, loops, switch)',
            'Stack vs Heap Memory',
            'Method Calls & Stack Frames',
            'Variable Scope'
          ],
          resources: [
            { name: 'Java Theory & Fundamentals', link: '/java-theory', type: 'THEORY' },
            { name: 'GC Deep Dive (Memory Structure)', link: '/gc-deep-dive', type: 'THEORY' }
          ]
        },
        {
          week: 3,
          title: 'Object-Oriented Programming',
          topics: [
            'Classes & Objects',
            'References & Reachability',
            'Method Calls (garbage collection perspective)',
            'Memory Impact of OOP'
          ],
          resources: [
            { name: 'Java Theory & Fundamentals', link: '/java-theory', type: 'THEORY' },
            { name: 'GC Deep Dive (Fundamentals)', link: '/gc-deep-dive', type: 'THEORY' }
          ]
        },
        {
          week: 4,
          title: 'String Handling & Memory Impact',
          topics: [
            'String Immutability',
            'String Pool',
            'StringBuilder vs StringBuffer',
            'Memory Efficiency'
          ],
          resources: [
            { name: 'Java Theory & Fundamentals', link: '/java-theory', type: 'THEORY' },
            { name: 'Edge Cases & Debugging', link: '/edge-cases', type: 'ADVANCED' }
          ]
        },
        {
          week: '5-6',
          title: 'Exception Handling & GC Introduction',
          topics: [
            'Try-Catch-Finally',
            'Exception Types',
            'Custom Exceptions',
            'Introduction to Garbage Collection Concept'
          ],
          resources: [
            { name: 'Java Theory & Fundamentals', link: '/java-theory', type: 'THEORY' },
            { name: 'GC Deep Dive (Fundamentals)', link: '/gc-deep-dive', type: 'THEORY' }
          ]
        }
      ]
    },
    {
      title: 'Intermediate Developer',
      duration: '3-4 weeks',
      description: 'Deep dive into GC, JVM internals, and memory management',
      modules: [
        {
          week: 1,
          title: 'Garbage Collection Theory',
          topics: [
            'GC Fundamentals & Reachability',
            'Generational Hypothesis',
            'Heap Structure (Eden, Survivor, Old Gen)',
            'Stop-the-World Pauses'
          ],
          resources: [
            { name: 'GC Deep Dive', link: '/gc-deep-dive', type: 'THEORY' },
            { name: 'GC Visualizer', link: '/gc-simulator', type: 'INTERACTIVE' }
          ]
        },
        {
          week: 2,
          title: 'GC Algorithms in Detail',
          topics: [
            'Mark-Sweep-Compact Algorithm',
            'Copy Collection (Generational)',
            'G1GC Algorithm & Regions',
            'ZGC & Low-Latency Concepts'
          ],
          resources: [
            { name: 'GC Deep Dive (Algorithms)', link: '/gc-deep-dive', type: 'THEORY' },
            { name: 'GC Algorithm Comparison', link: '/gc-comparison', type: 'COMPARISON' }
          ]
        },
        {
          week: 3,
          title: 'JVM Architecture',
          topics: [
            'JVM vs JDK vs JRE',
            'Heap Structure & Regions',
            'Memory Model (Stack, Heap, Metaspace)',
            'Class Loading & Metaspace'
          ],
          resources: [
            { name: 'JVM/JDK/JRE Guide', link: '/jvm-guide', type: 'GUIDE' },
            { name: 'Memory Analysis', link: '/memory-analyzer', type: 'VISUALIZATION' }
          ]
        },
        {
          week: 4,
          title: 'Memory Leaks & Edge Cases',
          topics: [
            'Memory Leak Patterns',
            'Static References & Listeners',
            'String Pool Overflow',
            'Debugging Memory Issues'
          ],
          resources: [
            { name: 'Edge Cases & Debugging', link: '/edge-cases', type: 'ADVANCED' },
            { name: 'GC Deep Dive (Edge Cases)', link: '/gc-deep-dive', type: 'THEORY' }
          ]
        }
      ]
    },
    {
      title: 'Advanced/Senior Developer',
      duration: '2-3 weeks',
      description: 'Master GC tuning, performance optimization, and production debugging',
      modules: [
        {
          week: 1,
          title: 'GC Tuning & JVM Flags',
          topics: [
            'GC Algorithm Selection (Parallel, G1, ZGC)',
            'Heap Sizing & Ratio Tuning',
            'Pause Time vs Throughput Trade-offs',
            'Real-time Monitoring'
          ],
          resources: [
            { name: 'GC Deep Dive (All sections)', link: '/gc-deep-dive', type: 'THEORY' },
            { name: 'GC Algorithm Comparison', link: '/gc-comparison', type: 'COMPARISON' },
            { name: 'Edge Cases & Debugging (Tuning)', link: '/edge-cases', type: 'ADVANCED' }
          ]
        },
        {
          week: 2,
          title: 'Production Issues & Full GC Storms',
          topics: [
            'Promotion Buffer Overflow',
            'Full GC Cascades',
            'Metaspace Explosion',
            'Real-time Analysis Tools (jstat, jmap, jstack)'
          ],
          resources: [
            { name: 'GC Deep Dive (Edge Cases)', link: '/gc-deep-dive', type: 'THEORY' },
            { name: 'Edge Cases & Debugging', link: '/edge-cases', type: 'ADVANCED' }
          ]
        },
        {
          week: 3,
          title: 'Concurrency & Advanced Topics',
          topics: [
            'Concurrency Issues & Visibility',
            'Double-Checked Locking Pitfalls',
            'ConcurrentModificationException',
            'Synchronization & GC Impact'
          ],
          resources: [
            { name: 'Edge Cases & Debugging (Concurrency)', link: '/edge-cases', type: 'ADVANCED' },
            { name: 'Java Theory (Advanced Topics)', link: '/java-theory', type: 'THEORY' }
          ]
        }
      ]
    }
  ]

  return (
    <div className="min-h-screen bg-background">
      <nav className="sticky top-0 z-50 bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 py-4">
          <Link href="/" className="flex items-center gap-2 text-primary hover:opacity-80">
            <ArrowLeft className="w-5 h-5" />
            Back to Home
          </Link>
        </div>
      </nav>

      <div className="max-w-7xl mx-auto px-4 py-12">
        <h1 className="text-5xl font-bold mb-4">Recommended Learning Path</h1>
        <p className="text-xl text-muted-foreground mb-12">Structured progression from beginner to senior level</p>

        <div className="space-y-12">
          {paths.map((path, pathIdx) => (
            <Card key={pathIdx} className="p-8 border-border">
              <div className="flex items-start justify-between mb-8">
                <div>
                  <h2 className="text-3xl font-bold mb-2">{path.title}</h2>
                  <p className="text-muted-foreground">{path.description}</p>
                </div>
                <div className="flex items-center gap-2 text-sm font-semibold text-primary bg-primary/10 px-3 py-2 rounded-lg whitespace-nowrap">
                  <Clock className="w-4 h-4" />
                  {path.duration}
                </div>
              </div>

              <div className="space-y-6">
                {path.modules.map((module, modIdx) => (
                  <div key={modIdx} className="border-l-4 border-primary/50 pl-6 pb-6">
                    <div className="flex items-start gap-3 mb-4">
                      <div className="bg-primary/20 text-primary rounded-full w-12 h-12 flex items-center justify-center font-bold text-sm flex-shrink-0">
                        W{module.week}
                      </div>
                      <div className="flex-1">
                        <h3 className="text-2xl font-bold">{module.title}</h3>
                      </div>
                    </div>

                    <div className="grid md:grid-cols-2 gap-6">
                      <div>
                        <h4 className="font-semibold text-sm mb-3 text-primary">Topics to Learn</h4>
                        <ul className="space-y-2">
                          {module.topics.map((topic, idx) => (
                            <li key={idx} className="flex items-start gap-2 text-sm">
                              <CheckCircle className="w-4 h-4 text-green-500 mt-0.5 flex-shrink-0" />
                              <span>{topic}</span>
                            </li>
                          ))}
                        </ul>
                      </div>

                      <div>
                        <h4 className="font-semibold text-sm mb-3 text-primary">Resources</h4>
                        <div className="space-y-2">
                          {module.resources.map((resource, idx) => (
                            <Link key={idx} href={resource.link}>
                              <div className="p-3 bg-card border border-border rounded hover:border-primary transition-colors cursor-pointer">
                                <div className="flex items-center justify-between gap-2 mb-1">
                                  <span className="font-semibold text-sm">{resource.name}</span>
                                  <Badge className="text-xs">{resource.type}</Badge>
                                </div>
                                <p className="text-xs text-muted-foreground">Click to access</p>
                              </div>
                            </Link>
                          ))}
                        </div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </Card>
          ))}
        </div>

        {/* SUMMARY */}
        <Card className="p-8 border-border mt-12">
          <h2 className="text-3xl font-bold mb-6">Learning Summary</h2>
          <div className="grid md:grid-cols-3 gap-6">
            <div className="border-l-4 border-green-500 pl-4">
              <h3 className="font-semibold mb-2">Fundamentals</h3>
              <p className="text-sm text-muted-foreground">
                Understand data types, memory layout (stack/heap), and object lifecycle. Foundation for everything else.
              </p>
            </div>
            <div className="border-l-4 border-blue-500 pl-4">
              <h3 className="font-semibold mb-2">GC Theory</h3>
              <p className="text-sm text-muted-foreground">
                Learn how GC identifies unreachable objects, generational hypothesis, heap structure, and major algorithms.
              </p>
            </div>
            <div className="border-l-4 border-purple-500 pl-4">
              <h3 className="font-semibold mb-2">Practical Skills</h3>
              <p className="text-sm text-muted-foreground">
                Debug memory leaks, tune GC flags, identify performance issues, and solve real production problems.
              </p>
            </div>
          </div>
        </Card>

        <div className="mt-12">
          <Link href="/" className="inline-flex items-center gap-2 text-primary hover:opacity-80">
            <ArrowLeft className="w-5 h-5" />
            Back to Home
          </Link>
        </div>
      </div>
    </div>
  )
}
