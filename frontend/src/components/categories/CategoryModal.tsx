"use client";

import React, { useEffect, useState } from "react";
import { Modal } from "@/components/ui/modal";
import { Button } from "@/components/ui/button";
import { Input, Label, Select, Textarea } from "@/components/ui/input";
import { FINPRIO_THEME } from "@/config/theme";
import type { UserCategory } from "@/types/finprio";

interface DefaultCatOption {
  category_id: string;
  label: string;
  title: string;
  description: string;
}

interface CategoryModalProps {
  open: boolean;
  onClose: () => void;
  defaults: DefaultCatOption[];
  editing: UserCategory | null;
  onSave: (payload: {
    mode: "create" | "edit";
    id?: number;
    custom: boolean;
    categoryId?: string;
    label?: string;
    title?: string;
    description?: string;
    budget: number;
    percentAllocation: number;
    priority: number;
    color: string;
    active: boolean;
  }) => Promise<void>;
}

export function CategoryModal({ open, onClose, defaults, editing, onSave }: CategoryModalProps) {
  const [sourceMode, setSourceMode] = useState<"preset" | "custom">("preset");
  const [selectedPreset, setSelectedPreset] = useState("");
  const [title, setTitle] = useState("");
  const [label, setLabel] = useState("");
  const [description, setDescription] = useState("");
  const [budget, setBudget] = useState("400");
  const [percentAllocation, setPercentAllocation] = useState("10");
  const [priority, setPriority] = useState("1");
  const [color, setColor] = useState<string>(FINPRIO_THEME.colors.gold[500]);
  const [active, setActive] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (editing) {
      setSourceMode(editing.isCustom ? "custom" : "preset");
      setSelectedPreset(editing.categoryId);
      setTitle(editing.title);
      setLabel(editing.label);
      setDescription(editing.description || "");
      setBudget(String(editing.budget ?? 300));
      setPercentAllocation(String(editing.percentAllocation ?? 10));
      setPriority(String(editing.priority ?? 1));
      setColor(editing.color || FINPRIO_THEME.colors.gold[500]);
      setActive(editing.active);
    } else {
      setSourceMode("preset");
      setSelectedPreset(defaults[0]?.category_id || "groceries");
      setTitle("");
      setLabel("");
      setDescription("");
      setBudget("400");
      setPercentAllocation("10");
      setPriority("1");
      setColor(FINPRIO_THEME.colors.gold[500]);
      setActive(true);
    }
  }, [editing, defaults, open]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await onSave({
        mode: editing ? "edit" : "create",
        id: editing?.id,
        custom: editing ? editing.isCustom : sourceMode === "custom",
        categoryId: sourceMode === "preset" ? selectedPreset : undefined,
        title: title || undefined,
        label: label || undefined,
        description: description || undefined,
        budget: Number(budget) || 0,
        percentAllocation: Number(percentAllocation) || 0,
        priority: Number(priority) || 1,
        color,
        active,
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
      title={editing ? `Edit Guardrail: ${editing.title}` : "Add Spending Guardrail Category"}
      description="Select from curated defaults or create a custom category to prevent silent budget drift."
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {!editing && (
          <div className="grid grid-cols-2 gap-2 rounded-xl bg-navy-950 p-1 border border-slatevault-800">
            <button
              type="button"
              onClick={() => setSourceMode("preset")}
              className={`rounded-lg py-2 text-xs font-semibold transition-colors ${
                sourceMode === "preset" ? "bg-gold-500 text-navy-950" : "text-slatevault-300 hover:text-white"
              }`}
            >
              Default Categories JSON
            </button>
            <button
              type="button"
              onClick={() => setSourceMode("custom")}
              className={`rounded-lg py-2 text-xs font-semibold transition-colors ${
                sourceMode === "custom" ? "bg-gold-500 text-navy-950" : "text-slatevault-300 hover:text-white"
              }`}
            >
              Custom Category
            </button>
          </div>
        )}

        {!editing && sourceMode === "preset" ? (
          <div>
            <Label htmlFor="presetCat">Choose Category</Label>
            <Select
              id="presetCat"
              value={selectedPreset}
              onChange={(e) => setSelectedPreset(e.target.value)}
              className="mt-1"
            >
              {defaults.map((d) => (
                <option key={d.category_id} value={d.category_id}>
                  {d.title} ({d.label})
                </option>
              ))}
            </Select>
          </div>
        ) : (
          (sourceMode === "custom" || editing?.isCustom) && (
            <>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <Label htmlFor="catTitle">Title</Label>
                  <Input
                    id="catTitle"
                    value={title}
                    onChange={(e) => setTitle(e.target.value)}
                    placeholder="Pet Care"
                    className="mt-1"
                    required
                  />
                </div>
                <div>
                  <Label htmlFor="catLabel">Tag / Label</Label>
                  <Input
                    id="catLabel"
                    value={label}
                    onChange={(e) => setLabel(e.target.value)}
                    placeholder="Essential"
                    className="mt-1"
                  />
                </div>
              </div>
              <div>
                <Label htmlFor="catDesc">Description</Label>
                <Textarea
                  id="catDesc"
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Protect this category from overspending..."
                  className="mt-1"
                />
              </div>
            </>
          )
        )}

        <div className="grid grid-cols-3 gap-3">
          <div>
            <Label htmlFor="catBudget">Monthly Limit ($)</Label>
            <Input
              id="catBudget"
              type="number"
              min={0}
              step="10"
              value={budget}
              onChange={(e) => setBudget(e.target.value)}
              className="mt-1"
              required
            />
          </div>
          <div>
            <Label htmlFor="catAlloc">% Allocation</Label>
            <Input
              id="catAlloc"
              type="number"
              min={0}
              max={100}
              step="0.5"
              value={percentAllocation}
              onChange={(e) => setPercentAllocation(e.target.value)}
              className="mt-1"
            />
          </div>
          <div>
            <Label htmlFor="catPrio">Priority (1 = most important)</Label>
            <Input
              id="catPrio"
              type="number"
              min={1}
              max={20}
              value={priority}
              onChange={(e) => setPriority(e.target.value)}
              className="mt-1"
            />
          </div>
        </div>

        <div className="flex items-center justify-between pt-2">
          <div className="flex items-center gap-2">
            <Label htmlFor="catColor">Accent:</Label>
            <input
              id="catColor"
              type="color"
              value={color}
              onChange={(e) => setColor(e.target.value)}
              className="h-8 w-10 rounded border border-slatevault-700 bg-transparent cursor-pointer"
            />
          </div>
          <label className="flex items-center gap-2 text-xs text-slatevault-300 cursor-pointer">
            <input
              type="checkbox"
              checked={active}
              onChange={(e) => setActive(e.target.checked)}
              className="rounded border-slatevault-700 accent-gold-500"
            />
            Active Guardrail
          </label>
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <Button type="button" variant="ghost" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" disabled={saving}>
            {saving ? "Saving..." : editing ? "Update Guardrail" : "Lock In Category"}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
