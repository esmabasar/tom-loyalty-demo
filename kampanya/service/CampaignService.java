package com.tom.kampanya.service;

import com.tom.kampanya.dto.CreateCampaignRequest;
import com.tom.kampanya.entity.Campaign;
import com.tom.kampanya.enums.Status;
import com.tom.kampanya.repository.CampaignRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;

    public CampaignService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    @Transactional
    public Campaign createCampaign(CreateCampaignRequest request) {
        if (campaignRepository.findByName(request.name()).isPresent()) {
            throw new IllegalArgumentException("Aynı isimde bir kampanya zaten mevcut.");
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("Bitiş tarihi başlangıç tarihinden önce olamaz.");
        }

        Campaign campaign = new Campaign();
        campaign.setName(request.name());
        campaign.setDescription(request.description());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        campaign.setRewardType(request.rewardType());
        campaign.setRewardValue(request.rewardValue());
        campaign.setMaxRewardPerTransaction(request.maxRewardPerTransaction());
        campaign.setMaxRewardPerCustomerMonthly(request.maxRewardPerCustomerMonthly());
        campaign.setStatus(Status.ACTIVE);

        return campaignRepository.save(campaign);
    }
}
