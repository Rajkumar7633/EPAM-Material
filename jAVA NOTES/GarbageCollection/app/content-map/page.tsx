'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { ArrowLeft, BookOpen } from 'lucide-react'
import Link from 'next/link'

export default function ContentMap() {
  const content = [
    {
      category: 'COMPREHENSIVE THEORY',
      items: [
        {
          title: 'GC Deep Dive',
          link: '/gc-deep-dive',
          description: 'Complete theory covering fundamentals, generational GC, algorithms, and real-world edge cases',
          sections: [
            '• What is Garbage Collection and Reachability',
            '• GC Root Set and How Objects Survive',
            '• JVM Heap Structure (Eden, Survivor, Old Gen, Metaspace)',
            '• Stop-the-World (STW) Pause Mechanics',
            '• Generational Hypothesis (Weak & Strong)',
            '• Why Generational GC is Efficient',
            '• Object Promotion & Aging (Max Tenuring Threshold)',
            '• Survivor Space Copy Collection & Compaction',
            '• Mark-Sweep-Compact Algorithm (Detailed)',
            '• Generational GC (Parallel GC)',
            '• G1GC Algorithm & Regions',
            '• ZGC Ultra-Low Latency GC',
            '• Memory Leaks (Static Collections, Listeners)',
            '• Object Pooling Trap & Over-Optimization',
            '• Circular References (Myth vs Reality)',
            '• Full GC Storm (Cascading Failure)',
            '• Promotion Buffer Overflow',
            '• Metaspace Explosion',
            '• GC Tuning Parameters Reference Table'
          ]
        },
        {
          title: 'Java Theory & Fundamentals',
          link: '/java-theory',
          description: 'Deep theory for all Java fundamentals with edge cases and advanced topics',
          sections: [
            '• Primitive vs Reference Types (Storage & Memory)',
            '• Autoboxing & Unboxing (NullPointerException trap)',
            '• Type Casting (Implicit, Explicit, Overflow)',
            '• Stack vs Heap Memory (Complete Comparison)',
            '• Stack Frame Layout During Method Calls',
            '• Escape Analysis & Stack Allocation',
            '• StackOverflowError vs OutOfMemoryError',
            '• String Immutability & Why It Matters',
            '• String Pool (Literal Strings & intern())',
            '• String Concatenation Performance Analysis',
            '• StringBuilder vs StringBuffer (Thread Safety)',
            '• hashCode() & equals() Contract',
            '• Exception Hierarchy (Checked vs Unchecked)',
            '• Try-Catch-Finally Execution Order',
            '• Custom Exceptions (Best Practices)',
            '• Try-with-Resources (Java 7+ Safety)',
            '• Static Variables (Class Variables)',
            '• Static Initialization Blocks (Execution Order)',
            '• Instance Initialization Blocks',
            '• Class Initialization at Runtime',
            '• final, finally, finalize() Differences',
            '• Annotations (Built-in & Custom)',
            '• Retention & Target Meta-Annotations'
          ]
        }
      ]
    },
    {
      category: 'INTERACTIVE & VISUALIZATION',
      items: [
        {
          title: 'GC Simulator (Interactive)',
          link: '/gc-simulator',
          description: 'Real-time animated garbage collection visualization',
          features: [
            '• Live heap allocation animation',
            '• Young generation collection',
            '• Object movement between generations',
            '• GC pause time metrics',
            '• Heap usage graphs over time',
            '• Adjustable simulation speed'
          ]
        },
        {
          title: 'Memory Analyzer',
          link: '/memory-analyzer',
          description: 'Heap structure and memory usage visualization',
          features: [
            '• Heap distribution by generation',
            '• Eden, Survivor, Old Gen proportions',
            '• Memory timeline graphs',
            '• Object lifecycle visualization',
            '• Generational hypothesis illustration',
            '• Stop-the-world pause effects'
          ]
        },
        {
          title: 'GC Algorithm Comparison',
          link: '/gc-comparison',
          description: 'Side-by-side comparison of GC algorithms',
          features: [
            '• Mark-Sweep, Generational, G1, ZGC comparison',
            '• Radar chart of algorithm characteristics',
            '• Pause time vs throughput trade-offs',
            '• Algorithm selection guide',
            '• JVM flags for each algorithm',
            '• Use case recommendations'
          ]
        }
      ]
    },
    {
      category: 'PRACTICAL & DEBUGGING',
      items: [
        {
          title: 'Edge Cases & Debugging',
          link: '/edge-cases',
          description: 'Real-world problems, gotchas, and solutions',
          sections: [
            '• Memory Leak in Event Listeners (Pattern)',
            '• Circular References with Parent-Child',
            '• String Pool Explosion (intern() overuse)',
            '• Double-Checked Locking Broken Pattern',
            '• ConcurrentModificationException Solutions',
            '• Visibility Problems & Memory Barriers',
            '• Integer Division Trap',
            '• == vs equals() Gotchas',
            '• Null Reference Exception Patterns',
            '• JVM Command-Line Debugging Tools',
            '• Memory Leak Detection Process',
            '• Heap Dump Analysis (Eclipse MAT, JHat)',
            '• GC Tuning for Common Problems',
            '• Finding Full GC Root Causes',
            '• ThreadLocal Leak Prevention'
          ]
        }
      ]
    },
    {
      category: 'REFERENCE GUIDES',
      items: [
        {
          title: 'JVM/JDK/JRE Guide',
          link: '/jvm-guide',
          description: 'Understanding Java ecosystem components',
          features: [
            '• JVM (Java Virtual Machine) Role & Architecture',
            '• JDK (Java Development Kit) Components',
            '• JRE (Java Runtime Environment) Contents',
            '• Compilation & Execution Flow',
            '• Development vs Runtime Tools',
            '• Class Loading Process',
            '• Method Area & Class Metadata'
          ]
        },
        {
          title: 'Java Fundamentals (Quick Reference)',
          link: '/fundamentals',
          description: 'Quick lookup for core Java concepts',
          features: [
            '• Data types overview',
            '• Control structures',
            '• Arrays & Collections basics',
            '• String operations',
            '• OOP principles',
            '• Exception handling quick guide'
          ]
        },
        {
          title: 'Code Playground',
          link: '/code-playground',
          description: 'Write and execute Java with memory tracking',
          features: [
            '• Live Java code editor',
            '• Memory allocation tracking',
            '• Execution output display',
            '• Pre-built examples',
            '• Memory info panel',
            '• Learning-focused environment'
          ]
        }
      ]
    },
    {
      category: 'LEARNING ORGANIZATION',
      items: [
        {
          title: 'Learning Path',
          link: '/learning-path',
          description: 'Structured progression from beginner to advanced',
          paths: [
            '• Complete Beginner (4-6 weeks)',
            '• Intermediate Developer (3-4 weeks)',
            '• Advanced/Senior Developer (2-3 weeks)',
            'Each path includes week-by-week modules with resources'
          ]
        },
        {
          title: 'Dashboard',
          link: '/dashboard',
          description: 'Learning progress tracking and statistics',
          features: [
            '• Progress tracking across learning paths',
            '• Statistics (topics learned, time spent, streak)',
            '• Recent activity log',
            '• Resource library access',
            '• Next steps suggestions'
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
        <h1 className="text-5xl font-bold mb-4">Complete Content Map</h1>
        <p className="text-xl text-muted-foreground mb-12">
          Comprehensive index of all theory, visualizations, and practical guides
        </p>

        <div className="space-y-12">
          {content.map((section, secIdx) => (
            <div key={secIdx}>
              <div className="mb-6">
                <Badge className="text-base px-4 py-2 mb-4">{section.category}</Badge>
              </div>

              <div className="grid gap-6">
                {section.items.map((item, itemIdx) => (
                  <Link key={itemIdx} href={item.link}>
                    <Card className="p-8 border-border hover:border-primary transition-colors cursor-pointer h-full">
                      <div className="flex items-start justify-between mb-4">
                        <div className="flex-1">
                          <h3 className="text-2xl font-bold mb-2">{item.title}</h3>
                          <p className="text-muted-foreground">{item.description}</p>
                        </div>
                        <BookOpen className="w-6 h-6 text-primary flex-shrink-0 ml-4" />
                      </div>

                      {(item.sections || item.features || item.paths) && (
                        <div className="mt-6 pt-6 border-t border-border">
                          <div className="space-y-2">
                            {(item.sections || item.features || item.paths)?.map((point, idx) => (
                              <div key={idx} className="text-sm text-muted-foreground">
                                {point}
                              </div>
                            ))}
                          </div>
                        </div>
                      )}
                    </Card>
                  </Link>
                ))}
              </div>
            </div>
          ))}
        </div>

        {/* STATISTICS */}
        <Card className="p-8 border-border mt-12">
          <h2 className="text-3xl font-bold mb-6">Platform Statistics</h2>
          <div className="grid md:grid-cols-4 gap-6">
            <div className="border-l-4 border-primary pl-4">
              <div className="text-4xl font-bold text-primary">50+</div>
              <div className="text-sm text-muted-foreground">Detailed Topics Covered</div>
            </div>
            <div className="border-l-4 border-accent pl-4">
              <div className="text-4xl font-bold text-accent">100+</div>
              <div className="text-sm text-muted-foreground">Code Examples & Patterns</div>
            </div>
            <div className="border-l-4 border-green-500 pl-4">
              <div className="text-4xl font-bold text-green-500">12</div>
              <div className="text-sm text-muted-foreground">Interactive Tools</div>
            </div>
            <div className="border-l-4 border-blue-500 pl-4">
              <div className="text-4xl font-bold text-blue-500">3</div>
              <div className="text-sm text-muted-foreground">Complete Learning Paths</div>
            </div>
          </div>
        </Card>

        {/* HOW TO USE */}
        <Card className="p-8 border-border mt-12">
          <h2 className="text-3xl font-bold mb-6">How to Use This Platform</h2>
          <div className="space-y-6">
            <div className="flex gap-4">
              <div className="bg-primary/20 text-primary rounded-full w-10 h-10 flex items-center justify-center font-bold flex-shrink-0">1</div>
              <div>
                <h3 className="font-semibold mb-1">Choose Your Level</h3>
                <p className="text-sm text-muted-foreground">
                  Go to <Link href="/learning-path" className="text-primary hover:underline">Learning Path</Link> and select whether you're a beginner, intermediate, or advanced developer.
                </p>
              </div>
            </div>

            <div className="flex gap-4">
              <div className="bg-primary/20 text-primary rounded-full w-10 h-10 flex items-center justify-center font-bold flex-shrink-0">2</div>
              <div>
                <h3 className="font-semibold mb-1">Learn Theory First</h3>
                <p className="text-sm text-muted-foreground">
                  Start with <Link href="/java-theory" className="text-primary hover:underline">Java Theory</Link> and <Link href="/gc-deep-dive" className="text-primary hover:underline">GC Deep Dive</Link> to understand the concepts deeply with complete explanations and edge cases.
                </p>
              </div>
            </div>

            <div className="flex gap-4">
              <div className="bg-primary/20 text-primary rounded-full w-10 h-10 flex items-center justify-center font-bold flex-shrink-0">3</div>
              <div>
                <h3 className="font-semibold mb-1">Visualize & Experiment</h3>
                <p className="text-sm text-muted-foreground">
                  Use <Link href="/gc-simulator" className="text-primary hover:underline">GC Simulator</Link>, <Link href="/memory-analyzer" className="text-primary hover:underline">Memory Analyzer</Link>, and <Link href="/code-playground" className="text-primary hover:underline">Code Playground</Link> to see concepts in action.
                </p>
              </div>
            </div>

            <div className="flex gap-4">
              <div className="bg-primary/20 text-primary rounded-full w-10 h-10 flex items-center justify-center font-bold flex-shrink-0">4</div>
              <div>
                <h3 className="font-semibold mb-1">Learn Real-World Gotchas</h3>
                <p className="text-sm text-muted-foreground">
                  Study <Link href="/edge-cases" className="text-primary hover:underline">Edge Cases & Debugging</Link> to understand real production problems and how to solve them.
                </p>
              </div>
            </div>

            <div className="flex gap-4">
              <div className="bg-primary/20 text-primary rounded-full w-10 h-10 flex items-center justify-center font-bold flex-shrink-0">5</div>
              <div>
                <h3 className="font-semibold mb-1">Master as You Go</h3>
                <p className="text-sm text-muted-foreground">
                  Reference <Link href="/jvm-guide" className="text-primary hover:underline">JVM Guide</Link> and <Link href="/gc-comparison" className="text-primary hover:underline">Algorithm Comparison</Link> for deeper understanding and comparisons.
                </p>
              </div>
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
