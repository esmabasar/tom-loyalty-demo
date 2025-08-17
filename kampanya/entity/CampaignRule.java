package com.tom.kampanya.entity;

import com.tom.kampanya.enums.Category;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "campaign_rule")
public class CampaignRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    @Column(name = "min_amount")
    private BigDecimal minAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "merchant_category")
    private Category merchantCategory;

// --- Getter & Setter ---

    public Long getId() { return id; }
    public Campaign getCampaign() { return campaign; }
    public void setCampaign(Campaign campaign) { this.campaign = campaign; }
    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }
    public Category getMerchantCategory() { return merchantCategory; }
    public void setMerchantCategory(Category merchantCategory) { this.merchantCategory = merchantCategory; }
}

