/* Jude Anandaraj
2026/12/01
AccountDao class */

package ca.campusbank.atm.dao;

import java.sql.*;
import java.math.BigDecimal;
import ca.campusbank.atm.model.Account;

public class AccountDao {
	// Check account number and PIN hash.
	public Account login(String number, String pinHash) throws SQLException {
		String sql = "SELECT account_id, account_number, customer_name, balance FROM accounts "
				+ "WHERE account_number = ? AND pin_hash = ?";
		try (Connection con = DatabaseConnection.getDBConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, number);
			ps.setString(2, pinHash);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new Account(rs.getInt("account_id"), rs.getString("account_number"),
							rs.getString("customer_name"), rs.getBigDecimal("balance"));
				}
			}
		}
		return null;
	}

	public BigDecimal getBalance(int id) throws SQLException {
		String sql = "SELECT balance FROM accounts WHERE account_id = ?";
		try (Connection con = DatabaseConnection.getDBConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next())
					return rs.getBigDecimal("balance");
			}
		}
		throw new SQLException("Account not found");
	}

	// Lock the account row.
	public BigDecimal lockBalance(Connection con, int id) throws SQLException {
		String sql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getBigDecimal("balance");
				}
			}
		}
		throw new SQLException("Account not found.");
	}

	// Save the new balance.
	public void updateBalance(Connection con, int id, BigDecimal balance) throws SQLException {
		String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setBigDecimal(1, balance);
			ps.setInt(2, id);
			ps.executeUpdate();
		}
	}
}
