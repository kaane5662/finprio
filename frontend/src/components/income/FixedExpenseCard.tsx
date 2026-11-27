"use client";

import React from "react";
import { Pencil, Trash2, Shield } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { formatCurrency } from "@/lib/utils";
import type { FixedExpense } from "@/types/finprio";

interface FixedExpenseCardProps {
  expense: FixedExpense;
  currency?: string;
  onEdit: (item: FixedExpense) => void;
  onDelete: (item: FixedExpense) => void;
}

export function FixedExpenseCard({ expense, currency = "USD", onEdit, onDelete }: FixedExpenseCardProps) {
  return (
    <div className="flex items-center justify-between gap-3 rounded-xl border border-slatevault-800 bg-navy-900/70 px-4 py-3 hover:border-slatevault-600 transition-colors">
      <div className="flex items-center gap-3 min-w-0">
        <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-slatevault-800 text-slatevault-300">
          <Shield className="h-4 w-4" />
        </div>
        <div className="min-w-0">
          <div className="flex items-center gap-2">
            <p className="text-sm font-medium text-white truncate">{expense.title}</p>
            <Badge variant="slate" className="text-[10px]">
              Due day {expense.dueDay}
            </Badge>
          </div>
          {expense.description && (
            <p className="text-xs text-slatevault-400 truncate">{expense.description}</p>
          )}
        </div>
      </div>

      <div className="flex items-center gap-3 shrink-0">
        <span className="text-sm font-semibold text-amber-300">
          -{formatCurrency(expense.monthlyEquivalent, currency)}/mo
        </span>
        <button
          onClick={() => onEdit(expense)}
          className="rounded-lg p-1.5 text-slatevault-400 hover:bg-navy-800 hover:text-gold-400"
          title="Edit fixed expense"
        >
          <Pencil className="h-3.5 w-3.5" />
        </button>
        <button
          onClick={() => onDelete(expense)}
          className="rounded-lg p-1.5 text-slatevault-400 hover:bg-navy-800 hover:text-red-400"
          title="Remove fixed expense"
        >
          <Trash2 className="h-3.5 w-3.5" />
        </button>
      </div>
    </div>
  );
}
