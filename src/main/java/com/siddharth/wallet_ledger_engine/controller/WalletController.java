package com.siddharth.wallet_ledger_engine.controller;


import com.siddharth.wallet_ledger_engine.dto.WalletResponse;
import com.siddharth.wallet_ledger_engine.dto.WalletTransactionRequest;
import com.siddharth.wallet_ledger_engine.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/{walletId}/credit")
    public ResponseEntity<WalletResponse> credit(
            @PathVariable Long walletId, @Valid@RequestBody WalletTransactionRequest request){
        WalletResponse response = walletService.credit(
                walletId,
                request.amount(),
                request.referenceId()
        );
        return ResponseEntity.ok(response);
    }
    @PostMapping("/{walletId}/debit")
    public ResponseEntity<WalletResponse> debit(@PathVariable Long walletId, @Valid@RequestBody WalletTransactionRequest request){
        WalletResponse response = walletService.debit(
                walletId,
                request.amount(),
                request.referenceId()
        );
        return ResponseEntity.ok(response);
    }
}
