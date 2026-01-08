package com.example.labb2.repository;

import com.example.labb2.model.Account;
import com.example.labb2.model.TransactionLog;
import com.example.labb2.model.TransactionLog.TransactionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class TransactionLogRepositoryTests {

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    @Autowired
    private AccountRepository accountRepository;

    private Account account1;
    private Account account2;
    private Account account3;
    private Account account4;

    @BeforeEach
    void setUp() {

        transactionLogRepository.deleteAll();
        accountRepository.deleteAll();

        account1 = accountRepository.save(new Account("Kostas", new BigDecimal("1000.00")));
        account2 = accountRepository.save(new Account("Evelina", new BigDecimal("500.00")));
        account3 = accountRepository.save(new Account("Ofelia", new BigDecimal("2000.00")));
        account4 = accountRepository.save(new Account("Oscar", new BigDecimal("0.00")));
    }

    @Test
    void shouldSaveAndFindTransactionLog() {

        TransactionLog log = new TransactionLog();
        log.setFromAccountId(account1.getId());
        log.setToAccountId(account2.getId());
        log.setAmount(new BigDecimal("500.00"));
        log.setStatus(TransactionStatus.SUCCESS);

        TransactionLog saved = transactionLogRepository.save(log);
        TransactionLog found = transactionLogRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getFromAccountId()).isEqualTo(account1.getId());
        assertThat(found.getToAccountId()).isEqualTo(account2.getId());
        assertThat(found.getAmount()).isEqualByComparingTo(new BigDecimal("500.00"));
        assertThat(found.getStatus()).isEqualTo(TransactionStatus.SUCCESS);
    }

    @Test
    void shouldSaveFailedTransaction() {
        TransactionLog log = new TransactionLog();
        log.setFromAccountId(account3.getId());
        log.setToAccountId(account4.getId());
        log.setAmount(new BigDecimal("100.00"));
        log.setStatus(TransactionStatus.FAILED);
        log.setErrorMessage("Insufficient funds");

        TransactionLog saved = transactionLogRepository.save(log);

        TransactionLog found = transactionLogRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(found.getErrorMessage()).isEqualTo("Insufficient funds");
    }

    @Test
    void shouldFindAllLogs() {
        TransactionLog log1 = new TransactionLog();
        log1.setFromAccountId(account1.getId());
        log1.setToAccountId(account2.getId());
        log1.setAmount(new BigDecimal("100.00"));
        log1.setStatus(TransactionStatus.SUCCESS);

        TransactionLog log2 = new TransactionLog();
        log2.setFromAccountId(account2.getId());
        log2.setToAccountId(account1.getId());
        log2.setAmount(new BigDecimal("50.00"));
        log2.setStatus(TransactionStatus.FAILED);
        log2.setErrorMessage("Invalid amount");

        transactionLogRepository.save(log1);
        transactionLogRepository.save(log2);

        List<TransactionLog> logs = transactionLogRepository.findAll();

        assertThat(logs).hasSize(2);
        assertThat(logs)
                .extracting(TransactionLog::getStatus)
                .containsExactlyInAnyOrder(TransactionStatus.SUCCESS, TransactionStatus.FAILED);
    }

    @Test
    void shouldReturnEmptyWhenLogNotFound() {
        var result = transactionLogRepository.findById(99999);
        assertThat(result).isEmpty();
    }
}