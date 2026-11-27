"use client";

import React from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import {
  LayoutDashboard,
  Wallet,
  Target,
  Tags,
  BarChart3,
  Landmark,
  Settings,
  LogOut,
  ShieldCheck,
  X,
} from "lucide-react";
import { cn } from "@/lib/utils";
import { api } from "@/lib/api";
import { FINPRIO_THEME } from "@/config/theme";
import type { User } from "@/types/finprio";

const NAV_ITEMS = [
  { href: "/dashboard", label: "Overview", icon: LayoutDashboard },
  { href: "/income", label: "Income & Bills", icon: Wallet },
  { href: "/goals", label: "Saving Goals", icon: Target },
  { href: "/categories", label: "Categories", icon: Tags },
  { href: "/spending", label: "Spending", icon: BarChart3 },
  { href: "/accounts", label: "Accounts", icon: Landmark },
  { href: "/settings", label: "Settings", icon: Settings },
];

interface SidebarProps {
  user: User;
  openMobile: boolean;
  onCloseMobile: () => void;
}

export function Sidebar({ user, openMobile, onCloseMobile }: SidebarProps) {
  const pathname = usePathname();
  const router = useRouter();

  const handleSignout = async () => {
    try {
      await api.auth.signout();
    } catch {
      // clear session client-side even if already expired
    }
    router.push("/login");
  };

  return (
    <>
      {openMobile && (
        <div
          className="fixed inset-0 z-40 bg-black/60 lg:hidden"
          onClick={onCloseMobile}
        />
      )}
      <aside
        className={cn(
          "fixed inset-y-0 left-0 z-50 flex w-64 flex-col border-r border-slatevault-800 bg-navy-900 transition-transform duration-200 lg:static lg:translate-x-0",
          openMobile ? "translate-x-0" : "-translate-x-full"
        )}
      >
        <div className="flex items-center justify-between border-b border-slatevault-800 px-5 py-4">
          <Link href="/dashboard" className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gold-500/15 border border-gold-500/40 text-gold-400">
              <ShieldCheck className="h-5 w-5" />
            </div>
            <div>
              <span className="text-lg font-bold tracking-tight text-white">
                {FINPRIO_THEME.brandName}
              </span>
              <p className="text-[10px] uppercase tracking-widest text-gold-400">
                Wealth Guard
              </p>
            </div>
          </Link>
          <button
            onClick={onCloseMobile}
            className="rounded-lg p-1 text-slatevault-400 hover:bg-navy-800 lg:hidden"
            aria-label="Close sidebar"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="flex-1 space-y-1 p-3 overflow-y-auto">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            const active =
              pathname === item.href ||
              (item.href === "/goals" && pathname.startsWith("/saving-goals"));
            return (
              <Link
                key={item.href}
                href={item.href}
                onClick={onCloseMobile}
                className={cn(
                  "flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition-all",
                  active
                    ? "bg-gold-500/15 text-gold-300 border border-gold-500/30 shadow-sm"
                    : "text-slatevault-300 hover:bg-navy-800 hover:text-white border border-transparent"
                )}
              >
                <Icon className={cn("h-4 w-4", active ? "text-gold-400" : "text-slatevault-400")} />
                {item.label}
              </Link>
            );
          })}
        </nav>

        <div className="border-t border-slatevault-800 p-4 space-y-3">
          <div className="rounded-xl bg-navy-950/70 border border-slatevault-800 p-3">
            <p className="text-xs font-semibold text-white truncate">{user.fullName || user.email}</p>
            <p className="text-[11px] text-slatevault-400 truncate">{user.email}</p>
            <div className="mt-2 flex items-center justify-between text-[11px]">
              <span className="text-slatevault-400">Risk Posture</span>
              <span className="font-semibold text-gold-400">{user.riskTolerance || "CONSERVATIVE"}</span>
            </div>
          </div>

          <button
            onClick={handleSignout}
            className="flex w-full items-center justify-center gap-2 rounded-xl border border-slatevault-700 bg-navy-950/60 px-3 py-2 text-xs font-medium text-slatevault-300 hover:border-red-500/50 hover:text-red-300 transition-colors"
          >
            <LogOut className="h-3.5 w-3.5" />
            Sign Out Safely
          </button>
        </div>
      </aside>
    </>
  );
}
