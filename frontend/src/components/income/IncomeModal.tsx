"use client";

import React, { useEffect, useState } from "react";
import { Modal } from "@/components/ui/modal";
import { Button } from "@/components/ui/button";
import { Input, Label, Select, Textarea } from "@/components/ui/input";
import type { FixedIncome } from "@/types/finprio";

interface DefaultIncomeOption {
  income_id: string;
  label: string;
  title: string;
  description: string;
  suggested_amount?: number;
}

interface IncomeModalProps {
  open: boolean;
  onClose: () => void;
  defaults: DefaultIncomeOption[];
  editing: FixedIncome | null;
  onSave: (payload: {
    id?: number;
    incomeId?: string;
    title: string;
    description?: string;
    amount: number;
    frequency: string;
  }) => Promise<void>;
}

export function IncomeModal({ open, onClose, defaults, editing, onSave }: IncomeModalProps) {
  const [selectedPreset, setSelectedPreset] = useState("");
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [amount, setAmount] = useState("5000");
  const [frequency, setFrequency] = useState("MONTHLY");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (editing) {
      setSelectedPreset(editing.incomeId || "custom");
      setTitle(editing.title);
      setDescription(editing.description || "");
      setAmount(String(editing.amount));
      setFrequency(editing.frequency || "MONTHLY");
    } else if (defaults.length > 0) {
      const first = defaults[0];
      setSelectedPreset(first.income_id);
      setTitle(first.title);
      setDescription(first.description);
      setAmount(String(first.suggested_amount || 5000));
      setFrequency("MONTHLY");
    } else {
      setSelectedPreset("custom");
      setTitle("");
      setDescription("");
      setAmount("4000");
      setFrequency("MONTHLY");
    }
  }, [editing, defaults, open]);

  const handlePresetChange = (val: string) => {
    setSelectedPreset(val);
    const found = defaults.find((d) => d.income_id === val);
    if (found) {
      setTitle(found.title);
      setDescription(found.description);
      if (found.suggested_amount) setAmount(String(found.suggested_amount));
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await onSave({
        id: editing?.id,
        incomeId: selectedPreset === "custom" ? undefined : selectedPreset,
        title,
        description,
        amount: Number(amount) || 0,
        frequency,
      });
      onClose();
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={editing ? `Update Income: ${editing.title}` : "Add Fixed Income Stream"}
      description="Anchor your reliable monthly baseline so FinPrio can compute safe spending caps."
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {!editing && defaults.length > 0 && (
          <div>
            <Label htmlFor="incomePreset">Template from FixedIncome.json</Label>
            <Select
              id="incomePreset"
              value={selectedPreset}
              onChange={(e) => handlePresetChange(e.target.value)}
              className="mt-1"
            >
              {defaults.map((d) => (
                <option key={d.income_id} value={d.income_id}>
                  {d.title} ({d.label})
                </option>
              ))}
              <option value="custom">Custom Income Source</option>
            </Select>
          </div>
        )}

        <div>
          <Label htmlFor="incTitle">Income Title</Label>
          <Input
            id="incTitle"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            required
            className="mt-1"
          />
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <Label htmlFor="incAmount">Amount ($)</Label>
            <Input
              id="incAmount"
              type="number"
              min={1}
              step="10"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
              className="mt-1"
            />
          </div>
          <div>
            <Label htmlFor="incFreq">Frequency</Label>
            <Select
              id="incFreq"
              value={frequency}
              onChange={(e) => setFrequency(e.target.value)}
              className="mt-1"
            >
              <option value="MONTHLY">Monthly</option>
              <option value="BIWEEKLY">Bi-Weekly</option>
              <option value="WEEKLY">Weekly</option>
              <option value="YEARLY">Yearly</option>
            </Select>
          </div>
        </div>

        <div>
          <Label htmlFor="incDesc">Description</Label>
          <Textarea
            id="incDesc"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            className="mt-1"
          />
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={saving}>
            {saving ? "Saving..." : editing ? "Save Changes" : "Anchor Income"}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
