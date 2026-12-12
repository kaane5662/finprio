package com.finprio.dto;

import com.finprio.model.Transaction;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class TransactionDtos {

    public static class CreateTransactionRequest {
        @NotNull(message = "Amount is required")
        private Double amount;
        @NotBlank(message = "Merchant is required")
        private String merchant;
        private String description;
        private String categoryId;
        private LocalDate transactionDate;
        private Boolean isFixedExpense;

        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        public String getMerchant() { return merchant; }
        public void setMerchant(String merchant) { this.merchant = merchant; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getCategoryId() { return categoryId; }
        public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
        public LocalDate getTransactionDate() { return transactionDate; }
        public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
        public Boolean getIsFixedExpense() { return isFixedExpense; }
        public void setIsFixedExpense(Boolean fixedExpense) { isFixedExpense = fixedExpense; }
    }

    public static class UpdateTransactionCategoryRequest {
        /** Catalog category_id to assign, or "uncategorized" / blank to clear it. */
        private String categoryId;

        public String getCategoryId() { return categoryId; }
        public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    }

    public static class TransactionResponse {
        private Long id;
        private Long userId;
        private Long bankAccountId;
        private String categoryId;
        private String categoryTitle;
        private String categoryLabel;
        private Double amount;
        private String merchant;
        private String description;
        private LocalDate transactionDate;
        private String plaidTransactionId;
        private Boolean isFixedExpense;
        private Boolean pending;
        private Instant createdAt;
        private Instant updatedAt;

        public static TransactionResponse from(Transaction t) {
            TransactionResponse dto = new TransactionResponse();
            dto.id = t.getId();
            dto.userId = t.getUser().getId();
            dto.bankAccountId = t.getBankAccount() != null ? t.getBankAccount().getId() : null;
            dto.categoryId = t.getCategory() != null ? t.getCategory().getCategoryId() : "uncategorized";
            dto.categoryTitle = t.getCategory() != null ? t.getCategory().getTitle() : "Uncategorized";
            dto.categoryLabel = t.getCategory() != null ? t.getCategory().getLabel() : "Other";
            dto.amount = t.getAmount();
            dto.merchant = t.getMerchant();
            dto.description = t.getDescription();
            dto.transactionDate = t.getTransactionDate();
            dto.plaidTransactionId = t.getPlaidTransactionId();
            dto.isFixedExpense = t.getIsFixedExpense();
            dto.pending = t.getPending();
            dto.createdAt = t.getCreatedAt();
            dto.updatedAt = t.getUpdatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public Long getBankAccountId() { return bankAccountId; }
        public String getCategoryId() { return categoryId; }
        public String getCategoryTitle() { return categoryTitle; }
        public String getCategoryLabel() { return categoryLabel; }
        public Double getAmount() { return amount; }
        public String getMerchant() { return merchant; }
        public String getDescription() { return description; }
        public LocalDate getTransactionDate() { return transactionDate; }
        public String getPlaidTransactionId() { return plaidTransactionId; }
        public Boolean getIsFixedExpense() { return isFixedExpense; }
        public Boolean getPending() { return pending; }
        public Instant getCreatedAt() { return createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
    }

    public static class PagedTransactionsResponse {
        private List<TransactionResponse> items;
        private int page;
        private int size;
        private long totalItems;
        private int totalPages;

        public PagedTransactionsResponse(List<TransactionResponse> items, int page, int size, long totalItems, int totalPages) {
            this.items = items;
            this.page = page;
            this.size = size;
            this.totalItems = totalItems;
            this.totalPages = totalPages;
        }

        public List<TransactionResponse> getItems() { return items; }
        public int getPage() { return page; }
        public int getSize() { return size; }
        public long getTotalItems() { return totalItems; }
        public int getTotalPages() { return totalPages; }
    }
}
