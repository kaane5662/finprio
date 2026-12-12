"use client";

import React from "react";
import { TrendingUp, CreditCard, ShieldAlert, PiggyBank } from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { formatCurrency } from "@/lib/utils";
import type { OverviewInfo } from "@/types/finprio";

interface SummaryCardsProps {
  overview: OverviewInfo;
  currency?: string;
}

export function SummaryCards({ overview, currency = "USD" }: SummaryCardsProps) {
  const isPositiveSavings = overview.approximateSavings >= 0;

  return (
    <div className="space-y-3">
      <Card className="border-gold-500/30 bg-gradient-to-br from-navy-900 to-navy-800">
        <CardContent className="p-4 flex items-start gap-3">
          <ShieldAlert className="h-5 w-5 shrink-0 text-gold-400 mt-0.5" />
          <div>
            <p className="text-xs font-semibold uppercase tracking-wider text-gold-400">
              Behavioral Risk Guard
            </p>
            <p className="mt-1 text-xs text-slatevault-200 leading-relaxed">
              {overview.nudgeBanner}
            </p>
          </div>
        </CardContent>
      </Card>

      <div className="grid grid-cols-1 gap-3 sm:grid-cols-3 lg:grid-cols-1">
        <Card>
          <CardContent className="p-4 flex items-center justify-between">
            <div>
              <p className="text-xs text-slatevault-400">Fixed Monthly Income</p>
              <p className="mt-1 text-2xl font-bold text-white">
                {formatCurrency(overview.totalFixedIncome, currency)}
              </p>
              <p className="text-[11px] text-slatevault-400 mt-0.5">
                Fixed bills: {formatCurrency(overview.totalFixedExpenses, currency)}
              </p>
            </div>
            <div className="h-10 w-10 rounded-xl bg-gold-500/15 border border-gold-500/30 flex items-center justify-center text-gold-400">
              <TrendingUp className="h-5 w-5" />
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4 flex items-center justify-between">
            <div>
              <p className="text-xs text-slatevault-400">Spending This Month</p>
              <p className="mt-1 text-2xl font-bold text-white">
                {formatCurrency(overview.totalCategorySpending, currency)}
              </p>
              <p className="text-[11px] text-slatevault-400 mt-0.5">
                {overview.overBudgetCount > 0 ? (
                  <span className="text-red-400 font-medium">
                    {overview.overBudgetCount} category limit(s) breached
                  </span>
                ) : (
                  <span className="text-emerald-400">All category caps intact</span>
                )}
              </p>
            </div>
            <div className="h-10 w-10 rounded-xl bg-slatevault-800 border border-slatevault-700 flex items-center justify-center text-slatevault-200">
              <CreditCard className="h-5 w-5" />
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4 flex items-center justify-between">
            <div>
              <p className="text-xs text-slatevault-400">Approximate Savings</p>
              <p
                className={`mt-1 text-2xl font-bold ${
                  isPositiveSavings ? "text-emerald-400" : "text-red-400"
                }`}
              >
                {formatCurrency(overview.approximateSavings, currency)}
              </p>
              <p className="text-[11px] text-slatevault-400 mt-0.5">
                {overview.savingsRatePercent}% of income, based on avg spending of{" "}
                {formatCurrency(overview.averageMonthlySpending, currency)}/mo
              </p>
            </div>
            <div
              className={`h-10 w-10 rounded-xl flex items-center justify-center border ${
                isPositiveSavings
                  ? "bg-emerald-500/15 border-emerald-500/30 text-emerald-400"
                  : "bg-red-500/15 border-red-500/30 text-red-400"
              }`}
            >
              <PiggyBank className="h-5 w-5" />
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
