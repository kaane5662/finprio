package com.finprio.dto;

import com.finprio.model.SavingGoal;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class SavingGoalDtos {

    public static class SaveGoalRequest {
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        @NotNull(message = "Target amount is required")
        @Positive(message = "Amount must be positive")
        private Double amount;
        private Double currentAmount;
        @NotNull(message = "Expected date is required")
        private LocalDate expectedDate;
        private Integer priority;
        private Boolean active;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        public Double getCurrentAmount() { return currentAmount; }
        public void setCurrentAmount(Double currentAmount) { this.currentAmount = currentAmount; }
        public LocalDate getExpectedDate() { return expectedDate; }
        public void setExpectedDate(LocalDate expectedDate) { this.expectedDate = expectedDate; }
        public Integer getPriority() { return priority; }
        public void setPriority(Integer priority) { this.priority = priority; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class GoalResponse {
        private Long id;
        private Long userId;
        private String title;
        private String description;
        private Double amount;
        private Double currentAmount;
        private LocalDate expectedDate;
        private Integer priority;
        private Boolean active;
        private Double progressPercent;
        private String status; // ON_TRACK, AHEAD, AT_RISK, ACHIEVED
        private String nudgeSummary;
        private LocalDate projectedCompletionDate;
        private Instant createdAt;
        private Instant updatedAt;

        public static GoalResponse from(SavingGoal g, String status, String nudgeSummary, LocalDate projectedDate) {
            GoalResponse dto = new GoalResponse();
            dto.id = g.getId();
            dto.userId = g.getUser().getId();
            dto.title = g.getTitle();
            dto.description = g.getDescription();
            dto.amount = g.getAmount();
            dto.currentAmount = g.getCurrentAmount();
            dto.expectedDate = g.getExpectedDate();
            dto.priority = g.getPriority();
            dto.active = g.getActive();
            dto.progressPercent = (g.getAmount() != null && g.getAmount() > 0)
                    ? Math.min(100.0, Math.round((g.getCurrentAmount() / g.getAmount()) * 1000.0) / 10.0)
                    : 0.0;
            dto.status = status;
            dto.nudgeSummary = nudgeSummary;
            dto.projectedCompletionDate = projectedDate;
            dto.createdAt = g.getCreatedAt();
            dto.updatedAt = g.getUpdatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Double getAmount() { return amount; }
        public Double getCurrentAmount() { return currentAmount; }
        public LocalDate getExpectedDate() { return expectedDate; }
        public Integer getPriority() { return priority; }
        public Boolean getActive() { return active; }
        public Double getProgressPercent() { return progressPercent; }
        public String getStatus() { return status; }
        public String getNudgeSummary() { return nudgeSummary; }
        public LocalDate getProjectedCompletionDate() { return projectedCompletionDate; }
        public Instant getCreatedAt() { return createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
    }

    public static class ProjectionPoint {
        private String month;
        private double expectedSaved;
        private double projectedSaved;
        private double targetAmount;

        public ProjectionPoint(String month, double expectedSaved, double projectedSaved, double targetAmount) {
            this.month = month;
            this.expectedSaved = expectedSaved;
            this.projectedSaved = projectedSaved;
            this.targetAmount = targetAmount;
        }

        public String getMonth() { return month; }
        public double getExpectedSaved() { return expectedSaved; }
        public double getProjectedSaved() { return projectedSaved; }
        public double getTargetAmount() { return targetAmount; }
    }

    public static class BudgetCutSuggestion {
        private String categoryId;
        private String categoryTitle;
        private double currentMonthlySpend;
        private double budget;
        private double suggestedMonthlyCut;
        private int monthsSaved;
        private String nudgeMessage;
        private Integer priority;

        public BudgetCutSuggestion(String categoryId, String categoryTitle, double currentMonthlySpend,
                                   double budget, double suggestedMonthlyCut, int monthsSaved, String nudgeMessage,
                                   Integer priority) {
            this.priority = priority;
            this.categoryId = categoryId;
            this.categoryTitle = categoryTitle;
            this.currentMonthlySpend = currentMonthlySpend;
            this.budget = budget;
            this.suggestedMonthlyCut = suggestedMonthlyCut;
            this.monthsSaved = monthsSaved;
            this.nudgeMessage = nudgeMessage;
        }

        public String getCategoryId() { return categoryId; }
        public String getCategoryTitle() { return categoryTitle; }
        public double getCurrentMonthlySpend() { return currentMonthlySpend; }
        public double getBudget() { return budget; }
        public double getSuggestedMonthlyCut() { return suggestedMonthlyCut; }
        public int getMonthsSaved() { return monthsSaved; }
        public String getNudgeMessage() { return nudgeMessage; }
        /** The user's importance ranking for the category (1 = most important); null if unranked. */
        public Integer getPriority() { return priority; }
    }

    public static class GoalOnTrackResponse {
        private GoalResponse goal;
        private String status;
        private double remainingAmount;
        private long monthsRemaining;
        private double requiredMonthlySavings;
        private double estimatedMonthlySavings;
        private double monthlySurplusGap;
        private LocalDate projectedCompletionDate;
        private long daysVariance;
        private String riskNudgeMessage;
        private List<ProjectionPoint> trajectory;
        private List<BudgetCutSuggestion> suggestions;

        public GoalResponse getGoal() { return goal; }
        public void setGoal(GoalResponse goal) { this.goal = goal; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public double getRemainingAmount() { return remainingAmount; }
        public void setRemainingAmount(double remainingAmount) { this.remainingAmount = remainingAmount; }
        public long getMonthsRemaining() { return monthsRemaining; }
        public void setMonthsRemaining(long monthsRemaining) { this.monthsRemaining = monthsRemaining; }
        public double getRequiredMonthlySavings() { return requiredMonthlySavings; }
        public void setRequiredMonthlySavings(double requiredMonthlySavings) { this.requiredMonthlySavings = requiredMonthlySavings; }
        public double getEstimatedMonthlySavings() { return estimatedMonthlySavings; }
        public void setEstimatedMonthlySavings(double estimatedMonthlySavings) { this.estimatedMonthlySavings = estimatedMonthlySavings; }
        public double getMonthlySurplusGap() { return monthlySurplusGap; }
        public void setMonthlySurplusGap(double monthlySurplusGap) { this.monthlySurplusGap = monthlySurplusGap; }
        public LocalDate getProjectedCompletionDate() { return projectedCompletionDate; }
        public void setProjectedCompletionDate(LocalDate projectedCompletionDate) { this.projectedCompletionDate = projectedCompletionDate; }
        public long getDaysVariance() { return daysVariance; }
        public void setDaysVariance(long daysVariance) { this.daysVariance = daysVariance; }
        public String getRiskNudgeMessage() { return riskNudgeMessage; }
        public void setRiskNudgeMessage(String riskNudgeMessage) { this.riskNudgeMessage = riskNudgeMessage; }
        public List<ProjectionPoint> getTrajectory() { return trajectory; }
        public void setTrajectory(List<ProjectionPoint> trajectory) { this.trajectory = trajectory; }
        public List<BudgetCutSuggestion> getSuggestions() { return suggestions; }
        public void setSuggestions(List<BudgetCutSuggestion> suggestions) { this.suggestions = suggestions; }
    }
}
