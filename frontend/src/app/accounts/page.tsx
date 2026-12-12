"use client";

import React, { useEffect, useState } from "react";
import { Plus, Landmark, Sparkles, CheckCircle2 } from "lucide-react";
import { AppShell } from "@/components/layout/AppShell";
import { useTransactionsSynced } from "@/lib/plaidSync";
import { AccountCard } from "@/components/accounts/AccountCard";
import { ConnectAccountModal } from "@/components/accounts/ConnectAccountModal";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { api } from "@/lib/api";
import type { BankAccount, PlaidImportResult } from "@/types/finprio";

export default function AccountsPage() {
  const [accounts, setAccounts] = useState<BankAccount[]>([]);
  const [connectOpen, setConnectOpen] = useState(false);
  const [syncing, setSyncing] = useState(false);
  const [importBanner, setImportBanner] = useState<PlaidImportResult | null>(null);
  const [loading, setLoading] = useState(true);

  const loadAccounts = async () => {
    setLoading(true);
    try {
      setAccounts(await api.accounts.list());
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAccounts();
  }, []);

  // Refresh "Last synced" on the account cards after any sync.
  useTransactionsSynced(() => loadAccounts());

  const handleConnect = async (institutionName: string, importOneMonth: boolean) => {
    const oauth = await api.accounts.oauth(institutionName);
    const result = await api.accounts.connectCallback({
      state: oauth.state,
      public_token: "public-sandbox-demo",
      institution: institutionName,
    });
    if (importOneMonth && result.importedTransactions === 0) {
      const extra = await api.plaid.importTransactions(1);
      setImportBanner(extra);
    } else {
      setImportBanner(result);
    }
    await loadAccounts();
  };

  const handleImportMonth = async () => {
    setSyncing(true);
    try {
      const res = await api.plaid.importTransactions(1);
      setImportBanner(res);
      await loadAccounts();
    } finally {
      setSyncing(false);
    }
  };

  return (
    <AppShell
      title="Connected Bank Accounts"
      subtitle="Link accounts through Plaid OAuth and import recent transactions for automated categorization."
      headerActions={
        <Button size="sm" onClick={() => setConnectOpen(true)}>
          <Plus className="h-4 w-4" />
          Connect Account
        </Button>
      }
    >
      {(user) => (
        <div className="space-y-6">
          {importBanner && (
            <Card className="border-emerald-500/40 bg-emerald-500/10">
              <CardContent className="p-4 space-y-2">
                <div className="flex items-center gap-2 text-sm font-semibold text-emerald-300">
                  <CheckCircle2 className="h-4 w-4" />
                  {importBanner.message}
                </div>
                {importBanner.suggestedGoals.length > 0 && (
                  <div className="space-y-1 pt-1">
                    <p className="flex items-center gap-1.5 text-xs font-semibold text-gold-300">
                      <Sparkles className="h-3.5 w-3.5" />
                      Suggested Saving Opportunities Identified:
                    </p>
                    {importBanner.suggestedGoals.map((sg, idx) => (
                      <p key={idx} className="text-xs text-slatevault-200">
                        • <strong>{sg.title}</strong>: {sg.nudgeReason}
                      </p>
                    ))}
                  </div>
                )}
              </CardContent>
            </Card>
          )}

          {!loading && accounts.length === 0 ? (
            <div className="rounded-2xl border border-dashed border-slatevault-700 bg-navy-900/60 p-12 text-center space-y-4">
              <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-gold-500/15 text-gold-400">
                <Landmark className="h-6 w-6" />
              </div>
              <div className="space-y-1 max-w-md mx-auto">
                <h2 className="text-lg font-bold text-white">No bank accounts linked yet</h2>
                <p className="text-xs text-slatevault-400">
                  Manual tracking misses up to 22% of recurring subscriptions. Connect via Plaid to audit your last 1–2 months automatically.
                </p>
              </div>
              <Button onClick={() => setConnectOpen(true)}>
                <Plus className="h-4 w-4" />
                Connect Bank via Plaid
              </Button>
            </div>
          ) : (
            <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
              {accounts.map((acc) => (
                <AccountCard
                  key={acc.id}
                  account={acc}
                  currency={user.currency}
                  syncing={syncing}
                  onImportMonth={handleImportMonth}
                  onRemove={async (id) => {
                    await api.accounts.remove(id);
                    await loadAccounts();
                  }}
                />
              ))}
            </div>
          )}

          <ConnectAccountModal
            open={connectOpen}
            onClose={() => setConnectOpen(false)}
            onConnect={handleConnect}
          />
        </div>
      )}
    </AppShell>
  );
}
