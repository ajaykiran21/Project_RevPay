package com.revpay.service;

import java.util.Scanner;

public class AdminService {

	private static final String ADMIN_PASSWORD = "admin123";

	public static void adminLogin(Scanner sc) {

		System.out.print("Enter Admin Password: ");
		String pwd = sc.nextLine();

		if (pwd.equals(ADMIN_PASSWORD)) {
			System.out.println("Admin login successful");
			adminMenu(sc);
		} else {
			System.out.println("Invalid admin password");
		}
	}

	private static void adminMenu(Scanner sc) {

		while (true) {
			System.out.println("\n--- ADMIN MENU ---");
			System.out.println("1. View Pending Loans");
			System.out.println("2. Approve Loan");
			System.out.println("3. View Unpaid Invoices");
			System.out.println("4. Approve Invoice Payment");
			System.out.println("5. Logout");

			System.out.print("Choose option: ");
			String input = sc.nextLine();

			int choice;
			try {
			    choice = Integer.parseInt(input);
			} catch (NumberFormatException e) {
			    System.out.println("❌ Invalid input. Enter numbers only.");
			    continue; // go back to menu
			}


			switch (choice) {

			case 1:
				LoanApprovalService.viewPendingLoans();
				break;

			case 2:
				LoanApprovalService.approveLoan(sc);
				break;

			case 3:
				InvoiceApprovalService.viewUnpaidInvoices();
				break;

			case 4:
				InvoiceApprovalService.approveInvoice(sc);
				break;

			case 5:
				return;

			default:
				System.out.println("Invalid choice");
			}
		}
	}
}
