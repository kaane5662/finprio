"use client";

import React from "react";
import { Pencil, Trash2, ArrowDownToLine } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { formatCurrency } from "@/lib/utils";
import type { FixedIncome } from "@/types/finprio";

interface IncomeStreamCardProps {
  income: FixedIncome;
  totalIncome: number;
  currency?: string;
  onEdit: (item: FixedIncome) => void;
  onDelete: (item: FixedIncome) => void;
}

export function IncomeStreamCard({
  income,
  totalIncome,
  currency = "USD",
  onEdit,
  onDelete,
}: IncomeStreamCardProps) {
  const share = totalIncome > 0 ? Math.round((income.monthlyEquivalent / totalIncome) * 100) : 0;

  return (
    <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 rounded-xl border border-slatevault-800 bg-gradient-to-r from-navy-900 via-navy-900 to-navy-800/80 p-4 hover:border-gold-500/50 transition-colors">
      <div className="flex items-start gap-3.5 min-w-0">
        <div className="mt-0.5 flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-gold-500/15 border border-gold-500/30 text-gold-400">
          <ArrowDownToLine className="h-5 w-5" />
        </div>
        <div className="min-w-0">
          <div className="flex flex-wrap items-center gap-2">
            <h3 className="text-sm font-semibold text-white">{income.title}</h3>
            <Badge variant="gold">{income.frequency}</Badge>
            <Badge variant="slate">{share}% of inflow</Badge>
          </div>
          {income.description && (
            <p className="mt-1 text-xs text-slatevault-400">{income.description}</p>
          )}
        </div>
      </div>

      <div className="flex items-center justify-between sm:justify-end gap-4 shrink-0">
        <div className="text-left sm:text-right">
          <p className="text-lg font-bold text-emerald-400">
            +{formatCurrency(income.monthlyEquivalent, currency)}
            <span className="text-[11px] font-normal text-slatevault-400"> /mo</span>
          </p>
          {income.frequency !== "MONTHLY" && (
            <p className="text-[11px] text-slatevault-400">
              {formatCurrency(income.amount, currency)} per cycle
            </p>
          )}
        </div>
        <div className="flex items-center gap-1">
          <button
            onClick={() => onEdit(income)}
            title="Edit income stream"
            className="rounded-lg p-2 text-slatevault-400 hover:bg-navy-800 hover:text-gold-400"
          >
            <Pencil className="h-4 w-4" />
          </button>
          <button
            onClick={() => onDelete(income)}
            title="Remove income stream"
            className="rounded-lg p-2 text-slatevault-400 hover:bg-navy-800 hover:text-red-400"
          >
            <Trash2 className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  );
}
