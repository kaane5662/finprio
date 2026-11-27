"use client";

import React, { useEffect, useState } from "react";
import { Modal } from "@/components/ui/modal";
import { Button } from "@/components/ui/button";
import { Input, Label, Select, Textarea } from "@/components/ui/input";
import type { FixedExpense } from "@/types/finprio";

interface DefaultExpenseOption {
  expense_id: string;
  label: string;
  title: string;
  description: string;
  suggested_amount?: number;
}

interface FixedExpenseModalProps {
  open: boolean;
  onClose: () => void;
  defaults: DefaultExpenseOption[];
  editing: FixedExpense | null;
  onSave: (payload: {
    id?: number;
    expenseId?: string;
    title: string;
    description?: string;
    amount: number;
    frequency: string;
    dueDay: number;
  }) => Promise<void>;
}

export function FixedExpenseModal({ open, onClose, defaults, editing, onSave }: FixedExpenseModalProps) {
  const [selectedPreset, setSelectedPreset] = useState("");
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [amount, setAmount] = useState("200");
  const [frequency, setFrequency] = useState("MONTHLY");
  const [dueDay, setDueDay] = useState("1");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (editing) {
      setSelectedPreset(editing.expenseId || "custom");
      setTitle(editing.title);
      setDescription(editing.description || "");
      setAmount(String(editing.amount));
      setFrequency(editing.frequency || "MONTHLY");
      setDueDay(String(editing.dueDay || 1));
    } else if (defaults.length > 0) {
      const first = defaults[0];
      setSelectedPreset(first.expense_id);
      setTitle(first.title);
      setDescription(first.description);
      setAmount(String(first.suggested_amount || 200));
      setFrequency("MONTHLY");
      setDueDay("1");
    }
  }, [editing, defaults, open]);

  const handlePresetChange = (val: string) => {
    setSelectedPreset(val);
    const found = defaults.find((d) => d.expense_id === val);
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
        expenseId: selectedPreset === "custom" ? undefined : selectedPreset,
        title,
        description,
        amount: Number(amount) || 0,
        frequency,
        dueDay: Number(dueDay) || 1,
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
      title={editing ? `Edit Fixed Bill: ${editing.title}` : "Add Fixed Obligation"}
      description="Pre-deduct unavoidable bills so you never overestimate spendable cash."
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {!editing && defaults.length > 0 && (
          <div>
            <Label htmlFor="expPreset">Template from DefaultFixedExpenses.json</Label>
            <Select
              id="expPreset"
              value={selectedPreset}
              onChange={(e) => handlePresetChange(e.target.value)}
              className="mt-1"
            >
              {defaults.map((d) => (
                <option key={d.expense_id} value={d.expense_id}>
                  {d.title} ({d.label})
                </option>
              ))}
              <option value="custom">Custom Fixed Expense</option>
            </Select>
          </div>
        )}

        <div>
          <Label htmlFor="expTitle">Bill Title</Label>
          <Input id="expTitle" value={title} onChange={(e) => setTitle(e.target.value)} required className="mt-1" />
        </div>

        <div className="grid grid-cols-3 gap-3">
          <div>
            <Label htmlFor="expAmt">Amount ($)</Label>
            <Input
              id="expAmt"
              type="number"
              min={1}
              step="5"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
              className="mt-1"
            />
          </div>
          <div>
            <Label htmlFor="expFreq">Frequency</Label>
            <Select id="expFreq" value={frequency} onChange={(e) => setFrequency(e.target.value)} className="mt-1">
              <option value="MONTHLY">Monthly</option>
              <option value="BIWEEKLY">Bi-Weekly</option>
              <option value="WEEKLY">Weekly</option>
              <option value="YEARLY">Yearly</option>
            </Select>
          </div>
          <div>
            <Label htmlFor="expDue">Due Day</Label>
            <Input
              id="expDue"
              type="number"
              min={1}
              max={31}
              value={dueDay}
              onChange={(e) => setDueDay(e.target.value)}
              className="mt-1"
            />
          </div>
        </div>

        <div>
          <Label htmlFor="expDesc">Description</Label>
          <Textarea id="expDesc" value={description} onChange={(e) => setDescription(e.target.value)} className="mt-1" />
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={saving}>
            {saving ? "Saving..." : editing ? "Update Bill" : "Lock Fixed Bill"}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
