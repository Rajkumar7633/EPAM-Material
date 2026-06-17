'use client';

import { Card } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { ArrowLeft, Lightbulb } from 'lucide-react';
import Link from 'next/link';

export default function GCDeepDive() {
  return (
    <div className="min-h-screen bg-background">
      {/* NAVBAR */}
      <nav className="sticky top-0 z-50 bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 py-4">
          <Link href="/" className="flex items-center gap-2 text-primary hover:opacity-80">
            <ArrowLeft className="w-5 h-5" />
            Back to Home
          </Link>
        </div>
      </nav>

      {/* MAIN */}
      <div className="max-w-7xl mx-auto px-4 py-12">
        <h1 className="text-5xl font-bold mb-4">Garbage Collection Deep Dive</h1>
        <p className="text-xl text-muted-foreground mb-12">
          Complete theory, practical examples, and edge cases
        </p>

        <Tabs defaultValue="fundamentals" className="w-full">
          <TabsList className="grid w-full grid-cols-2 mb-8">
            <TabsTrigger value="fundamentals">Fundamentals</TabsTrigger>
            <TabsTrigger value="generational">Generational GC</TabsTrigger>
          </TabsList>

          {/* ================= FUNDAMENTALS ================= */}
          <TabsContent value="fundamentals">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">What is Garbage Collection?</h2>

              <p className="mb-4">
                Garbage Collection (GC) is an automatic memory management mechanism in Java.
                It removes objects that are no longer reachable.
              </p>

              <Alert>
                <Lightbulb className="h-4 w-4" />
                <AlertDescription>
                  GC does NOT run immediately after object becomes eligible.
                </AlertDescription>
              </Alert>

              {/* GC ROOT SECTION (FIXED) */}
              <div className="mt-6">
                <h3 className="text-xl font-semibold mb-3 text-primary">
                  GC Root Set
                </h3>

                <div className="space-y-3">
                  <p className="text-sm">
                    Objects reachable from these roots are NOT garbage:
                  </p>

                  <div className="grid gap-3">
                    <div className="bg-card border p-3 rounded">
                      <h4>1. Stack Variables</h4>
                    </div>

                    <div className="bg-card border p-3 rounded">
                      <h4>2. Static Variables</h4>
                    </div>

                    <div className="bg-card border p-3 rounded">
                      <h4>3. Instance Variables</h4>
                    </div>

                    <div className="bg-card border p-3 rounded">
                      <h4>4. JNI References</h4>
                      <p className="text-xs">Native C/C++ references</p>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* ================= GENERATIONAL ================= */}
          <TabsContent value="generational">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">Generational GC</h2>

              <p className="mb-4">
                Most objects die young → JVM optimizes using Young & Old generation.
              </p>

              <div className="bg-secondary/10 p-4 rounded">
                <p className="text-sm">
                  Young GC is fast (~20ms), Full GC is slow (~500ms+)
                </p>
              </div>
            </Card>
          </TabsContent>
        </Tabs>

        {/* FOOTER */}
        <div className="mt-12">
          <Link href="/" className="flex items-center gap-2 text-primary">
            <ArrowLeft className="w-5 h-5" />
            Back
          </Link>
        </div>
      </div>
    </div>
  );
}