package com.finprio.dto;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PlaidDtos {

    public static class PlaidAuthRequest {
        private String institutionName;
        private String redirectUri;

        public String getInstitutionName() { return institutionName; }
        public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }
        public String getRedirectUri() { return redirectUri; }
        public void setRedirectUri(String redirectUri) { this.redirectUri = redirectUri; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PlaidAuthResponse {
        
        private String linkToken;
        private String oauthUrl;
        private String state;
        private boolean sandboxSimulated;


        public PlaidAuthResponse(String linkToken, String oauthUrl, String state, boolean sandboxSimulated) {
            this.linkToken = linkToken;
            this.oauthUrl = oauthUrl;
            this.state = state;
            this.sandboxSimulated = sandboxSimulated;
        }

        public String getLinkToken() { return linkToken; }
        public String getOauthUrl() { return oauthUrl; }
        public String getState() { return state; }
        public boolean isSandboxSimulated() { return sandboxSimulated; }
    }

    public static class DetectedFixedExpense {
        private String title;
        private String merchant;
        private double amount;
        private String rationale;

        public DetectedFixedExpense(String title, String merchant, double amount, String rationale) {
            this.title = title;
            this.merchant = merchant;
            this.amount = amount;
            this.rationale = rationale;
        }

        public String getTitle() { return title; }
        public String getMerchant() { return merchant; }
        public double getAmount() { return amount; }
        public String getRationale() { return rationale; }
    }

    public static class SuggestedGoalOpportunity {
        private String title;
        private String categoryOrMerchant;
        private double suggestedMonthlyTarget;
        private double suggestedGoalAmount;
        private String nudgeReason;

        public SuggestedGoalOpportunity(String title, String categoryOrMerchant, double suggestedMonthlyTarget,
                                          double suggestedGoalAmount, String nudgeReason) {
            this.title = title;
            this.categoryOrMerchant = categoryOrMerchant;
            this.suggestedMonthlyTarget = suggestedMonthlyTarget;
            this.suggestedGoalAmount = suggestedGoalAmount;
            this.nudgeReason = nudgeReason;
        }

        public String getTitle() { return title; }
        public String getCategoryOrMerchant() { return categoryOrMerchant; }
        public double getSuggestedMonthlyTarget() { return suggestedMonthlyTarget; }
        public double getSuggestedGoalAmount() { return suggestedGoalAmount; }
        public String getNudgeReason() { return nudgeReason; }
    }

    public static class PlaidImportResult {
        private int importedTransactions;
        private int detectedFixedExpensesCount;
        private List<DetectedFixedExpense> detectedFixedExpenses;
        private List<SuggestedGoalOpportunity> suggestedGoals;
        private FinanceDtos.BankAccountResponse account;
        private String analyzerMode;
        private String startDate;
        private String endDate;
        private String message;

        public int getImportedTransactions() { return importedTransactions; }
        public void setImportedTransactions(int importedTransactions) { this.importedTransactions = importedTransactions; }
        public int getDetectedFixedExpensesCount() { return detectedFixedExpensesCount; }
        public void setDetectedFixedExpensesCount(int detectedFixedExpensesCount) { this.detectedFixedExpensesCount = detectedFixedExpensesCount; }
        public List<DetectedFixedExpense> getDetectedFixedExpenses() { return detectedFixedExpenses; }
        public void setDetectedFixedExpenses(List<DetectedFixedExpense> detectedFixedExpenses) { this.detectedFixedExpenses = detectedFixedExpenses; }
        public List<SuggestedGoalOpportunity> getSuggestedGoals() { return suggestedGoals; }
        public void setSuggestedGoals(List<SuggestedGoalOpportunity> suggestedGoals) { this.suggestedGoals = suggestedGoals; }
        public FinanceDtos.BankAccountResponse getAccount() { return account; }
        public void setAccount(FinanceDtos.BankAccountResponse account) { this.account = account; }
        public String getAnalyzerMode() { return analyzerMode; }
        public void setAnalyzerMode(String analyzerMode) { this.analyzerMode = analyzerMode; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    /** Result of POST /Plaid/sync. */
    public static class PlaidSyncResult {
        /** New transactions were fetched (possibly zero). */
        public static final String SYNCED = "SYNCED";
        /** Skipped: the last sync was under an hour ago and the request wasn't forced. */
        public static final String SKIPPED_RECENT = "SKIPPED_RECENT";
        /** Skipped: the user has no connected bank account. */
        public static final String NO_ACCOUNTS = "NO_ACCOUNTS";

        private String status;
        private String message;
        private String syncedFrom;
        private int importedTransactions;
        private Instant lastSyncedAt;
        private Instant nextAutoSyncAt;
        private PlaidImportResult importResult;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        /** First date queried (the date of the previous Plaid transaction); null unless SYNCED. */
        public String getSyncedFrom() { return syncedFrom; }
        public void setSyncedFrom(String syncedFrom) { this.syncedFrom = syncedFrom; }
        public int getImportedTransactions() { return importedTransactions; }
        public void setImportedTransactions(int importedTransactions) { this.importedTransactions = importedTransactions; }
        public Instant getLastSyncedAt() { return lastSyncedAt; }
        public void setLastSyncedAt(Instant lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
        /** Earliest time a non-forced sync will run again. */
        public Instant getNextAutoSyncAt() { return nextAutoSyncAt; }
        public void setNextAutoSyncAt(Instant nextAutoSyncAt) { this.nextAutoSyncAt = nextAutoSyncAt; }
        @JsonProperty("import")
        public PlaidImportResult getImport() { return importResult; }
        public void setImport(PlaidImportResult importResult) { this.importResult = importResult; }
    }
}
