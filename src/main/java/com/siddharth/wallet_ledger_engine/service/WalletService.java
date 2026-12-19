package com.siddharth.wallet_ledger_engine.service;

import com.siddharth.wallet_ledger_engine.dto.LedgerEntryResponse;
import com.siddharth.wallet_ledger_engine.dto.WalletResponse;
import com.siddharth.wallet_ledger_engine.entity.EntryType;
import com.siddharth.wallet_ledger_engine.entity.LedgerEntry;
import com.siddharth.wallet_ledger_engine.entity.Wallet;
import com.siddharth.wallet_ledger_engine.repository.LedgerEntryRepository;
import com.siddharth.wallet_ledger_engine.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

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
        if (ledgerEntryRepository.existsByReferenceId(referenceId)) {
            throw new IllegalArgumentException("Duplicate transaction referenceId");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        // 2. Find wallet by walletId or throw
        Wallet wallet = walletRepository.findByIdForUpdate(walletId)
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
        if (ledgerEntryRepository.existsByReferenceId(referenceId)) {
            throw new IllegalArgumentException("Duplicate transaction referenceId");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Wallet wallet = walletRepository.findByIdForUpdate(walletId)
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

    @Transactional
    public void transfer(Long fromWalletId, Long toWalletId, BigDecimal amount, String referenceId) {
        // 1. Idempotency and input validation
        if (ledgerEntryRepository.existsByReferenceId(referenceId)) {
            throw new IllegalArgumentException("Duplicate transaction referenceId");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (fromWalletId == null || toWalletId == null) {
            throw new IllegalArgumentException("Source and destination wallet IDs are required");
        }
        if (fromWalletId.equals(toWalletId)) {
            throw new IllegalArgumentException("Cannot Transfer to the same wallet");
        }

        Long firstId = Math.min(fromWalletId, toWalletId);
        Long secondId = Math.max(fromWalletId, toWalletId);

        // 2. Fetch both wallets
        Wallet firstWallet = walletRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new IllegalArgumentException(
                        firstId.equals(fromWalletId) ? "Source wallet not found" : "Destination wallet not found"));

        Wallet secondWallet = walletRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new IllegalArgumentException(
                        secondId.equals(fromWalletId) ? "Source wallet not found" : "Destination wallet not found"));

        Wallet fromWallet = fromWalletId.equals(firstId) ? firstWallet : secondWallet;
        Wallet toWallet = toWalletId.equals(firstId) ? firstWallet : secondWallet;

        // 3. Check sufficient balance
        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        // 4. Subtract from fromWallet and add to toWallet, then save both

        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        Wallet subWallet = walletRepository.save(fromWallet);

        toWallet.setBalance(toWallet.getBalance().add(amount));
        Wallet updatedWallet = walletRepository.save(toWallet);

        // 5. Save a DEBIT ledger entry for fromWallet and a CREDIT ledger entry for toWallet

        LedgerEntry entry = new LedgerEntry();
        entry.setWallet(subWallet);
        entry.setAmount(amount);
        entry.setEntryType(EntryType.DEBIT);
        entry.setReferenceId(referenceId);
        entry.setBalanceAfter(subWallet.getBalance());
        ledgerEntryRepository.save(entry);


        LedgerEntry creditEntry = new LedgerEntry();
        creditEntry.setWallet(updatedWallet);
        creditEntry.setAmount(amount);
        creditEntry.setEntryType(EntryType.CREDIT);
        creditEntry.setReferenceId(referenceId);
        creditEntry.setBalanceAfter(updatedWallet.getBalance());
        ledgerEntryRepository.save(creditEntry);
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
        return new WalletResponse(
                wallet.getId(),
                wallet.getUser().getId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getUpdatedAt()
        );

    }

    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getLedger(Long walletId) {
        if (!walletRepository.existsById(walletId)) {
            throw new IllegalArgumentException("Wallet not found");
        }
        return ledgerEntryRepository.findByWalletIdOrderByCreatedAtDesc(walletId)
                .stream()
                .map(entry -> new LedgerEntryResponse(
                        entry.getId(),
                        entry.getWallet().getId(),
                        entry.getReferenceId(),
                        entry.getEntryType(),
                        entry.getBalanceAfter(),
                        entry.getAmount(),
                        entry.getCreatedAt()
                ))
                .toList();

    }

}
