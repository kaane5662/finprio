"use client";

import React from "react";
import { Pencil, Trash2, AlertCircle, CheckCircle2 } from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Progress } from "@/components/ui/progress";
import { formatCurrency } from "@/lib/utils";
import type { UserCategory } from "@/types/finprio";

interface CategoryCardProps {
  category: UserCategory;
  currency?: string;
  onEdit: (cat: UserCategory) => void;
  onDelete: (cat: UserCategory) => void;
}

export function CategoryCard({ category, currency = "USD", onEdit, onDelete }: CategoryCardProps) {
  const budget = category.budget || 0;
  const spent = category.currentMonthSpend || 0;
  const pct = budget > 0 ? Math.min(100, Math.round((spent / budget) * 100)) : spent > 0 ? 100 : 0;
  const over = budget > 0 && spent > budget;

  return (
    <Card className="group relative overflow-hidden border-slatevault-800 hover:border-gold-500/50 transition-all">
      <div
        className="h-1.5 w-full"
        style={{ backgroundColor: over ? "#EF4444" : category.color || "#D4AF37" }}
      />
      <CardContent className="p-5 space-y-4">
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              <Badge variant={category.isCustom ? "gold" : "slate"}>{category.label}</Badge>
              <span className="text-[11px] text-slatevault-400">P{category.priority}</span>
            </div>
            <h3 className="mt-2 text-base font-semibold text-white truncate">{category.title}</h3>
            <p className="mt-0.5 text-xs text-slatevault-400 line-clamp-2">{category.description}</p>
          </div>
          <div className="flex items-center gap-1 shrink-0">
            <button
              onClick={() => onEdit(category)}
              title="Edit category guardrail"
              className="rounded-lg p-1.5 text-slatevault-400 hover:bg-navy-800 hover:text-gold-400"
            >
              <Pencil className="h-4 w-4" />
            </button>
            <button
              onClick={() => onDelete(category)}
              title="Remove category"
              className="rounded-lg p-1.5 text-slatevault-400 hover:bg-navy-800 hover:text-red-400"
            >
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        </div>

        <div className="space-y-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="text-slatevault-300">
              Spent: <strong className="text-white">{formatCurrency(spent, currency)}</strong>
            </span>
            <span className="text-slatevault-400">
              Limit: <strong className="text-gold-300">{formatCurrency(budget, currency)}</strong>
            </span>
          </div>
          <Progress value={pct} barClassName={over ? "bg-red-500" : "bg-emerald-500"} />
          <div className="flex items-center justify-between text-[11px]">
            {over ? (
              <span className="flex items-center gap-1 text-red-400 font-medium">
                <AlertCircle className="h-3.5 w-3.5" />
                Over by {formatCurrency(spent - budget, currency)}
              </span>
            ) : (
              <span className="flex items-center gap-1 text-emerald-400">
                <CheckCircle2 className="h-3.5 w-3.5" />
                {formatCurrency(Math.max(0, budget - spent), currency)} left safe
              </span>
            )}
            <span className="text-slatevault-400">{category.percentAllocation}% alloc</span>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
