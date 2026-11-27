"use client";

import React, { useState } from "react";
import { Palette, Shield, CheckCircle2 } from "lucide-react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input, Label, Select } from "@/components/ui/input";
import { FINPRIO_THEME } from "@/config/theme";
import { api } from "@/lib/api";
import type { User } from "@/types/finprio";

interface SettingsPanelProps {
  user: User;
  onUpdated: (u: User) => void;
}

export function SettingsPanel({ user, onUpdated }: SettingsPanelProps) {
  const [fullName, setFullName] = useState(user.fullName || "");
  const [budget, setBudget] = useState(String(user.budget ?? 4000));
  const [currency, setCurrency] = useState(user.currency || "USD");
  const [riskTolerance, setRiskTolerance] = useState(user.riskTolerance || "CONSERVATIVE");
  const [nudgeFrequency, setNudgeFrequency] = useState(user.nudgeFrequency || "WEEKLY");
  const [saving, setSaving] = useState(false);
  const [savedMsg, setSavedMsg] = useState<string | null>(null);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setSavedMsg(null);
    try {
      const updated = await api.auth.updateSettings({
        fullName,
        budget: Number(budget) || 0,
        currency,
        riskTolerance,
        nudgeFrequency,
      });
      onUpdated(updated);
      setSavedMsg("Guardrail preferences updated.");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
      <Card className="lg:col-span-2">
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Shield className="h-5 w-5 text-gold-400" />
            Financial Security & Nudge Preferences
          </CardTitle>
          <CardDescription>
            Calibrate how aggressively FinPrio warns you before discretionary spending erodes your goals.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSave} className="space-y-4">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div>
                <Label htmlFor="setName">Full Name</Label>
                <Input
                  id="setName"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  className="mt-1"
                />
              </div>
              <div>
                <Label htmlFor="setBudget">Monthly Guardrail Budget</Label>
                <Input
                  id="setBudget"
                  type="number"
                  min={0}
                  step="50"
                  value={budget}
                  onChange={(e) => setBudget(e.target.value)}
                  className="mt-1"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
              <div>
                <Label htmlFor="setCurrency">Currency</Label>
                <Select
                  id="setCurrency"
                  value={currency}
                  onChange={(e) => setCurrency(e.target.value)}
                  className="mt-1"
                >
                  <option value="USD">USD ($)</option>
                  <option value="EUR">EUR (€)</option>
                  <option value="GBP">GBP (£)</option>
                  <option value="CAD">CAD ($)</option>
                </Select>
              </div>
              <div>
                <Label htmlFor="setRisk">Risk Aversion Posture</Label>
                <Select
                  id="setRisk"
                  value={riskTolerance}
                  onChange={(e) => setRiskTolerance(e.target.value)}
                  className="mt-1"
                >
                  <option value="CONSERVATIVE">Conservative (Safety First)</option>
                  <option value="BALANCED">Balanced Guard</option>
                  <option value="GROWTH">Growth Focus</option>
                </Select>
              </div>
              <div>
                <Label htmlFor="setNudge">Nudge Cadence</Label>
                <Select
                  id="setNudge"
                  value={nudgeFrequency}
                  onChange={(e) => setNudgeFrequency(e.target.value)}
                  className="mt-1"
                >
                  <option value="DAILY">Daily Loss-Check</option>
                  <option value="WEEKLY">Weekly Digest</option>
                  <option value="MONTHLY">Monthly Review</option>
                </Select>
              </div>
            </div>

            {savedMsg && (
              <div className="flex items-center gap-2 rounded-lg border border-emerald-500/40 bg-emerald-500/10 px-3 py-2 text-xs text-emerald-300">
                <CheckCircle2 className="h-4 w-4" />
                {savedMsg}
              </div>
            )}

            <Button type="submit" disabled={saving}>
              {saving ? "Saving..." : "Save Security Settings"}
            </Button>
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Palette className="h-5 w-5 text-gold-400" />
            Global Theme Tokens
          </CardTitle>
          <CardDescription>
            Editable globally in <code className="text-gold-300">src/config/theme.ts</code> and{" "}
            <code className="text-gold-300">globals.css</code>.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-3">
          {[
            { name: "Deep Navy (Trust)", hex: FINPRIO_THEME.colors.navy[900] },
            { name: "Navy Surface", hex: FINPRIO_THEME.colors.navy[800] },
            { name: "Slate Guard", hex: FINPRIO_THEME.colors.slate[700] },
            { name: "Security Gold", hex: FINPRIO_THEME.colors.gold[500] },
            { name: "Safe Emerald", hex: FINPRIO_THEME.colors.status.safe },
            { name: "Overspend Alert", hex: FINPRIO_THEME.colors.status.danger },
          ].map((swatch) => (
            <div
              key={swatch.name}
              className="flex items-center justify-between rounded-lg border border-slatevault-800 bg-navy-950/70 px-3 py-2"
            >
              <div className="flex items-center gap-2.5">
                <span
                  className="h-5 w-5 rounded-md border border-white/15"
                  style={{ backgroundColor: swatch.hex }}
                />
                <span className="text-xs font-medium text-white">{swatch.name}</span>
              </div>
              <code className="text-[11px] text-slatevault-400">{swatch.hex}</code>
            </div>
          ))}
        </CardContent>
      </Card>
    </div>
  );
}
