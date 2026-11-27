"use client";

import React, { useEffect, useState } from "react";
import { Plus, Tags } from "lucide-react";
import { AppShell } from "@/components/layout/AppShell";
import { CategoryCard } from "@/components/categories/CategoryCard";
import { CategoryModal } from "@/components/categories/CategoryModal";
import { Button } from "@/components/ui/button";
import { api } from "@/lib/api";
import type { UserCategory } from "@/types/finprio";

interface DefaultCat {
  category_id: string;
  label: string;
  title: string;
  description: string;
}

export default function CategoriesPage() {
  const [categories, setCategories] = useState<UserCategory[]>([]);
  const [defaults, setDefaults] = useState<DefaultCat[]>([]);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<UserCategory | null>(null);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const [mine, defs] = await Promise.all([
        api.categories.myCategories(),
        api.defaults.categories(),
      ]);
      setCategories(mine);
      setDefaults(defs);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSave = async (payload: {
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
  }) => {
    if (payload.mode === "edit" && payload.id) {
      await api.categories.update(payload.id, payload);
    } else {
      await api.categories.create(payload, payload.custom);
    }
    await loadData();
  };

  const handleDelete = async (cat: UserCategory) => {
    await api.categories.remove(cat.id);
    await loadData();
  };

  return (
    <AppShell
      title="Category Guardrails"
      subtitle="Cap discretionary drift with preset categories or custom envelopes."
      headerActions={
        <Button
          size="sm"
          onClick={() => {
            setEditing(null);
            setModalOpen(true);
          }}
        >
          <Plus className="h-4 w-4" />
          Add Category
        </Button>
      }
    >
      {(user) => (
        <div className="space-y-6">
          {!loading && categories.length === 0 ? (
            <div className="rounded-2xl border border-dashed border-slatevault-700 bg-navy-900/60 p-12 text-center space-y-4">
              <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-gold-500/15 text-gold-400">
                <Tags className="h-6 w-6" />
              </div>
              <div className="space-y-1 max-w-md mx-auto">
                <h2 className="text-lg font-bold text-white">No spending guardrails configured</h2>
                <p className="text-xs text-slatevault-400">
                  Without explicit category ceilings, small recurring purchases quietly erode your monthly savings pool. Create your first guardrail now.
                </p>
              </div>
              <Button
                onClick={() => {
                  setEditing(null);
                  setModalOpen(true);
                }}
              >
                <Plus className="h-4 w-4" />
                Create First Guardrail
              </Button>
            </div>
          ) : (
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
              {categories.map((cat) => (
                <CategoryCard
                  key={cat.id}
                  category={cat}
                  currency={user.currency}
                  onEdit={(c) => {
                    setEditing(c);
                    setModalOpen(true);
                  }}
                  onDelete={handleDelete}
                />
              ))}
            </div>
          )}

          <CategoryModal
            open={modalOpen}
            onClose={() => setModalOpen(false)}
            defaults={defaults}
            editing={editing}
            onSave={handleSave}
          />
        </div>
      )}
    </AppShell>
  );
}
