"use client";

import React, { useEffect, useState } from "react";
import { Modal } from "@/components/ui/modal";
import { Button } from "@/components/ui/button";
import { Input, Label, Textarea } from "@/components/ui/input";
import type { SavingGoal } from "@/types/finprio";

interface GoalModalProps {
  open: boolean;
  onClose: () => void;
  editing: SavingGoal | null;
  onSave: (payload: {
    id?: number;
    title: string;
    description?: string;
    amount: number;
    currentAmount: number;
    expectedDate: string;
    priority: number;
  }) => Promise<void>;
}

export function GoalModal({ open, onClose, editing, onSave }: GoalModalProps) {
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [amount, setAmount] = useState("10000");
  const [currentAmount, setCurrentAmount] = useState("1000");
  const [expectedDate, setExpectedDate] = useState("");
  const [priority, setPriority] = useState("1");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (editing) {
      setTitle(editing.title);
      setDescription(editing.description || "");
      setAmount(String(editing.amount));
      setCurrentAmount(String(editing.currentAmount));
      setExpectedDate(editing.expectedDate);
      setPriority(String(editing.priority || 1));
    } else {
      const sixMonths = new Date();
      sixMonths.setMonth(sixMonths.getMonth() + 6);
      setTitle("");
      setDescription("");
      setAmount("10000");
      setCurrentAmount("0");
      setExpectedDate(sixMonths.toISOString().slice(0, 10));
      setPriority("1");
    }
  }, [editing, open]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await onSave({
        id: editing?.id,
        title,
        description,
        amount: Number(amount) || 0,
        currentAmount: Number(currentAmount) || 0,
        expectedDate,
        priority: Number(priority) || 1,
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
      title={editing ? `Edit Goal: ${editing.title}` : "Create Protected Saving Goal"}
      description="Give every surplus dollar a non-negotiable target date before discretionary spend claims it."
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <Label htmlFor="goalTitle">Goal Title</Label>
          <Input
            id="goalTitle"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="6-Month Emergency Fortress"
            required
            className="mt-1"
          />
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <Label htmlFor="goalTarget">Target Amount ($)</Label>
            <Input
              id="goalTarget"
              type="number"
              min={1}
              step="50"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
              className="mt-1"
            />
          </div>
          <div>
            <Label htmlFor="goalCurrent">Already Saved ($)</Label>
            <Input
              id="goalCurrent"
              type="number"
              min={0}
              step="50"
              value={currentAmount}
              onChange={(e) => setCurrentAmount(e.target.value)}
              className="mt-1"
            />
          </div>
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <Label htmlFor="goalDate">Expected Target Date</Label>
            <Input
              id="goalDate"
              type="date"
              value={expectedDate}
              onChange={(e) => setExpectedDate(e.target.value)}
              required
              className="mt-1"
            />
          </div>
          <div>
            <Label htmlFor="goalPrio">Priority (1 = highest)</Label>
            <Input
              id="goalPrio"
              type="number"
              min={1}
              max={10}
              value={priority}
              onChange={(e) => setPriority(e.target.value)}
              className="mt-1"
            />
          </div>
        </div>

        <div>
          <Label htmlFor="goalDesc">Why this reserve matters</Label>
          <Textarea
            id="goalDesc"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Protect household runway from unexpected income disruptions."
            className="mt-1"
          />
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={saving}>
            {saving ? "Saving..." : editing ? "Update Goal" : "Lock In Goal"}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
