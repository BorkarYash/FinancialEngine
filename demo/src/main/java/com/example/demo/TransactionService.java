package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;

    @Autowired
    public TransactionService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @PostConstruct
    public void seedDatabase() {
        if (!accountRepository.existsById("ACC-1001")) {
            accountRepository.save(new Account("ACC-1001", 10000.0));
            accountRepository.save(new Account("ACC-1002", 10000.0));
            accountRepository.save(new Account("ACC-1003", 10000.0)); // ADDED THIRD ACCOUNT
        }
    }

    @Transactional
    public String transfer(String fromId, String toId, double amount) {
        // Lock ordering prevents SQL deadlocks
        String firstId = fromId.compareTo(toId) < 0 ? fromId : toId;
        String secondId = fromId.compareTo(toId) < 0 ? toId : fromId;

        Account firstLock = accountRepository.findByIdForUpdate(firstId);
        Account secondLock = accountRepository.findByIdForUpdate(secondId);

        if (firstLock == null || secondLock == null) return "Error: Account not found.";

        Account fromAccount = firstLock.getAccountId().equals(fromId) ? firstLock : secondLock;
        Account toAccount = firstLock.getAccountId().equals(toId) ? firstLock : secondLock;

        if (fromAccount.getBalance() < amount) {
            throw new InsufficientFundsException("Failed: Insufficient funds in " + fromId); // CHANGED THIS LINE
        }

        fromAccount.withdraw(amount);
        toAccount.deposit(amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        return "Success: Transferred $" + amount + " from " + fromId + " to " + toId;
    }
}