'use client'

import { Card } from '@/components/ui/card'
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts'

interface GCMetricsProps {
  heapUsage: number
  gcPauses: number[]
}

export default function GCMetrics({ heapUsage, gcPauses }: GCMetricsProps) {
  // Prepare data for chart
  const chartData = gcPauses.map((pause, index) => ({
    name: `GC ${index + 1}`,
    pauseTime: pause
  }))

  const avgPause = gcPauses.length > 0 
    ? (gcPauses.reduce((a, b) => a + b, 0) / gcPauses.length).toFixed(1)
    : 0

  const maxPause = gcPauses.length > 0 
    ? Math.max(...gcPauses).toFixed(1)
    : 0

  return (
    <div className="grid md:grid-cols-2 gap-6">
      {/* GC Pause Times */}
      <Card className="p-6 bg-card dark:bg-card border-border">
        <h4 className="font-semibold text-foreground dark:text-foreground mb-4">GC Pause Times</h4>
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={chartData.slice(-10)}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(100, 100, 100, 0.2)" />
              <XAxis 
                dataKey="name" 
                stroke="rgba(100, 100, 100, 0.6)"
                style={{ fontSize: '12px' }}
              />
              <YAxis 
                stroke="rgba(100, 100, 100, 0.6)"
                style={{ fontSize: '12px' }}
              />
              <Tooltip 
                contentStyle={{
                  backgroundColor: 'rgba(30, 30, 30, 0.9)',
                  border: '1px solid rgba(100, 100, 100, 0.3)',
                  borderRadius: '6px',
                  color: '#fff'
                }}
                formatter={(value) => `${value}ms`}
              />
              <Line 
                type="monotone" 
                dataKey="pauseTime" 
                stroke="rgb(239, 68, 68)" 
                dot={{ fill: 'rgb(239, 68, 68)', r: 4 }}
                strokeWidth={2}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </Card>

      {/* Statistics */}
      <Card className="p-6 bg-card dark:bg-card border-border">
        <h4 className="font-semibold text-foreground dark:text-foreground mb-4">Statistics</h4>
        <div className="space-y-4">
          <div className="p-4 bg-primary/10 dark:bg-accent/10 rounded-lg">
            <div className="text-sm text-muted-foreground dark:text-muted-foreground">Current Heap Usage</div>
            <div className="text-3xl font-bold text-primary dark:text-accent mt-1">{heapUsage.toFixed(1)}%</div>
          </div>

          <div className="p-4 bg-blue-500/10 rounded-lg">
            <div className="text-sm text-muted-foreground dark:text-muted-foreground">Total GC Events</div>
            <div className="text-3xl font-bold text-blue-600 dark:text-blue-400 mt-1">{gcPauses.length}</div>
          </div>

          <div className="p-4 bg-orange-500/10 rounded-lg">
            <div className="text-sm text-muted-foreground dark:text-muted-foreground">Average Pause Time</div>
            <div className="text-3xl font-bold text-orange-600 dark:text-orange-400 mt-1">{avgPause}ms</div>
          </div>

          <div className="p-4 bg-red-500/10 rounded-lg">
            <div className="text-sm text-muted-foreground dark:text-muted-foreground">Max Pause Time</div>
            <div className="text-3xl font-bold text-red-600 dark:text-red-400 mt-1">{maxPause}ms</div>
          </div>
        </div>
      </Card>
    </div>
  )
}
