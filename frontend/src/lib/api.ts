import type {
  BankAccount,
  CashFlowResponse,
  CategoriesInfoResponse,
  CategoryCatalogItem,
  FixedExpense,
  FixedIncome,
  GoalOnTrackDetail,
  OverviewInfo,
  PagedTransactionsResponse,
  PlaidImportResult,
  PlaidSyncResult,
  SavingGoal,
  SpendingTimeSeriesResponse,
  TransactionItem,
  User,
  UserCategory,
} from "@/types/finprio";

export const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL || "/api/backend";

export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string> | undefined),
  };

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
    credentials: "include",
    cache: "no-store",
  });

  if (!res.ok) {
    let message = `Request failed (${res.status})`;
    try {
      const errBody = await res.json();
      message = errBody.message || errBody.error || message;
    } catch {
      // ignore parse failure
    }
    throw new ApiError(res.status, message);
  }

  if (res.status === 204) {
    return undefined as T;
  }
  return (await res.json()) as T;
}

export const api = {
  auth: {
    signup: (body: { email: string; password: string; fullName?: string; budget?: number }) =>
      request<{ user: User; message: string }>("/Auth/signup", {
        method: "POST",
        body: JSON.stringify(body),
      }),
    login: (body: { email: string; password: string }) =>
      request<{ user: User; message: string }>("/Auth/login", {
        method: "POST",
        body: JSON.stringify(body),
      }),
    signout: () =>
      request<{ message: string }>("/Auth/signout", {
        method: "PUT",
      }),
    me: () => request<User>("/Auth/me"),
    updateSettings: (body: Partial<User> & { currentPassword?: string; newPassword?: string }) =>
      request<User>("/Auth/settings", {
        method: "PUT",
        body: JSON.stringify(body),
      }),
  },

  info: {
    overview: () => request<OverviewInfo>("/Info"),
    categories: () => request<CategoriesInfoResponse>("/Info/Categories"),
    cashFlow: () => request<CashFlowResponse>("/Info/Cash-flow"),
    spending: () => request<SpendingTimeSeriesResponse>("/Info/spending"),
  },

  categories: {
    catalog: () => request<CategoryCatalogItem[]>("/Category/categories"),
    myCategories: () => request<UserCategory[]>("/Category/my-categories"),
    create: (
      body: {
        categoryId?: string;
        custom?: boolean;
        label?: string;
        title?: string;
        description?: string;
        percentAllocation?: number;
        budget?: number;
        priority?: number;
        active?: boolean;
        color?: string;
      },
      custom = false
    ) =>
      request<UserCategory>(`/Category/create?custom=${custom ? "true" : "false"}`, {
        method: "POST",
        body: JSON.stringify(body),
      }),
    update: (
      id: number,
      body: {
        budget?: number;
        percentAllocation?: number;
        priority?: number;
        active?: boolean;
        color?: string;
        title?: string;
        label?: string;
        description?: string;
      }
    ) =>
      request<UserCategory>(`/Category/my-categories/${id}`, {
        method: "PUT",
        body: JSON.stringify(body),
      }),
    remove: (id: number) =>
      request<{ message: string }>(`/Category/my-categories/${id}`, {
        method: "DELETE",
      }),
  },

  goals: {
    list: () => request<SavingGoal[]>("/SavingGoal"),
    get: (id: number | string) => request<SavingGoal>(`/SavingGoal/${id}`),
    onTrack: (id: number | string) => request<GoalOnTrackDetail>(`/SavingGoal/${id}/on_track`),
    create: (body: {
      title: string;
      description?: string;
      amount: number;
      currentAmount?: number;
      expectedDate: string;
      priority?: number;
      active?: boolean;
    }) =>
      request<SavingGoal>("/SavingGoal", {
        method: "POST",
        body: JSON.stringify(body),
      }),
    update: (
      id: number | string,
      body: Partial<{
        title: string;
        description: string;
        amount: number;
        currentAmount: number;
        expectedDate: string;
        priority: number;
        active: boolean;
      }>
    ) =>
      request<SavingGoal>(`/SavingGoal/${id}`, {
        method: "PUT",
        body: JSON.stringify(body),
      }),
    remove: (id: number | string) =>
      request<{ message: string }>(`/SavingGoal/${id}`, {
        method: "DELETE",
      }),
  },

  income: {
    list: () => request<FixedIncome[]>("/FixedIncome"),
    create: (body: { incomeId?: string; title: string; description?: string; amount: number; frequency?: string; active?: boolean }) =>
      request<FixedIncome>("/FixedIncome", { method: "POST", body: JSON.stringify(body) }),
    update: (id: number, body: Partial<FixedIncome>) =>
      request<FixedIncome>(`/FixedIncome/${id}`, { method: "PUT", body: JSON.stringify(body) }),
    remove: (id: number) =>
      request<{ message: string }>(`/FixedIncome/${id}`, { method: "DELETE" }),
  },

  fixedExpenses: {
    list: () => request<FixedExpense[]>("/FixedExpense"),
    create: (body: { expenseId?: string; title: string; description?: string; amount: number; frequency?: string; dueDay?: number; active?: boolean }) =>
      request<FixedExpense>("/FixedExpense", { method: "POST", body: JSON.stringify(body) }),
    update: (id: number, body: Partial<FixedExpense>) =>
      request<FixedExpense>(`/FixedExpense/${id}`, { method: "PUT", body: JSON.stringify(body) }),
    remove: (id: number) =>
      request<{ message: string }>(`/FixedExpense/${id}`, { method: "DELETE" }),
  },

  accounts: {
    list: () => request<BankAccount[]>("/Accounts"),
    oauth: (institutionName?: string) =>
      request<{ linkToken: string; oauthUrl: string; state: string; sandboxSimulated: boolean }>("/Accounts/oauth", {
        method: "POST",
        body: JSON.stringify({ institutionName }),
      }),
    connectCallback: (payload: { state: string; public_token?: string; institution?: string }) =>
      request<PlaidImportResult>("/Accounts/callback", {
        method: "POST",
        body: JSON.stringify(payload),
      }),
    remove: (id: number) =>
      request<{ message: string }>(`/Accounts/${id}`, { method: "DELETE" }),
  },

  plaid: {
    importTransactions: (
      options?:
        | number
        | {
            monthsBack?: number;
            daysBack?: number;
            startDate?: string;
            endDate?: string;
          }
    ) => {
      const sp = new URLSearchParams();
      if (typeof options === "number") {
        sp.set("monthsBack", String(options));
      } else if (options) {
        if (options.monthsBack) sp.set("monthsBack", String(options.monthsBack));
        if (options.daysBack) sp.set("daysBack", String(options.daysBack));
        if (options.startDate) sp.set("startDate", options.startDate);
        if (options.endDate) sp.set("endDate", options.endDate);
      }
      const qs = sp.toString();
      return request<PlaidImportResult>(`/Plaid/import${qs ? `?${qs}` : ""}`);
    },
    /** Import transactions since the last Plaid transaction; the server skips it if run within the hour unless forced. */
    sync: (force = false) =>
      request<PlaidSyncResult>(`/Plaid/sync${force ? "?force=true" : ""}`, { method: "POST" }),
  },

  transactions: {
    search: (params: {
      q?: string;
      categoryId?: string;
      startDate?: string;
      endDate?: string;
      page?: number;
      size?: number;
      sortBy?: string;
      sortDir?: string;
    }) => {
      const sp = new URLSearchParams();
      if (params.q) sp.set("q", params.q);
      if (params.categoryId) sp.set("categoryId", params.categoryId);
      if (params.startDate) sp.set("startDate", params.startDate);
      if (params.endDate) sp.set("endDate", params.endDate);
      sp.set("page", String(params.page ?? 0));
      sp.set("size", String(params.size ?? 10));
      if (params.sortBy) sp.set("sortBy", params.sortBy);
      if (params.sortDir) sp.set("sortDir", params.sortDir);
      return request<PagedTransactionsResponse>(`/Transactions?${sp.toString()}`);
    },
    create: (body: { amount: number; merchant: string; description?: string; categoryId?: string; transactionDate?: string }) =>
      request<TransactionItem>("/Transactions", { method: "POST", body: JSON.stringify(body) }),
    updateCategory: (id: number, categoryId: string) =>
      request<TransactionItem>(`/Transactions/${id}`, {
        method: "PUT",
        body: JSON.stringify({ categoryId }),
      }),
    remove: (id: number) =>
      request<{ message: string }>(`/Transactions/${id}`, { method: "DELETE" }),
  },

  defaults: {
    categories: () => request<Array<{ category_id: string; label: string; title: string; description: string }>>("/Defaults/categories"),
    fixedExpenses: () => request<Array<{ expense_id: string; label: string; title: string; description: string; suggested_amount?: number }>>("/Defaults/fixed-expenses"),
    fixedIncome: () => request<Array<{ income_id: string; label: string; title: string; description: string; suggested_amount?: number }>>("/Defaults/fixed-income"),
  },
};
