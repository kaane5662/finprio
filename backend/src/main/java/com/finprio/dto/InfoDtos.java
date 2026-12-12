package com.finprio.dto;

import java.util.List;

public class InfoDtos {

    public static class OverviewResponse {
        private double totalFixedIncome;
        private double totalFixedExpenses;
        private double totalCategorySpending;
        private double totalCategoryBudget;
        private double averageMonthlySpending;
        private double approximateSavings;
        private double monthlyUserBudget;
        private double savingsRatePercent;
        private int overBudgetCount;
        private String nudgeBanner;

        public double getTotalFixedIncome() { return totalFixedIncome; }
        public void setTotalFixedIncome(double totalFixedIncome) { this.totalFixedIncome = totalFixedIncome; }
        public double getTotalFixedExpenses() { return totalFixedExpenses; }
        public void setTotalFixedExpenses(double totalFixedExpenses) { this.totalFixedExpenses = totalFixedExpenses; }
        public double getTotalCategorySpending() { return totalCategorySpending; }
        public void setTotalCategorySpending(double totalCategorySpending) { this.totalCategorySpending = totalCategorySpending; }
        public double getTotalCategoryBudget() { return totalCategoryBudget; }
        public void setTotalCategoryBudget(double totalCategoryBudget) { this.totalCategoryBudget = totalCategoryBudget; }
        /** Average monthly category spending over recent history; what approximateSavings is based on. */
        public double getAverageMonthlySpending() { return averageMonthlySpending; }
        public void setAverageMonthlySpending(double averageMonthlySpending) { this.averageMonthlySpending = averageMonthlySpending; }
        public double getApproximateSavings() { return approximateSavings; }
        public void setApproximateSavings(double approximateSavings) { this.approximateSavings = approximateSavings; }
        public double getMonthlyUserBudget() { return monthlyUserBudget; }
        public void setMonthlyUserBudget(double monthlyUserBudget) { this.monthlyUserBudget = monthlyUserBudget; }
        public double getSavingsRatePercent() { return savingsRatePercent; }
        public void setSavingsRatePercent(double savingsRatePercent) { this.savingsRatePercent = savingsRatePercent; }
        public int getOverBudgetCount() { return overBudgetCount; }
        public void setOverBudgetCount(int overBudgetCount) { this.overBudgetCount = overBudgetCount; }
        public String getNudgeBanner() { return nudgeBanner; }
        public void setNudgeBanner(String nudgeBanner) { this.nudgeBanner = nudgeBanner; }
    }

    public static class CategorySpendingSummary {
        private Long userCategoryId;
        private String categoryId;
        private String label;
        private String title;
        private String color;
        private double budget;
        private double spent;
        private double remaining;
        private double percentUsed;
        private boolean overBudget;
        private String warning;
        private double averageMonthlySpent;
        private Integer priority;

        public Long getUserCategoryId() { return userCategoryId; }
        public void setUserCategoryId(Long userCategoryId) { this.userCategoryId = userCategoryId; }
        public String getCategoryId() { return categoryId; }
        public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public double getBudget() { return budget; }
        public void setBudget(double budget) { this.budget = budget; }
        public double getSpent() { return spent; }
        public void setSpent(double spent) { this.spent = spent; }
        public double getRemaining() { return remaining; }
        public void setRemaining(double remaining) { this.remaining = remaining; }
        public double getPercentUsed() { return percentUsed; }
        public void setPercentUsed(double percentUsed) { this.percentUsed = percentUsed; }
        public boolean isOverBudget() { return overBudget; }
        public void setOverBudget(boolean overBudget) { this.overBudget = overBudget; }
        public String getWarning() { return warning; }
        public void setWarning(String warning) { this.warning = warning; }
        /** Average monthly spend for this category over recent history (see averageWindowDays). */
        public double getAverageMonthlySpent() { return averageMonthlySpent; }
        public void setAverageMonthlySpent(double averageMonthlySpent) { this.averageMonthlySpent = averageMonthlySpent; }
        /** The user's importance ranking for this category (1 = most important); null when it has no budget row. */
        public Integer getPriority() { return priority; }
        public void setPriority(Integer priority) { this.priority = priority; }
    }

    public static class CategoriesInfoResponse {
        private String month;
        private List<CategorySpendingSummary> categories;
        private List<FinanceDtos.FixedIncomeResponse> fixedIncomes;
        private List<String> overBudgetWarnings;
        private double totalMonthlySpending;
        private double averageMonthlySpending;
        private long averageWindowDays;

        public String getMonth() { return month; }
        public void setMonth(String month) { this.month = month; }
        public List<CategorySpendingSummary> getCategories() { return categories; }
        public void setCategories(List<CategorySpendingSummary> categories) { this.categories = categories; }
        public List<FinanceDtos.FixedIncomeResponse> getFixedIncomes() { return fixedIncomes; }
        public void setFixedIncomes(List<FinanceDtos.FixedIncomeResponse> fixedIncomes) { this.fixedIncomes = fixedIncomes; }
        public List<String> getOverBudgetWarnings() { return overBudgetWarnings; }
        public void setOverBudgetWarnings(List<String> overBudgetWarnings) { this.overBudgetWarnings = overBudgetWarnings; }
        public double getTotalMonthlySpending() { return totalMonthlySpending; }
        public void setTotalMonthlySpending(double totalMonthlySpending) { this.totalMonthlySpending = totalMonthlySpending; }
        public double getAverageMonthlySpending() { return averageMonthlySpending; }
        public void setAverageMonthlySpending(double averageMonthlySpending) { this.averageMonthlySpending = averageMonthlySpending; }
        /** Number of days of transaction history the averages were computed from. */
        public long getAverageWindowDays() { return averageWindowDays; }
        public void setAverageWindowDays(long averageWindowDays) { this.averageWindowDays = averageWindowDays; }
    }

    public static class CashFlowNode {
        private String stage;
        private String name;
        private double amount;
        private double sharePercent;
        private String tone;

        public CashFlowNode(String stage, String name, double amount, double sharePercent, String tone) {
            this.stage = stage;
            this.name = name;
            this.amount = amount;
            this.sharePercent = sharePercent;
            this.tone = tone;
        }

        public String getStage() { return stage; }
        public String getName() { return name; }
        public double getAmount() { return amount; }
        public double getSharePercent() { return sharePercent; }
        public String getTone() { return tone; }
    }

    public static class CashFlowResponse {
        private double totalFixedIncome;
        private double totalFixedExpenses;
        private double totalCategorySpending;
        private double netSavingsPool;
        private double goalAllocationTarget;
        private List<CashFlowNode> flow;

        public double getTotalFixedIncome() { return totalFixedIncome; }
        public void setTotalFixedIncome(double totalFixedIncome) { this.totalFixedIncome = totalFixedIncome; }
        public double getTotalFixedExpenses() { return totalFixedExpenses; }
        public void setTotalFixedExpenses(double totalFixedExpenses) { this.totalFixedExpenses = totalFixedExpenses; }
        public double getTotalCategorySpending() { return totalCategorySpending; }
        public void setTotalCategorySpending(double totalCategorySpending) { this.totalCategorySpending = totalCategorySpending; }
        public double getNetSavingsPool() { return netSavingsPool; }
        public void setNetSavingsPool(double netSavingsPool) { this.netSavingsPool = netSavingsPool; }
        public double getGoalAllocationTarget() { return goalAllocationTarget; }
        public void setGoalAllocationTarget(double goalAllocationTarget) { this.goalAllocationTarget = goalAllocationTarget; }
        public List<CashFlowNode> getFlow() { return flow; }
        public void setFlow(List<CashFlowNode> flow) { this.flow = flow; }
    }

    public static class SpendingPoint {
        private String date;
        private double dailySpend;
        private double cumulativeSpend;

        public SpendingPoint(String date, double dailySpend, double cumulativeSpend) {
            this.date = date;
            this.dailySpend = dailySpend;
            this.cumulativeSpend = cumulativeSpend;
        }

        public String getDate() { return date; }
        public double getDailySpend() { return dailySpend; }
        public double getCumulativeSpend() { return cumulativeSpend; }
    }

    public static class SpendingTimeSeriesResponse {
        private String month;
        private double totalSpend;
        private double averageDailySpend;
        private List<SpendingPoint> points;

        public SpendingTimeSeriesResponse(String month, double totalSpend, double averageDailySpend, List<SpendingPoint> points) {
            this.month = month;
            this.totalSpend = totalSpend;
            this.averageDailySpend = averageDailySpend;
            this.points = points;
        }

        public String getMonth() { return month; }
        public double getTotalSpend() { return totalSpend; }
        public double getAverageDailySpend() { return averageDailySpend; }
        public List<SpendingPoint> getPoints() { return points; }
    }
}
