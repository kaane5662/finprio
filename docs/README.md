# FinPrio MVP Documentation

Welcome to **FinPrio**, a fintech expense tracking, behavioral budgeting, and saving goal projection platform designed around **financial security**, **loss-aversion nudges**, and **cash-flow clarity**.

## MVP Feature Index

- [Architecture Overview](./ARCHITECTURE.md) — System topology, stateful JWT `@RequireAuth` decorator, Plaid + OpenAI pipeline, and default JSON seeders.
- [Database Schema](./DATABASE.md) — PostgreSQL tables, foreign-key relationships, and audit timestamps (`created_at`, `updated_at`).
- [REST API Reference](./API.md) — Complete specification of `/Auth`, `/Plaid`, `/Category`, `/SavingGoal`, `/Info`, `/Accounts`, `/Transactions`, `/FixedIncome`, `/FixedExpense`, and `/Defaults`.
- [Frontend Modularity & Theme Guide](./FRONTEND_THEMING.md) — How to edit the Deep Navy, Slate, and Gold theme (`src/config/theme.ts`), modular components, and behavioral nudge UX.
- [Local Setup & Verification](./SETUP.md) — Environment variables, PostgreSQL setup, backend & frontend run commands, and demo credentials.
- [Appendix: Who Did What](./APPENDIX.md) — Each team member's role and contributions.
