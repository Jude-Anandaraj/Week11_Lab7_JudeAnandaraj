-- Only reset the fictional concurrency test account. Close its ATM sessions first.
USE campus_atm_db;
START TRANSACTION;
UPDATE accounts SET balance = 100.00 WHERE account_number = '10000002';
DELETE FROM transactions WHERE account_id = (SELECT account_id FROM accounts WHERE account_number = '10000002');
COMMIT;
