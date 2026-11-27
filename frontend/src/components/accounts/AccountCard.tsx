"use client";

import React from "react";
import { Landmark, Trash2, RefreshCw } from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { formatCurrency, formatShortDate } from "@/lib/utils";
import type { BankAccount } from "@/types/finprio";

interface AccountCardProps {
  account: BankAccount;
  currency?: string;
  syncing: boolean;
  onImportMonth: () => void;
  onRemove: (id: number) => void;
}

export function AccountCard({
  account,
  currency = "USD",
  syncing,
  onImportMonth,
  onRemove,
}: AccountCardProps) {
  return (
    <Card className="border-slatevault-800 bg-navy-900">
      <CardContent className="p-5 space-y-4">
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-gold-500/15 border border-gold-500/40 text-gold-400">
              <Landmark className="h-5 w-5" />
            </div>
            <div>
              <h3 className="text-base font-semibold text-white">{account.institutionName}</h3>
              <p className="text-xs text-slatevault-400">
                {account.accountName} •••• {account.accountMask}
              </p>
            </div>
          </div>

          <Badge variant="gold" className="uppercase">
            {account.provider}
          </Badge>
        </div>

        <div className="grid grid-cols-2 gap-3 rounded-xl bg-navy-950/80 border border-slatevault-800 p-3">
          <div>
            <p className="text-[11px] text-slatevault-400">Current Balance</p>
            <p className="text-base font-bold text-white">
              {formatCurrency(account.currentBalance, currency)}
            </p>
          </div>
          <div>
            <p className="text-[11px] text-slatevault-400">Available</p>
            <p className="text-base font-bold text-emerald-400">
              {formatCurrency(account.availableBalance, currency)}
            </p>
          </div>
        </div>

        <div className="flex items-center justify-between gap-2 pt-1">
          <span className="text-[11px] text-slatevault-400">
            Last synced: {formatShortDate(account.lastSyncedAt)}
          </span>
          <div className="flex items-center gap-2">
            <Button size="sm" variant="outline" onClick={onImportMonth} disabled={syncing}>
              <RefreshCw className={`h-3.5 w-3.5 ${syncing ? "animate-spin" : ""}`} />
              {syncing ? "Importing..." : "Import Last 1 Month"}
            </Button>
            <Button
              size="icon"
              variant="ghost"
              onClick={() => onRemove(account.id)}
              title="Disconnect account"
              className="text-slatevault-400 hover:text-red-400"
            >
              <Trash2 className="h-4 w-4" />
            </Button>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
