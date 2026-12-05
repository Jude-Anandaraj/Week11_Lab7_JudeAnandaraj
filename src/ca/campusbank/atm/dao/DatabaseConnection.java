/* Jude Anandaraj
2026/12/01
DatabaseConnection class */

package ca.campusbank.atm.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
	// Replace YOUR_PASSWORD with your password.
	private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
	private static final String DB_URL = "jdbc:mysql://localhost:3306/campus_atm_db";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "Judegerry@1705";

	// Open a database connection.
	public static Connection getDBConnection() throws SQLException {
		try {
			// Load the MySQL driver.
			Class.forName(DB_DRIVER);
		} catch (ClassNotFoundException e) {
			throw new SQLException("MySQL driver not found.", e);
		}
		return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
	}
}
