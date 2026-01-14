package com.psd.shardedsagaproject.Services.Saga.Steps;

import com.psd.shardedsagaproject.Entities.Wallet;
import com.psd.shardedsagaproject.Repositories.WalletRepository;
import com.psd.shardedsagaproject.Services.Saga.SagaContext;
import com.psd.shardedsagaproject.Services.Saga.SagaStepInterface;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditDestinationWalletStep implements SagaStepInterface {

    private final WalletRepository walletRepository;

    @Override
    @Transactional
    public boolean execute(SagaContext context) {
        // Step 1 : Get the destinationWalletId from the context
        Long toWalletId = context.getLong("toWalletId");
        BigDecimal amount = context.getBigDecimal("toWalletId");

        log.info("Creating destination wallet {} with amount {}", toWalletId, amount);

        // Step 2 : Fetch the destination wallet from the database with a lock
        Wallet wallet = walletRepository.findByIdWithLock(toWalletId)
                .orElseThrow(() -> new RuntimeException("wallet not found"));

        log.info(" Wallet fetched with balance {}", wallet.getBalance());
        context.put("originalToWalletBalance", wallet.getBalance());

        // Step 3 : Credit the destination wallet
//        wallet.credit(amount);
//        walletRepository.save(wallet);
        walletRepository.updateBalanceByUserId(toWalletId,wallet.getBalance().add(amount));

        log.info("Wallet saved with new balance {}", wallet.getBalance());
        context.put("toWalletBalanceAfterCredit", wallet.getBalance());

        log.info("Credit Destination Wallet Step Executed Successfully");

        return true;
    }

    @Override
    @Transactional
    public boolean compensate(SagaContext context) {
        // Step 1 : Get the destinationWalletId from the context
        Long toWalletId = context.getLong("toWalletId");
        BigDecimal amount = context.getBigDecimal("toWalletId");

        log.info("Compensation credit of the  destination wallet {} with amount {}", toWalletId, amount);

        // Step 2 : Fetch the destination wallet from the database with a lock
        Wallet wallet = walletRepository.findByIdWithLock(toWalletId)
                .orElseThrow(() -> new RuntimeException("wallet not found"));

        log.info(" Wallet fetched with balance {}", wallet.getBalance());

        // Step 3 : Credit the destination wallet
//        wallet.debit(amount);
//        walletRepository.save(wallet);
        walletRepository.updateBalanceByUserId(toWalletId,wallet.getBalance().subtract(amount));

        log.info("Wallet saved with  balance {}", wallet.getBalance());
        context.put("toWalletBalanceAfterCreditCompensation", wallet.getBalance());

        log.info("Credit Compensation of the Destination Wallet Step Executed Successfully");

        return true;
    }

    @Override
    public String getStepName() {
        return SagaStepFactory.SagaStepType.CREDIT_DESTINATION_WALLET_STEP.toString();
    }
}
