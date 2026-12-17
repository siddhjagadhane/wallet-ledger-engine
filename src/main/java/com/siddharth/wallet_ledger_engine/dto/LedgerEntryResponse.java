package com.siddharth.wallet_ledger_engine.dto;

import com.siddharth.wallet_ledger_engine.entity.EntryType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LedgerEntryResponse(
        Long id,
        Long walletId,
        String referenceId,
        EntryType entryType,
        BigDecimal amount,
        BigDecimal balanceAfter,
        LocalDateTime createdAt
) {
}
