/* Jude Anandaraj
2026/12/01
Main class */

package application;

import ca.campusbank.atm.model.*;
import ca.campusbank.atm.service.AtmService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.util.ArrayList;

public class Main extends Application {
	private Stage stage;
	private AtmService atmService = new AtmService();
	private Account account;
	private Label status = new Label();
	private Label balanceLabel = new Label();
	private TextField amountField = new TextField();
	private VBox controls;
	private TableView<BankTransaction> table = new TableView<>();

	@Override
	public void start(Stage stage) {
		this.stage = stage;
		stage.setTitle("Campus Bank - ATM Simulator");
		showLogin();
		stage.show();
	}

	// Create the login screen.
	private void showLogin() {
		account = null;
		status = new Label("Enter your sample account details.");
		TextField number = new TextField();
		number.setPromptText("Account number");
		PasswordField pin = new PasswordField();
		pin.setPromptText("PIN");
		Button login = new Button("Login");
		login.setDefaultButton(true); // Enter key logs in
		Label heading = new Label("Campus Bank");
		heading.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
		VBox form = new VBox(12, new Label("Account number"), number, new Label("PIN"), pin, login);
		form.setMaxWidth(300);
		VBox root = new VBox(18, heading, form, status);
		root.setPadding(new Insets(30));
		root.setAlignment(Pos.CENTER);
		login.setOnAction(_ -> {
			String n = number.getText().trim();
			String p = pin.getText().trim();
			if (n.isEmpty() || p.isEmpty()) {
				status.setText("Failed: Enter account number and PIN.");
				return;
			}
			form.setDisable(true);
			status.setText("Processing login...");
			// Run in a background thread.
			Thread worker = new Thread(new Runnable() {
				@Override
				public void run() {
					try {
						Account result = atmService.login(n, p);
						// Update the screen.
						Platform.runLater(() -> {
							form.setDisable(false);
							pin.clear();
							if (result == null)
								status.setText("Failed: Invalid account or PIN.");
							else {
								account = result;
								showDashboard();
							}
						});
					} catch (Exception ex) {
						System.out.println("Error: " + ex.getMessage());
						Platform.runLater(() -> {
							form.setDisable(false);
							status.setText("Failed: Cannot access database.");
						});
					}
				}
			});
			worker.start();
		});
		setScreen(root, 460, 350);
	}

	// Create the ATM dashboard.
	private void showDashboard() {
		Label heading = new Label("Campus Bank - ATM Dashboard");
		heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
		String number = account.getNumber();
		String masked = "****" + number.substring(Math.max(0, number.length() - 4));
		Label customer = new Label("Welcome, " + account.getName() + " | Account: " + masked);
		balanceLabel = new Label("Balance: $" + account.getBalance().toPlainString());
		balanceLabel.setStyle("-fx-font-size: 22px; -fx-text-fill: #17633b;");
		amountField = new TextField();
		amountField.setPromptText("Amount (e.g. 50.00)");
		Button deposit = new Button("Deposit");
		Button withdraw = new Button("Withdraw");
		Button refresh = new Button("Refresh Balance");
		Button history = new Button("Transaction History");
		Button logout = new Button("Logout");
		HBox buttons = new HBox(10, deposit, withdraw, refresh, history, logout);
		controls = new VBox(10, new Label("Enter amount"), amountField, buttons);
		status = new Label("Successful: Logged in.");
		status.setWrapText(true);
		table = new TableView<>();
		TableColumn<BankTransaction, Long> id = new TableColumn<>("ID");
		id.setCellValueFactory(new PropertyValueFactory<>("id"));
		TableColumn<BankTransaction, String> time = new TableColumn<>("Date / Time");
		time.setCellValueFactory(new PropertyValueFactory<>("time"));
		TableColumn<BankTransaction, String> type = new TableColumn<>("Type");
		type.setCellValueFactory(new PropertyValueFactory<>("type"));
		TableColumn<BankTransaction, BigDecimal> amount = new TableColumn<>("Amount ($)");
		amount.setCellValueFactory(new PropertyValueFactory<>("amount"));
		TableColumn<BankTransaction, BigDecimal> balance = new TableColumn<>("Balance ($)");
		balance.setCellValueFactory(new PropertyValueFactory<>("balance"));
		id.setPrefWidth(65);
		time.setPrefWidth(200);
		type.setPrefWidth(130);
		amount.setPrefWidth(110);
		balance.setPrefWidth(125);
		table.getColumns().add(id);
		table.getColumns().add(time);
		table.getColumns().add(type);
		table.getColumns().add(amount);
		table.getColumns().add(balance);
		table.setPlaceholder(new Label("Click Transaction History to load records."));
		deposit.setOnAction(_ -> processMoney("DEPOSIT"));
		withdraw.setOnAction(_ -> processMoney("WITHDRAWAL"));
		refresh.setOnAction(_ -> refreshBalance());
		history.setOnAction(_ -> loadHistory("Successful: Transaction history loaded."));
		logout.setOnAction(_ -> showLogin());
		VBox root = new VBox(14, heading, customer, balanceLabel, controls, status, new Label("Transaction History"),
				table);
		root.setPadding(new Insets(24));
		VBox.setVgrow(table, Priority.ALWAYS);
		setScreen(root, 760, 560);
	}

	// Apply the CSS style.
	private void setScreen(VBox root, int width, int height) {
		Scene scene = new Scene(root, width, height);
		scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
		stage.setScene(scene);
	}

	private void processing() {
		controls.setDisable(true);
		status.setText("Processing...");
	}

	private void finish(String message) {
		controls.setDisable(false);
		status.setText(message);
	}

	// Check the amount. Returns an error message, or null if valid.
	private static String checkAmount(String text) {
		if (text.isEmpty()) {
			return "Failed: Please enter an amount.";
		}
		if (text.matches("-[0-9]+(\\.[0-9]+)?")) {
			return "Failed: Amount cannot be negative.";
		}
		if (!text.matches("[0-9]+(\\.[0-9]+)?")) {
			return "Failed: Amount must be a number, e.g. 50 or 50.25.";
		}
		if (text.matches("[0-9]+\\.[0-9]{3,}")) {
			return "Failed: Amount can have only two decimal places.";
		}
		if (new BigDecimal(text).compareTo(BigDecimal.ZERO) == 0) {
			return "Failed: Amount must be greater than zero.";
		}
		return null;
	}

	private void processMoney(String type) {
		String text = amountField.getText().trim();
		String error = checkAmount(text);
		if (error != null) {
			status.setText(error);
			return;
		}
		BigDecimal amount = new BigDecimal(text);
		int id = account.getId();
		String action = type.equals("DEPOSIT") ? "Deposit" : "Withdrawal";
		processing();
		// Run in a background thread.
		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					BigDecimal result = atmService.transaction(id, type, amount);
					Platform.runLater(() -> {
						balanceLabel.setText("Balance: $" + result.toPlainString());
						amountField.clear();
						// Reload the history table.
						loadHistory("Successful: " + action + " of $" + amount.toPlainString() + " completed.");
					});
				} catch (IllegalArgumentException e) {
					Platform.runLater(() -> finish("Failed: " + e.getMessage()));
				} catch (Exception e) {
					System.out.println("Error: " + e.getMessage());
					Platform.runLater(
							() -> finish("Failed: Database error. Refresh balance and history before retrying."));
				}
			}
		});
		worker.start();
	}

	private void refreshBalance() {
		int id = account.getId();
		processing();
		// Run in a background thread.
		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					BigDecimal result = atmService.getBalance(id);
					Platform.runLater(() -> {
						balanceLabel.setText("Balance: $" + result.toPlainString());
						finish("Successful: Balance refreshed.");
					});
				} catch (Exception e) {
					System.out.println("Error: " + e.getMessage());
					Platform.runLater(() -> finish("Failed: Cannot retrieve balance."));
				}
			}
		});
		worker.start();
	}

	// Load the history table.
	private void loadHistory(String message) {
		int id = account.getId();
		processing();
		// Run in a background thread.
		Thread worker = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					ArrayList<BankTransaction> list = atmService.getHistory(id);
					Platform.runLater(() -> {
						table.getItems().setAll(list);
						finish(message);
					});
				} catch (Exception e) {
					System.out.println("Error: " + e.getMessage());
					Platform.runLater(() -> finish("Failed: Cannot retrieve history."));
				}
			}
		});
		worker.start();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
