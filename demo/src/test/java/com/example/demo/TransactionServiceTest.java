package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class TransactionServiceTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void testOptimisticLockingUnderLoad() throws InterruptedException {
        System.out.println("Starting High-Load Concurrency Test...");

        int numberOfThreads = 100;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        // CountDownLatch forces all 100 threads to wait and fire at the EXACT same millisecond
        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch completionLatch = new CountDownLatch(numberOfThreads);

        for (int i = 0; i < numberOfThreads; i++) {
            executor.submit(() -> {
                try {
                    latch.await(); 
                    // Randomly route money between the 3 accounts
                    int route = (int) (Math.random() * 3);
                    if (route == 0) transactionService.transfer("ACC-1001", "ACC-1002", 50.0);
                    else if (route == 1) transactionService.transfer("ACC-1002", "ACC-1003", 50.0);
                    else transactionService.transfer("ACC-1003", "ACC-1001", 50.0);
                } catch (Exception e) {
                    System.out.println("Transaction failed: " + e.getMessage());
                } finally {
                    completionLatch.countDown();
                }
            });
        }

        // ... existing latch code ...

        Account acc1 = accountRepository.findById("ACC-1001").orElseThrow();
        Account acc2 = accountRepository.findById("ACC-1002").orElseThrow();
        Account acc3 = accountRepository.findById("ACC-1003").orElseThrow(); // FETCH 3RD ACCOUNT
        
        double totalSystemFunds = acc1.getBalance() + acc2.getBalance() + acc3.getBalance();
        
        System.out.println("Final Balance ACC-1001: $" + acc1.getBalance());
        System.out.println("Final Balance ACC-1002: $" + acc2.getBalance());
        System.out.println("Final Balance ACC-1003: $" + acc3.getBalance());
        System.out.println("Total System Funds: $" + totalSystemFunds);

        assertEquals(30000.0, totalSystemFunds, "CRITICAL FAILURE: Money was duplicated or lost!");
    }
}