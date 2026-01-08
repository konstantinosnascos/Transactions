package com.example.labb2.service;

import com.example.labb2.model.Account;
import com.example.labb2.model.TransactionLog;
import com.example.labb2.model.TransactionLog.TransactionStatus;
import com.example.labb2.repository.AccountRepository;
import com.example.labb2.repository.TransactionLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = "transfer.simulate-failure=true")
public class TechnicalErrorTests {

    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    @Value("${transfer.simulate-failure}")
    private boolean simulateFailure;

    private Account accountA;
    private Account accountB;

    @BeforeEach
    void setUp() {
        transactionLogRepository.deleteAll();
        accountRepository.deleteAll();

        accountA = accountRepository.save(new Account("Kostas", new BigDecimal("1000.00")));
        accountB = accountRepository.save(new Account("Evelina", new BigDecimal("500.00")));
    }

    @Test
    void shouldRollbackOnTechnicalError() {
        assertThatThrownBy(() ->
                transferService.transfer(accountA.getId(), accountB.getId(), new BigDecimal("200.00")))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("technical error");

        Account unchangedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account unchangedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(unchangedA.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(unchangedB.getBalance()).isEqualByComparingTo(new BigDecimal("500.00"));

        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(logs.get(0).getErrorMessage()).contains("Simulated technical failure");
    }
}