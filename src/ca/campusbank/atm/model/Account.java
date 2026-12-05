/* Jude Anandaraj
2026/12/01
Account class */

package ca.campusbank.atm.model;

import java.math.BigDecimal;

// Stores the account details.
public class Account {
	private int id;
	private String number;
	private String name;
	private BigDecimal balance;

	public Account(int id, String number, String name, BigDecimal balance) {
		this.id = id;
		this.number = number;
		this.name = name;
		this.balance = balance;
	}

	public int getId() {
		return id;
	}

	public String getNumber() {
		return number;
	}

	public String getName() {
		return name;
	}

	public BigDecimal getBalance() {
		return balance;
	}
}
