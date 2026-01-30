package com.revpay.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

import com.revpay.config.DBConnection;
import com.revpay.dao.TransactionDAO;
import com.revpay.model.User;
import org.apache.log4j.Logger;

public class UserService {
	private static final Logger logger = Logger.getLogger(AuthService.class);

	// 🔹 MENU ROUTER
	public static void userMenu(Scanner sc, User user) {

		if (user.getUserType().equalsIgnoreCase("BUSINESS")) {
			businessMenu(sc, user);
		} else {
			personalMenu(sc, user);
		}
	}

	// 🔹 PERSONAL USER MENU
	private static void personalMenu(Scanner sc, User user) {

		while (true) {
			System.out.println("\n--- PERSONAL USER MENU ---");
			System.out.println("1. Add Money");
			System.out.println("2. Send Money");
			System.out.println("3. View Balance");
			System.out.println("4. Request Money");
			System.out.println("5. View Money Requests");
			System.out.println("6. View Transaction History");

			System.out.println("7. Filter Transactions"); // 🔵 NEW
			System.out.println("8. View Notifications");
			// System.out.println("9. Create Invoice");
			System.out.println("9. View Invoices");
			System.out.println("10. Pay Invoice");
			// System.out.println("12. Apply Loan");
			// System.out.println("13. View Loans");
			System.out.println("11. Logout");

			int choice;
			try {
				choice = Integer.parseInt(sc.nextLine());
			} catch (NumberFormatException e) {
				logger.warn("Invalid menu input by userId=" + user.getUserId());
				System.out.println("Invalid input. Enter numbers only.");
				continue;
			}

			switch (choice) {

			case 1:
				WalletService.addMoney(user.getUserId(), sc);
				break;

			case 2:
				WalletService.sendMoney(user.getUserId(), sc);
				break;

			case 3:
				WalletService.viewBalance(user.getUserId());
				break;

			case 4:
				MoneyRequestService.requestMoney(user.getUserId(), sc);
				break;

			case 5:
				MoneyRequestService.manageRequests(user.getUserId(), sc);
				break;

			case 6:
				TransactionService.showTransactionHistory(user.getUserId());
				break;

			case 7: // 🔵 NEW
				TransactionService.filterTransactions(user.getUserId(), sc);
				break;

			case 8:
				NotificationService.showNotifications(user.getUserId());
				break;

			// case 9:
			// InvoiceService.createInvoice(user.getUserId(), sc);
			// break;

			case 9:
				InvoiceService.viewInvoices(user.getUserId());
				break;

			case 10:
				InvoiceService.payInvoice(user.getUserId(), sc);
				break;

			// case 12:
			// LoanService.applyLoan(user.getUserId(), sc);
			// break;
			//
			// case 13:
			// LoanService.viewLoans(user.getUserId());
			// break;

			case 11:
				return;

			default:
				System.out.println("Invalid choice");
			}
		}
	}

	public static void filterTransactions(int userId, Scanner sc) {

		while (true) {
			System.out.println("\n--- FILTER TRANSACTIONS ---");
			System.out.println("1. Filter by Type");
			System.out.println("2. Filter by Amount Range");
			System.out.println("3. Back");
			int choice;
			try {
				choice = Integer.parseInt(sc.nextLine());
			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Enter numbers only.");
				continue;
			}

			switch (choice) {

			case 1:
				System.out.print("Enter Type (ADD_MONEY / SEND_MONEY): ");
				String type = sc.nextLine().toUpperCase();
				TransactionDAO.filterByType(userId, type);
				break;

			case 2:
				System.out.print("Enter Min Amount: ");
				double min = sc.nextDouble();
				System.out.print("Enter Max Amount: ");
				double max = sc.nextDouble();
				sc.nextLine();
				TransactionDAO.filterByAmount(userId, min, max);
				break;

			case 3:
				return;

			default:
				System.out.println("Invalid choice");
			}
		}
	}

	// 🔹 BUSINESS USER MENU 
	private static void businessMenu(Scanner sc, User user) {

		while (true) {
			System.out.println("\n--- BUSINESS USER MENU ---");
			System.out.println("1. Add Money");
			System.out.println("2. Send Money");
			System.out.println("3. View Balance");
			System.out.println("4. Request Money");
			System.out.println("5. View Money Requests");
			System.out.println("6. View Transaction History");
			System.out.println("7. View Notifications");
			System.out.println("8. Create Invoice");
			System.out.println("9. View Invoices");
			System.out.println("10. Pay Invoice");
			System.out.println("11. Apply Loan");
			System.out.println("12. View Loans");
			System.out.println("13. Pay Loan");
			System.out.println("14. Logout");

			int choice;
			try {
				choice = Integer.parseInt(sc.nextLine());
			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Enter numbers only.");
				continue;
			}

			switch (choice) {

			case 1:
				WalletService.addMoney(user.getUserId(), sc);
				break;

			case 2:
				WalletService.sendMoney(user.getUserId(), sc);
				break;

			case 3:
				WalletService.viewBalance(user.getUserId());
				break;

			case 4:
				MoneyRequestService.requestMoney(user.getUserId(), sc);
				break;

			case 5:
				MoneyRequestService.manageRequests(user.getUserId(), sc);
				break;

			case 6:
				TransactionService.showTransactionHistory(user.getUserId());
				break;

			case 7:
				NotificationService.showNotifications(user.getUserId());
				break;

			case 8:
				InvoiceService.createInvoice(user.getUserId(), sc);
				break;

			case 9:
				InvoiceService.viewInvoices(user.getUserId());
				break;

			case 10:
				InvoiceService.payInvoice(user.getUserId(), sc);
				break;

			case 11:
				LoanService.applyLoan(user.getUserId(), sc);
				break;

			case 12:
				LoanService.viewLoans(user.getUserId());
				break;

			case 13:
				LoanService.payLoan(user.getUserId(), sc);
				break;

			case 14:
				return;

			default:
				System.out.println("Invalid choice");
			}
		}
	}

	public static void filterByAmount(int userId, double min, double max) {

		Connection con = null;

		try {
			con = DBConnection.getConnection();

			String sql = "SELECT * FROM revpay_transactions "
					+ "WHERE (from_user_id = ? OR to_user_id = ?) "
					+ "AND amount BETWEEN ? AND ?";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
			ps.setInt(2, userId);
			ps.setDouble(3, min);
			ps.setDouble(4, max);

			ResultSet rs = ps.executeQuery();

			boolean found = false;

			while (rs.next()) {
				found = true;
				System.out.println(rs.getInt("txn_id") + " | "
						+ rs.getString("txn_type") + " | "
						+ rs.getDouble("amount") + " | "
						+ rs.getDate("txn_date"));
			}

			if (!found) {
				System.out.println("No transactions in this amount range");
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}
	}

}
