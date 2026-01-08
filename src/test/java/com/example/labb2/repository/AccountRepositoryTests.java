package com.example.labb2.repository;

import com.example.labb2.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(locations = "classpath:application-test.properties")
class AccountRepositoryTests {

    @Autowired
    private AccountRepository accountRepository;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
    }

    @Test
    void shouldSaveAndFindAccountById() {
        Account account = new Account("Test User", new BigDecimal("1000.00"));

        Account saved = accountRepository.save(account);
        Optional<Account> found = accountRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getOwnerName()).isEqualTo("Test User");
        assertThat(found.get().getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    void shouldUpdateAccountBalance() {
        Account account = accountRepository.save(new Account("Alice", new BigDecimal("500.00")));

        account.setBalance(new BigDecimal("800.00"));
        accountRepository.save(account);

        Account updated = accountRepository.findById(account.getId()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(new BigDecimal("800.00"));
    }

    @Test
    void shouldDeleteAccount() {
        Account account = accountRepository.save(new Account("Bob", new BigDecimal("300.00")));
        int id = account.getId();

        accountRepository.deleteById(id);

        Optional<Account> result = accountRepository.findById(id);
        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllAccounts() {
        accountRepository.save(new Account("Kostas", new BigDecimal("500.00")));
        accountRepository.save(new Account("Evelina", new BigDecimal("300.00")));
        accountRepository.save(new Account("Ofelia", new BigDecimal("700.00")));

        var accounts = accountRepository.findAll();

        assertThat(accounts).hasSize(3);
        assertThat(accounts)
                .extracting(Account::getOwnerName)
                .containsExactlyInAnyOrder("Kostas", "Evelina", "Ofelia");
    }

    @Test
    void shouldReturnEmptyWhenAccountNotFound() {
        Optional<Account> result = accountRepository.findById(99999);
        assertThat(result).isEmpty();
    }

    @Test
    void shouldUpdateOwnerName() {
        Account account = accountRepository.save(new Account("Old Name", new BigDecimal("1000.00")));

        account.setOwnerName("New Name");
        accountRepository.save(account);

        Account updated = accountRepository.findById(account.getId()).orElseThrow();
        assertThat(updated.getOwnerName()).isEqualTo("New Name");
    }
}