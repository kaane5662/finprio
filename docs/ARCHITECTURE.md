# FinPrio Architecture Overview

## Stack
- **Frontend**: Next.js 14 (App Router, TypeScript), Tailwind CSS, shadcn-style UI primitives (`src/components/ui/`), Recharts, Lucide Icons.
- **Backend**: Spring Boot 2.7.18 (Java 8 / Maven), Spring Data JPA, Hibernate, Bean Validation, JJWT.
- **Database**: PostgreSQL with enforced foreign-key relationships and `created_at` / `updated_at` timestamps on all domain tables.
- **3rd-Party Integrations**:
  - **Plaid**: OAuth / Link token generation (`POST /Plaid/import/auth`), token exchange & 1–2 month initial import (`GET /Plaid/import/callback`), and incremental delta sync (`GET /Plaid/import`). Falls back gracefully to realistic sandbox simulation when `PLAID_CLIENT_ID`/`PLAID_SECRET` are unset.
  - **OpenAI**: Categorizes imported transactions, identifies recurring fixed expenses, and proposes saving goal opportunities. Falls back to deterministic merchant heuristics when `OPENAI_API_KEY` is unset.

## Reusable Stateful JWT Authentication Decorator
Authentication is enforced via two lightweight annotations in `com.finprio.security`:
- `@RequireAuth`: Placed on any controller class or method (`AuthController`, `CategoryController`, `SavingGoalController`, `InfoController`, `AccountsController`, `TransactionsController`, `PlaidController`, `FixedIncomeController`, `FixedExpenseController`).
- `@CurrentUser`: Injects the resolved `User` entity directly into controller method parameters via `CurrentUserArgumentResolver`.

`AuthInterceptor` extracts the `finprio_token` HttpOnly cookie (or `Authorization: Bearer` header), validates the HS256 JWT signature, and checks the `user_sessions` table to verify the `token_id` (`jti`) has not been revoked or expired. Calling `PUT /Auth/signout` revokes the session row in PostgreSQL and clears the cookie.

## Default JSON Templates
Stored in both `defaults/` and `backend/src/main/resources/defaults/`:
- `DefaultCategoeies.json` (`category_id`, `label`, `title`, `description`)
- `DefaultFixedExpenses.json` (`expense_id`, `label`, `title`, `description`, `suggested_amount`)
- `FixedIncome.json` (`income_id`, `label`, `title`, `description`, `suggested_amount`)
