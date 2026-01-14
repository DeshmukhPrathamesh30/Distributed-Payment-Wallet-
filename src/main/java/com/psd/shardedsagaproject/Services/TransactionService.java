package com.psd.shardedsagaproject.Services;

import com.psd.shardedsagaproject.Entities.Transaction;
import com.psd.shardedsagaproject.Entities.TransactionStatus;
import com.psd.shardedsagaproject.Entities.TransactionType;
import com.psd.shardedsagaproject.Repositories.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional
    public Transaction createTransaction(Long fromWalletId, Long toWalletId, BigDecimal amount, String description)
    {
        log.info("Creating Transaction from wallet{} to wallet {} with amount {} and description {}",fromWalletId,toWalletId,amount,description);

        System.out.println("before");
        Transaction transaction = Transaction.builder()
                .fromWalletId(fromWalletId)
                .toWalletId(toWalletId)
                .amount(amount)
                .description(description)
                .build();
        System.out.println("after");
        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info("Transaction created with id {}", savedTransaction.getId());
        return savedTransaction;
    }

    public Transaction getTransactionById(Long id)
    {
        return transactionRepository.findById(id)
                .orElseThrow(()-> new RuntimeException(" Transaction not found "));
    }

    public List<Transaction> getTransactionByWalletId(Long walletId)
    {
        return transactionRepository.findByWalletId(walletId);
    }

    public List<Transaction> getTransactionByFromWalletId(Long fromWalletId)
    {
        return transactionRepository.findByWalletId(fromWalletId);
    }

    public List<Transaction> getTransactionByToWalletId(Long toWalletId)
    {
        return transactionRepository.findByWalletId(toWalletId);
    }

    public List<Transaction> getTransactionBySagaInstanceId(Long sagaInstanceId)
    {
        return transactionRepository.findByWalletId(sagaInstanceId);
    }

    public List<Transaction> getTransactionByStatus(TransactionStatus status)
    {
        return transactionRepository.findByStatus(status);
    }

    public void updateTransactionWithSagaInstanceId(Long transactionId, Long sagaInstanceId)
    {
        Transaction transaction = getTransactionById(transactionId);
        transaction.setSagaInstanceId(sagaInstanceId);
        transactionRepository.save(transaction);
        log.info("Transaction updated with saga instance id {}", sagaInstanceId);
    }
}

