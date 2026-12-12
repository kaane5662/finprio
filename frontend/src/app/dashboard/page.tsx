"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { RefreshCw, Plus, DownloadCloud, CheckCircle2, X } from "lucide-react";
import { AppShell } from "@/components/layout/AppShell";
import { GoalStrip } from "@/components/dashboard/GoalStrip";
import { SummaryCards } from "@/components/dashboard/SummaryCards";
import { SpendingTimeSeriesChart } from "@/components/dashboard/SpendingTimeSeriesChart";
import { CategoryPieChart } from "@/components/dashboard/CategoryPieChart";
import { BudgetVsSpendingBars } from "@/components/dashboard/BudgetVsSpendingBars";
import { PlaidImportModal } from "@/components/dashboard/PlaidImportModal";
import { useTransactionsSynced } from "@/lib/plaidSync";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { api } from "@/lib/api";
import type {
  CategoriesInfoResponse,
  OverviewInfo,
  PlaidImportResult,
  SavingGoal,
  SpendingTimeSeriesResponse,
} from "@/types/finprio";

export default function DashboardPage() {
  const [overview, setOverview] = useState<OverviewInfo | null>(null);
  const [catInfo, setCatInfo] = useState<CategoriesInfoResponse | null>(null);
  const [spending, setSpending] = useState<SpendingTimeSeriesResponse | null>(null);
  const [goals, setGoals] = useState<SavingGoal[]>([]);
  const [loading, setLoading] = useState(true);
  const [importOpen, setImportOpen] = useState(false);
  const [importResult, setImportResult] = useState<PlaidImportResult | null>(null);

  const loadDashboard = async () => {
    setLoading(true);
    try {
      const [ov, cats, sp, gl] = await Promise.all([
        api.info.overview(),
        api.info.categories(),
        api.info.spending(),
        api.goals.list(),
      ]);
      setOverview(ov);
      setCatInfo(cats);
      setSpending(sp);
      setGoals(gl);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  useTransactionsSynced((r) => {
    if (r.importedTransactions > 0) loadDashboard();
  });

  return (
    <AppShell
      title="Financial Security Overview"
      subtitle="Monitor fixed income, category guardrails, and goal pacing at a glance."
      headerActions={
        <div className="flex items-center gap-2">
          <Button size="sm" variant="outline" onClick={() => setImportOpen(true)}>
            <DownloadCloud className="h-3.5 w-3.5 text-gold-400" />
            Import
          </Button>
          <Button size="sm" variant="outline" onClick={loadDashboard} disabled={loading}>
            <RefreshCw className={`h-3.5 w-3.5 ${loading ? "animate-spin" : ""}`} />
            Refresh
          </Button>
          <Link href="/goals">
            <Button size="sm">
              <Plus className="h-3.5 w-3.5" />
              Protect Goal
            </Button>
          </Link>
        </div>
      }
    >
      {(user) => (
        <div className="space-y-6">
          {importResult && (
            <Card className="border-emerald-500/40 bg-emerald-500/10">
              <CardContent className="p-4 flex items-start justify-between gap-3">
                <div className="flex items-start gap-2.5 text-xs text-emerald-200">
                  <CheckCircle2 className="h-4 w-4 text-emerald-400 shrink-0 mt-0.5" />
                  <div>
                    <p className="font-semibold text-emerald-300">{importResult.message}</p>
                    {importResult.startDate && importResult.endDate && (
                      <p className="mt-0.5 text-slatevault-300">
                        Window synced: {importResult.startDate} → {importResult.endDate}
                      </p>
                    )}
                  </div>
                </div>
                <button
                  onClick={() => setImportResult(null)}
                  className="rounded-lg p-1 text-slatevault-400 hover:bg-navy-800 hover:text-white"
                  aria-label="Dismiss import summary"
                >
                  <X className="h-3.5 w-3.5" />
                </button>
              </CardContent>
            </Card>
          )}

          {/* Top Saving Goals Strip */}
          <section className="space-y-2">
            <div className="flex items-center justify-between">
              <h2 className="text-xs font-semibold uppercase tracking-widest text-gold-400">
                Active Saving Goals — Click to Inspect Trajectory
              </h2>
              <Link href="/goals" className="text-xs text-slatevault-400 hover:text-gold-300">
                Manage all goals →
              </Link>
            </div>
            <GoalStrip goals={goals} currency={user.currency} />
          </section>

          {/* Top Left Summary Cards + Top Right Time Series Chart */}
          <section className="grid grid-cols-1 gap-6 lg:grid-cols-12">
            <div className="lg:col-span-4">
              {overview && <SummaryCards overview={overview} currency={user.currency} />}
            </div>
            <div className="lg:col-span-8">
              {spending && <SpendingTimeSeriesChart data={spending} currency={user.currency} />}
            </div>
          </section>

          {/* Bottom Pie Chart + Horizontal Budget vs Spending Bars */}
          <section className="grid grid-cols-1 gap-6 lg:grid-cols-12">
            <div className="lg:col-span-5">
              {catInfo && (
                <CategoryPieChart categories={catInfo.categories} currency={user.currency} />
              )}
            </div>
            <div className="lg:col-span-7">
              {catInfo && (
                <BudgetVsSpendingBars
                  categories={catInfo.categories}
                  warnings={catInfo.overBudgetWarnings}
                  currency={user.currency}
                />
              )}
            </div>
          </section>
          <PlaidImportModal
            open={importOpen}
            onClose={() => setImportOpen(false)}
            onImported={async (res) => {
              setImportResult(res);
              await loadDashboard();
            }}
          />
        </div>
      )}
    </AppShell>
  );
}
