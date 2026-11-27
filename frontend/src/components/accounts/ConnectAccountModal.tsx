"use client";

import React, { useState } from "react";
import { ShieldCheck } from "lucide-react";
import { Modal } from "@/components/ui/modal";
import { Button } from "@/components/ui/button";
import { Input, Label } from "@/components/ui/input";
import ConnectBank from "./ConnectBank";

interface ConnectAccountModalProps {
  open: boolean;
  onClose: () => void;
  onConnect: (institutionName: string, importOneMonth: boolean) => Promise<void>;
}

export function ConnectAccountModal({ open, onClose, onConnect }: ConnectAccountModalProps) {
  const [institution, setInstitution] = useState("Chase Private Client");
  const [importOneMonth, setImportOneMonth] = useState(true);
  const [connecting, setConnecting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setConnecting(true);
    try {
      await onConnect(institution, importOneMonth);
      onClose();
    } finally {
      setConnecting(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      title="Connect Bank via Plaid OAuth"
      description="Read-only bank connection that detects hidden fixed expenses and categorizes transactions automatically."
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <Label htmlFor="instName">Financial Institution</Label>
          <Input
            id="instName"
            value={institution}
            onChange={(e) => setInstitution(e.target.value)}
            placeholder="Chase, Bank of America, Mercury..."
            required
            className="mt-1"
          />
        </div>

        <label className="flex items-start gap-2.5 rounded-xl border border-slatevault-800 bg-navy-950/70 p-3 cursor-pointer">
          <input
            type="checkbox"
            checked={importOneMonth}
            onChange={(e) => setImportOneMonth(e.target.checked)}
            className="mt-0.5 accent-gold-500"
          />
          <div>
            <p className="text-xs font-semibold text-white">
              Import last 1–2 months of transactions immediately
            </p>
            <p className="text-[11px] text-slatevault-400">
              Runs AI/merchant classification to surface recurring bills and saving goal opportunities.
            </p>
          </div>
        </label>

        <div className="flex items-center gap-2 text-[11px] text-slatevault-400">
          <ShieldCheck className="h-4 w-4 text-gold-400 shrink-0" />
          Protected with encryption
        </div>

        <ConnectBank/>
      </form>
    </Modal>
  );
}
