package com.revpay.service;

import java.sql.ResultSet;
import java.util.List;
import com.revpay.model.MoneyRequest;

import java.util.Scanner;
import com.revpay.dao.MoneyRequestDAO;
import com.revpay.dao.UserDAO;
import com.revpay.dao.WalletDAO;
import com.revpay.dao.TransactionDAO;
import com.revpay.service.NotificationService;
import java.util.List;
import java.util.ArrayList;


/**
 * MoneyRequestService
 * -------------------
 * Handles money request functionality.
 *
 * Features:
 * - Request money from another user
 * - View incoming requests
 * - Accept or decline requests
 *
 * Money is transferred ONLY after acceptance.
 */

public class MoneyRequestService {

	private static MoneyRequestDAO reqDAO = new MoneyRequestDAO();
	private static WalletDAO walletDAO = new WalletDAO();
	private static TransactionDAO txnDAO = new TransactionDAO();

	
	/**
	 * Creates a money request from sender to receiver.
	 *
	 * INPUT:
	 * - int senderId : Logged-in user's ID (who requests money).
	 * - Scanner sc   : Reads receiver ID and amount.
	 *
	 * PROCESS:
	 * - Validates receiver ID.
	 * - Prevents self-request.
	 * - Validates amount.
	 * - Stores request in database.
	 * - Sends notification to receiver.
	 *
	 * OUTPUT:
	 * - Prints success or error message.
	 */

	// Request money
	public static void requestMoney(int requesterId, Scanner sc) {

		int receiverId;
		double amount;

		// Receiver ID input
		while (true) {
			System.out.print("Enter Receiver User ID: ");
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

		// Amount input
		while (true) {
			System.out.print("Enter Amount: ");
			String input = sc.nextLine();

			try {
				amount = Double.parseDouble(input);
				if (amount <= 0) {
					System.out.println("❌ Amount must be greater than zero");
				} else {
					break;
				}
			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid amount. Enter numbers only");
			}
		}

		UserDAO userDAO = new UserDAO();

		// 🔴 EXISTENCE CHECK (IMPORTANT)
		if (!userDAO.isUserExists(receiverId)) {
			System.out.println("❌ Receiver user does not exist");
			return;
		}

		if (receiverId == requesterId) {
			System.out.println("❌ You cannot request money from yourself");
			return;
		}

		reqDAO.createRequest(requesterId, receiverId, amount);

		NotificationService.notifyUser(receiverId,
				"Money request received from User ID " + requesterId);

		System.out.println("✅ Money request sent successfully");
	}

	
	/**
	 * Displays incoming money requests and allows action.
	 *
	 * INPUT:
	 * - int userId : Logged-in user's ID.
	 * - Scanner sc : Reads accept/decline choice.
	 *
	 * PROCESS:
	 * - Fetches pending requests.
	 * - Displays each request.
	 * - Accept → transfers money.
	 * - Decline → deletes request.
	 *
	 * OUTPUT:
	 * - Prints action result.
	 */

	// View & manage incoming requests
	public static void manageRequests(int userId, Scanner sc) {

		List<MoneyRequest> requests = reqDAO.getIncomingRequests(userId);

		if (requests.isEmpty()) {
			System.out.println("No pending requests");
			return;
		}

		for (MoneyRequest req : requests) {

			System.out.println("Request ID: " + req.getRequestId()
					+ " | From User: " + req.getRequesterId() + " | Amount: "
					+ req.getAmount());

			int choice;

			while (true) {
				System.out.print("1.Accept  2.Decline : ");
				String input = sc.nextLine();

				try {
					choice = Integer.parseInt(input);

					if (choice == 1 || choice == 2) {
						break;
					} else {
						System.out
								.println("❌ Invalid choice. Enter 1 or 2 only.");
					}

				} catch (NumberFormatException e) {
					System.out.println("❌ Invalid input. Enter numbers only.");
				}
			}

			if (choice == 1) {

				double balance = walletDAO.getBalance(userId);

				if (balance < req.getAmount()) {
					System.out.println("Insufficient balance");
					continue;
				}

				walletDAO.updateBalance(userId, balance - req.getAmount());

				double senderBal = walletDAO.getBalance(req.getRequesterId());
				walletDAO.updateBalance(req.getRequesterId(),
						senderBal + req.getAmount());

				txnDAO.saveTransaction(userId, req.getRequesterId(),
						req.getAmount(), "REQUEST_ACCEPTED");

				reqDAO.updateStatus(req.getRequestId(), "ACCEPTED");

				NotificationService.notifyUser(req.getRequesterId(),
						"Your money request was accepted");

				System.out.println("Request accepted");

			} else {

				reqDAO.updateStatus(req.getRequestId(), "DECLINED");

				NotificationService.notifyUser(req.getRequesterId(),
						"Your money request was declined");

				System.out.println("Request declined");
			}
		}
	}

}
