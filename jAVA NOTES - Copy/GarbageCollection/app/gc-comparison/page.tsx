'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import Link from 'next/link'
import { ArrowLeft, BarChart3 } from 'lucide-react'
import { RadarChart, PolarGrid, PolarAngleAxis, PolarRadiusAxis, Radar, Legend, ResponsiveContainer } from 'recharts'

export default function GCComparison() {
  const algorithms = [
    {
      name: 'Mark-Sweep',
      shortName: 'MS',
      description: 'Traditional algorithm marking reachable objects and sweeping garbage',
      pros: ['Simple & easy to understand', 'Works well for small heaps', 'Compacting variant exists'],
      cons: ['Fragmentation without compaction', 'Two-pass algorithm', 'Long pause times'],
      useCase: 'Educational purposes, simple applications',
      complexity: 'O(n + m) where n=objects, m=roots',
      jsCode: `class MarkSweepGC {
  mark(root) {
    const marked = new Set()
    const stack = [root]
    while (stack.length) {
      const obj = stack.pop()
      if (!marked.has(obj)) {
        marked.add(obj)
        stack.push(...obj.references)
      }
    }
    return marked
  }

  sweep(marked, heap) {
    return heap.filter(obj => marked.has(obj))
  }
}`
    },
    {
      name: 'Generational GC',
      shortName: 'GenGC',
      description: 'Divides heap into generations, most objects die young',
      pros: ['Fast minor collections', 'Reduces GC overhead', 'Better cache locality'],
      cons: ['More complex implementation', 'Implicit write barriers needed', 'Requires tuning'],
      useCase: 'Most Java applications (default in JVM)',
      complexity: 'Minor O(live_young), Major O(heap)',
      jsCode: `class GenerationalGC {
  minorGC(youngGen) {
    const survivors = this.mark(youngGen.root)
    const promoted = survivors.filter(
      obj => obj.age++ > THRESHOLD
    )
    this.moveToOldGen(promoted)
    return survivors.filter(obj => !promoted.includes(obj))
  }

  majorGC(heap) {
    const survivors = this.mark(heap.root)
    this.compact(survivors)
    return survivors
  }
}`
    },
    {
      name: 'G1 Garbage Collector',
      shortName: 'G1GC',
      description: 'Divides heap into regions, low-latency with predictable pauses',
      pros: ['Predictable pause times', 'Scalable to large heaps', 'Efficient for modern hardware'],
      cons: ['Higher overhead', 'Concurrent marking phase', 'Tuning more complex'],
      useCase: 'Large heaps (>4GB), low-latency requirements',
      complexity: 'Amortized O(log n) pause time',
      jsCode: `class G1GC {
  selectRegions() {
    const regions = this.heap.regions
    return regions.sort((a, b) => 
      b.garbageRatio - a.garbageRatio
    ).slice(0, this.maxRegions)
  }

  collect(regions) {
    for (const region of regions) {
      this.markRegion(region)
      this.evacuateRegion(region)
    }
  }

  evacuate(region) {
    const live = region.liveObjects()
    this.moveToNewRegion(live)
  }
}`
    },
    {
      name: 'ZGC (Z Garbage Collector)',
      shortName: 'ZGC',
      description: 'Ultra-low latency, concurrent collection, millisecond pauses',
      pros: ['Sub-millisecond pauses', 'Concurrent marking', 'Scales to TB heaps'],
      cons: ['Highest overhead', 'Color marking required', 'Load barriers', 'Java 11+'],
      useCase: 'Ultra-low latency systems (HFT, gaming)',
      complexity: 'Concurrent O(1) pause time amortized',
      jsCode: `class ZGC {
  // Colored references for concurrent marking
  loadBarrier(ref) {
    if (!ref.isMarked()) {
      this.mark(ref.target)
      ref.setMarked()
    }
    return ref.target
  }

  concurrentMark() {
    // Runs concurrently with application
    this.markRoots()
    while (this.hasUnmarked()) {
      this.markOne()
    }
  }

  relocatePhase() {
    // Relocates live objects with short STW
    const selected = this.selectPages()
    this.relocatePages(selected)
  }
}`
    }
  ]

  const comparisonData = [
    { algorithm: 'Mark-Sweep', pauseTime: 3, throughput: 3, latency: 2, overhead: 2, scalability: 2 },
    { algorithm: 'Generational', pauseTime: 4, throughput: 5, latency: 4, overhead: 3, scalability: 4 },
    { algorithm: 'G1', pauseTime: 5, throughput: 4, latency: 5, overhead: 4, scalability: 5 },
    { algorithm: 'ZGC', pauseTime: 5, throughput: 3, latency: 5, overhead: 5, scalability: 5 }
  ]

  return (
    <div className="min-h-screen bg-background dark:bg-background">
      {/* Navigation */}
      <nav className="sticky top-0 z-50 bg-background/95 dark:bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <Link href="/" className="flex items-center gap-2 text-primary dark:text-accent hover:opacity-80">
            <ArrowLeft className="w-5 h-5" />
            <span>Back to Home</span>
          </Link>
        </div>
      </nav>

      {/* Main Content */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="mb-12">
          <h1 className="text-5xl font-bold text-foreground dark:text-foreground mb-4">GC Algorithms Comparison</h1>
          <p className="text-xl text-muted-foreground dark:text-muted-foreground max-w-2xl">
            Compare different garbage collection algorithms and understand their trade-offs
          </p>
        </div>

        {/* Radar Comparison */}
        <Card className="p-6 bg-card dark:bg-card border-border mb-8">
          <h3 className="text-2xl font-semibold text-foreground dark:text-foreground mb-6">Algorithm Characteristics</h3>
          <div className="h-96">
            <ResponsiveContainer width="100%" height="100%">
              <RadarChart data={comparisonData}>
                <PolarGrid stroke="rgba(100, 100, 100, 0.2)" />
                <PolarAngleAxis dataKey="algorithm" stroke="rgba(100, 100, 100, 0.6)" />
                <PolarRadiusAxis angle={90} domain={[0, 5]} stroke="rgba(100, 100, 100, 0.6)" />
                <Radar name="Pause Time" dataKey="pauseTime" stroke="#3b82f6" fill="#3b82f6" fillOpacity={0.1} />
                <Radar name="Throughput" dataKey="throughput" stroke="#f59e0b" fill="#f59e0b" fillOpacity={0.1} />
                <Radar name="Latency" dataKey="latency" stroke="#ef4444" fill="#ef4444" fillOpacity={0.1} />
                <Radar name="Overhead" dataKey="overhead" stroke="#10b981" fill="#10b981" fillOpacity={0.1} />
                <Radar name="Scalability" dataKey="scalability" stroke="#8b5cf6" fill="#8b5cf6" fillOpacity={0.1} />
                <Legend />
              </RadarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        {/* Algorithm Details */}
        <div className="space-y-8">
          {algorithms.map((algo, idx) => (
            <Card key={idx} className="p-8 bg-card dark:bg-card border-border overflow-hidden">
              <div className="flex items-start justify-between mb-6">
                <div>
                  <div className="flex items-center gap-3 mb-2">
                    <h2 className="text-3xl font-bold text-foreground dark:text-foreground">{algo.name}</h2>
                    <Badge className="bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground">
                      {algo.shortName}
                    </Badge>
                  </div>
                  <p className="text-muted-foreground dark:text-muted-foreground">{algo.description}</p>
                </div>
              </div>

              <Tabs defaultValue="overview" className="w-full">
                <TabsList className="grid w-full grid-cols-4 mb-6">
                  <TabsTrigger value="overview">Overview</TabsTrigger>
                  <TabsTrigger value="implementation">Code</TabsTrigger>
                  <TabsTrigger value="tradeoffs">Trade-offs</TabsTrigger>
                  <TabsTrigger value="usage">Usage</TabsTrigger>
                </TabsList>

                <TabsContent value="overview" className="space-y-4">
                  <div className="grid md:grid-cols-2 gap-4">
                    <div>
                      <h4 className="font-semibold text-foreground dark:text-foreground mb-3">Advantages</h4>
                      <ul className="space-y-2">
                        {algo.pros.map((pro, i) => (
                          <li key={i} className="flex items-start gap-2 text-sm text-muted-foreground dark:text-muted-foreground">
                            <span className="text-green-600 dark:text-green-400 font-bold mt-1">✓</span>
                            <span>{pro}</span>
                          </li>
                        ))}
                      </ul>
                    </div>
                    <div>
                      <h4 className="font-semibold text-foreground dark:text-foreground mb-3">Disadvantages</h4>
                      <ul className="space-y-2">
                        {algo.cons.map((con, i) => (
                          <li key={i} className="flex items-start gap-2 text-sm text-muted-foreground dark:text-muted-foreground">
                            <span className="text-red-600 dark:text-red-400 font-bold mt-1">✗</span>
                            <span>{con}</span>
                          </li>
                        ))}
                      </ul>
                    </div>
                  </div>

                  <div className="grid md:grid-cols-2 gap-4 pt-4 border-t border-border">
                    <div>
                      <h4 className="font-semibold text-foreground dark:text-foreground mb-2">Time Complexity</h4>
                      <code className="bg-secondary/50 dark:bg-secondary/30 px-3 py-2 rounded text-sm font-mono text-primary dark:text-accent">
                        {algo.complexity}
                      </code>
                    </div>
                    <div>
                      <h4 className="font-semibold text-foreground dark:text-foreground mb-2">Ideal Use Case</h4>
                      <p className="text-sm text-muted-foreground dark:text-muted-foreground">{algo.useCase}</p>
                    </div>
                  </div>
                </TabsContent>

                <TabsContent value="implementation">
                  <div className="bg-secondary/30 dark:bg-secondary/20 rounded-lg p-4 border border-border overflow-x-auto">
                    <pre className="font-mono text-xs text-foreground dark:text-foreground whitespace-pre-wrap break-words">
                      {algo.jsCode}
                    </pre>
                  </div>
                </TabsContent>

                <TabsContent value="tradeoffs" className="space-y-4">
                  <div className="grid md:grid-cols-2 gap-4">
                    {idx === 0 && (
                      <>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Simplicity vs Performance</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Mark-Sweep is simple to implement but produces fragmentation, requiring a separate compaction phase.</p>
                        </Card>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Memory vs CPU</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Needs extra space for marking bits or separate mark array, adding memory overhead.</p>
                        </Card>
                      </>
                    )}
                    {idx === 1 && (
                      <>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Throughput vs Latency</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Minor GC is fast but frequent. Major GC causes STW pauses. Tuning requires careful heap size configuration.</p>
                        </Card>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Generational Assumption</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Assumes young objects die quickly. Performance suffers if many old objects are garbage.</p>
                        </Card>
                      </>
                    )}
                    {idx === 2 && (
                      <>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Predictability vs Throughput</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Maintains target pause time but may reduce throughput. Good balance for most applications.</p>
                        </Card>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Region Selection</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Garbage-first selection minimizes live object copying. Overhead of tracking per-region statistics.</p>
                        </Card>
                      </>
                    )}
                    {idx === 3 && (
                      <>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Concurrency vs Complexity</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Runs marking concurrently but requires sophisticated color marking and load barriers.</p>
                        </Card>
                        <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                          <h5 className="font-semibold text-foreground dark:text-foreground mb-2">Memory Bandwidth</h5>
                          <p className="text-sm text-muted-foreground dark:text-muted-foreground">Load barriers add CPU overhead. Best suited for systems with available CPU cores and memory bandwidth.</p>
                        </Card>
                      </>
                    )}
                  </div>
                </TabsContent>

                <TabsContent value="usage">
                  <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border mb-4">
                    <h5 className="font-semibold text-foreground dark:text-foreground mb-3">JVM Flags</h5>
                    {idx === 0 && <code className="text-sm font-mono">-XX:+UseSerialGC (rarely used in modern systems)</code>}
                    {idx === 1 && <code className="text-sm font-mono">-XX:+UseParallelGC (default for throughput)</code>}
                    {idx === 2 && <code className="text-sm font-mono">-XX:+UseG1GC (default for Java 9+)</code>}
                    {idx === 3 && <code className="text-sm font-mono">-XX:+UseZGC (Java 11+, experimental)</code>}
                  </Card>

                  <div className="space-y-3">
                    <h5 className="font-semibold text-foreground dark:text-foreground">When to Use</h5>
                    <p className="text-sm text-muted-foreground dark:text-muted-foreground">{algo.useCase}</p>
                    
                    <h5 className="font-semibold text-foreground dark:text-foreground mt-4">Tuning Parameters</h5>
                    <div className="text-sm text-muted-foreground dark:text-muted-foreground space-y-1">
                      {idx === 1 && (
                        <>
                          <p>• <code>-Xmn</code>: Young generation size</p>
                          <p>• <code>-XX:NewRatio</code>: Ratio of young to old generation</p>
                          <p>• <code>-XX:MaxTenuringThreshold</code>: Age before promotion</p>
                        </>
                      )}
                      {idx === 2 && (
                        <>
                          <p>• <code>-XX:MaxGCPauseMillis</code>: Target pause time (200ms default)</p>
                          <p>• <code>-XX:G1HeapRegionSize</code>: Region size (16MB default)</p>
                        </>
                      )}
                      {idx === 3 && (
                        <>
                          <p>• <code>-XX:ZCollectionInterval</code>: Collection frequency</p>
                          <p>• <code>-XX:ZUncommit</code>: Uncommit unused memory</p>
                        </>
                      )}
                    </div>
                  </div>
                </TabsContent>
              </Tabs>
            </Card>
          ))}
        </div>

        {/* Selection Guide */}
        <Card className="p-8 bg-primary/10 dark:bg-accent/10 border-primary dark:border-accent mt-12">
          <h3 className="text-2xl font-bold text-foreground dark:text-foreground mb-6">GC Selection Guide</h3>
          <div className="grid md:grid-cols-2 gap-6">
            {[
              { scenario: 'Micro-benchmarks & learning', recommended: 'Mark-Sweep', reason: 'Simple to understand and implement' },
              { scenario: 'Throughput-critical apps', recommended: 'Parallel GC / Generational', reason: 'Maximizes throughput, acceptable pause times' },
              { scenario: 'Large heaps (4GB+)', recommended: 'G1 GC', reason: 'Scalable, predictable pause times' },
              { scenario: 'Ultra-low latency systems', recommended: 'ZGC', reason: 'Millisecond pauses even with TB heaps' },
              { scenario: 'Cloud/Container apps', recommended: 'G1 GC', reason: 'Good balance of throughput and latency' },
              { scenario: 'Real-time trading systems', recommended: 'ZGC / Epsilon', reason: 'Minimize GC pauses for consistency' }
            ].map((item, idx) => (
              <Card key={idx} className="p-4 bg-background dark:bg-background border-border">
                <div className="flex justify-between items-start mb-2">
                  <h4 className="font-semibold text-foreground dark:text-foreground">{item.scenario}</h4>
                  <Badge className="bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground">
                    {item.recommended}
                  </Badge>
                </div>
                <p className="text-sm text-muted-foreground dark:text-muted-foreground">{item.reason}</p>
              </Card>
            ))}
          </div>
        </Card>
      </div>
    </div>
  )
}
