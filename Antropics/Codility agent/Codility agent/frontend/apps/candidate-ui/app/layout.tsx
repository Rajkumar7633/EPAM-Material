import type { ReactNode } from "react";
import { Suspense } from "react";
import { Inter } from "next/font/google";
import "./globals.css";
import { CandidateProviders } from "@/components/CandidateProviders";
import { AppChrome } from "@/components/AppChrome";
import { LoadingShell } from "@/components/LoadingShell";

const inter = Inter({
  subsets: ["latin"],
  variable: "--font-sans",
});

export const metadata = {
  title: "CodEval — Candidate",
  description: "Secure coding assessments for candidates",
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en" className={inter.variable}>
      <body
        className={`${inter.className} font-sans`}
        style={{
          margin: 0,
          minHeight: "100vh",
          backgroundColor: "#020617",
          color: "#e2e8f0",
        }}
      >
        <Suspense fallback={<LoadingShell label="Loading CodEval…" />}>
          <CandidateProviders>
            <AppChrome>{children}</AppChrome>
          </CandidateProviders>
        </Suspense>
      </body>
    </html>
  );
}
