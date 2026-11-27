"use client";

import React from "react";
import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { formatCurrency } from "@/lib/utils";
import { FINPRIO_THEME } from "@/config/theme";
import type { SpendingTimeSeriesResponse } from "@/types/finprio";

interface Props {
  data: SpendingTimeSeriesResponse;
  currency?: string;
}

export function SpendingTimeSeriesChart({ data, currency = "USD" }: Props) {
  return (
    <Card className="h-full flex flex-col">
      <CardHeader className="flex flex-row items-center justify-between gap-4 pb-2">
        <div>
          <CardTitle>Monthly Spending Velocity ({data.month})</CardTitle>
          <CardDescription>
            Cumulative & daily outflow — spot spend acceleration before month-end erosion.
          </CardDescription>
        </div>
        <div className="text-right shrink-0">
          <p className="text-xs text-slatevault-400">Avg / Day</p>
          <p className="text-sm font-bold text-gold-400">
            {formatCurrency(data.averageDailySpend, currency)}
          </p>
        </div>
      </CardHeader>
      <CardContent className="flex-1 min-h-[270px] pt-2">
        <ResponsiveContainer width="100%" height={270}>
          <AreaChart data={data.points} margin={{ top: 10, right: 12, left: 0, bottom: 0 }}>
            <defs>
              <linearGradient id="goldCumGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor={FINPRIO_THEME.colors.gold[500]} stopOpacity={0.45} />
                <stop offset="95%" stopColor={FINPRIO_THEME.colors.gold[500]} stopOpacity={0.02} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" />
            <XAxis
              dataKey="date"
              tick={{ fill: "#94A3B8", fontSize: 11 }}
              tickFormatter={(v: string) => v.slice(8)}
            />
            <YAxis
              tick={{ fill: "#94A3B8", fontSize: 11 }}
              tickFormatter={(v: number) => `$${v}`}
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
                name === "cumulativeSpend" ? "Cumulative Spend" : "Daily Spend",
              ]}
            />
            <Area
              type="monotone"
              dataKey="cumulativeSpend"
              stroke={FINPRIO_THEME.colors.gold[500]}
              strokeWidth={2.5}
              fillOpacity={1}
              fill="url(#goldCumGrad)"
            />
            <Area
              type="monotone"
              dataKey="dailySpend"
              stroke="#38BDF8"
              strokeWidth={1.8}
              fillOpacity={0}
            />
          </AreaChart>
        </ResponsiveContainer>
      </CardContent>
    </Card>
  );
}
