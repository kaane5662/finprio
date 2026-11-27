"use client";

import React from "react";
import Link from "next/link";
import { AlertTriangle, CheckCircle2, Rocket, ShieldCheck, ArrowUpRight } from "lucide-react";
import { formatCurrency } from "@/lib/utils";
import { Progress } from "@/components/ui/progress";
import type { SavingGoal } from "@/types/finprio";

interface GoalStripProps {
  goals: SavingGoal[];
  currency?: string;
}

export function GoalStrip({ goals, currency = "USD" }: GoalStripProps) {
  if (!goals.length) {
    return (
      <div className="rounded-xl border border-dashed border-slatevault-700 bg-navy-900/50 p-4 flex items-center justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-white">No saving goals locked in yet</p>
          <p className="text-xs text-slatevault-400">
            Unassigned surplus tends to evaporate into impulse spending. Anchor a goal now.
          </p>
        </div>
        <Link
          href="/goals"
          className="shrink-0 rounded-lg bg-gold-500 px-3.5 py-2 text-xs font-semibold text-navy-950 hover:bg-gold-400"
        >
          Protect First Goal
        </Link>
      </div>
    );
  }

  return (
    <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
      {goals.map((goal) => {
        const meta = getStatusMeta(goal.status);
        const Icon = meta.icon;
        return (
          <Link
            key={goal.id}
            href={`/saving-goals/${goal.id}`}
            className="group rounded-xl border border-slatevault-800 bg-navy-900/90 p-3.5 transition-all hover:border-gold-500/60 hover:bg-navy-800/80"
          >
            <div className="flex items-start justify-between gap-2">
              <div className="flex items-center gap-2 min-w-0">
                <span className={`inline-flex h-7 w-7 shrink-0 items-center justify-center rounded-lg ${meta.bg}`}>
                  <Icon className={`h-4 w-4 ${meta.color}`} />
                </span>
                <div className="min-w-0">
                  <p className="text-sm font-semibold text-white truncate group-hover:text-gold-300">
                    {goal.title}
                  </p>
                  <p className={`text-[11px] font-medium ${meta.color}`}>{meta.label}</p>
                </div>
              </div>
              <ArrowUpRight className="h-4 w-4 shrink-0 text-slatevault-500 group-hover:text-gold-400" />
            </div>

            <div className="mt-3 space-y-1.5">
              <div className="flex items-center justify-between text-xs">
                <span className="text-slatevault-300">
                  {formatCurrency(goal.currentAmount, currency)} / {formatCurrency(goal.amount, currency)}
                </span>
                <span className="font-semibold text-gold-400">{goal.progressPercent}%</span>
              </div>
              <Progress value={goal.progressPercent} barClassName={meta.bar} />
            </div>
          </Link>
        );
      })}
    </div>
  );
}

export function getStatusMeta(status: string) {
  switch (status) {
    case "ACHIEVED":
      return {
        label: "Achieved & Secured",
        icon: ShieldCheck,
        color: "text-emerald-400",
        bg: "bg-emerald-500/15",
        bar: "bg-emerald-500",
      };
    case "AHEAD":
      return {
        label: "Achievable Earlier",
        icon: Rocket,
        color: "text-gold-400",
        bg: "bg-gold-500/15",
        bar: "bg-gold-500",
      };
    case "ON_TRACK":
      return {
        label: "On Track",
        icon: CheckCircle2,
        color: "text-emerald-400",
        bg: "bg-emerald-500/15",
        bar: "bg-emerald-500",
      };
    default:
      return {
        label: "At Risk — Action Needed",
        icon: AlertTriangle,
        color: "text-red-400",
        bg: "bg-red-500/15",
        bar: "bg-red-500",
      };
  }
}
