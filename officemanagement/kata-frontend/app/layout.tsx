import type { Metadata } from 'next';
import './globals.css';
import { AppProvider } from './context/AppContext';

export const metadata: Metadata = {
  title: 'Office Supply Management',
  description: 'Manage office supply requests and inventory',
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en" className="h-full">
      <body className="h-full bg-gray-50 antialiased">
        <AppProvider>{children}</AppProvider>
      </body>
    </html>
  );
}
