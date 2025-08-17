package com.tom.kampanya.entity;

import com.tom.kampanya.enums.RewardType;
import com.tom.kampanya.enums.Status;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "campaign")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type", nullable = false)
    private RewardType rewardType;

    @Column(name = "reward_value", nullable = false)
    private BigDecimal rewardValue;

    @Column(name = "max_reward_per_transaction")
    private BigDecimal maxRewardPerTransaction;

    @Column(name = "max_reward_per_customer_monthly")
    private BigDecimal maxRewardPerCustomerMonthly;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CampaignRule> rules;

// --- Getter & Setter ve Diğer Metotlar ---

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public RewardType getRewardType() { return rewardType; }
    public void setRewardType(RewardType rewardType) { this.rewardType = rewardType; }
    public BigDecimal getRewardValue() { return rewardValue; }
    public void setRewardValue(BigDecimal rewardValue) { this.rewardValue = rewardValue; }
    public BigDecimal getMaxRewardPerTransaction() { return maxRewardPerTransaction; }
    public void setMaxRewardPerTransaction(BigDecimal maxRewardPerTransaction) { this.maxRewardPerTransaction = maxRewardPerTransaction; }
    public BigDecimal getMaxRewardPerCustomerMonthly() { return maxRewardPerCustomerMonthly; }
    public void setMaxRewardPerCustomerMonthly(BigDecimal maxRewardPerCustomerMonthly) { this.maxRewardPerCustomerMonthly = maxRewardPerCustomerMonthly; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public List<CampaignRule> getRules() { return rules; }
    public void setRules(List<CampaignRule> rules) { this.rules = rules; }

    @PrePersist
    @PreUpdate
    public void validateDates() {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Kampanya bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
    }
}
