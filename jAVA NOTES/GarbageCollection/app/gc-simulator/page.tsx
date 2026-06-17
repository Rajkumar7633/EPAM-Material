'use client'

import { useState, useEffect } from 'react'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Slider } from '@/components/ui/slider'
import { Badge } from '@/components/ui/badge'
import { Play, Pause, RotateCcw, Zap } from 'lucide-react'
import Link from 'next/link'
import GCHeapVisualizer from '@/components/gc-heap-visualizer'
import GCMetrics from '@/components/gc-metrics'

export default function GCSimulator() {
  const [isRunning, setIsRunning] = useState(false)
  const [speed, setSpeed] = useState(1)
  const [objectCount, setObjectCount] = useState(0)
  const [heapUsage, setHeapUsage] = useState(0)
  const [gcPauses, setGcPauses] = useState<number[]>([])
  const [objects, setObjects] = useState<any[]>([])

  useEffect(() => {
    if (!isRunning) return

    const interval = setInterval(() => {
      // Simulate object creation
      if (Math.random() > 0.3) {
        const newObject = {
          id: Math.random(),
          size: Math.floor(Math.random() * 100) + 10,
          age: 0,
          generation: Math.random() > 0.8 ? 'old' : 'young',
          x: Math.random() * 100,
          y: Math.random() * 100
        }
        setObjects(prev => [...prev.slice(-200), newObject])
        setObjectCount(prev => prev + 1)
        setHeapUsage(prev => Math.min(100, prev + (speed * 2)))
      }

      // Simulate garbage collection
      if (heapUsage > 75 + Math.random() * 20) {
        const pauseTime = Math.floor(Math.random() * 50) + 20
        setGcPauses(prev => [...prev.slice(-10), pauseTime])
        
        setObjects(prev => {
          const newObjects = prev.filter(obj => {
            if (obj.generation === 'young') {
              return Math.random() > 0.7
            } else {
              return Math.random() > 0.2
            }
          })
          return newObjects
        })
        
        setHeapUsage(prev => Math.max(20, prev - 40))
      } else {
        setHeapUsage(prev => Math.max(0, prev - 0.5))
      }
    }, 1000 / speed)

    return () => clearInterval(interval)
  }, [isRunning, speed, heapUsage])

  const reset = () => {
    setIsRunning(false)
    setObjectCount(0)
    setHeapUsage(0)
    setGcPauses([])
    setObjects([])
  }

  return (
    <div className="min-h-screen bg-background dark:bg-background">
      {/* Navigation */}
      <nav className="sticky top-0 z-50 bg-background/95 dark:bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4 flex justify-between items-center">
          <Link href="/" className="flex items-center gap-2">
            <div className="w-10 h-10 rounded-lg bg-primary dark:bg-accent flex items-center justify-center">
              <Zap className="w-6 h-6 text-primary-foreground dark:text-accent-foreground" />
            </div>
            <h1 className="text-xl font-bold text-foreground dark:text-foreground">GC Simulator</h1>
          </Link>
        </div>
      </nav>

      {/* Main Content */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="grid lg:grid-cols-4 gap-6">
          {/* Left Control Panel */}
          <div className="lg:col-span-1 space-y-4">
            <Card className="p-6 bg-card dark:bg-card border-border">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Controls</h3>
              
              <div className="space-y-4">
                <div className="flex gap-2">
                  <Button 
                    onClick={() => setIsRunning(!isRunning)}
                    className="flex-1 bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground"
                  >
                    {isRunning ? (
                      <><Pause className="w-4 h-4 mr-2" /> Pause</>
                    ) : (
                      <><Play className="w-4 h-4 mr-2" /> Start</>
                    )}
                  </Button>
                  <Button 
                    onClick={reset}
                    variant="outline"
                    className="flex-1 border-border"
                  >
                    <RotateCcw className="w-4 h-4" />
                  </Button>
                </div>

                <div>
                  <label className="text-sm font-medium text-foreground dark:text-foreground mb-2 block">
                    Speed: {speed}x
                  </label>
                  <Slider 
                    value={[speed]} 
                    onValueChange={(val) => setSpeed(val[0])}
                    min={0.5}
                    max={3}
                    step={0.5}
                    className="w-full"
                  />
                </div>

                <div className="space-y-2 pt-4 border-t border-border">
                  <div className="flex justify-between text-sm">
                    <span className="text-muted-foreground dark:text-muted-foreground">Objects</span>
                    <span className="font-bold text-primary dark:text-accent">{objectCount}</span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span className="text-muted-foreground dark:text-muted-foreground">Heap Usage</span>
                    <span className="font-bold text-primary dark:text-accent">{heapUsage.toFixed(1)}%</span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span className="text-muted-foreground dark:text-muted-foreground">GC Pauses</span>
                    <span className="font-bold text-primary dark:text-accent">{gcPauses.length}</span>
                  </div>
                </div>
              </div>
            </Card>

            <Card className="p-6 bg-card dark:bg-card border-border">
              <h4 className="font-semibold text-foreground dark:text-foreground mb-2">Legend</h4>
              <div className="space-y-2 text-sm">
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 rounded-full bg-blue-500"></div>
                  <span className="text-muted-foreground dark:text-muted-foreground">Young Gen</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 rounded-full bg-orange-500"></div>
                  <span className="text-muted-foreground dark:text-muted-foreground">Old Gen</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 rounded-full bg-red-500"></div>
                  <span className="text-muted-foreground dark:text-muted-foreground">GC Event</span>
                </div>
              </div>
            </Card>
          </div>

          {/* Visualizer Area */}
          <div className="lg:col-span-3 space-y-4">
            {/* Heap Visualization */}
            <Card className="p-6 bg-card dark:bg-card border-border">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Heap Memory Visualization</h3>
              <GCHeapVisualizer 
                objects={objects} 
                heapUsage={heapUsage}
                isGcRunning={gcPauses.length % 2 === 1}
              />
            </Card>

            {/* Metrics */}
            <GCMetrics heapUsage={heapUsage} gcPauses={gcPauses} />

            {/* Information Panel */}
            <Card className="p-6 bg-secondary/50 dark:bg-secondary/30 border-border">
              <h4 className="font-semibold text-foreground dark:text-foreground mb-2">How It Works</h4>
              <div className="text-sm text-muted-foreground dark:text-muted-foreground space-y-2">
                <p>
                  This simulator demonstrates real-time garbage collection in the JVM. Objects are created (blue dots) and moved through generations.
                </p>
                <p>
                  When heap usage exceeds 75%, an automatic garbage collection is triggered, which reclaims memory from dead objects.
                </p>
                <p>
                  Watch the memory patterns and understand how the JVM manages memory efficiently.
                </p>
              </div>
            </Card>
          </div>
        </div>
      </div>
    </div>
  )
}
