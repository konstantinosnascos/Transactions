package com.example.labb2.service;

import com.example.labb2.model.TransactionLog;
import com.example.labb2.model.TransactionLog.TransactionStatus;
import com.example.labb2.repository.TransactionLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionLogService {

    private final TransactionLogRepository transactionLogRepository;

    public TransactionLogService(TransactionLogRepository transactionLogRepository) {
        this.transactionLogRepository = transactionLogRepository;
    }

    /**
     * Bad AI förklara REQUIRES_NEW för mig.
     *
     * Sparar en logg i en separat transaktion.
     * REQUIRES_NEW betyder:
     * - Pausa den yttre transaktionen
     * - Starta en helt ny transaktion
     * - Spara logg
     * - Committa ny transaktion
     * - Återuppta den första transaktionen
     * Logg sparas även om den första(yttre) transaktionen rullas tillbaka!
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveLog(int fromAccountId, int toAccountId, BigDecimal amount,
                        TransactionStatus status, String errorMessage) {

        TransactionLog log = new TransactionLog();
        log.setFromAccountId(fromAccountId);
        log.setToAccountId(toAccountId);
        log.setAmount(amount);
        log.setStatus(status);
        log.setErrorMessage(errorMessage);
        log.setCreatedAt(LocalDateTime.now());

        transactionLogRepository.save(log);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSuccess(int fromAccountId, int toAccountId, BigDecimal amount) {
        saveLog(fromAccountId, toAccountId, amount, TransactionStatus.SUCCESS, null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailure(int fromAccountId, int toAccountId, BigDecimal amount, String errorMessage) {
        saveLog(fromAccountId, toAccountId, amount, TransactionStatus.FAILED, errorMessage);
    }
}