package com.finprio.model;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_transactions_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
        name = "bank_account_id",
        nullable = true,
        foreignKey = @ForeignKey(name = "fk_transactions_bank_account")
    )
    private BankAccount bankAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_transactions_category"))
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_category_id", foreignKey = @ForeignKey(name = "fk_transactions_user_category"))
    private UserCategory userCategory;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, length = 255)
    private String merchant;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "plaid_transaction_id", length = 255)
    private String plaidTransactionId;

    @Column(name = "is_fixed_expense", nullable = false)
    private Boolean isFixedExpense = false;

    @Column(nullable = false)
    private Boolean pending = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public BankAccount getBankAccount() { return bankAccount; }
    public void setBankAccount(BankAccount bankAccount) { this.bankAccount = bankAccount; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public UserCategory getUserCategory() { return userCategory; }
    public void setUserCategory(UserCategory userCategory) { this.userCategory = userCategory; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getMerchant() { return merchant; }
    public void setMerchant(String merchant) { this.merchant = merchant; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public String getPlaidTransactionId() { return plaidTransactionId; }
    public void setPlaidTransactionId(String plaidTransactionId) { this.plaidTransactionId = plaidTransactionId; }

    public Boolean getIsFixedExpense() { return isFixedExpense; }
    public void setIsFixedExpense(Boolean fixedExpense) { isFixedExpense = fixedExpense; }

    public Boolean getPending() { return pending; }
    public void setPending(Boolean pending) { this.pending = pending; }
}
