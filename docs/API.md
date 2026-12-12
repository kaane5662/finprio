# FinPrio REST API Reference

Base URL (direct backend): `http://localhost:8080`  
Proxied via Next.js: `/api/backend/*`

## `/Auth`
- `POST /Auth/signup` — Create user, create stateful `UserSession`, set `finprio_token` HttpOnly cookie.
- `POST /Auth/login` — Authenticate credentials, create stateful session, set cookie.
- `PUT /Auth/signout` (`@RequireAuth`) — Revoke `UserSession` in DB and clear cookie.
- `GET /Auth/me` (`@RequireAuth`) — Return authenticated user profile.
- `PUT /Auth/settings` (`@RequireAuth`) — Update `fullName`, `budget`, `currency`, `riskTolerance`, `nudgeFrequency`, or password.

## `/Plaid`
- `POST /Plaid/import/auth` (`@RequireAuth`) — Generate Plaid Link token & OAuth URL with Base64 `user_id` in `state`.
- `GET /Plaid/import/callback` — Exchange `public_token`, save `BankAccount`, import last 1–2 months of transactions, run OpenAI/heuristic analysis for fixed expenses & saving goal suggestions.
- `GET /Plaid/import` (`@RequireAuth`) — Fetch transactions for a set period via `startDate` & `endDate` (`YYYY-MM-DD`), `daysBack`, `monthsBack`, or incremental since the user's latest `created_at`.
- `POST /Plaid/sync` (`@RequireAuth`) — Import transactions posted since the date of the user's latest Plaid transaction (last 2 months if none). Runs at most once an hour per user; `?force=true` runs it anyway. Returns `status` (`SYNCED`, `SKIPPED_RECENT` or `NO_ACCOUNTS`), `syncedFrom`, `importedTransactions`, `lastSyncedAt` and `nextAutoSyncAt`. The frontend calls it on page load and from the header's Sync button.

## `/Accounts`
- `GET /Accounts` (`@RequireAuth`) — List connected bank accounts.
- `POST /Accounts/oauth` (`@RequireAuth`) — Generate Plaid OAuth session URL.
- `GET|POST /Accounts/callback` — Connect bank account in DB and import recent activity.
- `DELETE /Accounts/{account_id}` (`@RequireAuth`) — Remove connected account.

## `/Category`
- `POST /Category/create` (`@RequireAuth`) — Accepts `?custom=true|false`. Creates custom `Category` if needed and attaches `UserCategory`.
- `GET /Category/categories` — List all catalog categories from `categories`.
- `GET /Category/my-categories` (`@RequireAuth`) — List user's `UserCategory` records with current-month spend.
- `GET /Category/my-categories/{user_category_id}` (`@RequireAuth`) — Get one `UserCategory`.
- `PUT /Category/my-categories/{user_category_id}` (`@RequireAuth`) — Update `budget`, `percentAllocation`, `priority`, `active`, `color`, or custom metadata.
- `DELETE /Category/my-categories/{user_category_id}` (`@RequireAuth`) — Delete user category.

## `/SavingGoal`
- `POST /SavingGoal` (`@RequireAuth`) — Create saving goal.
- `GET /SavingGoal` (`@RequireAuth`) — List all user goals with computed status (`ON_TRACK`, `AHEAD`, `AT_RISK`, `ACHIEVED`).
- `GET /SavingGoal/{goal_id}` (`@RequireAuth`) — Get goal details.
- `PUT /SavingGoal/{goal_id}` (`@RequireAuth`) — Update goal.
- `DELETE /SavingGoal/{goal_id}` (`@RequireAuth`) — Delete goal.
- `GET /SavingGoal/{goal_id}/on_track` (`@RequireAuth`) — Compute time-series projection (`trajectory`), projected finish date, variance, and budget-cut suggestions.

## `/Info`
- `GET /Info` (`@RequireAuth`) — Total fixed income, fixed expenses, total category spending, approximate savings, and behavioral nudge banner.
- `GET /Info/Cash-flow` (`@RequireAuth`) — Cash flow stages from Fixed Income -> Fixed Expenses -> Category Spending -> Category Savings.
- `GET /Info/Categories` (`@RequireAuth`) — Category spending totals joined by `category_id`, fixed incomes, and over-budget warnings.
- `GET /Info/spending` (`@RequireAuth`) — Daily and cumulative spending time series for the current month.

## `/Transactions`, `/FixedIncome`, `/FixedExpense`, `/Defaults`
- `GET /Transactions` (`@RequireAuth`) — Paginated search (`q`, `categoryId`, `startDate`, `endDate`, `minAmount`, `maxAmount`, `page`, `size`, `sortBy`, `sortDir`).
- `POST /Transactions` & `DELETE /Transactions/{id}` (`@RequireAuth`) — Manual transaction entry/removal.
- `PUT /Transactions/{id}` (`@RequireAuth`) — Correct a transaction's category. Body: `{"categoryId": "dining_out"}`; send `"uncategorized"` to clear it. 404 for another user's transaction or an unknown category.
- `GET|POST|PUT|DELETE /FixedIncome` & `/FixedExpense` (`@RequireAuth`) — Full CRUD for fixed income and fixed obligations.
- `GET /Defaults/categories`, `/Defaults/fixed-expenses`, `/Defaults/fixed-income` — Serve default JSON catalogs.
