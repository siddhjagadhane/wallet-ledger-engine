package com.siddharth.wallet_ledger_engine.repository;

import com.siddharth.wallet_ledger_engine.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUserId(Long userId);

}
