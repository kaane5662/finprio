package com.finprio.dto;

import com.finprio.model.Category;
import com.finprio.model.UserCategory;

import java.time.Instant;

public class CategoryDtos {

    public static class CreateCategoryRequest {
        private String categoryId;
        private boolean custom;
        private String label;
        private String title;
        private String description;
        private Double percentAllocation;
        private Double budget;
        private Integer priority;
        private Boolean active;
        private String color;

        public String getCategoryId() { return categoryId; }
        public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
        public boolean isCustom() { return custom; }
        public void setCustom(boolean custom) { this.custom = custom; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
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

    public static class UpdateUserCategoryRequest {
        private Double percentAllocation;
        private Double budget;
        private Integer priority;
        private Boolean active;
        private String color;
        private String title;
        private String label;
        private String description;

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
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class CategoryCatalogResponse {
        private Long id;
        private String categoryId;
        private String label;
        private String title;
        private String description;
        private Boolean isCustom;
        private Instant createdAt;
        private Instant updatedAt;

        public static CategoryCatalogResponse from(Category c) {
            CategoryCatalogResponse dto = new CategoryCatalogResponse();
            dto.id = c.getId();
            dto.categoryId = c.getCategoryId();
            dto.label = c.getLabel();
            dto.title = c.getTitle();
            dto.description = c.getDescription();
            dto.isCustom = c.getIsCustom();
            dto.createdAt = c.getCreatedAt();
            dto.updatedAt = c.getUpdatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public String getCategoryId() { return categoryId; }
        public String getLabel() { return label; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Boolean getIsCustom() { return isCustom; }
        public Instant getCreatedAt() { return createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
    }

    public static class UserCategoryResponse {
        private Long id;
        private Long userId;
        private Long categoryDbId;
        private String categoryId;
        private String label;
        private String title;
        private String description;
        private Boolean isCustom;
        private Double percentAllocation;
        private Double budget;
        private Integer priority;
        private Boolean active;
        private String color;
        private Double currentMonthSpend;
        private Instant createdAt;
        private Instant updatedAt;

        public static UserCategoryResponse from(UserCategory uc, double currentMonthSpend) {
            UserCategoryResponse dto = new UserCategoryResponse();
            dto.id = uc.getId();
            dto.userId = uc.getUser().getId();
            dto.categoryDbId = uc.getCategory().getId();
            dto.categoryId = uc.getCategory().getCategoryId();
            dto.label = uc.getCategory().getLabel();
            dto.title = uc.getCategory().getTitle();
            dto.description = uc.getCategory().getDescription();
            dto.isCustom = uc.getCategory().getIsCustom();
            dto.percentAllocation = uc.getPercentAllocation();
            dto.budget = uc.getBudget();
            dto.priority = uc.getPriority();
            dto.active = uc.getActive();
            dto.color = uc.getColor();
            dto.currentMonthSpend = currentMonthSpend;
            dto.createdAt = uc.getCreatedAt();
            dto.updatedAt = uc.getUpdatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public Long getUserId() { return userId; }
        public Long getCategoryDbId() { return categoryDbId; }
        public String getCategoryId() { return categoryId; }
        public String getLabel() { return label; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Boolean getIsCustom() { return isCustom; }
        public Double getPercentAllocation() { return percentAllocation; }
        public Double getBudget() { return budget; }
        public Integer getPriority() { return priority; }
        public Boolean getActive() { return active; }
        public String getColor() { return color; }
        public Double getCurrentMonthSpend() { return currentMonthSpend; }
        public Instant getCreatedAt() { return createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
    }
}
