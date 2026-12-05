/* Jude Anandaraj
2026/12/01
ConcurrencyTest class */

package application;

import ca.campusbank.atm.model.*;
import ca.campusbank.atm.service.AtmService;
import java.math.BigDecimal;
import java.sql.SQLException;

public class ConcurrencyTest {
	public static void main(String[] args) throws SQLException, InterruptedException {
		AtmService atmService = new AtmService();
		Account account = atmService.login("10000002", "5678");
		if (account == null) {
			System.out.println("Test account not found.");
			return;
		}
		int id = account.getId();
		BigDecimal start = atmService.getBalance(id);
		System.out.println("Starting balance: $" + start);
		if (start.compareTo(new BigDecimal("100.00")) != 0) {
			System.out.println("Reset the dedicated test account using reset_concurrency.sql first.");
			return;
		}
		Runnable task = new Runnable() {
			@Override
			public void run() {
				String name = Thread.currentThread().getName();
				System.out.println(name + " attempts $80.00 withdrawal");
				try {
					BigDecimal result = atmService.transaction(id, "WITHDRAWAL", new BigDecimal("80.00"));
					System.out.println(name + " successful. Balance: $" + result);
				} catch (IllegalArgumentException e) {
					System.out.println(name + " rejected: " + e.getMessage());
				} catch (SQLException e) {
					System.out.println(name + " database error: " + e.getMessage());
				}
			}
		};
		Thread first = new Thread(task, "ATM 1");
		Thread second = new Thread(task, "ATM 2");
		// Start both ATM threads.
		first.start();
		second.start();
		first.join();
		second.join();
		BigDecimal end = atmService.getBalance(id);
		System.out.println("Final balance: $" + end);
		System.out.println("Expected: $20.00. Verify one successful withdrawal and one rejection above.");
	}
}
