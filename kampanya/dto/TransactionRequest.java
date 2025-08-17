package com.tom.kampanya.dto;

import com.tom.kampanya.enums.Category;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TransactionRequest(
        @NotNull Long customerId,
        @NotNull @Min(value = 1, message = "İşlem tutarı 0'dan büyük olmalıdır.") BigDecimal amount,
        @NotNull Category category
) {
}
