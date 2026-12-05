/* Jude Anandaraj
2026/12/01
BankTransaction class */

package ca.campusbank.atm.model;

import java.math.BigDecimal;

// Stores one history row.
public class BankTransaction {
	private final long id;
	private final String time;
	private final String type;
	private final BigDecimal amount;
	private final BigDecimal balance;

	public BankTransaction(long id, String time, String type, BigDecimal amount, BigDecimal balance) {
		this.id = id;
		this.time = time;
		this.type = type;
		this.amount = amount;
		this.balance = balance;
	}

	public long getId() {
		return id;
	}

	public String getTime() {
		return time;
	}

	public String getType() {
		return type;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public BigDecimal getBalance() {
		return balance;
	}
}
