import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Code2, Users, BarChart3, Zap, Shield, Smartphone } from 'lucide-react';

export const metadata = {
  title: 'Code Assessment Platform | Professional Coding Assessments',
  description: 'Comprehensive platform for creating and managing technical assessments with real-time code execution and AI-powered scoring.',
};

export default function Home() {
  return (
    <div className="min-h-screen bg-background">
      {/* Navigation */}
      <nav className="border-b border-border bg-background sticky top-0 z-40">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 py-4 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 bg-primary rounded flex items-center justify-center">
              <span className="text-primary-foreground font-bold text-sm">CA</span>
            </div>
            <span className="text-sm font-semibold text-foreground">Assessment Platform</span>
          </div>
          <div className="flex gap-3">
            <Link href="/login">
              <Button variant="ghost" size="sm">Log in</Button>
            </Link>
            <Link href="/login">
              <Button size="sm">Get Started</Button>
            </Link>
          </div>
        </div>
      </nav>

      <main>
        {/* Hero Section */}
        <section className="max-w-6xl mx-auto px-4 sm:px-6 py-20 text-center">
          <div className="space-y-6">
            <h1 className="text-4xl sm:text-5xl font-bold text-foreground text-balance leading-tight">
              Professional Code Assessment Platform
            </h1>
            <p className="text-base text-muted-foreground max-w-xl mx-auto text-balance">
              Create and manage technical assessments with real-time code execution, automated scoring, and detailed candidate insights.
            </p>
            <div className="flex gap-3 justify-center pt-2">
              <Link href="/login">
                <Button size="sm">Start Now</Button>
              </Link>
              <Button size="sm" variant="outline">
                Learn More
              </Button>
            </div>
          </div>

          {/* Hero Image Placeholder */}
          <div className="mt-16 rounded-2xl border border-border bg-secondary/50 p-8 h-96 flex items-center justify-center">
            <p className="text-muted-foreground">Dashboard Preview</p>
          </div>
        </section>

        {/* Features Section */}
        <section className="max-w-6xl mx-auto px-4 sm:px-6 py-20">
          <h2 className="text-3xl font-bold text-center text-foreground mb-12">
            Key Features
          </h2>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div className="border border-border rounded-lg p-6">
              <Code2 className="w-6 h-6 text-primary mb-3" />
              <h3 className="font-semibold text-foreground mb-2">Code Execution</h3>
              <p className="text-sm text-muted-foreground">
                Execute code in isolated Docker containers with multiple language support
              </p>
            </div>

            <div className="border border-border rounded-lg p-6">
              <Users className="w-6 h-6 text-primary mb-3" />
              <h3 className="font-semibold text-foreground mb-2">Dual Dashboards</h3>
              <p className="text-sm text-muted-foreground">
                Separate interfaces for administrators and candidates
              </p>
            </div>

            <div className="border border-border rounded-lg p-6">
              <BarChart3 className="w-6 h-6 text-primary mb-3" />
              <h3 className="font-semibold text-foreground mb-2">Analytics</h3>
              <p className="text-sm text-muted-foreground">
                Performance metrics and detailed evaluation reports
              </p>
            </div>

            <div className="border border-border rounded-lg p-6">
              <Zap className="w-6 h-6 text-primary mb-3" />
              <h3 className="font-semibold text-foreground mb-2">Scalable</h3>
              <p className="text-sm text-muted-foreground">
                Microservices architecture for independent scaling
              </p>
            </div>

            <div className="border border-border rounded-lg p-6">
              <Shield className="w-6 h-6 text-primary mb-3" />
              <h3 className="font-semibold text-foreground mb-2">Secure</h3>
              <p className="text-sm text-muted-foreground">
                Sandboxed execution with resource limits and isolation
              </p>
            </div>

            <div className="border border-border rounded-lg p-6">
              <Smartphone className="w-6 h-6 text-primary mb-3" />
              <h3 className="font-semibold text-foreground mb-2">Responsive</h3>
              <p className="text-sm text-muted-foreground">
                Works seamlessly on desktop, tablet, and mobile
              </p>
            </div>
          </div>
        </section>

        {/* Tech Stack Section */}
        <section className="max-w-6xl mx-auto px-4 sm:px-6 py-20 border-t border-border">
          <h2 className="text-3xl font-bold text-center text-foreground mb-12">
            Tech Stack
          </h2>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
            <div className="border border-border rounded-lg p-6">
              <h3 className="font-semibold text-lg text-foreground mb-4">Frontend</h3>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li>• Next.js 16 with App Router</li>
                <li>• React 19 with TypeScript</li>
                <li>• Tailwind CSS + shadcn/ui</li>
                <li>• Monaco Editor</li>
                <li>• SWR for data fetching</li>
              </ul>
            </div>

            <div className="border border-border rounded-lg p-6">
              <h3 className="font-semibold text-lg text-foreground mb-4">Backend</h3>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li>• Spring Boot 3.x Microservices</li>
                <li>• PostgreSQL Database</li>
                <li>• Apache Kafka Messaging</li>
                <li>• Redis Caching & Sessions</li>
                <li>• Docker Containers</li>
              </ul>
            </div>
          </div>
        </section>

        {/* CTA Section */}
        <section className="max-w-6xl mx-auto px-4 sm:px-6 py-20 border-t border-border text-center">
          <h2 className="text-3xl font-bold text-foreground mb-4">
            Ready to start?
          </h2>
          <p className="text-base text-muted-foreground max-w-lg mx-auto mb-8">
            Create your first assessment and evaluate candidates with our platform.
          </p>
          <Link href="/login">
            <Button size="sm">Sign In</Button>
          </Link>
        </section>
      </main>

      {/* Footer */}
      <footer className="border-t border-border py-12 mt-20">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 bg-primary rounded flex items-center justify-center">
              <span className="text-primary-foreground font-bold text-xs">CA</span>
            </div>
            <span className="text-sm font-semibold">Assessment Platform</span>
          </div>
          <p className="text-xs text-muted-foreground">
            © 2024 Code Assessment. All rights reserved.
          </p>
        </div>
      </footer>
    </div>
  );
}
