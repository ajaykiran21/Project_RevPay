package com.revpay.service;

import java.sql.ResultSet;
import com.revpay.model.Invoice;
import java.util.*;
import com.revpay.dao.InvoiceDAO;
import com.revpay.dao.UserDAO;
import com.revpay.dao.WalletDAO;
import com.revpay.dao.TransactionDAO;
import com.revpay.model.Invoice;
import java.sql.*;
import com.revpay.config.DBConnection;


/**
 * InvoiceService
 * --------------
 * Handles invoice-related operations.
 *
 * Features:
 * - Create invoice (business)
 * - View invoices
 * - Pay invoice (personal)
 *
 * Uses wallet, transaction, and notification services.
 */
public class InvoiceService {

	private static InvoiceDAO invoiceDAO = new InvoiceDAO();
	private static WalletDAO walletDAO = new WalletDAO();
	private static TransactionDAO txnDAO = new TransactionDAO();

	
	/**
	 * Creates an invoice for a customer.
	 *
	 * INPUT:
	 * - int businessUserId : Business user ID
	 * - Scanner sc         : Reads customer ID and amount
	 *
	 * PROCESS:
	 * - Validates customer existence
	 * - Creates invoice with status UNPAID
	 * - Sends notification to customer
	 *
	 * OUTPUT:
	 * - Invoice stored successfully
	 */

	// Create invoice
	public static void createInvoice(int businessUserId, Scanner sc) {

		int customerId;
		double amount;

		// 🔹 CUSTOMER USER ID VALIDATION
		while (true) {
			System.out.print("Customer User ID: ");
			String input = sc.nextLine();

			try {
				customerId = Integer.parseInt(input);

				if (customerId <= 0) {
					System.out.println("❌ Invalid user ID");
					continue;
				}

				// 🔴 CHECK CUSTOMER EXISTS
				UserDAO userDAO = new UserDAO();
				if (!userDAO.isUserExists(customerId)) {
					System.out.println("❌ Customer does not exist");
					continue;
				}

				// 🔴 PREVENT SELF INVOICE
				if (customerId == businessUserId) {
					System.out.println("❌ Cannot send invoice to yourself");
					continue;
				}

				break;

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid input. Enter numbers only");
			}
		}

		// 🔹 AMOUNT VALIDATION
		while (true) {
			System.out.print("Amount: ");
			String input = sc.nextLine();

			try {
				amount = Double.parseDouble(input);

				if (amount <= 0) {
					System.out.println("❌ Amount must be greater than zero");
					continue;
				}

				break;

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid amount. Enter numbers only");
			}
		}

		// ✅ CREATE INVOICE
		Invoice inv = new Invoice(businessUserId, customerId, amount);
		invoiceDAO.createInvoice(inv);

		NotificationService.notifyUser(customerId,
				"You have received an invoice of " + amount);

		System.out.println("✅ Invoice created successfully");
	}
	
	
	/**
	 * Displays invoices created by a business user.
	 *
	 * INPUT:
	 * - int businessUserId : Business user ID
	 *
	 * PROCESS:
	 * - Fetches invoices from database
	 *
	 * OUTPUT:
	 * - Prints invoice details
	 */
	
	/**
	 * Displays unpaid invoices for a customer.
	 *
	 * INPUT:
	 * - int customerId : Logged-in personal user
	 *
	 * PROCESS:
	 * - Fetches UNPAID invoices
	 *
	 * OUTPUT:
	 * - Prints pending invoices
	 */



	// View invoices
	// View invoices (business OR customer)
	public static void viewInvoices(int userId) {

		List<Invoice> invoices = invoiceDAO.getInvoicesByUser(userId);

		if (invoices.isEmpty()) {
			System.out.println("No invoices found");
			return;
		}

		for (Invoice inv : invoices) {
			System.out.println("Invoice ID: " + inv.getInvoiceId()
					+ " | Business ID: " + inv.getBusinessUserId()
					+ " | Customer ID: " + inv.getCustomerUserId()
					+ " | Amount: " + inv.getAmount() + " | Status: "
					+ inv.getStatus());
		}
	}

	
	/**
	 * Pays an invoice by transferring money.
	 *
	 * INPUT:
	 * - int customerId : Logged-in user
	 * - Scanner sc     : Reads invoice ID
	 *
	 * PROCESS:
	 * - Validates invoice
	 * - Checks wallet balance
	 * - Transfers money
	 * - Marks invoice PAID
	 * - Saves INVOICE_PAYMENT transaction
	 * - Sends notifications
	 *
	 * OUTPUT:
	 * - Invoice payment success or error
	 */

	// Pay invoice
	public static void payInvoice(int customerId, Scanner sc) {

		int invoiceId;

		while (true) {
			System.out.print("Enter Invoice ID to pay: ");
			String input = sc.nextLine();

			try {
				invoiceId = Integer.parseInt(input);

				if (invoiceId <= 0) {
					System.out.println("❌ Invalid invoice ID");
				} else {
					break;
				}

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid input. Enter numbers only");
			}
		}

		try {
			InvoiceDAO invoiceDAO = new InvoiceDAO();
			WalletDAO walletDAO = new WalletDAO();
			TransactionDAO txnDAO = new TransactionDAO();

			// 🔴 FETCH ONLY UNPAID INVOICE
			Invoice invoice = invoiceDAO
					.getUnpaidInvoice(invoiceId, customerId);

			if (invoice == null) {
				System.out
						.println("Invalid invoice ID or invoice already paid");
				return;
			}

			int businessId = invoice.getBusinessUserId();
			double amount = invoice.getAmount();

			double customerBalance = walletDAO.getBalance(customerId);

			if (customerBalance < amount) {
				System.out.println("Insufficient balance");
				return;
			}

			// 💰 TRANSFER MONEY
			walletDAO.updateBalance(customerId, customerBalance - amount);

			double businessBalance = walletDAO.getBalance(businessId);

			walletDAO.updateBalance(businessId, businessBalance + amount);

			// ✅ MARK INVOICE PAID
			invoiceDAO.markInvoicePaid(invoiceId);

			// 🧾 SAVE TRANSACTION
			txnDAO.saveTransaction(customerId, businessId, amount,
					"INVOICE_PAYMENT");

			// 🔔 NOTIFICATIONS
			NotificationService.notifyUser(customerId,
					"Invoice payment successful");

			NotificationService.notifyUser(businessId,
					"Invoice paid by customer ID " + customerId);

			System.out.println("Invoice paid successfully");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// View invoices for customer (personal user)
	public static void viewMyInvoices(int customerId) {

		String sql = "SELECT * FROM revpay_invoices WHERE customer_user_id = ? AND status = 'UNPAID'";

		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, customerId);

			ResultSet rs = ps.executeQuery();

			boolean found = false;
			while (rs.next()) {
				found = true;
				System.out.println("Invoice ID: " + rs.getInt("invoice_id")
						+ " | Business ID: " + rs.getInt("business_user_id")
						+ " | Amount: " + rs.getDouble("amount")
						+ " | Status: " + rs.getString("status"));
			}

			if (!found) {
				System.out.println("No pending invoices");
			}

			con.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
