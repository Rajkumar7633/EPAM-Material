'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import Link from 'next/link'
import { ArrowLeft, Cpu, Package, Zap } from 'lucide-react'

export default function JVMGuide() {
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
          <h1 className="text-5xl font-bold text-foreground dark:text-foreground mb-4">JVM, JDK, and JRE Explained</h1>
          <p className="text-xl text-muted-foreground dark:text-muted-foreground max-w-2xl">
            Deep dive into the core components of Java ecosystem and understand how they work together.
          </p>
        </div>

        <Tabs defaultValue="jvm" className="w-full">
          <TabsList className="grid w-full grid-cols-3 mb-8">
            <TabsTrigger value="jvm" className="flex items-center gap-2">
              <Cpu className="w-4 h-4" />
              JVM
            </TabsTrigger>
            <TabsTrigger value="jdk" className="flex items-center gap-2">
              <Package className="w-4 h-4" />
              JDK
            </TabsTrigger>
            <TabsTrigger value="jre" className="flex items-center gap-2">
              <Zap className="w-4 h-4" />
              JRE
            </TabsTrigger>
          </TabsList>

          {/* JVM Tab */}
          <TabsContent value="jvm" className="space-y-6">
            <Card className="p-8 bg-card dark:bg-card border-border">
              <div className="flex items-start gap-4 mb-6">
                <div className="w-12 h-12 rounded-lg bg-primary/10 dark:bg-accent/10 flex items-center justify-center">
                  <Cpu className="w-6 h-6 text-primary dark:text-accent" />
                </div>
                <div>
                  <h2 className="text-3xl font-bold text-foreground dark:text-foreground">Java Virtual Machine (JVM)</h2>
                  <p className="text-muted-foreground dark:text-muted-foreground mt-1">An abstract computing machine that enables a computer to run Java programs</p>
                </div>
              </div>

              <div className="space-y-6">
                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">What is JVM?</h3>
                  <p className="text-muted-foreground dark:text-muted-foreground leading-relaxed">
                    The Java Virtual Machine is an abstract computing machine that enables a computer to run Java programs and programs written in other languages that are compiled to Java bytecode. The JVM is a specification that provides a runtime environment to execute Java bytecode.
                  </p>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">Key Characteristics</h3>
                  <div className="grid md:grid-cols-2 gap-4">
                    {[
                      { title: 'Platform Independent', desc: 'Write once, run anywhere (WORA)' },
                      { title: 'Bytecode Compilation', desc: 'Java source compiled to bytecode' },
                      { title: 'Runtime Execution', desc: 'JVM interprets/JIT compiles bytecode' },
                      { title: 'Memory Management', desc: 'Automatic garbage collection' },
                      { title: 'Security Sandbox', desc: 'Controlled execution environment' },
                      { title: 'Performance', desc: 'JIT compilation for speed' }
                    ].map((item, idx) => (
                      <Card key={idx} className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                        <h4 className="font-semibold text-foreground dark:text-foreground mb-1">{item.title}</h4>
                        <p className="text-sm text-muted-foreground dark:text-muted-foreground">{item.desc}</p>
                      </Card>
                    ))}
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">JVM Architecture</h3>
                  <div className="bg-secondary/30 dark:bg-secondary/20 rounded-lg p-6 border border-border">
                    <div className="space-y-4 font-mono text-sm">
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent font-bold">┌─────────────────────────┐</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">│</span>
                        <span>Class Loader</span>
                        <span className="text-primary dark:text-accent">│</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">├─────────────────────────┤</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">│</span>
                        <span>Bytecode Verifier</span>
                        <span className="text-primary dark:text-accent">│</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">├─────────────────────────┤</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">│</span>
                        <span>Execution Engine (JIT)</span>
                        <span className="text-primary dark:text-accent">│</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">├─────────────────────────┤</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">│</span>
                        <span>Garbage Collector</span>
                        <span className="text-primary dark:text-accent">│</span>
                      </div>
                      <div className="flex items-center gap-4">
                        <span className="text-primary dark:text-accent">└─────────────────────────┘</span>
                      </div>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">Memory Structure</h3>
                  <div className="space-y-3">
                    {[
                      { 
                        name: 'Heap', 
                        desc: 'Shared memory for object allocation, managed by garbage collector',
                        details: 'Young Generation (Eden, Survivor S0, S1) and Old Generation'
                      },
                      { 
                        name: 'Stack', 
                        desc: 'Per-thread memory for method calls and local variables',
                        details: 'LIFO structure, automatically freed when methods return'
                      },
                      { 
                        name: 'Metaspace', 
                        desc: 'Stores class structures, method data, code, constants',
                        details: 'Located in native memory (not in heap)'
                      },
                      { 
                        name: 'Program Counter (PC)', 
                        desc: 'Contains address of currently executing JVM instruction',
                        details: 'One per thread, null for native methods'
                      }
                    ].map((mem, idx) => (
                      <Card key={idx} className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                        <div className="flex justify-between items-start mb-2">
                          <h4 className="font-semibold text-foreground dark:text-foreground">{mem.name}</h4>
                          <Badge variant="outline" className="border-primary dark:border-accent">{mem.name}</Badge>
                        </div>
                        <p className="text-sm text-muted-foreground dark:text-muted-foreground mb-1">{mem.desc}</p>
                        <p className="text-xs text-muted-foreground dark:text-muted-foreground italic">{mem.details}</p>
                      </Card>
                    ))}
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* JDK Tab */}
          <TabsContent value="jdk" className="space-y-6">
            <Card className="p-8 bg-card dark:bg-card border-border">
              <div className="flex items-start gap-4 mb-6">
                <div className="w-12 h-12 rounded-lg bg-primary/10 dark:bg-accent/10 flex items-center justify-center">
                  <Package className="w-6 h-6 text-primary dark:text-accent" />
                </div>
                <div>
                  <h2 className="text-3xl font-bold text-foreground dark:text-foreground">Java Development Kit (JDK)</h2>
                  <p className="text-muted-foreground dark:text-muted-foreground mt-1">A complete package for developing Java applications</p>
                </div>
              </div>

              <div className="space-y-6">
                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">What is JDK?</h3>
                  <p className="text-muted-foreground dark:text-muted-foreground leading-relaxed">
                    The Java Development Kit is a software development environment used to develop Java applications. It includes the JRE, compiler (javac), debugger, and other development tools necessary for Java application development.
                  </p>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">Components Included</h3>
                  <div className="grid md:grid-cols-2 gap-4">
                    {[
                      { tool: 'javac', desc: 'Java Compiler - Compiles .java to .class bytecode' },
                      { tool: 'java', desc: 'Java Launcher - Executes Java applications' },
                      { tool: 'jar', desc: 'Archive Tool - Creates JAR files' },
                      { tool: 'javadoc', desc: 'Documentation Generator - Creates API docs' },
                      { tool: 'jdb', desc: 'Java Debugger - Debug Java programs' },
                      { tool: 'jps', desc: 'Process Status - Lists running JVM processes' },
                      { tool: 'jstat', desc: 'Statistics Tool - Monitors JVM performance' },
                      { tool: 'jstack', desc: 'Stack Tool - Shows thread stack traces' }
                    ].map((item, idx) => (
                      <Card key={idx} className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                        <h4 className="font-mono font-semibold text-primary dark:text-accent mb-1">{item.tool}</h4>
                        <p className="text-sm text-muted-foreground dark:text-muted-foreground">{item.desc}</p>
                      </Card>
                    ))}
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">JDK Versions & Features</h3>
                  <div className="space-y-3">
                    {[
                      { version: 'JDK 8', feature: 'Lambda expressions, Streams API, Date-Time API' },
                      { version: 'JDK 11 (LTS)', feature: 'Modules, var keyword, Single-file programs' },
                      { version: 'JDK 17 (LTS)', feature: 'Records, Sealed classes, Pattern matching' },
                      { version: 'JDK 21 (LTS)', feature: 'Virtual threads, String templates, Sequenced collections' }
                    ].map((item, idx) => (
                      <Card key={idx} className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border flex justify-between items-center">
                        <h4 className="font-semibold text-foreground dark:text-foreground">{item.version}</h4>
                        <p className="text-sm text-muted-foreground dark:text-muted-foreground text-right">{item.feature}</p>
                      </Card>
                    ))}
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">Compilation & Execution Flow</h3>
                  <div className="bg-secondary/30 dark:bg-secondary/20 rounded-lg p-6 border border-border">
                    <div className="space-y-3 font-mono text-sm">
                      <div className="flex items-center gap-2">
                        <span>Source Code (.java)</span>
                        <span className="text-primary dark:text-accent">→</span>
                        <span>[javac]</span>
                        <span className="text-primary dark:text-accent">→</span>
                      </div>
                      <div className="flex items-center gap-2">
                        <span>Bytecode (.class)</span>
                        <span className="text-primary dark:text-accent">→</span>
                        <span>[ClassLoader]</span>
                        <span className="text-primary dark:text-accent">→</span>
                      </div>
                      <div className="flex items-center gap-2">
                        <span>JVM Execution</span>
                        <span className="text-primary dark:text-accent">→</span>
                        <span>[JIT/Interpreter]</span>
                        <span className="text-primary dark:text-accent">→</span>
                      </div>
                      <div className="flex items-center gap-2">
                        <span>Machine Code</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* JRE Tab */}
          <TabsContent value="jre" className="space-y-6">
            <Card className="p-8 bg-card dark:bg-card border-border">
              <div className="flex items-start gap-4 mb-6">
                <div className="w-12 h-12 rounded-lg bg-primary/10 dark:bg-accent/10 flex items-center justify-center">
                  <Zap className="w-6 h-6 text-primary dark:text-accent" />
                </div>
                <div>
                  <h2 className="text-3xl font-bold text-foreground dark:text-foreground">Java Runtime Environment (JRE)</h2>
                  <p className="text-muted-foreground dark:text-muted-foreground mt-1">A runtime package for executing Java applications</p>
                </div>
              </div>

              <div className="space-y-6">
                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">What is JRE?</h3>
                  <p className="text-muted-foreground dark:text-muted-foreground leading-relaxed">
                    The Java Runtime Environment is a subset of the JDK. It contains only the JVM and standard library classes needed to run Java applications. Users who only want to run Java programs (not develop them) need the JRE.
                  </p>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">JRE Components</h3>
                  <div className="space-y-3">
                    {[
                      { comp: 'JVM', desc: 'The Java Virtual Machine that executes bytecode' },
                      { comp: 'Standard Library', desc: 'java.lang, java.util, java.io, etc.' },
                      { comp: 'Class Loader', desc: 'Dynamically loads Java classes at runtime' },
                      { comp: 'Security Manager', desc: 'Enforces security policies' },
                      { comp: 'Runtime Library', desc: 'Core libraries needed for program execution' }
                    ].map((item, idx) => (
                      <Card key={idx} className="p-4 bg-secondary/50 dark:bg-secondary/30 border-border">
                        <div className="flex justify-between items-start">
                          <h4 className="font-semibold text-foreground dark:text-foreground">{item.comp}</h4>
                        </div>
                        <p className="text-sm text-muted-foreground dark:text-muted-foreground mt-1">{item.desc}</p>
                      </Card>
                    ))}
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold text-foreground dark:text-foreground mb-3">Comparison: JDK vs JRE vs JVM</h3>
                  <div className="overflow-x-auto">
                    <table className="w-full text-sm">
                      <thead>
                        <tr className="border-b border-border">
                          <th className="text-left p-3 font-semibold text-foreground dark:text-foreground">Feature</th>
                          <th className="text-left p-3 font-semibold text-foreground dark:text-foreground">JVM</th>
                          <th className="text-left p-3 font-semibold text-foreground dark:text-foreground">JRE</th>
                          <th className="text-left p-3 font-semibold text-foreground dark:text-foreground">JDK</th>
                        </tr>
                      </thead>
                      <tbody>
                        {[
                          { feat: 'Compiler', jvm: '✗', jre: '✗', jdk: '✓' },
                          { feat: 'Execution', jvm: '✓', jre: '✓', jdk: '✓' },
                          { feat: 'Debugger', jvm: '✗', jre: '✗', jdk: '✓' },
                          { feat: 'Development', jvm: '✗', jre: '✗', jdk: '✓' },
                          { feat: 'Size', jvm: 'Small', jre: 'Medium', jdk: 'Large' },
                          { feat: 'Use Case', jvm: 'Runtime', jre: 'Run Apps', jdk: 'Development' }
                        ].map((row, idx) => (
                          <tr key={idx} className="border-b border-border hover:bg-secondary/30 dark:hover:bg-secondary/20">
                            <td className="p-3 font-medium text-foreground dark:text-foreground">{row.feat}</td>
                            <td className="p-3 text-muted-foreground dark:text-muted-foreground">{row.jvm}</td>
                            <td className="p-3 text-muted-foreground dark:text-muted-foreground">{row.jre}</td>
                            <td className="p-3 text-muted-foreground dark:text-muted-foreground">{row.jdk}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>
        </Tabs>
      </div>
    </div>
  )
}
