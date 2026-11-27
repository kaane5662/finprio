package com.finprio.model;

import javax.persistence.*;

@Entity
@Table(name = "fixed_expenses")
public class FixedExpense extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_fixed_expenses_user"))
    private User user;

    @Column(name = "expense_id", length = 128)
    private String expenseId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, length = 32)
    private String frequency = "MONTHLY";

    @Column(name = "due_day")
    private Integer dueDay = 1;

    @Column(nullable = false)
    private Boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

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

    public double getMonthlyEquivalent() {
        double val = amount != null ? amount : 0.0;
        if ("WEEKLY".equalsIgnoreCase(frequency)) return val * 52.0 / 12.0;
        if ("BIWEEKLY".equalsIgnoreCase(frequency)) return val * 26.0 / 12.0;
        if ("YEARLY".equalsIgnoreCase(frequency)) return val / 12.0;
        return val;
    }
}
