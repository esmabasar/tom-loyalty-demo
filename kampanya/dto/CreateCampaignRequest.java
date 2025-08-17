package com.tom.kampanya.dto;

import com.tom.kampanya.enums.Category;
import com.tom.kampanya.enums.RewardType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCampaignRequest(
        @NotBlank String name,
        String description,
        @NotNull LocalDate startDate,
        @NotNull @Future(message = "Bitiş tarihi gelecekte olmalıdır.") LocalDate endDate,
        @NotNull RewardType rewardType,
        @Min(value = 0, message = "Ödül değeri 0 veya daha büyük olmalıdır.") @NotNull BigDecimal rewardValue,
        @Min(value = 0, message = "Min tutar 0 veya daha büyük olmalıdır.") @NotNull BigDecimal minAmount,
        Category category,
        @Min(value = 0) BigDecimal maxRewardPerTransaction,
        @Min(value = 0) BigDecimal maxRewardPerCustomerMonthly
) {
}

