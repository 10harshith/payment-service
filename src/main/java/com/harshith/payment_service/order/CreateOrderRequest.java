package com.harshith.payment_service.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @NotBlank @Size(max = 100)
        String merchantOrderRef,

        @Positive
        long amountMinor,

        @NotBlank
        @Pattern(regexp = "[A-Za-z]{3}", message = "must be a 3-letter currency code like INR")
        String currency
) {}