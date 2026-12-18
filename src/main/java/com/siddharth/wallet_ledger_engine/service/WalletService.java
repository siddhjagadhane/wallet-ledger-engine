package com.siddharth.wallet_ledger_engine.service;

import com.siddharth.wallet_ledger_engine.dto.WalletResponse;
import com.siddharth.wallet_ledger_engine.entity.EntryType;
import com.siddharth.wallet_ledger_engine.entity.LedgerEntry;
import com.siddharth.wallet_ledger_engine.entity.Wallet;
import com.siddharth.wallet_ledger_engine.repository.LedgerEntryRepository;
import com.siddharth.wallet_ledger_engine.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public WalletService(WalletRepository walletRepository, LedgerEntryRepository ledgerEntryRepository) {
        this.walletRepository = walletRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public WalletResponse credit(Long walletId, BigDecimal amount, String referenceId) {
        // 1. Check amount is greater than 0
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        // 2. Find wallet by walletId or throw
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        // 3. Add amount to balance and save wallet
        wallet.setBalance(wallet.getBalance().add(amount));
        Wallet updatedWallet = walletRepository.save(wallet);

        // 4. Create and save LedgerEntry (CREDIT)
        LedgerEntry entry = new LedgerEntry();
        entry.setWallet(updatedWallet);
        entry.setAmount(amount);
        entry.setEntryType(EntryType.CREDIT);
        entry.setReferenceId(referenceId);
        entry.setBalanceAfter(updatedWallet.getBalance());
        ledgerEntryRepository.save(entry);

        return new WalletResponse(
                updatedWallet.getId(),
                updatedWallet.getUser().getId(),
                updatedWallet.getBalance(),
                updatedWallet.getCurrency(),
                updatedWallet.getUpdatedAt()
        );

    }

    @Transactional
    public WalletResponse debit(Long walletId, BigDecimal amount, String referenceId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        Wallet updatedWallet = walletRepository.save(wallet);

        LedgerEntry entry = new LedgerEntry();
        entry.setWallet(updatedWallet);
        entry.setAmount(amount);
        entry.setEntryType(EntryType.DEBIT);
        entry.setReferenceId(referenceId);
        entry.setBalanceAfter(updatedWallet.getBalance());
        ledgerEntryRepository.save(entry);

        return new WalletResponse(
                updatedWallet.getId(),
                updatedWallet.getUser().getId(),
                updatedWallet.getBalance(),
                updatedWallet.getCurrency(),
                updatedWallet.getUpdatedAt()
        );


    }

}
