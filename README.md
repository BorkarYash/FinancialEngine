# High-Concurrency Financial Engine

A highly resilient Spring Boot REST API engineered to handle simultaneous financial transactions without data loss, race conditions, or deadlocks. 

## ⚡ Architecture Overview
When scaling financial systems, standard NoSQL (BASE) or basic SQL operations can result in "Partial Updates" or "Lost Updates" under heavy traffic. This engine enforces **Strict ACID Compliance** using PostgreSQL and **Pessimistic Row Locking**.

* **Framework:** Java 21, Spring Boot 3.x
* **Data Layer:** Spring Data JPA, Hibernate
* **Database:** PostgreSQL (Pessimistic Write Locks)
* **Testing:** JUnit 5, Java Concurrency (`CountDownLatch`, `ExecutorService`)

## 🛡️ Concurrency Protection (The Billion Dollar Bug)
If 100 threads attempt to transfer money simultaneously, standard logic will overwrite balances, destroying money. 

This engine solves this by utilizing SQL `FOR UPDATE` row-level locks, coupled with **Lock Ordering**. By programmatically sorting account IDs before acquiring locks, the engine mathematically eliminates the possibility of circular database deadlocks during high-volume bidirectional transfers.

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Account a WHERE a.accountId = :accountId")
Account findByIdForUpdate(@Param("accountId") String accountId);
### 🧪 API Verification Result
![Successful Transfer Proof](api-success.png)