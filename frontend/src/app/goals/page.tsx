"use client";

import React, { useEffect, useState } from "react";
import { Plus, Target } from "lucide-react";
import { AppShell } from "@/components/layout/AppShell";
import { GoalCard } from "@/components/goals/GoalCard";
import { GoalModal } from "@/components/goals/GoalModal";
import { Button } from "@/components/ui/button";
import { api } from "@/lib/api";
import type { SavingGoal } from "@/types/finprio";

export default function GoalsPage() {
  const [goals, setGoals] = useState<SavingGoal[]>([]);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<SavingGoal | null>(null);
  const [loading, setLoading] = useState(true);

  const loadGoals = async () => {
    setLoading(true);
    try {
      const list = await api.goals.list();
      setGoals(list);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadGoals();
  }, []);

  const handleSave = async (payload: {
    id?: number;
    title: string;
    description?: string;
    amount: number;
    currentAmount: number;
    expectedDate: string;
    priority: number;
  }) => {
    if (payload.id) {
      await api.goals.update(payload.id, payload);
    } else {
      await api.goals.create(payload);
    }
    await loadGoals();
  };

  return (
    <AppShell
      title="Protected Saving Goals"
      subtitle="Click any goal vault to inspect its time-series projection and surplus-recovery nudges."
      headerActions={
        <Button
          size="sm"
          onClick={() => {
            setEditing(null);
            setModalOpen(true);
          }}
        >
          <Plus className="h-4 w-4" />
          New Saving Goal
        </Button>
      }
    >
      {(user) => (
        <div className="space-y-6">
          {!loading && goals.length === 0 ? (
            <div className="rounded-2xl border border-dashed border-slatevault-700 bg-navy-900/60 p-12 text-center space-y-4">
              <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-gold-500/15 text-gold-400">
                <Target className="h-6 w-6" />
              </div>
              <div className="space-y-1 max-w-md mx-auto">
                <h2 className="text-lg font-bold text-white">No financial milestones protected yet</h2>
                <p className="text-xs text-slatevault-400">
                  Without an explicit target date and reserve amount, excess monthly cash tends to disappear into unplanned spending.
                </p>
              </div>
              <Button
                onClick={() => {
                  setEditing(null);
                  setModalOpen(true);
                }}
              >
                <Plus className="h-4 w-4" />
                Protect First Saving Goal
              </Button>
            </div>
          ) : (
            <div className="grid grid-cols-1 gap-5 md:grid-cols-2 lg:grid-cols-3">
              {goals.map((goal) => (
                <GoalCard
                  key={goal.id}
                  goal={goal}
                  currency={user.currency}
                  onEdit={(g) => {
                    setEditing(g);
                    setModalOpen(true);
                  }}
                  onDelete={async (g) => {
                    await api.goals.remove(g.id);
                    await loadGoals();
                  }}
                />
              ))}
            </div>
          )}

          <GoalModal
            open={modalOpen}
            onClose={() => setModalOpen(false)}
            editing={editing}
            onSave={handleSave}
          />
        </div>
      )}
    </AppShell>
  );
}
