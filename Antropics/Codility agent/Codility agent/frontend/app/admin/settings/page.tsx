'use client';

import { useState, useEffect } from 'react';
import { AdminNavbar } from '@/components/shared/admin-navbar';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Mail, Bell, Lock, Database, Save } from 'lucide-react';
import { getStoredUser, isAuthenticated } from '@/lib/auth';
import { useRouter } from 'next/navigation';

interface Settings {
  systemName: string;
  adminEmail: string;
  enableNotifications: boolean;
  defaultTestDuration: number;
  maxCandidatesPerTest: number;
  enableAutoGrading: boolean;
  executionTimeout: number;
  mailServer: string;
  mailPort: number;
}

export default function SettingsPage() {
  const router = useRouter();
  const user = getStoredUser();
  const [settings, setSettings] = useState<Settings>({
    systemName: 'Code Assessment Platform',
    adminEmail: 'admin@assessment.com',
    enableNotifications: true,
    defaultTestDuration: 90,
    maxCandidatesPerTest: 100,
    enableAutoGrading: true,
    executionTimeout: 10,
    mailServer: 'smtp.gmail.com',
    mailPort: 587,
  });
  const [isSaving, setIsSaving] = useState(false);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!isAuthenticated() || user?.role !== 'admin') {
      router.push('/login');
      return;
    }

    // TODO: Fetch actual settings from API
    setIsLoading(false);
  }, [router, user]);

  const handleSave = async () => {
    setIsSaving(true);
    // TODO: Call API to save settings
    setTimeout(() => {
      setIsSaving(false);
      alert('Settings saved successfully!');
    }, 1000);
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-background">
        <AdminNavbar />
        <div className="flex items-center justify-center h-96">
          <p className="text-muted-foreground">Loading settings...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <AdminNavbar />

      <main className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-foreground">Settings</h1>
          <p className="text-muted-foreground mt-1">
            Configure system preferences and parameters
          </p>
        </div>

        {/* General Settings */}
        <Card className="mb-6">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Mail className="w-5 h-5" />
              General Settings
            </CardTitle>
            <CardDescription>System name and contact information</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-foreground mb-2">
                System Name
              </label>
              <Input
                value={settings.systemName}
                onChange={(e) =>
                  setSettings({ ...settings, systemName: e.target.value })
                }
                placeholder="System name"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-foreground mb-2">
                Admin Email
              </label>
              <Input
                type="email"
                value={settings.adminEmail}
                onChange={(e) =>
                  setSettings({ ...settings, adminEmail: e.target.value })
                }
                placeholder="admin@example.com"
              />
            </div>
          </CardContent>
        </Card>

        {/* Test Configuration */}
        <Card className="mb-6">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Database className="w-5 h-5" />
              Test Configuration
            </CardTitle>
            <CardDescription>Default test parameters and limits</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Default Test Duration (minutes)
                </label>
                <Input
                  type="number"
                  value={settings.defaultTestDuration}
                  onChange={(e) =>
                    setSettings({
                      ...settings,
                      defaultTestDuration: parseInt(e.target.value),
                    })
                  }
                  placeholder="90"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Max Candidates per Test
                </label>
                <Input
                  type="number"
                  value={settings.maxCandidatesPerTest}
                  onChange={(e) =>
                    setSettings({
                      ...settings,
                      maxCandidatesPerTest: parseInt(e.target.value),
                    })
                  }
                  placeholder="100"
                />
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Execution Settings */}
        <Card className="mb-6">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Lock className="w-5 h-5" />
              Code Execution Settings
            </CardTitle>
            <CardDescription>Configure sandbox and execution parameters</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Execution Timeout (seconds)
                </label>
                <Input
                  type="number"
                  value={settings.executionTimeout}
                  onChange={(e) =>
                    setSettings({
                      ...settings,
                      executionTimeout: parseInt(e.target.value),
                    })
                  }
                  placeholder="10"
                />
                <p className="text-xs text-muted-foreground mt-1">
                  Maximum time allowed for code execution
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Enable Auto-Grading
                </label>
                <div className="flex items-center gap-4">
                  <button
                    onClick={() =>
                      setSettings({
                        ...settings,
                        enableAutoGrading: !settings.enableAutoGrading,
                      })
                    }
                    className={`relative inline-flex h-8 w-14 items-center rounded-full transition-colors ${
                      settings.enableAutoGrading ? 'bg-primary' : 'bg-secondary'
                    }`}
                  >
                    <span
                      className={`inline-block h-6 w-6 transform rounded-full bg-white transition-transform ${
                        settings.enableAutoGrading ? 'translate-x-7' : 'translate-x-1'
                      }`}
                    />
                  </button>
                  <span className="text-sm text-muted-foreground">
                    {settings.enableAutoGrading ? 'Enabled' : 'Disabled'}
                  </span>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Notification Settings */}
        <Card className="mb-6">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Bell className="w-5 h-5" />
              Notifications
            </CardTitle>
            <CardDescription>Email and notification preferences</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-foreground mb-2">
                Enable Notifications
              </label>
              <div className="flex items-center gap-4">
                <button
                  onClick={() =>
                    setSettings({
                      ...settings,
                      enableNotifications: !settings.enableNotifications,
                    })
                  }
                  className={`relative inline-flex h-8 w-14 items-center rounded-full transition-colors ${
                    settings.enableNotifications ? 'bg-primary' : 'bg-secondary'
                  }`}
                >
                  <span
                    className={`inline-block h-6 w-6 transform rounded-full bg-white transition-transform ${
                      settings.enableNotifications ? 'translate-x-7' : 'translate-x-1'
                    }`}
                  />
                </button>
                <span className="text-sm text-muted-foreground">
                  {settings.enableNotifications
                    ? 'Notifications enabled'
                    : 'Notifications disabled'}
                </span>
              </div>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-4 border-t border-border">
              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Mail Server
                </label>
                <Input
                  value={settings.mailServer}
                  onChange={(e) =>
                    setSettings({ ...settings, mailServer: e.target.value })
                  }
                  placeholder="smtp.gmail.com"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Mail Port
                </label>
                <Input
                  type="number"
                  value={settings.mailPort}
                  onChange={(e) =>
                    setSettings({
                      ...settings,
                      mailPort: parseInt(e.target.value),
                    })
                  }
                  placeholder="587"
                />
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Save Button */}
        <div className="flex gap-4 justify-end">
          <Button variant="outline">Cancel</Button>
          <Button onClick={handleSave} disabled={isSaving}>
            <Save className="w-4 h-4 mr-2" />
            {isSaving ? 'Saving...' : 'Save Settings'}
          </Button>
        </div>
      </main>
    </div>
  );
}
