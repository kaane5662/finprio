package com.finprio.dto;

import com.finprio.model.User;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.Instant;

public class AuthDtos {

    public static class SignupRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        private String fullName;
        private Double budget;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public Double getBudget() { return budget; }
        public void setBudget(Double budget) { this.budget = budget; }
    }

    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class UpdateSettingsRequest {
        private String fullName;
        private Double budget;
        private String currency;
        private String riskTolerance;
        private String nudgeFrequency;
        private String currentPassword;
        private String newPassword;

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public Double getBudget() { return budget; }
        public void setBudget(Double budget) { this.budget = budget; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public String getRiskTolerance() { return riskTolerance; }
        public void setRiskTolerance(String riskTolerance) { this.riskTolerance = riskTolerance; }
        public String getNudgeFrequency() { return nudgeFrequency; }
        public void setNudgeFrequency(String nudgeFrequency) { this.nudgeFrequency = nudgeFrequency; }
        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }

    public static class UserResponse {
        private Long id;
        private String email;
        private String fullName;
        private Instant verifiedAt;
        private Double budget;
        private String currency;
        private String riskTolerance;
        private String nudgeFrequency;
        private Instant createdAt;
        private Instant updatedAt;

        public static UserResponse from(User user) {
            UserResponse dto = new UserResponse();
            dto.id = user.getId();
            dto.email = user.getEmail();
            dto.fullName = user.getFullName();
            dto.verifiedAt = user.getVerifiedAt();
            dto.budget = user.getBudget();
            dto.currency = user.getCurrency();
            dto.riskTolerance = user.getRiskTolerance();
            dto.nudgeFrequency = user.getNudgeFrequency();
            dto.createdAt = user.getCreatedAt();
            dto.updatedAt = user.getUpdatedAt();
            return dto;
        }

        public Long getId() { return id; }
        public String getEmail() { return email; }
        public String getFullName() { return fullName; }
        public Instant getVerifiedAt() { return verifiedAt; }
        public Double getBudget() { return budget; }
        public String getCurrency() { return currency; }
        public String getRiskTolerance() { return riskTolerance; }
        public String getNudgeFrequency() { return nudgeFrequency; }
        public Instant getCreatedAt() { return createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
    }

    public static class AuthResponse {
        private UserResponse user;
        private String token;
        private String message;

        public AuthResponse(UserResponse user, String token, String message) {
            this.user = user;
            this.token = token;
            this.message = message;
        }

        public UserResponse getUser() { return user; }
        public String getToken() { return token; }
        public String getMessage() { return message; }
    }
}
