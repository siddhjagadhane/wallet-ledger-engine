package com.siddharth.wallet_ledger_engine.controller;


import com.siddharth.wallet_ledger_engine.dto.LedgerEntryResponse;
import com.siddharth.wallet_ledger_engine.dto.TransferRequest;
import com.siddharth.wallet_ledger_engine.dto.WalletResponse;
import com.siddharth.wallet_ledger_engine.dto.WalletTransactionRequest;
import com.siddharth.wallet_ledger_engine.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/{walletId}/credit")
    public ResponseEntity<WalletResponse> credit(
            @PathVariable Long walletId, @Valid @RequestBody WalletTransactionRequest request) {
        WalletResponse response = walletService.credit(
                walletId,
                request.amount(),
                request.referenceId()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{walletId}/debit")
    public ResponseEntity<WalletResponse> debit(@PathVariable Long walletId, @Valid @RequestBody WalletTransactionRequest request) {
        WalletResponse response = walletService.debit(
                walletId,
                request.amount(),
                request.referenceId()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferRequest request) {
        walletService.transfer(
                request.fromWalletId(),
                request.toWalletId(),
                request.amount(),
                request.referenceId()
        );
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{walletId}")
    public ResponseEntity<WalletResponse> getWallet(@PathVariable Long walletId) {
        WalletResponse response = walletService.getWallet(walletId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{walletId}/ledger")
    public ResponseEntity<List<LedgerEntryResponse>> getLedger(@PathVariable Long walletId) {
        List<LedgerEntryResponse> entries = walletService.getLedger(walletId);
        return ResponseEntity.ok(entries);
    }
}
