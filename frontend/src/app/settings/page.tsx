"use client";

import React, { useState } from "react";
import { AppShell } from "@/components/layout/AppShell";
import { SettingsPanel } from "@/components/settings/SettingsPanel";
import type { User } from "@/types/finprio";

export default function SettingsPage() {
  const [overrideUser, setOverrideUser] = useState<User | null>(null);

  return (
    <AppShell
      title="Account & Security Settings"
      subtitle="Configure risk-aversion alerts, nudge cadence, and inspect the global theme palette."
    >
      {(user) => (
        <SettingsPanel
          user={overrideUser || user}
          onUpdated={(u) => setOverrideUser(u)}
        />
      )}
    </AppShell>
  );
}
