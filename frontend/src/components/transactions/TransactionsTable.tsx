"use client";

import React, { useState } from "react";
import { Search, ChevronLeft, ChevronRight, Plus } from "lucide-react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input, Select } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { formatCurrency, formatShortDate } from "@/lib/utils";
import type { CategoryCatalogItem, PagedTransactionsResponse } from "@/types/finprio";

interface TransactionsTableProps {
  data: PagedTransactionsResponse;
  categories: CategoryCatalogItem[];
  currency?: string;
  query: string;
  categoryId: string;
  onQueryChange: (q: string) => void;
  onCategoryChange: (cat: string) => void;
  onPageChange: (page: number) => void;
  onAddManual?: () => void;
  /** Called when the user picks a different category for a transaction. */
  onRecategorize?: (transactionId: number, categoryId: string) => Promise<void>;
}

export function TransactionsTable({
  data,
  categories,
  currency = "USD",
  query,
  categoryId,
  onQueryChange,
  onCategoryChange,
  onPageChange,
  onAddManual,
  onRecategorize,
}: TransactionsTableProps) {
  const [localQ, setLocalQ] = useState(query);
  const [savingId, setSavingId] = useState<number | null>(null);
  const [errorId, setErrorId] = useState<number | null>(null);

  const handleRecategorize = async (transactionId: number, nextCategoryId: string) => {
    if (!onRecategorize) return;
    setSavingId(transactionId);
    setErrorId(null);
    try {
      await onRecategorize(transactionId, nextCategoryId);
    } catch {
      setErrorId(transactionId);
    } finally {
      setSavingId(null);
    }
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    onQueryChange(localQ);
  };

  return (
    <Card>
      <CardHeader className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <CardTitle>Audited Transactions Ledger</CardTitle>
          <CardDescription>
            Search merchants, filter by category guardrail, and fix any transaction that landed in the wrong category.
          </CardDescription>
        </div>
        {onAddManual && (
          <Button size="sm" onClick={onAddManual}>
            <Plus className="h-4 w-4" />
            Log Expense
          </Button>
        )}
      </CardHeader>

      <CardContent className="space-y-4">
        <div className="flex flex-col gap-3 sm:flex-row">
          <form onSubmit={handleSearch} className="flex flex-1 gap-2">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-2.5 h-4 w-4 text-slatevault-500" />
              <Input
                placeholder="Search merchant or description..."
                value={localQ}
                onChange={(e) => setLocalQ(e.target.value)}
                className="pl-9"
              />
            </div>
            <Button type="submit" variant="secondary">
              Search
            </Button>
          </form>

          <Select
            value={categoryId}
            onChange={(e) => onCategoryChange(e.target.value)}
            className="sm:w-56"
          >
            <option value="">All Categories</option>
            {categories.map((c) => (
              <option key={c.categoryId} value={c.categoryId}>
                {c.title}
              </option>
            ))}
          </Select>
        </div>

        <div className="overflow-x-auto rounded-xl border border-slatevault-800">
          <table className="w-full text-left text-sm">
            <thead className="bg-navy-950 text-xs uppercase text-slatevault-400">
              <tr>
                <th className="px-4 py-3">Date</th>
                <th className="px-4 py-3">Merchant</th>
                <th className="px-4 py-3">Category</th>
                <th className="px-4 py-3">Type</th>
                <th className="px-4 py-3 text-right">Amount</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slatevault-800/80">
              {data.items.length === 0 ? (
                <tr>
                  <td colSpan={5} className="px-4 py-8 text-center text-xs text-slatevault-400">
                    No matching transactions found.
                  </td>
                </tr>
              ) : (
                data.items.map((tx) => (
                  <tr key={tx.id} className="hover:bg-navy-800/40">
                    <td className="px-4 py-3 text-xs text-slatevault-300 whitespace-nowrap">
                      {formatShortDate(tx.transactionDate)}
                    </td>
                    <td className="px-4 py-3">
                      <p className="font-medium text-white">{tx.merchant}</p>
                      {tx.description && (
                        <p className="text-xs text-slatevault-400">{tx.description}</p>
                      )}
                    </td>
                    <td className="px-4 py-3">
                      {onRecategorize ? (
                        <div>
                          <Select
                            aria-label={`Category for ${tx.merchant}`}
                            value={tx.categoryId}
                            disabled={savingId === tx.id}
                            onChange={(e) => handleRecategorize(tx.id, e.target.value)}
                            className="h-8 min-w-[10rem] py-1 text-xs"
                          >
                            <option value="uncategorized">Uncategorized</option>
                            {!categories.some((c) => c.categoryId === tx.categoryId) &&
                              tx.categoryId !== "uncategorized" && (
                                <option value={tx.categoryId}>{tx.categoryTitle}</option>
                              )}
                            {categories.map((c) => (
                              <option key={c.categoryId} value={c.categoryId}>
                                {c.title}
                              </option>
                            ))}
                          </Select>
                          {errorId === tx.id && (
                            <p className="mt-1 text-[11px] text-red-400">Couldn't save. Try again.</p>
                          )}
                        </div>
                      ) : (
                        <Badge variant="slate">{tx.categoryTitle}</Badge>
                      )}
                    </td>
                    <td className="px-4 py-3">
                      {tx.isFixedExpense ? (
                        <Badge variant="gold">Fixed</Badge>
                      ) : (
                        <Badge variant="default">Variable</Badge>
                      )}
                    </td>
                    <td className="px-4 py-3 text-right font-semibold text-white whitespace-nowrap">
                      {formatCurrency(tx.amount, currency)}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="flex items-center justify-between text-xs text-slatevault-400">
          <span>
            Showing page {data.page + 1} of {Math.max(1, data.totalPages)} ({data.totalItems} total)
          </span>
          <div className="flex items-center gap-2">
            <Button
              size="sm"
              variant="outline"
              disabled={data.page <= 0}
              onClick={() => onPageChange(data.page - 1)}
            >
              <ChevronLeft className="h-3.5 w-3.5" />
              Prev
            </Button>
            <Button
              size="sm"
              variant="outline"
              disabled={data.page + 1 >= data.totalPages}
              onClick={() => onPageChange(data.page + 1)}
            >
              Next
              <ChevronRight className="h-3.5 w-3.5" />
            </Button>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
