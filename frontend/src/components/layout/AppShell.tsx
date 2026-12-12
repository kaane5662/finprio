"use client";

import React, { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { Menu, ShieldCheck } from "lucide-react";
import { api } from "@/lib/api";
import { Sidebar } from "./Sidebar";
import { PlaidSyncButton } from "./PlaidSyncButton";
import type { User } from "@/types/finprio";

interface AppShellProps {
  title: string;
  subtitle?: string;
  headerActions?: React.ReactNode;
  children: (user: User) => React.ReactNode;
}

export function AppShell({ title, subtitle, headerActions, children }: AppShellProps) {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const [openMobile, setOpenMobile] = useState(false);

  useEffect(() => {
    let mounted = true;
    api.auth
      .me()
      .then((u) => {
        if (mounted) {
          setUser(u);
          setLoading(false);
        }
      })
      .catch(() => {
        if (mounted) {
          router.replace("/login");
        }
      });
    return () => {
      mounted = false;
    };
  }, [router]);

  if (loading || !user) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-navy-950 text-slatevault-300">
        <div className="flex items-center gap-3 rounded-2xl border border-slatevault-800 bg-navy-900 px-6 py-4">
          <ShieldCheck className="h-5 w-5 animate-pulse text-gold-400" />
          <span className="text-sm font-medium">Verifying protected session...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="flex min-h-screen bg-navy-950 text-slatevault-100">
      <Sidebar user={user} openMobile={openMobile} onCloseMobile={() => setOpenMobile(false)} />

      <div className="flex flex-1 flex-col min-w-0">
        <header className="sticky top-0 z-30 flex items-center justify-between gap-4 border-b border-slatevault-800 bg-navy-950/90 px-4 py-3.5 backdrop-blur md:px-8">
          <div className="flex items-center gap-3 min-w-0">
            <button
              onClick={() => setOpenMobile(true)}
              className="rounded-lg border border-slatevault-800 bg-navy-900 p-2 text-slatevault-300 hover:text-white lg:hidden"
              aria-label="Open menu"
            >
              <Menu className="h-4 w-4" />
            </button>
            <div className="min-w-0">
              <h1 className="text-lg font-bold tracking-tight text-white truncate md:text-xl">
                {title}
              </h1>
              {subtitle && (
                <p className="text-xs text-slatevault-400 truncate">{subtitle}</p>
              )}
            </div>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <PlaidSyncButton />
            {headerActions}
          </div>
        </header>

        <main className="flex-1 p-4 md:p-8 max-w-7xl w-full mx-auto space-y-6">
          {children(user)}
        </main>
      </div>
    </div>
  );
}
