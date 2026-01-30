package com.revpay.service;



import java.sql.*;
import java.util.Scanner;
import com.revpay.config.DBConnection;


/**
 * LoanApprovalService
 * -------------------
 * Handles loan approval operations performed by ADMIN.
 *
 * Features:
 * - View all pending loan applications
 * - Approve loans
 * - Credit approved loan amount to wallet
 * - Save loan credit transaction
 */
public class InvoiceApprovalService {

	public static void viewUnpaidInvoices() {

		String sql = "SELECT * FROM revpay_invoices WHERE status='UNPAID'";

		try {
			Connection con = DBConnection.getConnection();
			Statement st = con.createStatement();
			ResultSet rs = st.executeQuery(sql);

			while (rs.next()) {
				System.out.println("Invoice ID: " + rs.getInt("invoice_id")
						+ " | Business ID: " + rs.getInt("business_user_id")
						+ " | Amount: " + rs.getDouble("amount"));
			}
			con.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void approveInvoice(Scanner sc) {

		System.out.print("Enter Invoice ID to approve: ");
		String input = sc.nextLine();

		int invoiceId;
		try {
		    invoiceId = Integer.parseInt(input);
		} catch (NumberFormatException e) {
		    System.out.println("❌ Invalid invoice ID. Enter numbers only.");
		    return; // go back to admin menu safely
		}
		if (invoiceId <= 0) {
		    System.out.println("❌ Invoice ID must be greater than zero");
		    return;
		}


		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con
					.prepareStatement("UPDATE revpay_invoices SET status='PAID' WHERE invoice_id=?");

			ps.setInt(1, invoiceId);
			ps.executeUpdate();

			System.out.println("Invoice marked as PAID");
			con.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
