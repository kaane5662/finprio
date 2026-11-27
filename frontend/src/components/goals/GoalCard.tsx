"use client";

import React from "react";
import Link from "next/link";
import { Pencil, Trash2, Calendar, ArrowRight } from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { formatCurrency, formatShortDate } from "@/lib/utils";
import { getStatusMeta } from "@/components/dashboard/GoalStrip";
import type { SavingGoal } from "@/types/finprio";

interface GoalCardProps {
  goal: SavingGoal;
  currency?: string;
  onEdit: (goal: SavingGoal) => void;
  onDelete: (goal: SavingGoal) => void;
}

export function GoalCard({ goal, currency = "USD", onEdit, onDelete }: GoalCardProps) {
  const meta = getStatusMeta(goal.status);
  const Icon = meta.icon;
  const remaining = Math.max(0, goal.amount - goal.currentAmount);

  return (
    <Card className="group border-slatevault-800 bg-navy-900 hover:border-gold-500/60 transition-all flex flex-col justify-between">
      <CardContent className="p-5 space-y-4">
        <div className="flex items-start justify-between gap-2">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className={`h-10 w-10 shrink-0 rounded-xl flex items-center justify-center ${meta.bg}`}>
              <Icon className={`h-5 w-5 ${meta.color}`} />
            </div>
            <div className="min-w-0">
              <Link
                href={`/saving-goals/${goal.id}`}
                className="text-base font-bold text-white hover:text-gold-300 truncate block"
              >
                {goal.title}
              </Link>
              <Badge
                variant={
                  goal.status === "AT_RISK"
                    ? "danger"
                    : goal.status === "AHEAD"
                    ? "gold"
                    : "safe"
                }
                className="mt-1"
              >
                {meta.label}
              </Badge>
            </div>
          </div>

          <div className="flex items-center gap-1 shrink-0">
            <button
              onClick={() => onEdit(goal)}
              title="Edit saving goal"
              className="rounded-lg p-1.5 text-slatevault-400 hover:bg-navy-800 hover:text-gold-400"
            >
              <Pencil className="h-4 w-4" />
            </button>
            <button
              onClick={() => onDelete(goal)}
              title="Delete saving goal"
              className="rounded-lg p-1.5 text-slatevault-400 hover:bg-navy-800 hover:text-red-400"
            >
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        </div>

        {goal.description && (
          <p className="text-xs text-slatevault-400 line-clamp-2">{goal.description}</p>
        )}

        <div className="rounded-xl bg-navy-950/80 border border-slatevault-800 p-3.5 space-y-2">
          <div className="flex items-baseline justify-between">
            <span className="text-xl font-bold text-white">
              {formatCurrency(goal.currentAmount, currency)}
            </span>
            <span className="text-xs text-slatevault-400">
              of {formatCurrency(goal.amount, currency)}
            </span>
          </div>
          <div className="h-2.5 w-full rounded-full bg-slatevault-800 overflow-hidden">
            <div
              className={`h-full rounded-full transition-all ${meta.bar}`}
              style={{ width: `${Math.min(100, goal.progressPercent)}%` }}
            />
          </div>
          <div className="flex items-center justify-between text-[11px] text-slatevault-400">
            <span>{goal.progressPercent}% funded</span>
            <span>{formatCurrency(remaining, currency)} remaining</span>
          </div>
        </div>

        <div className="flex items-center justify-between text-xs pt-1">
          <span className="flex items-center gap-1.5 text-slatevault-400">
            <Calendar className="h-3.5 w-3.5 text-gold-400" />
            Target: {formatShortDate(goal.expectedDate)}
          </span>
          <Link
            href={`/saving-goals/${goal.id}`}
            className="inline-flex items-center gap-1 font-semibold text-gold-400 hover:text-gold-300"
          >
            Projection
            <ArrowRight className="h-3.5 w-3.5" />
          </Link>
        </div>
      </CardContent>
    </Card>
  );
}
