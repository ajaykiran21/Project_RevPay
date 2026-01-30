package com.revpay.service;

import java.sql.*;
import java.util.Scanner;
import com.revpay.config.DBConnection;
import com.revpay.dao.TransactionDAO;
import com.revpay.dao.WalletDAO;

public class LoanApprovalService {

	
	/**
	 * Displays all loan applications waiting for approval.
	 *
	 * INPUT:
	 * - None
	 *
	 * PROCESS:
	 * - Fetches loans with status = APPLIED
	 *
	 * OUTPUT:
	 * - Prints loan ID, business ID, amount
	 */

	public static void viewPendingLoans() {

		String sql = "SELECT * FROM revpay_loans WHERE status='APPLIED'";

		try {
			Connection con = DBConnection.getConnection();
			Statement st = con.createStatement();
			ResultSet rs = st.executeQuery(sql);

			while (rs.next()) {
				System.out.println("Loan ID: " + rs.getInt("loan_id")
						+ " | Business ID: " + rs.getInt("business_user_id")
						+ " | Amount: " + rs.getDouble("amount"));
			}
			con.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	/**
	 * Approves a loan and credits money to business wallet.
	 *
	 * INPUT:
	 * - Scanner sc : Reads loan ID
	 *
	 * PROCESS:
	 * - Fetches loan details
	 * - Updates loan status to APPROVED
	 * - Adds loan amount to wallet
	 * - Saves LOAN_CREDIT transaction
	 * - Sends notification
	 *
	 * OUTPUT:
	 * - Loan approved confirmation
	 */

	public static void approveLoan(Scanner sc) {

		System.out.print("Enter Loan ID to approve: ");
		String input = sc.nextLine();

		int loanId;
		try {
		    loanId = Integer.parseInt(input);

		    if (loanId <= 0) {
		        System.out.println("❌ Loan ID must be a positive number");
		        return;
		    }

		} catch (NumberFormatException e) {
		    System.out.println("❌ Invalid Loan ID. Enter numbers only");
		    return;
		}

		try {
			Connection con = DBConnection.getConnection();

			String fetch = "SELECT business_user_id, amount FROM revpay_loans WHERE loan_id=?";
			PreparedStatement ps1 = con.prepareStatement(fetch);
			ps1.setInt(1, loanId);
			ResultSet rs = ps1.executeQuery();

			if (rs.next()) {
				int userId = rs.getInt(1);
				double amount = rs.getDouble(2);

				// Approve loan
				PreparedStatement ps2 = con
						.prepareStatement("UPDATE revpay_loans SET status='APPROVED' WHERE loan_id=?");
				ps2.setInt(1, loanId);
				ps2.executeUpdate();

				// Add money to wallet
				WalletDAO walletDAO = new WalletDAO();
				double bal = walletDAO.getBalance(userId);
				walletDAO.updateBalance(userId, bal + amount);
				
				// 🔹 SAVE LOAN TRANSACTION (THIS WAS MISSING)
				TransactionDAO txnDAO = new TransactionDAO();

				txnDAO.saveTransaction(
				    0,                     // from system / admin
				    userId,        // to business user
				    amount,                // loan amount
				    "LOAN_CREDIT"          // transaction type
				);


				NotificationService.notifyUser(userId,
						"Loan approved. Amount credited: " + amount);

				System.out.println("Loan approved successfully");
			}

			con.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
