package com.finprio.model;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "full_name", length = 255)
    private String fullName;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "budget")
    private Double budget = 0.0;

    @Column(name = "currency", length = 16)
    private String currency = "USD";

    @Column(name = "risk_tolerance", length = 32)
    private String riskTolerance = "CONSERVATIVE";

    @Column(name = "nudge_frequency", length = 32)
    private String nudgeFrequency = "WEEKLY";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Instant getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(Instant verifiedAt) { this.verifiedAt = verifiedAt; }

    public Double getBudget() { return budget; }
    public void setBudget(Double budget) { this.budget = budget; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getRiskTolerance() { return riskTolerance; }
    public void setRiskTolerance(String riskTolerance) { this.riskTolerance = riskTolerance; }

    public String getNudgeFrequency() { return nudgeFrequency; }
    public void setNudgeFrequency(String nudgeFrequency) { this.nudgeFrequency = nudgeFrequency; }
}
