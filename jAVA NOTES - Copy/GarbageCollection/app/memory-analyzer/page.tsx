'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import Link from 'next/link'
import { ArrowLeft, Layers, BarChart3, Zap } from 'lucide-react'
import { BarChart, Bar, LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts'

export default function MemoryAnalyzer() {
  const heapGenerationData = [
    { name: 'Eden Space', value: 45, size: '45MB' },
    { name: 'Survivor S0', value: 15, size: '15MB' },
    { name: 'Survivor S1', value: 10, size: '10MB' },
    { name: 'Old Generation', value: 30, size: '30MB' }
  ]

  const colors = ['#3b82f6', '#f59e0b', '#ef4444', '#10b981']

  const memoryTimeline = [
    { time: '0s', heap: 20, young: 18, old: 2 },
    { time: '10s', heap: 45, young: 40, old: 5 },
    { time: '20s', heap: 70, young: 50, old: 20 },
    { time: '30s', heap: 30, young: 10, old: 20 },
    { time: '40s', heap: 55, young: 45, old: 10 },
    { time: '50s', heap: 80, young: 60, old: 20 },
    { time: '60s', heap: 35, young: 15, old: 20 }
  ]

  const objectMovement = [
    { generation: 'Eden', count: 10000, size: '25MB' },
    { generation: 'Survivor', count: 2000, size: '5MB' },
    { generation: 'Old Gen', count: 500, size: '8MB' },
    { generation: 'Garbage', count: 7500, size: '12MB' }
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
          <h1 className="text-5xl font-bold text-foreground dark:text-foreground mb-4">Memory Analysis & Heap Structure</h1>
          <p className="text-xl text-muted-foreground dark:text-muted-foreground max-w-2xl">
            Understand how Java allocates, manages, and reclaims memory through the heap structure.
          </p>
        </div>

        <Tabs defaultValue="structure" className="w-full">
          <TabsList className="grid w-full grid-cols-4 mb-8">
            <TabsTrigger value="structure" className="flex items-center gap-2">
              <Layers className="w-4 h-4" />
              <span className="hidden sm:inline">Structure</span>
            </TabsTrigger>
            <TabsTrigger value="timeline" className="flex items-center gap-2">
              <BarChart3 className="w-4 h-4" />
              <span className="hidden sm:inline">Timeline</span>
            </TabsTrigger>
            <TabsTrigger value="objects" className="flex items-center gap-2">
              <Zap className="w-4 h-4" />
              <span className="hidden sm:inline">Objects</span>
            </TabsTrigger>
            <TabsTrigger value="concepts" className="flex items-center gap-2">
              <BarChart3 className="w-4 h-4" />
              <span className="hidden sm:inline">Concepts</span>
            </TabsTrigger>
          </TabsList>

          {/* Heap Structure */}
          <TabsContent value="structure" className="space-y-6">
            <div className="grid lg:grid-cols-2 gap-6">
              {/* Pie Chart */}
              <Card className="p-6 bg-card dark:bg-card border-border">
                <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Heap Memory Distribution</h3>
                <div className="h-80">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={heapGenerationData}
                        cx="50%"
                        cy="50%"
                        labelLine={true}
                        label={({ name, size }) => `${name}: ${size}`}
                        outerRadius={100}
                        fill="#8884d8"
                        dataKey="value"
                      >
                        {heapGenerationData.map((entry, index) => (
                          <Cell key={`cell-${index}`} fill={colors[index % colors.length]} />
                        ))}
                      </Pie>
                      <Tooltip formatter={(value) => `${value}%`} />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
              </Card>

              {/* Heap Diagram */}
              <Card className="p-6 bg-card dark:bg-card border-border">
                <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Generational GC Structure</h3>
                <div className="space-y-4">
                  <div className="space-y-2">
                    <div className="text-sm font-semibold text-foreground dark:text-foreground">Young Generation (80% of heap)</div>
                    <div className="space-y-2">
                      <div className="p-3 bg-blue-500/20 border border-blue-500 rounded-lg">
                        <div className="flex justify-between items-center">
                          <span className="font-mono text-sm">Eden Space</span>
                          <Badge className="bg-blue-600 text-white">50%</Badge>
                        </div>
                        <p className="text-xs text-muted-foreground dark:text-muted-foreground mt-1">All new objects created here</p>
                      </div>
                      <div className="grid grid-cols-2 gap-2">
                        <div className="p-3 bg-amber-500/20 border border-amber-500 rounded-lg">
                          <div className="flex justify-between items-center">
                            <span className="font-mono text-sm">Survivor S0</span>
                            <Badge className="bg-amber-600 text-white">25%</Badge>
                          </div>
                          <p className="text-xs text-muted-foreground dark:text-muted-foreground mt-1">1st GC survivors</p>
                        </div>
                        <div className="p-3 bg-orange-500/20 border border-orange-500 rounded-lg">
                          <div className="flex justify-between items-center">
                            <span className="font-mono text-sm">Survivor S1</span>
                            <Badge className="bg-orange-600 text-white">25%</Badge>
                          </div>
                          <p className="text-xs text-muted-foreground dark:text-muted-foreground mt-1">2nd GC survivors</p>
                        </div>
                      </div>
                    </div>
                  </div>

                  <div className="space-y-2 pt-4 border-t border-border">
                    <div className="text-sm font-semibold text-foreground dark:text-foreground">Old Generation (20% of heap)</div>
                    <div className="p-3 bg-green-500/20 border border-green-500 rounded-lg">
                      <div className="flex justify-between items-center">
                        <span className="font-mono text-sm">Tenured Space</span>
                        <Badge className="bg-green-600 text-white">100%</Badge>
                      </div>
                      <p className="text-xs text-muted-foreground dark:text-muted-foreground mt-1">Long-lived objects after threshold</p>
                    </div>
                  </div>
                </div>
              </Card>
            </div>

            {/* Detailed Explanation */}
            <Card className="p-6 bg-secondary/50 dark:bg-secondary/30 border-border">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Heap Structure Details</h3>
              <div className="grid md:grid-cols-2 gap-6">
                {[
                  {
                    title: 'Eden Space',
                    content: 'Initial allocation point for all new objects. When Eden is full, a Young Garbage Collection (Minor GC) occurs. Objects that survive are moved to Survivor space.'
                  },
                  {
                    title: 'Survivor Spaces (S0 & S1)',
                    content: 'Acts as intermediate zones. Objects oscillate between S0 and S1 during minor GCs. Age counter increments with each GC. Objects reaching age threshold promoted to Old Generation.'
                  },
                  {
                    title: 'Old Generation',
                    content: 'Contains long-lived objects. Major GC (Full GC) triggered when Old Generation is full. Expensive operation, minimized by efficient Minor GC and object tenure.'
                  },
                  {
                    title: 'Metaspace',
                    content: 'Not part of heap. Stores class metadata, method code, runtime constants. Allocated in native memory. Automatically cleaned when classes are unloaded.'
                  }
                ].map((item, idx) => (
                  <div key={idx}>
                    <h4 className="font-semibold text-foreground dark:text-foreground mb-2">{item.title}</h4>
                    <p className="text-sm text-muted-foreground dark:text-muted-foreground leading-relaxed">{item.content}</p>
                  </div>
                ))}
              </div>
            </Card>
          </TabsContent>

          {/* Memory Timeline */}
          <TabsContent value="timeline" className="space-y-6">
            <Card className="p-6 bg-card dark:bg-card border-border">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Heap Usage Over Time</h3>
              <div className="h-96">
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={memoryTimeline}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(100, 100, 100, 0.2)" />
                    <XAxis dataKey="time" stroke="rgba(100, 100, 100, 0.6)" />
                    <YAxis stroke="rgba(100, 100, 100, 0.6)" />
                    <Tooltip 
                      contentStyle={{
                        backgroundColor: 'rgba(30, 30, 30, 0.9)',
                        border: '1px solid rgba(100, 100, 100, 0.3)',
                        borderRadius: '6px',
                        color: '#fff'
                      }}
                      formatter={(value) => `${value}MB`}
                    />
                    <Legend />
                    <Line type="monotone" dataKey="heap" stroke="#3b82f6" strokeWidth={2} dot={{ r: 4 }} name="Total Heap" />
                    <Line type="monotone" dataKey="young" stroke="#f59e0b" strokeWidth={2} dot={{ r: 4 }} name="Young Gen" />
                    <Line type="monotone" dataKey="old" stroke="#10b981" strokeWidth={2} dot={{ r: 4 }} name="Old Gen" />
                  </LineChart>
                </ResponsiveContainer>
              </div>
            </Card>

            {/* GC Events Timeline */}
            <Card className="p-6 bg-secondary/50 dark:bg-secondary/30 border-border">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Key Observations</h3>
              <div className="space-y-3">
                {[
                  { time: '0-10s', event: 'Minor GC #1 triggered at 70% heap. Young Gen drops from 50MB to 10MB' },
                  { time: '20-30s', event: 'Heap pressure increases. Automatic GC collection prevents OutOfMemoryError' },
                  { time: '50-60s', event: 'Major GC occurs. Full collection. Heap drops to 35%. Long pause observable' },
                  { time: 'Pattern', event: 'Young GC fires frequently. Old GC fires infrequently but with longer pauses' }
                ].map((item, idx) => (
                  <div key={idx} className="p-3 bg-background dark:bg-background border border-border rounded-lg">
                    <div className="flex justify-between items-start">
                      <div>
                        <h4 className="font-semibold text-foreground dark:text-foreground">{item.time}</h4>
                        <p className="text-sm text-muted-foreground dark:text-muted-foreground mt-1">{item.event}</p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </Card>
          </TabsContent>

          {/* Object Movement */}
          <TabsContent value="objects" className="space-y-6">
            <Card className="p-6 bg-card dark:bg-card border-border">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Object Distribution After GC</h3>
              <div className="h-80">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={objectMovement}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(100, 100, 100, 0.2)" />
                    <XAxis dataKey="generation" stroke="rgba(100, 100, 100, 0.6)" />
                    <YAxis stroke="rgba(100, 100, 100, 0.6)" />
                    <Tooltip 
                      contentStyle={{
                        backgroundColor: 'rgba(30, 30, 30, 0.9)',
                        border: '1px solid rgba(100, 100, 100, 0.3)',
                        borderRadius: '6px',
                        color: '#fff'
                      }}
                      formatter={(value) => [`${value}`, 'Count']}
                    />
                    <Bar dataKey="count" fill="#3b82f6" radius={[8, 8, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </Card>

            {/* Object Promotion */}
            <Card className="p-6 bg-secondary/50 dark:bg-secondary/30 border-border">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Object Lifecycle & Promotion</h3>
              <div className="space-y-4">
                <div className="bg-background dark:bg-background p-4 rounded-lg border border-border">
                  <h4 className="font-semibold text-foreground dark:text-foreground mb-3">Young Object Lifecycle</h4>
                  <div className="space-y-2 font-mono text-sm">
                    <div className="flex items-center gap-2">
                      <span className="bg-blue-500/20 px-2 py-1 rounded">1. Birth</span>
                      <span className="text-muted-foreground dark:text-muted-foreground">Object created in Eden Space</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="text-primary dark:text-accent">→</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="bg-amber-500/20 px-2 py-1 rounded">2. Survival</span>
                      <span className="text-muted-foreground dark:text-muted-foreground">Minor GC: Move to Survivor (age 1)</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="text-primary dark:text-accent">→</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="bg-orange-500/20 px-2 py-1 rounded">3. Growth</span>
                      <span className="text-muted-foreground dark:text-muted-foreground">Multiple GCs: Age increases (2, 3, 4...)</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="text-primary dark:text-accent">→</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="bg-green-500/20 px-2 py-1 rounded">4. Promotion</span>
                      <span className="text-muted-foreground dark:text-muted-foreground">Age threshold (15): Move to Old Gen</span>
                    </div>
                  </div>
                </div>

                <div className="bg-background dark:bg-background p-4 rounded-lg border border-border">
                  <h4 className="font-semibold text-foreground dark:text-foreground mb-3">Age Tracking & Promotion Threshold</h4>
                  <div className="space-y-2 text-sm text-muted-foreground dark:text-muted-foreground">
                    <p>
                      <strong className="text-foreground dark:text-foreground">Age:</strong> Number of Minor GC events object has survived
                    </p>
                    <p>
                      <strong className="text-foreground dark:text-foreground">Threshold (default 15):</strong> When age reaches threshold, object promoted to Old Generation
                    </p>
                    <p>
                      <strong className="text-foreground dark:text-foreground">Configurable:</strong> Use JVM flag <code className="bg-secondary/50 px-2 py-1 rounded">-XX:MaxTenuringThreshold=N</code>
                    </p>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* Core Concepts */}
          <TabsContent value="concepts" className="space-y-6">
            <div className="grid md:grid-cols-2 gap-6">
              {[
                {
                  title: 'Generational Hypothesis',
                  desc: 'Most objects die young. Older objects are less likely to be garbage. Optimize based on this pattern.',
                  details: 'Young Gen GC is frequent but fast. Old Gen GC is rare but slow. This principle drives the generational GC design.'
                },
                {
                  title: 'Minor GC vs Major GC',
                  desc: 'Minor GC collects Young Gen only. Major GC collects entire heap.',
                  details: 'Minor GC frequent, short pauses (~50ms). Major GC rare, long pauses (~1-2 sec). Minimize major GC for responsive apps.'
                },
                {
                  title: 'Object Reachability',
                  desc: 'Objects reachable from GC roots are kept. Unreachable objects are garbage.',
                  details: 'GC roots: stack variables, static fields, active threads. GC algorithm marks reachable objects, sweeps unreachable ones.'
                },
                {
                  title: 'Stop-The-World (STW)',
                  desc: 'All application threads pause during GC. Necessary for safety and correctness.',
                  details: 'Causes latency spikes. Shorter STW pauses desired for low-latency applications. G1 and ZGC designed to minimize STW.'
                },
                {
                  title: 'Allocation Efficiency',
                  desc: 'Bump-the-pointer allocation in Eden is fast. No fragmentation like malloc.',
                  details: 'Thread-local allocation buffers (TLAB) for concurrent allocation. Lock-free allocation improves throughput.'
                },
                {
                  title: 'Memory Fragmentation',
                  desc: 'Compaction during GC reduces fragmentation. Moves objects to reclaim contiguous memory.',
                  details: 'Fragmentation reduces usable heap space. Compaction overhead justified by allocation efficiency gains.'
                }
              ].map((concept, idx) => (
                <Card key={idx} className="p-6 bg-card dark:bg-card border-border hover:border-primary dark:hover:border-accent transition-colors">
                  <h4 className="text-lg font-semibold text-foreground dark:text-foreground mb-2">{concept.title}</h4>
                  <p className="text-sm text-muted-foreground dark:text-muted-foreground mb-3">{concept.desc}</p>
                  <p className="text-xs text-muted-foreground dark:text-muted-foreground italic border-t border-border pt-3">{concept.details}</p>
                </Card>
              ))}
            </div>
          </TabsContent>
        </Tabs>
      </div>
    </div>
  )
}
