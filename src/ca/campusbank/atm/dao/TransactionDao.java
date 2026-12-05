/* Jude Anandaraj
2026/12/01
TransactionDao class */

package ca.campusbank.atm.dao;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import ca.campusbank.atm.model.BankTransaction;

public class TransactionDao {
	// Save the transaction.
	public void insertTransaction(Connection con, int id, String type, BigDecimal amount, BigDecimal balance)
			throws SQLException {
		String sql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) VALUES (?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			ps.setString(2, type);
			ps.setBigDecimal(3, amount);
			ps.setBigDecimal(4, balance);
			ps.executeUpdate();
		}
	}

	// Read history, newest first.
	public ArrayList<BankTransaction> getHistory(int id) throws SQLException {
		ArrayList<BankTransaction> list = new ArrayList<>();
		String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_time DESC, transaction_id DESC";
		try (Connection con = DatabaseConnection.getDBConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(new BankTransaction(rs.getLong("transaction_id"), rs.getString("transaction_time"),
							rs.getString("transaction_type"), rs.getBigDecimal("amount"),
							rs.getBigDecimal("balance_after")));
				}
			}
		}
		return list;
	}
}
