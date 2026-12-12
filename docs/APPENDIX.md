# Appendix: Who Did What

This appendix goes with the Finprio pitch for CS 291 (Fall 2026). It records what each team member built and owned.

**How this was put together:** each member's work follows the division of work in the proposal ([README](../README.md), sections 7 and 8), checked against the repository's git history. Most of the application landed in one combined commit on Nov 26, so individual files are credited by area of ownership, not by commit author.

## At a glance

| Member | Role | Main areas | Share of codebase (proposal estimate) |
|---|---|---|---|
| **Kaan** | Financial data and Plaid integration | Plaid account connection, transaction import and processing, data validation, user testing | 25% |
| **Elisha** | Budgeting and forecasting | Category spending calculations, priority weights, savings-goal forecasts | 30% |
| **Chinmay** | Backend engineering | Spring Boot project and PostgreSQL, REST APIs, integration and backend testing | 25% |
| **Zender** | Frontend and user experience | Onboarding, spending dashboard, categories and priorities, goals and forecast screens, demo | 20% |

## Kaan: financial data and Plaid integration

- Set up the repository and wrote the first README with the project details (Oct 5).
- Built the Plaid account connection and transaction import, including about two months of history per account.
  - [`PlaidService.java`](../backend/src/main/java/com/finprio/service/PlaidService.java), [`PlaidController.java`](../backend/src/main/java/com/finprio/controller/PlaidController.java), [`AccountService.java`](../backend/src/main/java/com/finprio/service/AccountService.java)
- Processed and validated imported transactions, and added automatic categorization of new transactions.
  - [`OpenAiCategorizationService.java`](../backend/src/main/java/com/finprio/service/OpenAiCategorizationService.java)
- Tested the Plaid integration against the Sandbox environment and fixed integration issues.
- Merged the team's work into the full-stack codebase on `main` (Nov 26: 129 files, about 13,400 lines).

## Elisha: budgeting and forecasting

- Built category spending calculations: total and average spending per category, budgets and over-budget warnings.
  - [`InfoService.java`](../backend/src/main/java/com/finprio/service/InfoService.java)
- Designed how category priorities (1 = most important) feed into recommendations.
- Built the savings-goal forecasting logic: required monthly savings, projected completion date and on-track status.
  - [`SavingGoalService.java`](../backend/src/main/java/com/finprio/service/SavingGoalService.java)
- Made forecasts update when spending or priorities change.

## Chinmay: backend engineering

- Set up the Spring Boot project, PostgreSQL schema and data models.
  - [`schema.sql`](../backend/src/main/resources/schema.sql), [`model/`](../backend/src/main/java/com/finprio/model), [`repository/`](../backend/src/main/java/com/finprio/repository)
- Built the REST APIs for authentication, categories, transactions, fixed income and expenses, savings goals and the info endpoints.
  - [`controller/`](../backend/src/main/java/com/finprio/controller), [`dto/`](../backend/src/main/java/com/finprio/dto), [API reference](./API.md)
- Revised the proposal's MVP scope, timeline, tech stack and Fed citation ([PR #1](https://github.com/kaane5662/finprio/pull/1), Oct 30).
- Built the priority engine that is the core of the pitch ([PR #2](https://github.com/kaane5662/finprio/pull/2), Dec 11):
  - Budget-cut suggestions follow the user's category priorities. The least important categories come first and get the largest trims, and top priorities are only brought back to their own budget.
  - A new `PUT /Transactions/{id}` endpoint and a category picker so users can correct a transaction's category.
  - Forecasts based on 90-day average monthly spending instead of month-to-date.
  - 9 new automated tests. All 11 backend tests pass.
- Integrated the system end to end and ran the backend tests.

## Zender: frontend and user experience

- Built onboarding and the account connection screens.
  - [`app/accounts`](../frontend/src/app/accounts), [`components/accounts`](../frontend/src/components/accounts), [`components/auth`](../frontend/src/components/auth)
- Built the spending dashboard and the category and priority screens.
  - [`app/dashboard`](../frontend/src/app/dashboard), [`app/spending`](../frontend/src/app/spending), [`app/categories`](../frontend/src/app/categories), [`components/dashboard`](../frontend/src/components/dashboard), [`components/categories`](../frontend/src/components/categories)
- Built the savings-goal creation, forecast and recommendation screens.
  - [`app/goals`](../frontend/src/app/goals), [`app/saving-goals`](../frontend/src/app/saving-goals), [`components/goals`](../frontend/src/components/goals)
- Kept the visual design consistent and made financial information easy to read.
  - [Theme guide](./FRONTEND_THEMING.md)
- Prepared the UI for the presentation demo.

## Shared work

- **Proposal:** all four members wrote the 11-section proposal in the [README](../README.md).
- **Pitch and demo:** the team built the pitch deck and rehearsed the live demo together.
- **User testing:** planned with 10 student testers outside the team, using Plaid Sandbox personas instead of members' own bank accounts.
