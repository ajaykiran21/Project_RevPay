package com.revpay.service;

import java.sql.ResultSet;
import java.util.Scanner;
import com.revpay.dao.LoanDAO;
import com.revpay.dao.WalletDAO;
import com.revpay.model.Loan;
import java.util.List;
import com.revpay.model.*;
import com.revpay.dao.*;

/**
 * LoanService
 * -----------
 * Handles all loan-related operations for BUSINESS users.
 *
 * Features:
 * - Apply for a loan
 * - View loan status
 * - Repay approved loans
 *
 * This class interacts with:
 * - LoanDAO (loan data)
 * - WalletDAO (wallet balance)
 * - TransactionDAO (transaction history)
 * - NotificationService (alerts)
 */
public class LoanService {

	private static LoanDAO loanDAO = new LoanDAO();
	private static WalletDAO walletDAO = new WalletDAO();
	private static TransactionDAO txnDAO = new TransactionDAO();

	
	/**
	 * Allows a business user to apply for a loan.
	 *
	 * INPUT:
	 * - int businessUserId : Logged-in business user ID
	 * - Scanner sc         : Reads loan amount and purpose
	 *
	 * PROCESS:
	 * - Takes loan amount and purpose
	 * - Creates a Loan object
	 * - Saves loan with status = APPLIED
	 * - Sends notification to user
	 *
	 * OUTPUT:
	 * - Loan application stored in database
	 * - Success message shown
	 */

	// Apply for loan
	public static void applyLoan(int businessUserId, Scanner sc) {

		double amount;
		String purpose;

		//  LOAN AMOUNT VALIDATION
		while (true) {
			System.out.print("Loan Amount: ");
			String input = sc.nextLine();

			try {
				amount = Double.parseDouble(input);

				if (amount <= 0) {
					System.out
							.println("❌ Loan amount must be greater than zero");
					continue;
				}

				break;

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid amount. Enter numbers only");
			}
		}

		//  PURPOSE VALIDATION
		while (true) {
			System.out.print("Purpose: ");
			purpose = sc.nextLine();

			if (purpose == null || purpose.trim().isEmpty()) {
				System.out.println("❌ Purpose cannot be empty");
				continue;
			}

			break;
		}

		//  APPLY LOAN
		Loan loan = new Loan(businessUserId, amount, purpose);
		loanDAO.applyLoan(loan);

		NotificationService.notifyUser(businessUserId,
				"Loan application submitted successfully");

		System.out.println("✅ Loan applied successfully");
	}

	
	/**
	 * Displays all loans of a business user.
	 *
	 * INPUT:
	 * - int businessUserId : Logged-in business user ID
	 *
	 * PROCESS:
	 * - Fetches loans from database
	 *
	 * OUTPUT:
	 * - Prints loan ID, amount, remaining amount, status
	 */

	// View loan status
	public static void viewLoans(int businessUserId) {

		java.util.List<Loan> loans = loanDAO.getLoansByUser(businessUserId);

		if (loans.isEmpty()) {
			System.out.println("No loans found");
			return;
		}

		for (Loan loan : loans) {
			System.out.println("Loan ID: " + loan.getLoanId() + " | Amount: "
					+ loan.getAmount() + " | Status: " + loan.getStatus());
		}
	}

	
	/**
	 * Allows business user to repay an approved loan.
	 *
	 * INPUT:
	 * - int businessUserId : Logged-in business user
	 * - Scanner sc         : Reads loan ID and payment amount
	 *
	 * PROCESS:
	 * - Validates loan ownership
	 * - Validates remaining amount
	 * - Deducts money from wallet
	 * - Updates remaining loan amount
	 * - Saves LOAN_PAYMENT transaction
	 * - Sends notification
	 *
	 * OUTPUT:
	 * - Loan repayment success or error message
	 */

	public static void payLoan(int businessUserId, Scanner sc) {

		int loanId;
		double payAmount;

		//  LOAN ID VALIDATION
		while (true) {
			System.out.print("Loan ID: ");
			String input = sc.nextLine();

			try {
				loanId = Integer.parseInt(input);
				if (loanId <= 0) {
					System.out.println("❌ Loan ID must be positive");
					continue;
				}
				break;
			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid Loan ID. Enter numbers only");
			}
		}

		//  FETCH LOAN (ONLY OWN + NOT CLOSED)
		Loan loan = loanDAO.getLoanById(loanId, businessUserId);

		if (loan == null) {
			System.out.println("❌ Loan not found or already closed");
			return;
		}
		if (loan.getRemainingAmount() == 0) {
		    System.out.println("❌ Loan already fully paid");
		    return;
		}


		System.out.println("Remaining Amount: " + loan.getRemainingAmount());

		//  PAYMENT AMOUNT VALIDATION
		while (true) {
			System.out.print("Pay Amount: ");
			String input = sc.nextLine();

			try {
				payAmount = Double.parseDouble(input);

				if (payAmount <= 0) {
					System.out.println("❌ Amount must be greater than zero");
					continue;
				}

				if (payAmount > loan.getRemainingAmount()) {
					System.out
							.println("❌ Cannot pay more than remaining amount");
					continue;
				}

				break;

			} catch (NumberFormatException e) {
				System.out.println("❌ Invalid amount. Enter numbers only");
			}
		}

		// UPDATE WALLET
		double balance = walletDAO.getBalance(businessUserId);

		if (balance < payAmount) {
			System.out.println("❌ Insufficient wallet balance");
			return;
		}

		walletDAO.updateBalance(businessUserId, balance - payAmount);

		// UPDATE LOAN
		double newRemaining = loan.getRemainingAmount() - payAmount;
		loanDAO.updateRemainingAmount(loanId, newRemaining);

		// SAVE TRANSACTION
		txnDAO.saveTransaction(businessUserId, businessUserId, payAmount,
				"LOAN_REPAYMENT");

		//  NOTIFICATION
		NotificationService.notifyUser(businessUserId, "Loan payment of "
				+ payAmount + " successful");

		System.out.println("✅ Loan payment successful");

		
		if (newRemaining == 0) {
		    loanDAO.closeLoan(loanId);
		    System.out.println("🎉 Loan fully paid and closed");
		}

	}

}
