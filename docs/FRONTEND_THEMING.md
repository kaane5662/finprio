# Frontend Modularity & Global Theme Guide

## Editing the Global Color Theme
FinPrio uses a security-focused palette of **Deep Navy**, **Slate**, and **Gold**:
1. Open [`frontend/src/config/theme.ts`](../frontend/src/config/theme.ts) to edit chart palettes, semantic color constants, and behavioral nudge copy.
2. Open [`frontend/src/app/globals.css`](../frontend/src/app/globals.css) to edit CSS variables (`--fp-navy-*`, `--fp-slate-*`, `--fp-gold-*`, `--fp-safe`, `--fp-danger`) reflected across Tailwind utility classes in [`frontend/tailwind.config.ts`](../frontend/tailwind.config.ts).

## Modular Feature Components
Each feature lives in its own focused folder under `frontend/src/components/` so you can edit individual widgets without touching entire pages:
- `components/layout/` — `Sidebar.tsx`, `AppShell.tsx`
- `components/dashboard/` — `GoalStrip.tsx`, `SummaryCards.tsx`, `SpendingTimeSeriesChart.tsx`, `CategoryPieChart.tsx`, `BudgetVsSpendingBars.tsx`
- `components/categories/` — `CategoryCard.tsx`, `CategoryModal.tsx`
- `components/income/` — `IncomeStreamCard.tsx`, `IncomeModal.tsx`, `FixedExpenseCard.tsx`, `FixedExpenseModal.tsx`
- `components/goals/` — `GoalCard.tsx`, `GoalModal.tsx`, `GoalProjectionChart.tsx`
- `components/accounts/` — `AccountCard.tsx`, `ConnectAccountModal.tsx`
- `components/transactions/` — `TransactionsTable.tsx`
- `components/settings/` — `SettingsPanel.tsx`
- `components/ui/` — Reusable shadcn-style primitives (`button.tsx`, `card.tsx`, `badge.tsx`, `input.tsx`, `modal.tsx`, `progress.tsx`)

## Risk Aversion & Nudge Theory UX
- **Loss-aversion framing**: Prompts emphasize preventing silent surplus erosion (e.g., *"Protect Your Surplus Before Impulse Spend Erodes It"*, *"Over by $45.40 — draining your goal"*).
- **Actionable goal nudges**: `/saving-goals/[id]` pairs red/green status alerts with concrete monthly category cuts and exact months saved.
