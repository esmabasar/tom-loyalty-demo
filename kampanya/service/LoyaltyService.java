package com.tom.kampanya.service;

import com.tom.kampanya.dto.TransactionRequest;
import com.tom.kampanya.entity.*;
import com.tom.kampanya.enums.Category;
import com.tom.kampanya.enums.RewardType;
import com.tom.kampanya.enums.Status;
import com.tom.kampanya.repository.CampaignRepository;
import com.tom.kampanya.repository.CustomerRepository;
import com.tom.kampanya.repository.LoyaltyEarningRepository;
import com.tom.kampanya.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class LoyaltyService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final CampaignRepository campaignRepository;
    private final LoyaltyEarningRepository loyaltyEarningRepository;

    public LoyaltyService(TransactionRepository transactionRepository, CustomerRepository customerRepository, CampaignRepository campaignRepository, LoyaltyEarningRepository loyaltyEarningRepository) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.campaignRepository = campaignRepository;
        this.loyaltyEarningRepository = loyaltyEarningRepository;
    }

    @Transactional
    public LoyaltyEarning processTransaction(TransactionRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new IllegalArgumentException("Müşteri bulunamadı: " + request.customerId()));

        Transaction transaction = new Transaction();
        transaction.setCustomer(customer);
        transaction.setAmount(request.amount());
        transaction.setMerchantCategory(request.category());
        transaction.setTransactionDate(LocalDateTime.now());
        transactionRepository.save(transaction);

// Aktif ve kurallara uyan kampanyaları bul
        List<Campaign> eligibleCampaigns = findEligibleCampaigns(transaction);

        if (eligibleCampaigns.isEmpty()) {
            return null; // Uygun kampanya yoksa bir şey yapma
        }

// En faydalı kampanyayı seç
        Campaign bestCampaign = eligibleCampaigns.stream()
                .max(Comparator.comparing(c -> calculateEarning(c, transaction, customer)))
                .orElse(null);

        if (bestCampaign != null) {
            BigDecimal earningAmount = calculateEarning(bestCampaign, transaction, customer);

            if (earningAmount.compareTo(BigDecimal.ZERO) > 0) {
                LoyaltyEarning earning = new LoyaltyEarning();
                earning.setCustomer(customer);
                earning.setTransaction(transaction);
                earning.setCampaign(bestCampaign);
                earning.setAmount(earningAmount);
                earning.setEarningDate(LocalDateTime.now());
                earning.setIsApproved(true);

                return loyaltyEarningRepository.save(earning);
            }
        }
        return null;
    }

    private List<Campaign> findEligibleCampaigns(Transaction transaction) {
// Aktif kampanyaları bul
        List<Campaign> activeCampaigns = campaignRepository.findByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                Status.ACTIVE, LocalDate.now(), LocalDate.now()
        );

        return activeCampaigns.stream()
                .filter(campaign -> meetsCampaignRules(campaign, transaction))
                .toList();
    }

    private boolean meetsCampaignRules(Campaign campaign, Transaction transaction) {
// Not: Bu kısım, Kampanya Kuralları için CampaignRule entity'sini kullanacak şekilde geliştirilebilir.
// Şimdilik sadece minAmount ve category alanlarını Campaign entity'sinden kontrol ediyoruz.
        if (campaign.getRules() == null || campaign.getRules().isEmpty()) {
            return true; // Kural yoksa her zaman geçerlidir
        }

        for (CampaignRule rule : campaign.getRules()) {
            if (rule.getMinAmount() != null && transaction.getAmount().compareTo(rule.getMinAmount()) < 0) {
                return false;
            }
            if (rule.getMerchantCategory() != null && !rule.getMerchantCategory().equals(transaction.getMerchantCategory())) {
                return false;
            }
        }
        return true;
    }

    private BigDecimal calculateEarning(Campaign campaign, Transaction transaction, Customer customer) {
        BigDecimal earning = BigDecimal.ZERO;
        if (campaign.getRewardType() == RewardType.PERCENT) {
            earning = transaction.getAmount().multiply(campaign.getRewardValue()).divide(BigDecimal.valueOf(100));
        } else if (campaign.getRewardType() == RewardType.FIXED_AMOUNT) {
            earning = campaign.getRewardValue();
        }

// Maksimum işlem ödül limitini kontrol et
        if (campaign.getMaxRewardPerTransaction() != null && earning.compareTo(campaign.getMaxRewardPerTransaction()) > 0) {
            earning = campaign.getMaxRewardPerTransaction();
        }

// Aylık müşteri ödül limitini kontrol et (Senaryo 3)
        if (campaign.getMaxRewardPerCustomerMonthly() != null) {
            LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();
            LocalDateTime endOfMonth = LocalDateTime.now().withDayOfMonth(LocalDateTime.now().toLocalDate().lengthOfMonth()).toLocalDate().atTime(23, 59, 59);

            BigDecimal totalEarningThisMonth = loyaltyEarningRepository.findByCustomerIdAndEarningDateBetween(
                            customer.getId(), startOfMonth, endOfMonth
                    ).stream()
                    .map(LoyaltyEarning::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal remainingLimit = campaign.getMaxRewardPerCustomerMonthly().subtract(totalEarningThisMonth);

            if (remainingLimit.compareTo(BigDecimal.ZERO) <= 0) {
                return BigDecimal.ZERO; // Limit dolmuşsa kazanç yok
            }
            if (earning.compareTo(remainingLimit) > 0) {
                return remainingLimit; // Kalan limit kadar ver
            }
        }
        return earning;
    }
}

