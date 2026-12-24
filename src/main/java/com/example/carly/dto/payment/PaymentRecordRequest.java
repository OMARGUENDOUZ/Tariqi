package com.example.carly.dto.payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PaymentRecordRequest(
        @NotNull Long studentId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount
) {
}
