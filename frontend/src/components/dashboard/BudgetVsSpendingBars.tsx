"use client";

import React from "react";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Cell,
} from "recharts";
import { AlertTriangle } from "lucide-react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { formatCurrency } from "@/lib/utils";
import { FINPRIO_THEME } from "@/config/theme";
import type { CategorySpendingSummary } from "@/types/finprio";

interface Props {
  categories: CategorySpendingSummary[];
  warnings?: string[];
  currency?: string;
}

export function BudgetVsSpendingBars({ categories, warnings = [], currency = "USD" }: Props) {
  return (
    <Card className="h-full flex flex-col">
      <CardHeader>
        <CardTitle>Budget Guardrails vs. Actual Spending</CardTitle>
        <CardDescription>
          Green bars stay inside your safety limit; red bars signal overspend draining your goals.
        </CardDescription>
      </CardHeader>
      <CardContent className="flex-1 space-y-4">
        {warnings.length > 0 && (
          <div className="rounded-xl border border-red-500/40 bg-red-500/10 p-3 space-y-1">
            {warnings.slice(0, 3).map((w, i) => (
              <p key={i} className="flex items-center gap-2 text-xs text-red-300">
                <AlertTriangle className="h-3.5 w-3.5 shrink-0 text-red-400" />
                {w}
              </p>
            ))}
          </div>
        )}

        {categories.length === 0 ? (
          <div className="flex h-[240px] items-center justify-center text-xs text-slatevault-400">
            Create category budgets to track limit compliance.
          </div>
        ) : (
          <ResponsiveContainer width="100%" height={Math.max(240, categories.length * 46)}>
            <BarChart
              data={categories}
              layout="vertical"
              margin={{ top: 5, right: 20, left: 20, bottom: 5 }}
            >
              <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" horizontal={false} />
              <XAxis
                type="number"
                tick={{ fill: "#94A3B8", fontSize: 11 }}
                tickFormatter={(v: number) => `$${v}`}
              />
              <YAxis
                type="category"
                dataKey="title"
                width={120}
                tick={{ fill: "#CBD5E1", fontSize: 11 }}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#0B192C",
                  borderColor: "#334155",
                  borderRadius: "10px",
                  color: "#F1F5F9",
                  fontSize: "12px",
                }}
                formatter={(value: number, name: string) => [
                  formatCurrency(value, currency),
                  name === "budget" ? "Safety Budget" : "Actual Spend",
                ]}
              />
              <Bar dataKey="budget" fill="#334155" radius={[0, 4, 4, 0]} barSize={14} name="budget" />
              <Bar dataKey="spent" radius={[0, 4, 4, 0]} barSize={14} name="spent">
                {categories.map((entry) => (
                  <Cell
                    key={entry.categoryId}
                    fill={
                      entry.overBudget
                        ? FINPRIO_THEME.colors.status.danger
                        : FINPRIO_THEME.colors.status.safe
                    }
                  />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        )}
      </CardContent>
    </Card>
  );
}
