"use client";

import React, { useEffect, useState } from "react";
import { RefreshCw } from "lucide-react";
import { Button } from "@/components/ui/button";
import { autoSyncOnce, forceSync, latestSyncResult } from "@/lib/plaidSync";
import type { PlaidSyncResult } from "@/types/finprio";

function timeAgo(iso: string, now: number): string {
  const mins = Math.floor((now - new Date(iso).getTime()) / 60000);
  if (mins < 1) return "just now";
  if (mins < 60) return `${mins} min ago`;
  const hours = Math.floor(mins / 60);
  if (hours < 24) return `${hours} h ago`;
  return `${Math.floor(hours / 24)} d ago`;
}

/**
 * Syncs Plaid transactions on page load (at most hourly, enforced by the server) and lets the
 * user force a sync. Hidden when no bank account is connected.
 */
export function PlaidSyncButton() {
  const [result, setResult] = useState<PlaidSyncResult | null>(() => latestSyncResult());
  const [syncing, setSyncing] = useState(() => latestSyncResult() === null);
  const [error, setError] = useState<string | null>(null);
  const [now, setNow] = useState(() => Date.now());

  useEffect(() => {
    let mounted = true;
    autoSyncOnce()
      .then(() => mounted && setResult(latestSyncResult()))
      .catch(() => mounted && setError("Couldn't sync"))
      .finally(() => mounted && setSyncing(false));
    const tick = window.setInterval(() => setNow(Date.now()), 60000);
    return () => {
      mounted = false;
      window.clearInterval(tick);
    };
  }, []);

  const handleSync = async () => {
    setSyncing(true);
    setError(null);
    try {
      const r = await forceSync();
      setResult(r);
      setNow(Date.now());
    } catch {
      setError("Couldn't sync");
    } finally {
      setSyncing(false);
    }
  };

  if (result?.status === "NO_ACCOUNTS") return null;

  let status = "Syncing…";
  if (!syncing) {
    if (error) status = error;
    else if (result?.status === "SYNCED" && result.importedTransactions > 0)
      status = `${result.importedTransactions} new · ${timeAgo(result.lastSyncedAt ?? new Date().toISOString(), now)}`;
    else if (result?.lastSyncedAt) status = `Synced ${timeAgo(result.lastSyncedAt, now)}`;
    else status = "";
  }

  return (
    <div className="flex items-center gap-2">
      {status && (
        <span
          className={`hidden text-[11px] sm:inline ${error ? "text-red-400" : "text-slatevault-400"}`}
          title={result?.message}
          aria-live="polite"
        >
          {status}
        </span>
      )}
      <Button
        size="sm"
        variant="outline"
        onClick={handleSync}
        disabled={syncing}
        title="Fetch new transactions from your bank now"
      >
        <RefreshCw className={`h-3.5 w-3.5 text-gold-400 ${syncing ? "animate-spin" : ""}`} />
        Sync
      </Button>
    </div>
  );
}
