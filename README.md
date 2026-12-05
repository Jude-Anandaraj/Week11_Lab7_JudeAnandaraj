# Campus Bank ATM Banking Simulator

A JavaFX ATM simulator that uses Java threads and MySQL (JDBC).
Educational simulation only: all accounts and PINs are fictional.

## Software versions

| Software | Version |
|---|---|
| JDK | 25 |
| JavaFX SDK | 25.0.5 |
| MySQL Connector/J | 9.7.0 |
| MySQL Server | **[fill in]** |
| IDE | Eclipse (no Maven) |

## Database setup

1. In MySQL Workbench, run `database/campus_atm_db.sql`.
   It creates the `campus_atm_db` database, the `accounts` and `transactions` tables, and two sample accounts.
2. In `src/ca/campusbank/atm/dao/DatabaseConnection.java`, replace `YOUR_PASSWORD` with your MySQL password.
   Connection: `jdbc:mysql://localhost:3306/campus_atm_db`, user `root`.

Changes to the suggested tables:
- `accounts` has `CHECK (balance >= 0)`, so the balance can never go negative.
- Both tables use `ENGINE=InnoDB`, which supports transactions and row locking.

## Eclipse setup

1. **File > Import > General > Existing Projects into Workspace** and select this folder.
2. **Project > Properties > Java Build Path > Libraries** (update the paths to match your computer):
   - **Modulepath:** the JAR files from the JavaFX SDK `lib` folder.
   - **Classpath:** the MySQL Connector/J JAR.
3. **Project > Clean**.
4. Right-click `src/application/Main.java` > **Run As > Java Application**.

Optional: to hide the Java "restricted method" warning at startup, add `--enable-native-access=javafx.graphics` to the VM arguments in **Run Configurations**.

## Sample accounts

| Account number | PIN | Starting balance |
|---|---|---|
| 10000001 | 1234 | $500.00 |
| 10000002 | 5678 | $100.00 (used for the concurrency test) |

PINs are stored as SHA-256 hashes, not plain text.

## Project structure

```
src/
├── module-info.java
├── application/          Main (JavaFX screens and threads), ConcurrencyTest, application.css
└── ca/campusbank/atm/
    ├── model/            Account, BankTransaction
    ├── dao/              DatabaseConnection, AccountDao, TransactionDao
    └── service/          AtmService, PinHasher
database/                 campus_atm_db.sql, reset_concurrency.sql
screenshots/              screenshots and concurrency test output
```

## Testing checklist

Run in this order on a fresh database. Screenshots are in `screenshots/`.

| Test | Action | Expected result |
|---|---|---|
| Valid login | 10000001 / 1234 | Dashboard opens with balance $500.00 |
| Invalid login | Wrong PIN | "Failed: Invalid account or PIN." |
| Deposit | Deposit 50.00 | Balance $550.00, new row in history |
| Withdrawal | Withdraw 20.00 | Balance $530.00, new row in history |
| Insufficient funds | Withdraw 600.00 | "Failed: Insufficient funds.", balance unchanged |
| Invalid amount | empty, -10, abc, 1.234, 0 | A different error for each, no database change |
| Database unavailable | Stop MySQL, click Refresh Balance | "Failed: Cannot retrieve balance.", window still responds |
| Concurrent withdrawals | Run `ConcurrencyTest` | One withdrawal succeeds, final balance $20.00 |
| Refresh history | Click Transaction History | Newest transaction first |

## Concurrency test

1. Run `database/reset_concurrency.sql` to set account 10000002 back to $100.00.
2. Right-click `src/application/ConcurrencyTest.java` > **Run As > Java Application**.

Two threads each try to withdraw $80.00 at the same time. Expected: one succeeds, the other is rejected with "Insufficient funds.", and the final balance is $20.00.
