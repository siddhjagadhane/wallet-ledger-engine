package com.siddharth.wallet_ledger_engine.repository;

import com.siddharth.wallet_ledger_engine.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByWalletIdOrderByCreatedAtDesc(Long walletId);
    boolean existsByReferenceId(String referenceId);

}
