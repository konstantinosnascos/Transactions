package com.example.labb2.service;

import com.example.labb2.exception.AccountNotFoundException;
import com.example.labb2.exception.InsufficientFundsException;
import com.example.labb2.exception.ValidationException;
import com.example.labb2.model.Account;
import com.example.labb2.model.TransactionLog;
import com.example.labb2.model.TransactionLog.TransactionStatus;
import com.example.labb2.repository.AccountRepository;
import com.example.labb2.repository.TransactionLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
public class TransferServiceTests {

    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    private Account accountA;
    private Account accountB;

    @BeforeEach
    void setUp() {

        transactionLogRepository.deleteAll();
        accountRepository.deleteAll();

        accountA = new Account("Kostas", new BigDecimal("1000.00"));
        accountB = new Account("Evelina", new BigDecimal("500.00"));

        accountA = accountRepository.save(accountA);
        accountB = accountRepository.save(accountB);
    }

    @Test
    void shouldTransferMoneySuccessfully() {

        transferService.transfer(accountA.getId(), accountB.getId(), new BigDecimal("200.00"));

        Account updatedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account updatedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(updatedA.getBalance()).isEqualByComparingTo(new BigDecimal("800.00"));
        assertThat(updatedB.getBalance()).isEqualByComparingTo(new BigDecimal("700.00"));

        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getStatus()).isEqualTo(TransactionStatus.SUCCESS);
        assertThat(logs.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
    }

    @Test
    void shouldFailWhenInsufficientFunds() {

        assertThatThrownBy(() -> transferService.transfer(accountA.getId(), accountB.getId(), new BigDecimal("1500.00")))
                .isInstanceOf(InsufficientFundsException.class);

        Account unchangedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account unchangedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(unchangedA.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(unchangedB.getBalance()).isEqualByComparingTo(new BigDecimal("500.00"));

        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(logs.get(0).getErrorMessage()).contains("Insufficient funds");
    }

    @Test
    void shouldFailWhenNegativeAmount() {

        assertThatThrownBy(() -> transferService.transfer(accountA.getId(), accountB.getId(), new BigDecimal("-100.00")))
                .isInstanceOf(ValidationException.class);

        Account unchangedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account unchangedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(unchangedA.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(unchangedB.getBalance()).isEqualByComparingTo(new BigDecimal("500.00"));

        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(logs.get(0).getErrorMessage()).contains("positive");
    }

    @Test
    void shouldFailWhenSameAccount() {

        assertThatThrownBy(() -> transferService.transfer(accountA.getId(), accountA.getId(), new BigDecimal("100.00")))
                .isInstanceOf(ValidationException.class);

        Account unchangedA = accountRepository.findById(accountA.getId()).orElseThrow();
        assertThat(unchangedA.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));

        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getStatus()).isEqualTo(TransactionStatus.FAILED);
    }

    @Test
    void shouldFailWhenAccountNotFound() {
        assertThatThrownBy(() ->
                transferService.transfer(99999, accountB.getId(), new BigDecimal("100.00")))
                .isInstanceOf(AccountNotFoundException.class);

        Account unchangedB = accountRepository.findById(accountB.getId()).orElseThrow();
        assertThat(unchangedB.getBalance()).isEqualByComparingTo(new BigDecimal("500.00"));

        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(logs.get(0).getErrorMessage()).contains("not found");
    }
}