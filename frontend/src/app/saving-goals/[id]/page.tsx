"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { ArrowLeft, AlertTriangle, Sparkles, CalendarClock, TrendingUp } from "lucide-react";
import { AppShell } from "@/components/layout/AppShell";
import { GoalProjectionChart } from "@/components/goals/GoalProjectionChart";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { formatCurrency, formatShortDate } from "@/lib/utils";
import { getStatusMeta } from "@/components/dashboard/GoalStrip";
import { api } from "@/lib/api";
import type { GoalOnTrackDetail } from "@/types/finprio";

export default function SavingGoalDetailPage() {
  const params = useParams<{ id: string }>();
  const [detail, setDetail] = useState<GoalOnTrackDetail | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!params?.id) return;
    setLoading(true);
    api.goals
      .onTrack(params.id)
      .then((res) => setDetail(res))
      .finally(() => setLoading(false));
  }, [params?.id]);

  return (
    <AppShell
      title={detail ? detail.goal.title : "Saving Goal Projection"}
      subtitle="Trajectory forecast and actionable budget cuts to prevent timeline slippage."
      headerActions={
        <Link
          href="/goals"
          className="inline-flex items-center gap-1.5 rounded-lg border border-slatevault-700 bg-navy-900 px-3 py-2 text-xs font-medium text-slatevault-200 hover:border-gold-500/60"
        >
          <ArrowLeft className="h-3.5 w-3.5" />
          All Goals
        </Link>
      }
    >
      {(user) =>
        loading || !detail ? (
          <div className="rounded-xl border border-slatevault-800 bg-navy-900 p-8 text-center text-sm text-slatevault-400">
            Calculating goal projection trajectory...
          </div>
        ) : (
          <div className="space-y-6">
            {/* Risk / Nudge Banner */}
            {(() => {
              const meta = getStatusMeta(detail.status);
              const Icon = meta.icon;
              return (
                <Card
                  className={
                    detail.status === "AT_RISK"
                      ? "border-red-500/40 bg-red-500/10"
                      : "border-gold-500/40 bg-navy-900"
                  }
                >
                  <CardContent className="p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                    <div className="flex items-start gap-3">
                      <div className={`h-10 w-10 shrink-0 rounded-xl flex items-center justify-center ${meta.bg}`}>
                        <Icon className={`h-5 w-5 ${meta.color}`} />
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <Badge
                            variant={
                              detail.status === "AT_RISK"
                                ? "danger"
                                : detail.status === "AHEAD"
                                ? "gold"
                                : "safe"
                            }
                          >
                            {meta.label}
                          </Badge>
                          <span className="text-xs text-slatevault-400">
                            Target date: {formatShortDate(detail.goal.expectedDate)}
                          </span>
                        </div>
                        <p className="mt-1.5 text-sm text-white font-medium">
                          {detail.riskNudgeMessage}
                        </p>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              );
            })()}

            {/* Metrics Grid */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400">Remaining to Target</p>
                  <p className="mt-1 text-2xl font-bold text-white">
                    {formatCurrency(detail.remainingAmount, user.currency)}
                  </p>
                  <p className="text-[11px] text-slatevault-400 mt-1">
                    {detail.monthsRemaining} month(s) until deadline
                  </p>
                </CardContent>
              </Card>

              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400">Required Monthly Save</p>
                  <p className="mt-1 text-2xl font-bold text-gold-400">
                    {formatCurrency(detail.requiredMonthlySavings, user.currency)}
                  </p>
                  <p className="text-[11px] text-slatevault-400 mt-1">
                    Needed to avoid deadline drift
                  </p>
                </CardContent>
              </Card>

              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400">Estimated Current Pace</p>
                  <p className="mt-1 text-2xl font-bold text-emerald-400">
                    {formatCurrency(detail.estimatedMonthlySavings, user.currency)}
                  </p>
                  <p className="text-[11px] text-slatevault-400 mt-1">
                    Based on current cash-flow surplus
                  </p>
                </CardContent>
              </Card>

              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400 flex items-center gap-1">
                    <CalendarClock className="h-3.5 w-3.5 text-gold-400" />
                    Projected Finish
                  </p>
                  <p className="mt-1 text-2xl font-bold text-white">
                    {formatShortDate(detail.projectedCompletionDate)}
                  </p>
                  <p className="text-[11px] text-slatevault-400 mt-1">
                    {detail.daysVariance >= 0
                      ? `${detail.daysVariance} days ahead of target`
                      : `${Math.abs(detail.daysVariance)} days behind target`}
                  </p>
                </CardContent>
              </Card>
            </div>

            {/* Projection Time Series Chart */}
            <GoalProjectionChart
              trajectory={detail.trajectory}
              targetAmount={detail.goal.amount}
              currency={user.currency}
            />

            {/* Budget Cut Suggestions */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Sparkles className="h-5 w-5 text-gold-400" />
                  Surplus Recovery Nudges — Cut Leaks to Reach Your Goal Sooner
                </CardTitle>
                <CardDescription>
                  Based on your category priorities: we suggest cutting what matters least to you first, and only
                  bring your top priorities back to their own budgets.{" "}
                  <Link href="/categories" className="text-gold-400 underline-offset-2 hover:underline">
                    Change priorities
                  </Link>
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-3">
                {detail.suggestions.length === 0 ? (
                  <p className="text-xs text-slatevault-400">
                    No cuts to suggest right now. Your top-priority categories are within budget, and there is no
                    other spending large enough to trim.
                  </p>
                ) : (
                  detail.suggestions.map((s) => (
                    <div
                      key={s.categoryId}
                      className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 rounded-xl border border-slatevault-800 bg-navy-950/70 p-4"
                    >
                      <div className="space-y-1">
                        <div className="flex items-center gap-2">
                          <TrendingUp className="h-4 w-4 text-gold-400" />
                          <span className="text-sm font-semibold text-white">{s.categoryTitle}</span>
                          {s.priority != null && <Badge variant="slate">Priority #{s.priority}</Badge>}
                          {s.budget > 0 && s.currentMonthlySpend > s.budget && (
                            <Badge variant="danger">
                              <AlertTriangle className="h-3 w-3" />
                              Over Budget
                            </Badge>
                          )}
                        </div>
                        <p className="text-xs text-slatevault-300">{s.nudgeMessage}</p>
                      </div>
                      <div className="text-left sm:text-right shrink-0">
                        <p className="text-sm font-bold text-gold-400">
                          Reclaim {formatCurrency(s.suggestedMonthlyCut, user.currency)}/mo
                        </p>
                        <p className="text-[11px] text-emerald-400">
                          Saves ~{s.monthsSaved} month(s)
                        </p>
                      </div>
                    </div>
                  ))
                )}
              </CardContent>
            </Card>
          </div>
        )
      }
    </AppShell>
  );
}
