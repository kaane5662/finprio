package com.finprio.dto;

import com.finprio.model.BankAccount;
import com.finprio.model.FixedExpense;
import com.finprio.model.FixedIncome;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.Instant;

public class FinanceDtos {

    public static class FixedIncomeRequest {
        private String incomeId;
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private Double amount;
        private String frequency;
        private Boolean active;

        public String getIncomeId() { return incomeId; }
        public void setIncomeId(String incomeId) { this.incomeId = incomeId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class FixedIncomeResponse {
        private Long id;
        private Long userId;
        private String incomeId;
        private String title;
        private String description;
        private Double amount;
        private Double monthlyEquivalent;
        private String frequency;
        private Boolean active;
        private Instant createdAt;
        private Instant updatedAt;

        public static FixedIncomeResponse from(FixedIncome fi) {
            FixedIncomeResponse dto = new FixedIncomeResponse();
            dto.id = fi.getId();
            dto.userId = fi.getUser().getId();
            dto.incomeId = fi.getIncomeId();
            dto.title = fi.getTitle();
            dto.description = fi.getDescription();
            dto.amount = fi.getAmount();
            dto.monthlyEquivalent = Math.round(fi.getMonthlyEquivalent() * 100.0) / 100.0;
            dto.frequency = fi.getFrequency();
            dto.active = fi.getActive();
            dto.createdAt = fi.getCreatedAt();
            dto.updatedAt = fi.getUpdatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public String getIncomeId() { return incomeId; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Double getAmount() { return amount; }
        public Double getMonthlyEquivalent() { return monthlyEquivalent; }
        public String getFrequency() { return frequency; }
        public Boolean getActive() { return active; }
        public Instant getCreatedAt() { return createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
    }

    public static class FixedExpenseRequest {
        private String expenseId;
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private Double amount;
        private String frequency;
        private Integer dueDay;
        private Boolean active;

        public String getExpenseId() { return expenseId; }
        public void setExpenseId(String expenseId) { this.expenseId = expenseId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public Integer getDueDay() { return dueDay; }
        public void setDueDay(Integer dueDay) { this.dueDay = dueDay; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class FixedExpenseResponse {
        private Long id;
        private Long userId;
        private String expenseId;
        private String title;
        private String description;
        private Double amount;
        private Double monthlyEquivalent;
        private String frequency;
        private Integer dueDay;
        private Boolean active;
        private Instant createdAt;
        private Instant updatedAt;

        public static FixedExpenseResponse from(FixedExpense fe) {
            FixedExpenseResponse dto = new FixedExpenseResponse();
            dto.id = fe.getId();
            dto.userId = fe.getUser().getId();
            dto.expenseId = fe.getExpenseId();
            dto.title = fe.getTitle();
            dto.description = fe.getDescription();
            dto.amount = fe.getAmount();
            dto.monthlyEquivalent = Math.round(fe.getMonthlyEquivalent() * 100.0) / 100.0;
            dto.frequency = fe.getFrequency();
            dto.dueDay = fe.getDueDay();
            dto.active = fe.getActive();
            dto.createdAt = fe.getCreatedAt();
            dto.updatedAt = fe.getUpdatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public String getExpenseId() { return expenseId; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Double getAmount() { return amount; }
        public Double getMonthlyEquivalent() { return monthlyEquivalent; }
        public String getFrequency() { return frequency; }
        public Integer getDueDay() { return dueDay; }
        public Boolean getActive() { return active; }
        public Instant getCreatedAt() { return createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
    }

    public static class BankAccountResponse {
        private Long id;
        private Long userId;
        private String provider;
        private String itemId;
        private String accountId;
        private String institutionName;
        private String accountName;
        private String accountMask;
        private String accountType;
        private String accountSubtype;
        private Double currentBalance;
        private Double availableBalance;
        private Instant lastSyncedAt;
        private Instant createdAt;

        public static BankAccountResponse from(BankAccount ba) {
            BankAccountResponse dto = new BankAccountResponse();
            dto.id = ba.getId();
            dto.userId = ba.getUser().getId();
            dto.provider = ba.getProvider();
            dto.itemId = ba.getItemId();
            dto.accountId = ba.getAccountId();
            dto.institutionName = ba.getInstitutionName();
            dto.accountName = ba.getAccountName();
            dto.accountMask = ba.getAccountMask();
            dto.accountType = ba.getAccountType();
            dto.accountSubtype = ba.getAccountSubtype();
            dto.currentBalance = ba.getCurrentBalance();
            dto.availableBalance = ba.getAvailableBalance();
            dto.lastSyncedAt = ba.getLastSyncedAt();
            dto.createdAt = ba.getCreatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public String getProvider() { return provider; }
        public String getItemId() { return itemId; }
        public String getAccountId() { return accountId; }
        public String getInstitutionName() { return institutionName; }
        public String getAccountName() { return accountName; }
        public String getAccountMask() { return accountMask; }
        public String getAccountType() { return accountType; }
        public String getAccountSubtype() { return accountSubtype; }
        public Double getCurrentBalance() { return currentBalance; }
        public Double getAvailableBalance() { return availableBalance; }
        public Instant getLastSyncedAt() { return lastSyncedAt; }
        public Instant getCreatedAt() { return createdAt; }
    }
}
