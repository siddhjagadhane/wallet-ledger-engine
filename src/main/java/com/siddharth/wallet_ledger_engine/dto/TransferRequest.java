package com.siddharth.wallet_ledger_engine.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull
        Long fromWalletId,
        @NotNull
        Long toWalletId,
        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount,
        @NotBlank
        String referenceId
) {
}
