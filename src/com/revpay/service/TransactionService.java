	package com.revpay.service;

import java.util.Scanner;
import com.revpay.dao.TransactionDAO;

import com.revpay.dao.TransactionDAO;

public class TransactionService {

	private static TransactionDAO transactionDAO = new TransactionDAO();

	public static void showTransactionHistory(int userId) {
		transactionDAO.viewTransactionHistory(userId);

	}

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
