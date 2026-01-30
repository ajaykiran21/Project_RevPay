	package com.revpay.service;

import java.util.Scanner;
import com.revpay.dao.TransactionDAO;

import com.revpay.dao.TransactionDAO;


/**
 * TransactionService
 * ------------------
 * This service class handles transaction history operations.
 *
 * Responsibilities:
 * - Display transaction history for a user
 * - Filter transactions by type
 * - Filter transactions by amount range
 *
 * This class DOES NOT modify wallet balances.
 * It only READS data using TransactionDAO.
 */

public class TransactionService {

	private static TransactionDAO transactionDAO = new TransactionDAO();

	
	/**
	 * Displays complete transaction history of a user.
	 *
	 * INPUT:
	 * - int userId : ID of the logged-in user.
	 *
	 * PROCESS:
	 * - Fetches all transactions where user is sender or receiver.
	 * - Orders transactions by date (latest first).
	 *
	 * OUTPUT:
	 * - Prints transaction details to console:
	 *   - Transaction ID
	 *   - From user
	 *   - To user
	 *   - Amount
	 *   - Transaction type
	 *   - Date
	 */
	
	public static void showTransactionHistory(int userId) {
		transactionDAO.viewTransactionHistory(userId);

	}

	
	/**
	 * Provides filtering options for user transaction history.
	 *
	 * INPUT:
	 * - int userId : Logged-in user ID.
	 * - Scanner sc : Reads filter choice from user.
	 *
	 * PROCESS:
	 * - Displays filter menu.
	 * - Based on user choice, calls specific filter method.
	 *
	 * OUTPUT:
	 * - Displays filtered transaction records.
	 */

	public static void filterTransactions(int userId, Scanner sc) {

		int choice;

		while (true) {
			System.out.println("\n--- FILTER TRANSACTIONS ---");
			System.out.println("1. Filter by ADD_MONEY");
			System.out.println("2. Filter by SEND_MONEY");
			System.out.println("3. Filter by Amount");
			System.out.println("4. Back");
			System.out.print("Choose option: ");

			String input = sc.nextLine();

			try {
				choice = Integer.parseInt(input);

				if (choice >= 1 && choice <= 4) {
					break;
				} else {
					System.out.println("❌ Invalid choice. Enter 1 to 4 only.");
				}

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid input. Enter numbers only.");
			}
		}

		switch (choice) {

		case 1:
			TransactionDAO.filterByType(userId, "ADD_MONEY");
			break;

		case 2:
			TransactionDAO.filterByType(userId, "SEND_MONEY");
			break;

		case 3:

			double min,
			max;

			// 🔹 MIN AMOUNT
			while (true) {
				System.out.print("Enter Min Amount: ");
				String input = sc.nextLine();

				try {
					min = Double.parseDouble(input);

					if (min < 0) {
						System.out.println("❌ Min amount cannot be negative");
					} else {
						break;
					}

				} catch (NumberFormatException e) {
					System.out.println("❌ Invalid input. Enter numbers only");
				}
			}

			// 🔹 MAX AMOUNT
			while (true) {
				System.out.print("Enter Max Amount: ");
				String input = sc.nextLine();

				try {
					max = Double.parseDouble(input);

					if (max < 0) {
						System.out.println("❌ Max amount cannot be negative");
					} else if (max <= min) {
						System.out
								.println("❌ Max amount must be greater than Min amount");
					} else {
						break;
					}

				} catch (NumberFormatException e) {
					System.out.println("❌ Invalid input. Enter numbers only");
				}
			}

			TransactionDAO.filterByAmount(userId, min, max);
			break;

		case 4:
			return;

		default:
			System.out.println("Invalid choice");
		}
	}
}
