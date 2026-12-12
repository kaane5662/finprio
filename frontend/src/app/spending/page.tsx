"use client";

import React, { useEffect, useState } from "react";
import { AppShell } from "@/components/layout/AppShell";
import { useTransactionsSynced } from "@/lib/plaidSync";
import { CategoryPieChart } from "@/components/dashboard/CategoryPieChart";
import { BudgetVsSpendingBars } from "@/components/dashboard/BudgetVsSpendingBars";
import { TransactionsTable } from "@/components/transactions/TransactionsTable";
import { Modal } from "@/components/ui/modal";
import { Button } from "@/components/ui/button";
import { Input, Label, Select } from "@/components/ui/input";
import { Card, CardContent } from "@/components/ui/card";
import { formatCurrency } from "@/lib/utils";
import { api } from "@/lib/api";
import type {
  CashFlowResponse,
  CategoriesInfoResponse,
  CategoryCatalogItem,
  PagedTransactionsResponse,
} from "@/types/finprio";

export default function SpendingPage() {
  const [catInfo, setCatInfo] = useState<CategoriesInfoResponse | null>(null);
  const [cashFlow, setCashFlow] = useState<CashFlowResponse | null>(null);
  const [catalog, setCatalog] = useState<CategoryCatalogItem[]>([]);
  const [txPage, setTxPage] = useState<PagedTransactionsResponse>({
    items: [],
    page: 0,
    size: 10,
    totalItems: 0,
    totalPages: 0,
  });
  const [q, setQ] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [page, setPage] = useState(0);

  const [manualOpen, setManualOpen] = useState(false);
  const [merchant, setMerchant] = useState("");
  const [amount, setAmount] = useState("");
  const [txCategory, setTxCategory] = useState("groceries");
  const [txDate, setTxDate] = useState(() => new Date().toISOString().slice(0, 10));
  const [desc, setDesc] = useState("");

  const loadCharts = async () => {
    const [ci, cf, cats] = await Promise.all([
      api.info.categories(),
      api.info.cashFlow(),
      api.categories.catalog(),
    ]);
    setCatInfo(ci);
    setCashFlow(cf);
    setCatalog(cats);
  };

  const loadTransactions = async (nextPage = page, nextQ = q, nextCat = categoryId) => {
    const res = await api.transactions.search({
      q: nextQ || undefined,
      categoryId: nextCat || undefined,
      page: nextPage,
      size: 10,
    });
    setTxPage(res);
  };

  useEffect(() => {
    loadCharts();
  }, []);

  useTransactionsSynced((r) => {
    if (r.importedTransactions > 0) {
      loadCharts();
      loadTransactions(page, q, categoryId);
    }
  });

  useEffect(() => {
    loadTransactions(page, q, categoryId);
  }, [page, q, categoryId]);

  const handleAddManual = async (e: React.FormEvent) => {
    e.preventDefault();
    await api.transactions.create({
      merchant,
      amount: Number(amount),
      categoryId: txCategory,
      transactionDate: txDate,
      description: desc,
    });
    setManualOpen(false);
    setMerchant("");
    setAmount("");
    setDesc("");
    await Promise.all([loadCharts(), loadTransactions(0, q, categoryId)]);
  };

  const handleRecategorize = async (transactionId: number, nextCategoryId: string) => {
    await api.transactions.updateCategory(transactionId, nextCategoryId);
    await Promise.all([loadCharts(), loadTransactions(page, q, categoryId)]);
  };

  return (
    <AppShell
      title="Spending Guardrails & Transactions"
      subtitle="Inspect category distribution, cash-flow leakage, and searchable ledger history."
    >
      {(user) => (
        <div className="space-y-6">
          {cashFlow && (
            <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400">Fixed Income</p>
                  <p className="mt-1 text-lg font-bold text-gold-400">
                    {formatCurrency(cashFlow.totalFixedIncome, user.currency)}
                  </p>
                </CardContent>
              </Card>
              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400">Fixed Bills</p>
                  <p className="mt-1 text-lg font-bold text-white">
                    {formatCurrency(cashFlow.totalFixedExpenses, user.currency)}
                  </p>
                </CardContent>
              </Card>
              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400">Avg Monthly Spending</p>
                  <p className="mt-1 text-lg font-bold text-white">
                    {formatCurrency(cashFlow.totalCategorySpending, user.currency)}
                  </p>
                </CardContent>
              </Card>
              <Card>
                <CardContent className="p-4">
                  <p className="text-xs text-slatevault-400">Net Savings Pool</p>
                  <p
                    className={`mt-1 text-lg font-bold ${
                      cashFlow.netSavingsPool >= 0 ? "text-emerald-400" : "text-red-400"
                    }`}
                  >
                    {formatCurrency(cashFlow.netSavingsPool, user.currency)}
                  </p>
                </CardContent>
              </Card>
            </div>
          )}

          <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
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
          </div>

          <TransactionsTable
            data={txPage}
            categories={catalog}
            currency={user.currency}
            query={q}
            categoryId={categoryId}
            onQueryChange={(nextQ) => {
              setPage(0);
              setQ(nextQ);
            }}
            onCategoryChange={(nextCat) => {
              setPage(0);
              setCategoryId(nextCat);
            }}
            onPageChange={(nextPage) => setPage(nextPage)}
            onAddManual={() => setManualOpen(true)}
            onRecategorize={handleRecategorize}
          />

          <Modal
            open={manualOpen}
            onClose={() => setManualOpen(false)}
            title="Log Expense Manually"
            description="Record an expense immediately so category guardrails stay accurate."
          >
            <form onSubmit={handleAddManual} className="space-y-4">
              <div>
                <Label htmlFor="mMerchant">Merchant</Label>
                <Input
                  id="mMerchant"
                  value={merchant}
                  onChange={(e) => setMerchant(e.target.value)}
                  placeholder="Trader Joe's"
                  required
                  className="mt-1"
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="mAmount">Amount ($)</Label>
                  <Input
                    id="mAmount"
                    type="number"
                    step="0.01"
                    min="0.01"
                    value={amount}
                    onChange={(e) => setAmount(e.target.value)}
                    required
                    className="mt-1"
                  />
                </div>
                <div>
                  <Label htmlFor="mDate">Date</Label>
                  <Input
                    id="mDate"
                    type="date"
                    value={txDate}
                    onChange={(e) => setTxDate(e.target.value)}
                    required
                    className="mt-1"
                  />
                </div>
              </div>
              <div>
                <Label htmlFor="mCat">Category</Label>
                <Select
                  id="mCat"
                  value={txCategory}
                  onChange={(e) => setTxCategory(e.target.value)}
                  className="mt-1"
                >
                  {catalog.map((c) => (
                    <option key={c.categoryId} value={c.categoryId}>
                      {c.title}
                    </option>
                  ))}
                </Select>
              </div>
              <div>
                <Label htmlFor="mDesc">Note</Label>
                <Input
                  id="mDesc"
                  value={desc}
                  onChange={(e) => setDesc(e.target.value)}
                  placeholder="Optional note"
                  className="mt-1"
                />
              </div>
              <div className="flex justify-end gap-2">
                <Button type="button" variant="ghost" onClick={() => setManualOpen(false)}>
                  Cancel
                </Button>
                <Button type="submit">Record Expense</Button>
              </div>
            </form>
          </Modal>
        </div>
      )}
    </AppShell>
  );
}
