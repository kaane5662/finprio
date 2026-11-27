# PostgreSQL Database Schema

All tables include `created_at` and `updated_at` timestamps managed by Hibernate (`@CreationTimestamp` / `@UpdateTimestamp`) and documented in `backend/src/main/resources/schema.sql`.

## Entity Relationships

- `users`: `id`, `email` (unique), `password` (BCrypt), `full_name`, `verified_at`, `budget`, `currency`, `risk_tolerance`, `nudge_frequency`
- `user_sessions`: `user_id` FK -> `users(id)` (`ON DELETE CASCADE`), `token_id` (unique), `expires_at`, `revoked_at`
- `bank_accounts`: `user_id` FK -> `users(id)`, `access_token`, `refresh_token`, `provider`, `item_id`, `account_id`, `institution_name`, `account_name`, `account_mask`, `current_balance`, `available_balance`, `last_synced_at`
- `fixed_incomes`: `user_id` FK -> `users(id)`, `income_id`, `title`, `description`, `amount`, `frequency`, `active`
- `fixed_expenses`: `user_id` FK -> `users(id)`, `expense_id`, `title`, `description`, `amount`, `frequency`, `due_day`, `active`
- `categories`: `id`, `category_id` (unique), `label`, `title`, `description`, `is_custom`, `created_by_user_id` FK -> `users(id)`
- `user_categories`: `user_id` FK -> `users(id)`, `category_id` FK -> `categories(id)`, `percent_allocation`, `budget`, `priority`, `active`, `color` (unique constraint on `(user_id, category_id)`)
- `transactions`: `user_id` FK -> `users(id)`, `bank_account_id` FK -> `bank_accounts(id)`, `category_id` FK -> `categories(id)`, `user_category_id` FK -> `user_categories(id)`, `amount`, `merchant`, `description`, `transaction_date`, `plaid_transaction_id`, `is_fixed_expense`, `pending`
- `saving_goals`: `user_id` FK -> `users(id)`, `title`, `description`, `amount`, `current_amount`, `expected_date`, `priority`, `active`
