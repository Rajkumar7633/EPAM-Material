import type { ReactNode } from "react";
import "./globals.css";

export const metadata = {
  title: "CodEval Admin",
  description: "Admin and manager dashboard for CodEval",
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
