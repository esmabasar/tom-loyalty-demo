package com.tom.kampanya.controller;

import com.tom.kampanya.dto.CreateCampaignRequest;
import com.tom.kampanya.entity.Campaign;
import com.tom.kampanya.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    public ResponseEntity<Campaign> createCampaign(@Valid @RequestBody CreateCampaignRequest request) {
        Campaign newCampaign = campaignService.createCampaign(request);
        return new ResponseEntity<>(newCampaign, HttpStatus.CREATED);
    }
}
