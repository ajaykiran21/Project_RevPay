package com.revpay.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

import com.revpay.config.DBConnection;
import com.revpay.dao.TransactionDAO;
import com.revpay.model.User;
import org.apache.log4j.Logger;


/**
 * UserService
 * -----------
 * This service class controls the user experience after login.
 *
 * Based on the logged-in user's type (PERSONAL or BUSINESS),
 * it displays the appropriate menu and routes user actions
 * to the corresponding service classes.
 *
 * Responsibilities:
 * - Decide which menu to show (personal/business)
 * - Read user choices from console
 * - Call Wallet, Invoice, Loan, Transaction, Notification services
 */

public class UserService {
	private static final Logger logger = Logger.getLogger(AuthService.class);

	
	/**
	 * Routes the logged-in user to the correct menu based on user type.
	 *
	 * INPUT:
	 * - Scanner sc : Used to read user choices from console.
	 * - User user  : Logged-in user object containing user details.
	 *
	 * PROCESS:
	 * - Checks the user type (PERSONAL or BUSINESS).
	 * - Calls either personalMenu() or businessMenu().
	 *
	 * OUTPUT:
	 * - Displays the correct menu for the user.
	 *
	 * FLOW:
	 * AuthService.login() → UserService.userMenu()
	 */

	//  MENU ROUTER
	public static void userMenu(Scanner sc, User user) {

		if (user.getUserType().equalsIgnoreCase("BUSINESS")) {
			businessMenu(sc, user);
		} else {
			personalMenu(sc, user);
		}
	}

	/**
	 * Displays and handles menu options for PERSONAL users.
	 *
	 * INPUT:
	 * - Scanner sc : Reads menu choices and required inputs.
	 * - User user  : Logged-in personal user.
	 *
	 * PROCESS:
	 * - Shows personal user menu options.
	 * - Reads user choice.
	 * - Routes actions to appropriate services such as:
	 *   - WalletService (add/send money, view balance)
	 *   - MoneyRequestService (request/manage money)
	 *   - TransactionService (view/filter transactions)
	 *   - NotificationService (view notifications)
	 *   - InvoiceService (view/pay invoices)
	 *
	 * OUTPUT:
	 * - Executes selected operation.
	 * - Continues menu until user chooses Logout.
	 *
	 * TERMINATION:
	 * - Returns control to AuthService when user logs out.
	 */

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

			System.out.println("7. Filter Transactions"); 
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

			case 7: 
				TransactionService.filterTransactions(user.getUserId(), sc);
				break;

			case 8:
				NotificationService.showNotifications(user.getUserId());
				break;

			case 9:
				InvoiceService.viewInvoices(user.getUserId());
				break;

			case 10:
				InvoiceService.payInvoice(user.getUserId(), sc);
				break;

			case 11:
				return;

			default:
				System.out.println("Invalid choice");
			}
		}
	}

	
	/**
	 * Displays only SEND_MONEY transactions for the user.
	 *
	 * INPUT:
	 * - int userId : Logged-in user ID.
	 *
	 * PROCESS:
	 * - Fetches transactions of type 'SEND_MONEY'.
	 *
	 * OUTPUT:
	 * - Prints SEND_MONEY transactions.
	 */
	
	/**
	 * Displays only SEND_MONEY transactions for the user.
	 *
	 * INPUT:
	 * - int userId : Logged-in user ID.
	 *
	 * PROCESS:
	 * - Fetches transactions of type 'SEND_MONEY'.
	 *
	 * OUTPUT:
	 * - Prints SEND_MONEY transactions.
	 */

	
	/**
	 * Displays only ADD_MONEY transactions for the user.
	 *
	 * INPUT:
	 * - int userId : Logged-in user ID.
	 *
	 * PROCESS:
	 * - Fetches transactions of type 'ADD_MONEY'.
	 *
	 * OUTPUT:
	 * - Prints ADD_MONEY transactions.
	 */


	
	//Display filter transaction Features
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

	
	/**
	 * Displays and handles menu options for BUSINESS users.
	 *
	 * INPUT:
	 * - Scanner sc : Reads menu choices and required inputs.
	 * - User user  : Logged-in business user.
	 *
	 * PROCESS:
	 * - Shows business user menu options.
	 * - Reads user choice.
	 * - Routes actions to appropriate services such as:
	 *   - WalletService (money operations)
	 *   - InvoiceService (create/view/pay invoices)
	 *   - LoanService (apply/view/pay loans)
	 *   - TransactionService (transaction history & filters)
	 *   - NotificationService (view notifications)
	 *
	 * OUTPUT:
	 * - Executes selected business operation.
	 * - Continues menu until user chooses Logout.
	 *
	 * DIFFERENCE FROM PERSONAL MENU:
	 * - Includes business-only features like invoices and loans.
	 */

	//  BUSINESS USER MENU 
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
			System.out.println("8. Filter Transactions"); 
			System.out.println("9. Create Invoice");
			System.out.println("10. View Invoices");
			System.out.println("11. Pay Invoice");
			System.out.println("12. Apply Loan");
			System.out.println("13. View Loans");
			System.out.println("14. Pay Loan");
			System.out.println("15. Logout");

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
				TransactionService.filterTransactions(user.getUserId(), sc);
				break;

			case 9:
				InvoiceService.createInvoice(user.getUserId(), sc);
				break;

			case 10:
				InvoiceService.viewInvoices(user.getUserId());
				break;

			case 11:
				InvoiceService.payInvoice(user.getUserId(), sc);
				break;

			case 12:
				LoanService.applyLoan(user.getUserId(), sc);
				break;

			case 13:
				LoanService.viewLoans(user.getUserId());
				break;

			case 14:
				LoanService.payLoan(user.getUserId(), sc);
				break;

			case 15:
				return;

			default:
				System.out.println("Invalid choice");
			}
		}
	}


}
