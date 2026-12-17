package com.siddharth.wallet_ledger_engine.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletResponse(
        Long id,
        Long userId,
        BigDecimal balance,
        String currency,
        LocalDateTime updatedAt

) {
}
