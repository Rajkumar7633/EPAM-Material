'use client'

import { Card } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import Link from 'next/link'
import { ArrowLeft, Play, Copy, RotateCcw } from 'lucide-react'
import { useState } from 'react'

export default function CodePlayground() {
  const [code, setCode] = useState(`// Example: Memory allocation and GC
public class MemoryDemo {
    public static void main(String[] args) {
        // Objects created in Eden Space
        List<String> list = new ArrayList<>();
        
        for (int i = 0; i < 1000; i++) {
            String str = new String("Object-" + i);
            list.add(str); // References kept, objects stay in heap
        }
        
        // At some point, GC is triggered
        System.out.println("Heap usage: " + 
            Runtime.getRuntime().totalMemory());
            
        list.clear(); // Dereferenced - can be collected
        System.gc(); // Request GC (not guaranteed)
        
        System.out.println("After GC: " + 
            Runtime.getRuntime().freeMemory());
    }
}`)

  const [output, setOutput] = useState('')
  const [isRunning, setIsRunning] = useState(false)

  const handleRun = () => {
    setIsRunning(true)
    setOutput('Simulating Java execution...\nHeap usage: 512 MB\nGarbage Collection triggered...\nAfter GC: 256 MB\n\nAnalysis:\n- 1000 String objects created in Eden\n- All references released after list.clear()\n- Major GC triggered, freed memory')
    setTimeout(() => setIsRunning(false), 2000)
  }

  const handleCopy = () => {
    navigator.clipboard.writeText(code)
  }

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

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="mb-8">
          <h1 className="text-5xl font-bold text-foreground dark:text-foreground mb-4">Java Code Playground</h1>
          <p className="text-xl text-muted-foreground dark:text-muted-foreground">
            Write and execute Java code with real-time memory tracking
          </p>
        </div>

        <div className="grid lg:grid-cols-2 gap-6">
          {/* Code Editor */}
          <Card className="p-6 bg-card dark:bg-card border-border flex flex-col h-96 lg:h-auto">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-lg font-semibold text-foreground dark:text-foreground">Code Editor</h3>
              <Badge variant="outline" className="border-primary dark:border-accent">Java</Badge>
            </div>
            
            <textarea
              value={code}
              onChange={(e) => setCode(e.target.value)}
              className="flex-1 bg-secondary/50 dark:bg-secondary/30 border border-border rounded-lg p-4 font-mono text-sm resize-none text-foreground dark:text-foreground focus:outline-none focus:ring-2 focus:ring-primary dark:focus:ring-accent"
            />
            
            <div className="flex gap-2 mt-4">
              <Button 
                onClick={handleRun}
                disabled={isRunning}
                className="flex-1 bg-primary dark:bg-accent text-primary-foreground dark:text-accent-foreground"
              >
                <Play className="w-4 h-4 mr-2" /> Run Code
              </Button>
              <Button 
                onClick={handleCopy}
                variant="outline"
                className="flex-1 border-border"
              >
                <Copy className="w-4 h-4 mr-2" /> Copy
              </Button>
              <Button 
                onClick={() => setCode('')}
                variant="outline"
                className="flex-1 border-border"
              >
                <RotateCcw className="w-4 h-4" />
              </Button>
            </div>
          </Card>

          {/* Output & Analysis */}
          <Card className="p-6 bg-card dark:bg-card border-border flex flex-col">
            <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Output & Memory Analysis</h3>
            
            <div className="flex-1 bg-secondary/50 dark:bg-secondary/30 border border-border rounded-lg p-4 font-mono text-sm text-foreground dark:text-foreground overflow-y-auto mb-4">
              {output || <span className="text-muted-foreground dark:text-muted-foreground">Output will appear here...</span>}
            </div>

            <Card className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
              <h4 className="font-semibold text-foreground dark:text-foreground mb-2 text-sm">Memory Info</h4>
              <div className="text-xs text-muted-foreground dark:text-muted-foreground space-y-1">
                <div className="flex justify-between">
                  <span>Heap Size:</span>
                  <span className="text-primary dark:text-accent font-bold">512 MB</span>
                </div>
                <div className="flex justify-between">
                  <span>Used:</span>
                  <span className="text-primary dark:text-accent font-bold">256 MB</span>
                </div>
                <div className="flex justify-between">
                  <span>Free:</span>
                  <span className="text-primary dark:text-accent font-bold">256 MB</span>
                </div>
              </div>
            </Card>
          </Card>
        </div>

        {/* Examples */}
        <div className="mt-12">
          <h2 className="text-2xl font-bold text-foreground dark:text-foreground mb-6">Code Examples</h2>
          <div className="grid md:grid-cols-2 gap-6">
            {[
              {
                title: 'String Creation & Memory',
                desc: 'Shows how strings occupy heap memory and how GC collects them',
                code: `String str1 = new String("Hello");
String str2 = str1; // Reference copy
str1 = null; // Dereference
// str1 can be garbage collected
// str2 still references object`
              },
              {
                title: 'Array Allocation',
                desc: 'Arrays allocation and memory patterns',
                code: `int[] arr = new int[1000];
// Allocated in heap, reference in stack
// Size: 1000 * 4 bytes = 4000 bytes

arr = null; // Dereference
// Can be collected by GC`
              },
              {
                title: 'Object Lifecycle',
                desc: 'Complete object creation and collection cycle',
                code: `Object obj = new Object();
obj = null; // Dereference
// Mark phase: Not reachable
// Sweep phase: Memory freed

// New objects can reuse this memory`
              },
              {
                title: 'Memory Leak Pattern',
                desc: 'How to accidentally keep references',
                code: `List<String> cache = new ArrayList<>();
for (int i = 0; i < 1000000; i++) {
    String str = getData();
    cache.add(str); // Never cleared!
}
// Memory grows unbounded`
              }
            ].map((example, idx) => (
              <Card key={idx} className="p-6 bg-card dark:bg-card border-border hover:border-primary dark:hover:border-accent transition-colors cursor-pointer" onClick={() => setCode(example.code)}>
                <h4 className="font-semibold text-foreground dark:text-foreground mb-2">{example.title}</h4>
                <p className="text-sm text-muted-foreground dark:text-muted-foreground mb-4">{example.desc}</p>
                <div className="bg-secondary/50 dark:bg-secondary/30 rounded p-3 text-xs font-mono text-foreground dark:text-foreground overflow-x-auto">
                  {example.code}
                </div>
              </Card>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
