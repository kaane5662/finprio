export interface User {
  id: number;
  email: string;
  fullName: string;
  verifiedAt?: string;
  budget: number;
  currency: string;
  riskTolerance: "CONSERVATIVE" | "BALANCED" | "GROWTH" | string;
  nudgeFrequency: "DAILY" | "WEEKLY" | "MONTHLY" | string;
  createdAt?: string;
  updatedAt?: string;
}

export interface CategoryCatalogItem {
  id: number;
  categoryId: string;
  label: string;
  title: string;
  description: string;
  isCustom: boolean;
}

export interface UserCategory {
  id: number;
  userId: number;
  categoryDbId: number;
  categoryId: string;
  label: string;
  title: string;
  description: string;
  isCustom: boolean;
  percentAllocation: number;
  budget: number;
  priority: number;
  active: boolean;
  color: string;
  currentMonthSpend: number;
}

export interface FixedIncome {
  id: number;
  userId: number;
  incomeId?: string;
  title: string;
  description?: string;
  amount: number;
  monthlyEquivalent: number;
  frequency: string;
  active: boolean;
}

export interface FixedExpense {
  id: number;
  userId: number;
  expenseId?: string;
  title: string;
  description?: string;
  amount: number;
  monthlyEquivalent: number;
  frequency: string;
  dueDay: number;
  active: boolean;
}

export interface SavingGoal {
  id: number;
  userId: number;
  title: string;
  description?: string;
  amount: number;
  currentAmount: number;
  expectedDate: string;
  priority: number;
  active: boolean;
  progressPercent: number;
  status: "ON_TRACK" | "AHEAD" | "AT_RISK" | "ACHIEVED" | string;
  nudgeSummary: string;
  projectedCompletionDate: string;
}

export interface GoalProjectionPoint {
  month: string;
  expectedSaved: number;
  projectedSaved: number;
  targetAmount: number;
}

export interface BudgetCutSuggestion {
  categoryId: string;
  categoryTitle: string;
  currentMonthlySpend: number;
  budget: number;
  suggestedMonthlyCut: number;
  monthsSaved: number;
  nudgeMessage: string;
  /** The user's ranking for this category (1 = most important); null when unranked. */
  priority: number | null;
}

export interface GoalOnTrackDetail {
  goal: SavingGoal;
  status: string;
  remainingAmount: number;
  monthsRemaining: number;
  requiredMonthlySavings: number;
  estimatedMonthlySavings: number;
  monthlySurplusGap: number;
  projectedCompletionDate: string;
  daysVariance: number;
  riskNudgeMessage: string;
  trajectory: GoalProjectionPoint[];
  suggestions: BudgetCutSuggestion[];
}

export interface OverviewInfo {
  totalFixedIncome: number;
  totalFixedExpenses: number;
  totalCategorySpending: number;
  totalCategoryBudget: number;
  /** Average monthly category spending over recent history; approximateSavings is based on this. */
  averageMonthlySpending: number;
  approximateSavings: number;
  monthlyUserBudget: number;
  savingsRatePercent: number;
  overBudgetCount: number;
  nudgeBanner: string;
}

export interface CategorySpendingSummary {
  userCategoryId?: number;
  categoryId: string;
  label: string;
  title: string;
  color: string;
  budget: number;
  spent: number;
  remaining: number;
  percentUsed: number;
  overBudget: boolean;
  warning?: string;
  averageMonthlySpent: number;
  /** 1 = most important; null when the category has no budget row. */
  priority: number | null;
}

export interface CategoriesInfoResponse {
  month: string;
  categories: CategorySpendingSummary[];
  fixedIncomes: FixedIncome[];
  overBudgetWarnings: string[];
  totalMonthlySpending: number;
  averageMonthlySpending: number;
  averageWindowDays: number;
}

export interface SpendingTimeSeriesResponse {
  month: string;
  totalSpend: number;
  averageDailySpend: number;
  points: {
    date: string;
    dailySpend: number;
    cumulativeSpend: number;
  }[];
}

export interface CashFlowResponse {
  totalFixedIncome: number;
  totalFixedExpenses: number;
  totalCategorySpending: number;
  netSavingsPool: number;
  goalAllocationTarget: number;
  flow: {
    stage: string;
    name: string;
    amount: number;
    sharePercent: number;
    tone: string;
  }[];
}

export interface BankAccount {
  id: number;
  userId: number;
  provider: string;
  itemId?: string;
  accountId?: string;
  institutionName: string;
  accountName: string;
  accountMask: string;
  accountType: string;
  accountSubtype: string;
  currentBalance: number;
  availableBalance: number;
  lastSyncedAt?: string;
}

export interface TransactionItem {
  id: number;
  userId: number;
  bankAccountId?: number;
  categoryId: string;
  categoryTitle: string;
  categoryLabel: string;
  amount: number;
  merchant: string;
  description?: string;
  transactionDate: string;
  isFixedExpense: boolean;
  pending: boolean;
}

export interface PagedTransactionsResponse {
  items: TransactionItem[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface PlaidImportResult {
  importedTransactions: number;
  detectedFixedExpensesCount: number;
  detectedFixedExpenses: {
    title: string;
    merchant: string;
    amount: number;
    rationale: string;
  }[];
  suggestedGoals: {
    title: string;
    categoryOrMerchant: string;
    suggestedMonthlyTarget: number;
    suggestedGoalAmount: number;
    nudgeReason: string;
  }[];
  account?: BankAccount;
  analyzerMode: string;
  startDate?: string;
  endDate?: string;
  message: string;
}

export interface PlaidSyncResult {
  /** SYNCED ran an import; SKIPPED_RECENT means the last sync was under an hour ago. */
  status: "SYNCED" | "SKIPPED_RECENT" | "NO_ACCOUNTS";
  message: string;
  /** First date queried: the date of the previous Plaid transaction. */
  syncedFrom?: string | null;
  importedTransactions: number;
  lastSyncedAt?: string | null;
  nextAutoSyncAt?: string | null;
  import?: PlaidImportResult | null;
}
