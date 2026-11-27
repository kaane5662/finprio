import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "FinPrio | Protect Your Surplus & Achieve Saving Goals On Time",
  description:
    "Fintech expense tracking, behavioral budgeting guardrails, Plaid bank sync, and predictive saving goal projections.",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body className="min-h-screen bg-navy-950 text-slatevault-100 antialiased">
        {children}
      </body>
    </html>
  );
}
