"use client";

import React, { useEffect, useState } from "react";
import { Plus, Wallet, ShieldAlert } from "lucide-react";
import { AppShell } from "@/components/layout/AppShell";
import { IncomeStreamCard } from "@/components/income/IncomeStreamCard";
import { IncomeModal } from "@/components/income/IncomeModal";
import { FixedExpenseCard } from "@/components/income/FixedExpenseCard";
import { FixedExpenseModal } from "@/components/income/FixedExpenseModal";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { formatCurrency } from "@/lib/utils";
import { api } from "@/lib/api";
import type { FixedExpense, FixedIncome } from "@/types/finprio";

interface DefaultIncome {
  income_id: string;
  label: string;
  title: string;
  description: string;
  suggested_amount?: number;
}

interface DefaultExpense {
  expense_id: string;
  label: string;
  title: string;
  description: string;
  suggested_amount?: number;
}

export default function IncomePage() {
  const [incomes, setIncomes] = useState<FixedIncome[]>([]);
  const [expenses, setExpenses] = useState<FixedExpense[]>([]);
  const [defaultIncomes, setDefaultIncomes] = useState<DefaultIncome[]>([]);
  const [defaultExpenses, setDefaultExpenses] = useState<DefaultExpense[]>([]);
  const [incomeModalOpen, setIncomeModalOpen] = useState(false);
  const [expenseModalOpen, setExpenseModalOpen] = useState(false);
  const [editingIncome, setEditingIncome] = useState<FixedIncome | null>(null);
  const [editingExpense, setEditingExpense] = useState<FixedExpense | null>(null);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const [inc, exp, defInc, defExp] = await Promise.all([
        api.income.list(),
        api.fixedExpenses.list(),
        api.defaults.fixedIncome(),
        api.defaults.fixedExpenses(),
      ]);
      setIncomes(inc);
      setExpenses(exp);
      setDefaultIncomes(defInc);
      setDefaultExpenses(defExp);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const totalIncome = incomes.reduce((acc, i) => acc + i.monthlyEquivalent, 0);
  const totalFixedBills = expenses.reduce((acc, e) => acc + e.monthlyEquivalent, 0);
  const freeBaseline = totalIncome - totalFixedBills;

  const handleSaveIncome = async (payload: {
    id?: number;
    incomeId?: string;
    title: string;
    description?: string;
    amount: number;
    frequency: string;
  }) => {
    if (payload.id) {
      await api.income.update(payload.id, payload);
    } else {
      await api.income.create(payload);
    }
    await loadData();
  };

  const handleSaveExpense = async (payload: {
    id?: number;
    expenseId?: string;
    title: string;
    description?: string;
    amount: number;
    frequency: string;
    dueDay: number;
  }) => {
    if (payload.id) {
      await api.fixedExpenses.update(payload.id, payload);
    } else {
      await api.fixedExpenses.create(payload);
    }
    await loadData();
  };

  return (
    <AppShell
      title="Fixed Income & Obligations Ledger"
      subtitle="Lock in recurring inflows and fixed bills so spendable cash is never overestimated."
      headerActions={
        <div className="flex items-center gap-2">
          <Button
            size="sm"
            variant="outline"
            onClick={() => {
              setEditingExpense(null);
              setExpenseModalOpen(true);
            }}
          >
            <Plus className="h-4 w-4" />
            Add Fixed Bill
          </Button>
          <Button
            size="sm"
            onClick={() => {
              setEditingIncome(null);
              setIncomeModalOpen(true);
            }}
          >
            <Plus className="h-4 w-4" />
            Add Income
          </Button>
        </div>
      }
    >
      {(user) => (
        <div className="space-y-8">
          {/* Cash-flow Baseline Banner */}
          <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
            <Card className="border-gold-500/30">
              <CardContent className="p-5">
                <p className="text-xs text-slatevault-400">Monthly Fixed Inflow</p>
                <p className="mt-1 text-2xl font-bold text-emerald-400">
                  {formatCurrency(totalIncome, user.currency)}
                </p>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-5">
                <p className="text-xs text-slatevault-400">Committed Fixed Bills</p>
                <p className="mt-1 text-2xl font-bold text-amber-300">
                  -{formatCurrency(totalFixedBills, user.currency)}
                </p>
              </CardContent>
            </Card>
            <Card className="bg-gradient-to-br from-navy-900 to-navy-800 border-slatevault-700">
              <CardContent className="p-5">
                <p className="text-xs text-gold-400 font-semibold">Protected Pre-Category Pool</p>
                <p className="mt-1 text-2xl font-bold text-white">
                  {formatCurrency(freeBaseline, user.currency)}
                </p>
              </CardContent>
            </Card>
          </div>

          {/* Fixed Income Streams */}
          <section className="space-y-3">
            <div className="flex items-center justify-between">
              <h2 className="text-sm font-semibold uppercase tracking-wider text-gold-400">
                Fixed Income Streams
              </h2>
              <span className="text-xs text-slatevault-400">{incomes.length} active stream(s)</span>
            </div>

            {!loading && incomes.length === 0 ? (
              <div className="rounded-2xl border border-dashed border-slatevault-700 bg-navy-900/60 p-10 text-center space-y-3">
                <Wallet className="mx-auto h-8 w-8 text-gold-400" />
                <p className="text-sm font-semibold text-white">No fixed income streams anchored</p>
                <p className="text-xs text-slatevault-400 max-w-md mx-auto">
                  Without an explicit income floor, FinPrio cannot warn you when spending puts your saving goals at risk.
                </p>
                <Button
                  size="sm"
                  onClick={() => {
                    setEditingIncome(null);
                    setIncomeModalOpen(true);
                  }}
                >
                  <Plus className="h-4 w-4" />
                  Anchor First Income
                </Button>
              </div>
            ) : (
              <div className="space-y-3">
                {incomes.map((inc) => (
                  <IncomeStreamCard
                    key={inc.id}
                    income={inc}
                    totalIncome={totalIncome}
                    currency={user.currency}
                    onEdit={(item) => {
                      setEditingIncome(item);
                      setIncomeModalOpen(true);
                    }}
                    onDelete={async (item) => {
                      await api.income.remove(item.id);
                      await loadData();
                    }}
                  />
                ))}
              </div>
            )}
          </section>

          {/* Fixed Expenses */}
          <section className="space-y-3">
            <div className="flex items-center justify-between">
              <h2 className="text-sm font-semibold uppercase tracking-wider text-slatevault-300">
                Recurring Fixed Obligations
              </h2>
              <span className="text-xs text-slatevault-400">{expenses.length} obligation(s)</span>
            </div>

            {expenses.length === 0 ? (
              <div className="rounded-xl border border-dashed border-slatevault-800 bg-navy-900/40 p-6 flex items-center justify-between">
                <div className="flex items-center gap-3">
                  <ShieldAlert className="h-5 w-5 text-amber-400" />
                  <p className="text-xs text-slatevault-300">
                    Add rent, insurance, and utilities so they are shielded from discretionary cash flow.
                  </p>
                </div>
                <Button
                  size="sm"
                  variant="outline"
                  onClick={() => {
                    setEditingExpense(null);
                    setExpenseModalOpen(true);
                  }}
                >
                  Add Fixed Bill
                </Button>
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
                {expenses.map((exp) => (
                  <FixedExpenseCard
                    key={exp.id}
                    expense={exp}
                    currency={user.currency}
                    onEdit={(item) => {
                      setEditingExpense(item);
                      setExpenseModalOpen(true);
                    }}
                    onDelete={async (item) => {
                      await api.fixedExpenses.remove(item.id);
                      await loadData();
                    }}
                  />
                ))}
              </div>
            )}
          </section>

          <IncomeModal
            open={incomeModalOpen}
            onClose={() => setIncomeModalOpen(false)}
            defaults={defaultIncomes}
            editing={editingIncome}
            onSave={handleSaveIncome}
          />

          <FixedExpenseModal
            open={expenseModalOpen}
            onClose={() => setExpenseModalOpen(false)}
            defaults={defaultExpenses}
            editing={editingExpense}
            onSave={handleSaveExpense}
          />
        </div>
      )}
    </AppShell>
  );
}
