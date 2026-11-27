"use client";

import React from "react";
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend } from "recharts";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { formatCurrency } from "@/lib/utils";
import { FINPRIO_THEME } from "@/config/theme";
import type { CategorySpendingSummary } from "@/types/finprio";

interface Props {
  categories: CategorySpendingSummary[];
  currency?: string;
}

export function CategoryPieChart({ categories, currency = "USD" }: Props) {
  const activeSlices = categories.filter((c) => c.spent > 0);

  return (
    <Card className="h-full flex flex-col">
      <CardHeader>
        <CardTitle>Spending Share by Category</CardTitle>
        <CardDescription>
          Visualizing where your monthly cash flow goes across categories.
        </CardDescription>
      </CardHeader>
      <CardContent className="flex-1 min-h-[300px]">
        {activeSlices.length === 0 ? (
          <div className="flex h-[260px] items-center justify-center text-xs text-slatevault-400">
            No category spending recorded this month yet.
          </div>
        ) : (
          <ResponsiveContainer width="100%" height={290}>
            <PieChart>
              <Pie
                data={activeSlices}
                dataKey="spent"
                nameKey="title"
                cx="50%"
                cy="48%"
                innerRadius={58}
                outerRadius={95}
                paddingAngle={3}
              >
                {activeSlices.map((entry, idx) => (
                  <Cell
                    key={entry.categoryId}
                    fill={
                      entry.color ||
                      FINPRIO_THEME.colors.chartPalette[
                        idx % FINPRIO_THEME.colors.chartPalette.length
                      ]
                    }
                  />
                ))}
              </Pie>
              <Tooltip
                contentStyle={{
                  backgroundColor: "#0B192C",
                  borderColor: "#334155",
                  borderRadius: "10px",
                  color: "#F1F5F9",
                  fontSize: "12px",
                }}
                formatter={(value: number) => formatCurrency(value, currency)}
              />
              <Legend
                wrapperStyle={{ fontSize: "12px", color: "#CBD5E1" }}
              />
            </PieChart>
          </ResponsiveContainer>
        )}
      </CardContent>
    </Card>
  );
}
