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
public class DebitSourceWalletStep implements SagaStepInterface {

    private final WalletRepository walletRepository;

    @Override
    @Transactional
    public boolean execute(SagaContext context) {

        Long fromWalletId = context.getLong("fromWalletId");
        BigDecimal amount = context.getBigDecimal("amount");

        log.info("Debiting the source wallet {} with amount {}", fromWalletId, amount);

        Wallet wallet = walletRepository.findByIdWithLock(fromWalletId)
                .orElseThrow(() -> new RuntimeException("Wallet not Found"));

        log.info("Wallet fetched with balance {}", wallet.getBalance());
        context.put("originalSourceWalletBalance",wallet.getBalance());

//        wallet.debit(amount);
//        walletRepository.save(wallet);
        walletRepository.updateBalanceByUserId(fromWalletId,wallet.getBalance().subtract(amount));

        log.info("Wallet saved with balance {}", wallet.getBalance());
        context.put("sourceWalletAfterDebit",wallet.getBalance());

        return true;
    }

    @Override
    @Transactional
    public boolean compensate(SagaContext context) {

        Long fromWalletId = context.getLong("fromWalletId");
        BigDecimal amount = context.getBigDecimal("amount");

        log.info("Compensating  the source wallet {} with amount {}", fromWalletId, amount);

        Wallet wallet = walletRepository.findByIdWithLock(fromWalletId)
                .orElseThrow(() -> new RuntimeException("Wallet not Found"));

        log.info("Wallet Fetched with balance{}", wallet.getBalance());
        context.put("sourceWalletBalanceBeforeCreditCompensation",wallet.getBalance());

//        wallet.credit(amount);
//        walletRepository.save(wallet);
        walletRepository.updateBalanceByUserId(fromWalletId,wallet.getBalance().add(amount));

        log.info("Wallet saved with balance {}", wallet.getBalance());
        context.put("sourceWalletBalanceAfterCreditCompensation",wallet.getBalance());

        log.info("Compensating source wallet step executed successfully");

        return true;
    }

    @Override
    public String getStepName() {
        return SagaStepFactory.SagaStepType.DEBIT_SOURCE_WALLET_STEP.toString();
    }
}
