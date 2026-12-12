"use client";

import { useEffect, useRef } from "react";
import { api } from "@/lib/api";
import type { PlaidSyncResult } from "@/types/finprio";

/** Fired on window after a sync that ran (status SYNCED), so open pages can reload their data. */
export const TRANSACTIONS_SYNCED_EVENT = "finprio:transactions-synced";

let autoSync: Promise<PlaidSyncResult> | null = null;
let latest: PlaidSyncResult | null = null;

/** The most recent sync result in this page load, automatic or forced. */
export function latestSyncResult(): PlaidSyncResult | null {
  return latest;
}

function record(result: PlaidSyncResult) {
  latest = result;
  if (result.status === "SYNCED" && typeof window !== "undefined") {
    window.dispatchEvent(new CustomEvent<PlaidSyncResult>(TRANSACTIONS_SYNCED_EVENT, { detail: result }));
  }
  return result;
}

/**
 * Runs the automatic sync once per page load; later callers share the same request, so moving
 * between pages doesn't repeat it. The server still skips it if the last sync was under an hour ago.
 */
export function autoSyncOnce(): Promise<PlaidSyncResult> {
  if (!autoSync) {
    autoSync = api.plaid.sync(false).then((r) => {
      // Ask again on the next page once a bank account might have been connected.
      if (r.status === "NO_ACCOUNTS") autoSync = null;
      return record(r);
    });
    // Let a failed attempt be retried on the next page load instead of caching the error.
    autoSync.catch(() => {
      autoSync = null;
    });
  }
  return autoSync;
}

/** Sync now, ignoring the one-hour limit. */
export function forceSync(): Promise<PlaidSyncResult> {
  return api.plaid.sync(true).then(record);
}

/** Calls `onSynced` whenever a sync brings in data, e.g. to reload a page's charts. */
export function useTransactionsSynced(onSynced: (result: PlaidSyncResult) => void) {
  const ref = useRef(onSynced);
  ref.current = onSynced;
  useEffect(() => {
    const handler = (e: Event) => ref.current((e as CustomEvent<PlaidSyncResult>).detail);
    window.addEventListener(TRANSACTIONS_SYNCED_EVENT, handler);
    return () => window.removeEventListener(TRANSACTIONS_SYNCED_EVENT, handler);
  }, []);
}
