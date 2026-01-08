package com.example.labb2.service;

import com.example.labb2.exception.AccountNotFoundException;
import com.example.labb2.exception.InsufficientFundsException;
import com.example.labb2.exception.ValidationException;
import com.example.labb2.model.Account;
import com.example.labb2.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionLogService transactionLogService;

    @Value("${transfer.simulate-failure:false}")
    private boolean simulateFailure;

    public TransferService(AccountRepository accountRepository,
                           TransactionLogService transactionLogService) {
        this.accountRepository = accountRepository;
        this.transactionLogService = transactionLogService;
    }

    /**
     * Bad AI förklara flödet för mig så jag förstod vad som behövde ändras.
     *
     * Transaktionsflöde:
     * 1. Validera indata
     * 2. Hämta konton
     * 3. Kontrollera saldo
     * 4. Uppdatera saldon
     * 5. Logga resultat
     * Vid fel: Logga FAILED (i separat transaktion), sedan rollback + kasta undantag
     */
    @Transactional
    public void transfer(int fromAccountId, int toAccountId, BigDecimal amount) {

        try {
            // Validera indata
            validateInput(fromAccountId, toAccountId, amount);

            // Hämta konton
            Account fromAccount = getAccountOrThrow(fromAccountId, "Source");
            Account toAccount = getAccountOrThrow(toAccountId, "Destination");

            // Kontrollera saldo
            if (fromAccount.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException(
                        "Insufficient funds: balance=" + fromAccount.getBalance() +
                                ", requested=" + amount
                );
            }

            // Genomför överföring
            fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
            toAccount.setBalance(toAccount.getBalance().add(amount));

            accountRepository.save(fromAccount);

            // Simulerar tekniskt fel (endast for testning)
            if (simulateFailure) {
                throw new RuntimeException("Simulated technical failure");
            }

            accountRepository.save(toAccount);

            // Logga SUCCESS
            transactionLogService.logSuccess(fromAccountId, toAccountId, amount);

        } catch (ValidationException | AccountNotFoundException | InsufficientFundsException e) {
            // Affärsfel - logga och kasta vidare
            transactionLogService.logFailure(fromAccountId, toAccountId, amount, e.getMessage());
            throw e;

        } catch (Exception e) {
            // Tekniskt fel - logga och kasta vidare
            transactionLogService.logFailure(fromAccountId, toAccountId, amount,
                    "Technical error: " + e.getMessage());
            throw new RuntimeException("Transfer failed due to technical error", e);
        }
    }

    private void validateInput(int fromAccountId, int toAccountId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Amount must be positive");
        }
        if (fromAccountId == toAccountId) {
            throw new ValidationException("Cannot transfer to same account");
        }
    }

    private Account getAccountOrThrow(int accountId, String accountType) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(
                        accountType + " account with id " + accountId + " not found"
                ));
    }
}