package com.tom.kampanya.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateCustomerRequest(
        @NotBlank String name,
        @NotBlank String surname,
        @NotNull LocalDate joinDate,
        @NotNull Boolean isActive
) {
}
