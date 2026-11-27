package com.finprio.model;

import javax.persistence.*;

@Entity
@Table(
    name = "user_categories",
    uniqueConstraints = @UniqueConstraint(name = "uk_user_categories_user_cat", columnNames = {"user_id", "category_id"})
)
public class UserCategory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_categories_user"))
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_categories_category"))
    private Category category;

    @Column(name = "percent_allocation")
    private Double percentAllocation = 0.0;

    @Column(name = "budget")
    private Double budget = 0.0;

    @Column(nullable = false)
    private Integer priority = 1;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(length = 32)
    private String color = "#D4AF37";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Double getPercentAllocation() { return percentAllocation; }
    public void setPercentAllocation(Double percentAllocation) { this.percentAllocation = percentAllocation; }

    public Double getBudget() { return budget; }
    public void setBudget(Double budget) { this.budget = budget; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
