/* Jude Anandaraj
2026/12/01
AtmService class */

package ca.campusbank.atm.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import ca.campusbank.atm.dao.*;
import ca.campusbank.atm.model.*;

public class AtmService {
	private AccountDao accountDao = new AccountDao();
	private TransactionDao transactionDao = new TransactionDao();

	public Account login(String number, String pin) throws SQLException {
		return accountDao.login(number, PinHasher.hashPin(pin));
	}

	public BigDecimal getBalance(int id) throws SQLException {
		return accountDao.getBalance(id);
	}

	public ArrayList<BankTransaction> getHistory(int id) throws SQLException {
		return transactionDao.getHistory(id);
	}

	// Deposit or withdraw in one transaction.
	public BigDecimal transaction(int id, String type, BigDecimal amount) throws SQLException {
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Enter a valid positive amount.");
		}
		if (!type.equals("DEPOSIT") && !type.equals("WITHDRAWAL")) {
			throw new IllegalArgumentException("Invalid transaction type.");
		}
		try (Connection con = DatabaseConnection.getDBConnection()) {
			con.setAutoCommit(false);
			try {
				BigDecimal balance = accountDao.lockBalance(con, id);
				if (type.equals("WITHDRAWAL")) {
					if (amount.compareTo(balance) > 0) {
						throw new IllegalArgumentException("Insufficient funds.");
					}
					balance = balance.subtract(amount);
				} else {
					balance = balance.add(amount);
				}
				// Save both changes together.
				accountDao.updateBalance(con, id, balance);
				transactionDao.insertTransaction(con, id, type, amount, balance);
				con.commit();
				return balance;
			} catch (SQLException | RuntimeException e) {
				// Undo both changes on error.
				con.rollback();
				throw e;
			}
		}
	}
}
