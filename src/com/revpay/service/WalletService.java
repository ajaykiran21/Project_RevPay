package com.revpay.service;

import java.util.Scanner;

import com.revpay.dao.*;
import com.revpay.service.NotificationService;
import org.apache.log4j.Logger;



/**
 * WalletService
 * -------------
 * This service class handles all wallet-related operations
 * for both PERSONAL and BUSINESS users.
 *
 * Responsibilities:
 * - Add money to wallet
 * - Send money between users
 * - Check and display wallet balance
 * - Trigger transaction records
 * - Trigger notifications
 *
 * This class DOES NOT talk directly to the database.
 * It uses DAO classes to perform database operations.
 */

public class WalletService {

	private static WalletDAO walletDAO = new WalletDAO();
	private static TransactionDAO txnDAO = new TransactionDAO();
	private static UserDAO userDAO = new UserDAO();
	private static final Logger logger = Logger.getLogger(WalletService.class);

	
	
	/**
	 * Adds money to the logged-in user's wallet.
	 *
	 * INPUT:
	 * - int userId     : ID of the logged-in user.
	 * - Scanner sc     : Used to read amount from console.
	 *
	 * PROCESS:
	 * - Reads amount from user.
	 * - Fetches current wallet balance.
	 * - Adds amount to existing balance.
	 * - Updates wallet table.
	 * - Saves transaction record as ADD_MONEY.
	 * - Sends notification to user.
	 *
	 * OUTPUT:
	 * - Wallet balance is increased.
	 * - Transaction record is created.
	 * - Notification is generated.
	 *
	 * VALIDATIONS:
	 * - Amount must be numeric.
	 * - Amount must be greater than zero.
	 */

	public static void addMoney(int userId, Scanner sc) {

		double amt;

		while (true) {
			System.out.print("Enter amount to add: ");
			String input = sc.nextLine();

			try {
				amt = Double.parseDouble(input);

				if (amt <= 0) {
					logger.warn("Invalid amount entered by user: " + amt);
					System.out.println("❌ Amount must be greater than zero");
				} else {
					break;
				}
				logger.info("Add money initiated. UserId=" + userId
						+ ", Amount=" + amt);

			} catch (NumberFormatException e) {
				logger.warn("Invalid amount input (non-numeric) by userId="
						+ userId);
				System.out.println("❌ Invalid amount. Enter numbers only");
			}
		}

		double balance = walletDAO.getBalance(userId);
		balance += amt;

		walletDAO.updateBalance(userId, balance);
		txnDAO.saveTransaction(userId, userId, amt, "ADD_MONEY");

		// NOTIFICATION 
		NotificationService.notifyUser(userId, "Money added to your wallet: "
				+ amt);

		System.out.println("✅ Money added successfully");

	}

	
	
	/**
	 * Transfers money from the logged-in user to another user.
	 *
	 * INPUT:
	 * - int senderId : ID of the sender (logged-in user).
	 * - Scanner sc   : Used to read receiver ID and amount.
	 *
	 * PROCESS:
	 * - Reads receiver user ID.
	 * - Checks if receiver exists.
	 * - Reads transfer amount.
	 * - Validates sufficient balance.
	 * - Deducts amount from sender wallet.
	 * - Adds amount to receiver wallet.
	 * - Saves SEND_MONEY transaction.
	 * - Sends notifications to both users.
	 * - Sends low-balance alert if applicable.
	 *
	 * OUTPUT:
	 * - Money is transferred successfully.
	 * - Wallet balances are updated.
	 * - Transaction history is saved.
	 * - Notifications are generated.
	 *
	 * VALIDATIONS:
	 * - Receiver must exist.
	 * - Sender cannot send money to self.
	 * - Amount must be positive.
	 * - Sender must have sufficient balance.
	 */

	public static void sendMoney(int senderId, Scanner sc) {

		int receiverId;
		double amt;

		//  Receiver ID input
		while (true) {
			System.out.print("Receiver User ID: ");
			String input = sc.nextLine();

			try {
				receiverId = Integer.parseInt(input);

				if (receiverId <= 0) {
					System.out.println("❌ Invalid user ID");
				} else {
					break;
				}

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid input. Enter numbers only");
			}
		}
		
		   if (!userDAO.isUserExists(receiverId)) {
		        System.out.println("❌ Receiver user does not exist");
		        return;
		    }
		   if (receiverId == senderId) {
			    System.out.println("❌ You cannot send money to yourself");
			    return;
			}

		// 🔹 Amount input
		while (true) {
			System.out.print("Amount: ");
			String input = sc.nextLine();

			try {
				amt = Double.parseDouble(input);

				if (amt <= 0) {
					System.out.println("❌ Amount must be greater than zero");
				} else {
					break;
				}

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid amount. Enter numbers only");
			}
		}

		double senderBal = walletDAO.getBalance(senderId);

		if (senderBal < amt) {
			System.out.println("❌ Insufficient balance");
			return;
		}

		double receiverBal = walletDAO.getBalance(receiverId);

		walletDAO.updateBalance(senderId, senderBal - amt);
		walletDAO.updateBalance(receiverId, receiverBal + amt);

		txnDAO.saveTransaction(senderId, receiverId, amt, "SEND_MONEY");

		// Notifications
		NotificationService.notifyUser(senderId, "You sent " + amt
				+ " to User ID " + receiverId);

		NotificationService.notifyUser(receiverId, "You received " + amt
				+ " from User ID " + senderId);

		//  Low balance alert
		if (walletDAO.getBalance(senderId) < 500) {
			NotificationService.notifyUser(senderId,
					"Low balance alert. Please add money.");
		}

		System.out.println("✅ Money sent successfully");
	}

	
	/**
	 * Displays the current wallet balance of the logged-in user.
	 *
	 * INPUT:
	 * - int userId : ID of the logged-in user.
	 *
	 * PROCESS:
	 * - Fetches wallet balance from database.
	 *
	 * OUTPUT:
	 * - Prints wallet balance to console.
	 */

	public static void viewBalance(int userId) {
		System.out.println("Wallet Balance: " + walletDAO.getBalance(userId));
	}
}
