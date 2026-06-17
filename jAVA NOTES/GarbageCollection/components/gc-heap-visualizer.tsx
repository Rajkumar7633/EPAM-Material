'use client'

import { useEffect, useRef } from 'react'

interface HeapObject {
  id: number
  size: number
  age: number
  generation: 'young' | 'old'
  x: number
  y: number
}

interface GCHeapVisualizerProps {
  objects: HeapObject[]
  heapUsage: number
  isGcRunning: boolean
}

export default function GCHeapVisualizer({ 
  objects, 
  heapUsage,
  isGcRunning 
}: GCHeapVisualizerProps) {
  const canvasRef = useRef<HTMLCanvasElement>(null)

  useEffect(() => {
    const canvas = canvasRef.current
    if (!canvas) return

    const ctx = canvas.getContext('2d')
    if (!ctx) return

    // Clear canvas
    ctx.fillStyle = getComputedStyle(document.documentElement).getPropertyValue('--background').trim() || '#f8f8f8'
    ctx.fillRect(0, 0, canvas.width, canvas.height)

    // Draw heap background
    const heapHeight = (canvas.height * 0.8 * heapUsage) / 100
    ctx.fillStyle = isGcRunning ? 'rgba(239, 68, 68, 0.1)' : 'rgba(59, 130, 246, 0.05)'
    ctx.fillRect(0, canvas.height - heapHeight, canvas.width, heapHeight)

    // Draw generation lines
    const youngGenLine = canvas.height * 0.3
    ctx.strokeStyle = 'rgba(100, 100, 100, 0.3)'
    ctx.setLineDash([5, 5])
    ctx.beginPath()
    ctx.moveTo(0, youngGenLine)
    ctx.lineTo(canvas.width, youngGenLine)
    ctx.stroke()
    ctx.setLineDash([])

    // Draw generation labels
    ctx.fillStyle = 'rgba(100, 100, 100, 0.6)'
    ctx.font = '12px sans-serif'
    ctx.fillText('Old Generation', 10, youngGenLine - 10)
    ctx.fillText('Young Generation', 10, canvas.height - 10)

    // Draw objects
    objects.forEach(obj => {
      const x = (obj.x / 100) * canvas.width
      const y = youngGenLine + ((obj.y / 100) * (canvas.height - youngGenLine))
      const radius = Math.sqrt(obj.size / Math.PI) * 2

      // Draw object circle
      ctx.beginPath()
      ctx.arc(x, y, radius, 0, Math.PI * 2)
      
      if (obj.generation === 'young') {
        ctx.fillStyle = 'rgb(59, 130, 246)'
      } else {
        ctx.fillStyle = 'rgb(249, 115, 22)'
      }
      
      ctx.fill()

      // Object outline
      ctx.strokeStyle = isGcRunning ? 'rgb(239, 68, 68)' : 'rgba(0, 0, 0, 0.1)'
      ctx.lineWidth = isGcRunning ? 2 : 1
      ctx.stroke()
    })

    // Draw heap usage bar
    ctx.fillStyle = 'rgba(0, 0, 0, 0.1)'
    ctx.fillRect(canvas.width - 30, 10, 20, 100)
    
    const usageHeight = (100 * heapUsage) / 100
    ctx.fillStyle = isGcRunning ? 'rgb(239, 68, 68)' : 'rgb(34, 197, 94)'
    ctx.fillRect(canvas.width - 30, 110 - usageHeight, 20, usageHeight)

    // Draw heap usage percentage
    ctx.fillStyle = 'rgba(100, 100, 100, 0.8)'
    ctx.font = 'bold 12px sans-serif'
    ctx.fillText(`${heapUsage.toFixed(0)}%`, canvas.width - 50, 115)

  }, [objects, heapUsage, isGcRunning])

  return (
    <canvas
      ref={canvasRef}
      width={600}
      height={400}
      className="w-full border border-border rounded-lg bg-background dark:bg-background"
    />
  )
}
