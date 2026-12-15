# Finprio: Personalized Budget Prioritization

**Team:** Kaan, Chinmay, Zender | **Category:** FinTech / Personal Finance | **Course:** CS 291, Fall 2026

## 1. Problem Statement

Most budgeting apps show users where their money went, but not what to change to reach a goal. Only 37% of U.S. adults aged 18 to 29 have a three-month emergency fund (Federal Reserve, 2026). Young adults with limited income have to balance everyday spending against savings goals, with no clear answer to "what should I give up, and what should I protect?"

## 2. Solution (MVP)

Finprio is a web app that builds a budget around the user's own priorities. Users connect a bank through Plaid, see their spending by category, and rank the categories that matter most. They then set a savings goal. Finprio forecasts when they will reach it and, if the goal is at risk, recommends dollar cuts that start with their lowest-ranked categories. It is built with a Java Spring Boot API, PostgreSQL, and a Next.js/React frontend.

## 3. Target Market

College students and young adults with regular income and expenses who want to reach a savings goal (an emergency fund, a trip, a down payment) without giving up what they care about most.

## 4. Why It Is Valuable

Other apps track the past. Finprio answers the question users actually have: "How much can I spend and still reach my goal, and what should I cut first to get there sooner?" Because cuts follow the user's own ranking, the plan is one they are likely to keep.

## 5. How We Will Make Money

Freemium. Spending tracking, bank sync, and one savings goal are free. A premium subscription unlocks cut lists across all goals and advanced forecasting, priced well below YNAB, Monarch, and Copilot (about $95 to $109 a year).

## 6. MVP Features

1. **Bank connection and categorization.** Connect a bank through Plaid and import about two months of history. Each purchase is categorized automatically (OpenAI, with a rule-based fallback), and users can correct any category. New transactions sync when the app opens, at most once an hour, or on demand.
2. **Personalized spending and priorities.** See total and 90-day average spending per category, set a monthly limit for each one, and rank categories by importance.
3. **Savings goals, forecasts, and cut lists.** Create a goal with a target amount and date. Finprio projects the completion date, flags goals that are at risk, and lists the cuts needed, lowest priority first. Top priorities are only trimmed back to their own limit.

## 7. Timeline and Division of Work

| Week | Kaan | Chinmay | Zender |
|---|---|---|---|
| 1 | Plaid integration and account connection | Spring Boot project and PostgreSQL schema | Onboarding and account connection UI |
| 2 | Transaction import, processing, and categorization | Spending, category, and transaction APIs; spending calculations | Spending dashboard, category, and priority UI |
| 3 | Plaid sandbox testing and data validation | Savings-goal forecasting and priority-based cut lists | Goal creation and forecast UI |
| 4 | Incremental sync testing and user testing | Integration, automated tests, and forecast updates | Recommendation screens, UI polish, and demo |

## 8. Team Roles and Responsibilities

- **Kaan: financial data and Plaid.** Builds and tests the Plaid connection, transaction import, and categorization, and runs user testing. *(about 30% of the codebase)*
- **Chinmay: backend, budgeting, and forecasting.** Builds the data model and REST APIs, spending calculations, goal forecasts, and the priority-based cut list, and owns automated testing. *(about 40%)*
- **Zender: frontend and user experience.** Builds the onboarding, dashboard, category, goal, and forecast screens, and keeps financial information easy to read. *(about 30%)*

## 9. Viability: How We Will Prove This Works

- **User testing.** The three of us use Finprio with Plaid sandbox accounts, then recruit at least three student testers. Each tester completes the full flow: connect a bank, review spending, rank categories, create a goal, and read the forecast and cut list.
- **Competitive analysis.** YNAB, Monarch, Rocket Money, and Copilot offer bank sync, categorization, and goals. None ranks categories by what the user values or turns an at-risk goal into a ranked cut list.
- **Market evidence.** 37% of U.S. adults could not cover a $400 emergency expense with cash or its equivalent (Federal Reserve, 2026). Only 46% of Americans have three months of emergency savings (Bankrate, 2025).
- **Success metrics.** At least 6 users finish the full flow. At least 70% understand their spending breakdown and goal forecast. At least 60% say Finprio is more useful for planning than viewing their spending history. Forecasts update correctly when spending or priorities change.

## 10. Scalability: Roadmap to 100K Users

| Phase | Users | Product | Revenue |
|---|---|---|---|
| Now (this semester) | First 50 students | MVP: bank sync, priorities, goals, forecasts, cut lists | Free beta |
| 6 months | 5,000 | Multiple goals, recurring income and expense detection, better categorization, AI explanations of recommendations | Freemium: cut lists go paid |
| 12 months | 100,000 | Household budgets, debt payoff planning, advanced forecasting | Premium subscriptions |

**Technical path.** The stateless Spring Boot API scales horizontally behind a load balancer on managed PostgreSQL. Bank syncing and AI categorization move from page-load requests to a background job queue, Plaid webhooks replace polling, and caching serves dashboard totals.

## 11. Sources and References

1. Federal Reserve Board. *Economic Well-Being of U.S. Households in 2025* (May 2026). https://www.federalreserve.gov/publications/2026-economic-well-being-of-us-households-in-2025-executive-summary.htm
2. Bankrate. *2025 Emergency Savings Report.* https://www.bankrate.com/banking/savings/emergency-savings-report/
3. Plaid. *Transactions API.* https://plaid.com/products/transactions/
4. Competitor pricing and features: YNAB (https://www.ynab.com), Monarch Money (https://www.monarchmoney.com), Copilot Money (https://www.copilot.money), Rocket Money (https://www.rocketmoney.com).

## Disclaimer

Finprio is a student project built for CS 291 and is for educational and informational purposes only. It is not financial, investment, tax, or legal advice, and Finprio is not a bank, broker, or licensed financial advisor. Forecasts, budgets, and suggested cuts are estimates based on past spending and can be wrong, so consult a qualified professional before making financial decisions. The MVP is a prototype tested with Plaid sandbox data and has not been audited for production security. Finprio is not affiliated with Plaid, OpenAI, YNAB, Monarch Money, Copilot Money, or Rocket Money; competitor features and prices come from public sources as of December 2026 and may change.

## Running the MVP and Documentation

- [Setup and demo account](docs/SETUP.md): run the backend and frontend locally. A demo user with sample data is preloaded.
- [Architecture](docs/ARCHITECTURE.md), [REST API](docs/API.md), [Database](docs/DATABASE.md), [Frontend theme](docs/FRONTEND_THEMING.md)
