"use client";

import React from "react";
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  ReferenceLine,
} from "recharts";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { formatCurrency } from "@/lib/utils";
import { FINPRIO_THEME } from "@/config/theme";
import type { GoalProjectionPoint } from "@/types/finprio";

interface Props {
  trajectory: GoalProjectionPoint[];
  targetAmount: number;
  currency?: string;
}

export function GoalProjectionChart({ trajectory, targetAmount, currency = "USD" }: Props) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Projected Trajectory vs. Expected Milestone Path</CardTitle>
        <CardDescription>
          Compares your required pace (Gold) against your real cash-flow savings pace (Emerald/Sky).
        </CardDescription>
      </CardHeader>
      <CardContent className="h-[340px]">
        <ResponsiveContainer width="100%" height={320}>
          <LineChart data={trajectory} margin={{ top: 10, right: 20, left: 0, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" />
            <XAxis dataKey="month" tick={{ fill: "#94A3B8", fontSize: 11 }} />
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
                name === "expectedSaved" ? "Required Pace" : "Your Projected Pace",
              ]}
            />
            <Legend />
            <ReferenceLine
              y={targetAmount}
              stroke="#F59E0B"
              strokeDasharray="5 5"
              label={{ value: "Goal Target", fill: "#F59E0B", fontSize: 11 }}
            />
            <Line
              type="monotone"
              dataKey="expectedSaved"
              name="Required Pace"
              stroke={FINPRIO_THEME.colors.gold[500]}
              strokeWidth={2.5}
              dot={false}
            />
            <Line
              type="monotone"
              dataKey="projectedSaved"
              name="Your Projected Pace"
              stroke="#10B981"
              strokeWidth={3}
              dot={{ r: 3 }}
            />
          </LineChart>
        </ResponsiveContainer>
      </CardContent>
    </Card>
  );
}
