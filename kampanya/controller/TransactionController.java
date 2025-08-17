package com.tom.kampanya.controller;

import com.tom.kampanya.dto.TransactionRequest;
import com.tom.kampanya.entity.LoyaltyEarning;
import com.tom.kampanya.service.LoyaltyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final LoyaltyService loyaltyService;

    public TransactionController(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    @PostMapping
    public ResponseEntity<String> processTransaction(@Valid @RequestBody TransactionRequest request) {
        LoyaltyEarning earning = loyaltyService.processTransaction(request);

        if (earning != null) {
            return new ResponseEntity<>("İşlem başarılı. " + earning.getAmount() + " TL ödül kazanıldı.", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("İşlem başarılı. Bu işlem için uygun bir kampanya bulunamadı.", HttpStatus.OK);
        }
    }
}
