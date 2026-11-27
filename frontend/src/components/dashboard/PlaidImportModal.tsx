"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { Calendar, DownloadCloud, Landmark, AlertCircle } from "lucide-react";
import { Modal } from "@/components/ui/modal";
import { Button } from "@/components/ui/button";
import { Input, Label } from "@/components/ui/input";
import { api } from "@/lib/api";
import type { BankAccount, PlaidImportResult } from "@/types/finprio";

type PresetId = "7d" | "14d" | "1m" | "2m" | "3m" | "custom";

const PRESETS: { id: Exclude<PresetId, "custom">; label: string; days?: number; months?: number }[] = [
  { id: "7d", label: "Last 7 Days", days: 7 },
  { id: "14d", label: "Last 14 Days", days: 14 },
  { id: "1m", label: "Last 1 Month", months: 1 },
  { id: "2m", label: "Last 2 Months", months: 2 },
  { id: "3m", label: "Last 3 Months", months: 3 },
];

interface PlaidImportModalProps {
  open: boolean;
  onClose: () => void;
  onImported: (result: PlaidImportResult) => Promise<void> | void;
}

function toIsoDate(d: Date): string {
  return d.toISOString().slice(0, 10);
}

export function PlaidImportModal({ open, onClose, onImported }: PlaidImportModalProps) {
  const [preset, setPreset] = useState<PresetId>("1m");
  const [startDate, setStartDate] = useState(() => {
    const d = new Date();
    d.setMonth(d.getMonth() - 1);
    return toIsoDate(d);
  });
  const [endDate, setEndDate] = useState(() => toIsoDate(new Date()));
  const [accounts, setAccounts] = useState<BankAccount[]>([]);
  const [loadingAccounts, setLoadingAccounts] = useState(false);
  const [importing, setImporting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!open) return;
    setError(null);
    setLoadingAccounts(true);
    api.accounts
      .list()
      .then((list) => setAccounts(list))
      .catch(() => setAccounts([]))
      .finally(() => setLoadingAccounts(false));
  }, [open]);

  const handleSelectPreset = (id: Exclude<PresetId, "custom">) => {
    setPreset(id);
    const today = new Date();
    const start = new Date(today);
    const match = PRESETS.find((p) => p.id === id);
    if (match?.days) {
      start.setDate(start.getDate() - match.days);
    } else if (match?.months) {
      start.setMonth(start.getMonth() - match.months);
    }
    setStartDate(toIsoDate(start));
    setEndDate(toIsoDate(today));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (preset === "custom" && startDate > endDate) {
      setError("Start date cannot be after end date.");
      return;
    }

    setImporting(true);
    try {
      const selectedPreset = PRESETS.find((p) => p.id === preset);
      const result = await api.plaid.importTransactions(
        preset === "custom"
          ? { startDate, endDate }
          : selectedPreset?.days
          ? { daysBack: selectedPreset.days }
          : { monthsBack: selectedPreset?.months ?? 1 }
      );
      await onImported(result);
      onClose();
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Failed to import transactions from Plaid.");
    } finally {
      setImporting(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      title="Import Plaid Transactions"
      description="Pull recent bank activity within a chosen window to catch hidden leaks and update goal projections."
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        <div className="rounded-xl border border-slatevault-800 bg-navy-950/70 p-3">
          {loadingAccounts ? (
            <p className="text-xs text-slatevault-400">Checking linked bank accounts...</p>
          ) : accounts.length === 0 ? (
            <div className="flex items-center justify-between gap-3">
              <div className="flex items-center gap-2 text-xs text-amber-300">
                <Landmark className="h-4 w-4 shrink-0" />
                <span>No bank account connected yet.</span>
              </div>
              <Link
                href="/accounts"
                onClick={onClose}
                className="shrink-0 rounded-lg bg-gold-500 px-3 py-1.5 text-xs font-semibold text-navy-950 hover:bg-gold-400"
              >
                Connect Bank
              </Link>
            </div>
          ) : (
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2 text-xs text-slatevault-200">
                <Landmark className="h-4 w-4 text-gold-400 shrink-0" />
                <span>
                  Syncing <strong>{accounts.length}</strong> connected account
                  {accounts.length > 1 ? "s" : ""} ({accounts[0].institutionName})
                </span>
              </div>
              <Link
                href="/accounts"
                onClick={onClose}
                className="text-[11px] text-gold-400 hover:underline shrink-0"
              >
                Manage
              </Link>
            </div>
          )}
        </div>

        <div className="space-y-2">
          <Label>Select Time Period</Label>
          <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
            {PRESETS.map((p) => (
              <button
                key={p.id}
                type="button"
                onClick={() => handleSelectPreset(p.id)}
                className={`rounded-lg border px-3 py-2 text-xs font-medium transition-colors ${
                  preset === p.id
                    ? "border-gold-500 bg-gold-500/15 text-gold-300"
                    : "border-slatevault-700 bg-navy-950/70 text-slatevault-300 hover:border-slatevault-500 hover:text-white"
                }`}
              >
                {p.label}
              </button>
            ))}
            <button
              type="button"
              onClick={() => setPreset("custom")}
              className={`rounded-lg border px-3 py-2 text-xs font-medium transition-colors ${
                preset === "custom"
                  ? "border-gold-500 bg-gold-500/15 text-gold-300"
                  : "border-slatevault-700 bg-navy-950/70 text-slatevault-300 hover:border-slatevault-500 hover:text-white"
              }`}
            >
              Custom Range
            </button>
          </div>
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <Label htmlFor="importStart">Start Date</Label>
            <Input
              id="importStart"
              type="date"
              value={startDate}
              max={endDate}
              onChange={(e) => {
                setPreset("custom");
                setStartDate(e.target.value);
              }}
              className="mt-1"
              required
            />
          </div>
          <div>
            <Label htmlFor="importEnd">End Date</Label>
            <Input
              id="importEnd"
              type="date"
              value={endDate}
              max={toIsoDate(new Date())}
              onChange={(e) => {
                setPreset("custom");
                setEndDate(e.target.value);
              }}
              className="mt-1"
              required
            />
          </div>
        </div>

        <div className="flex items-center gap-2 text-[11px] text-slatevault-400">
          <Calendar className="h-3.5 w-3.5 text-gold-400 shrink-0" />
          <span>
            Import window: <strong className="text-slatevault-200">{startDate}</strong> to{" "}
            <strong className="text-slatevault-200">{endDate}</strong> (duplicates are automatically skipped).
          </span>
        </div>

        {error && (
          <div className="flex items-start gap-2 rounded-lg border border-red-500/40 bg-red-500/10 px-3 py-2 text-xs text-red-300">
            <AlertCircle className="h-4 w-4 shrink-0 mt-0.5" />
            <span>{error}</span>
          </div>
        )}

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={importing || accounts.length === 0}>
            <DownloadCloud className={`h-4 w-4 ${importing ? "animate-pulse" : ""}`} />
            {importing ? "Importing from Plaid..." : "Import Period"}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
