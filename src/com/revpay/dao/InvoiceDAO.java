package com.revpay.dao;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

import com.revpay.config.DBConnection;
import com.revpay.model.Invoice;


/**
 * InvoiceDAO
 * ----------
 * Handles all invoice-related database operations.
 *
 * Responsibilities:
 * - Create invoice
 * - Fetch invoices
 * - Update invoice status
 *
 * Interacts with:
 * - revpay_invoices table
 */
public class InvoiceDAO {

	
	
	/**
	 * Creates a new invoice.
	 *
	 * INPUT:
	 * - Invoice invoice
	 *
	 * PROCESS:
	 * - Inserts invoice with status UNPAID
	 *
	 * OUTPUT:
	 * - Invoice stored
	 */

	public void createInvoice(Invoice inv) {

		String sql = "INSERT INTO revpay_invoices VALUES "
				+ "(revpay_invoice_seq.NEXTVAL, ?, ?, ?, 'UNPAID', SYSDATE)";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, inv.getBusinessUserId());
			ps.setInt(2, inv.getCustomerUserId());
			ps.setDouble(3, inv.getAmount());

			ps.executeUpdate();
			// con.close();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}
	}

	
	/**
	 * Fetches invoices for a user.
	 *
	 * INPUT:
	 * - int userId
	 *
	 * PROCESS:
	 * - Retrieves invoices where user is business or customer
	 *
	 * OUTPUT:
	 * - List of invoices
	 */

	
	public void markInvoicePaid(int invoiceId) {

		String sql = "UPDATE revpay_invoices SET status = 'PAID' WHERE invoice_id = ?";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, invoiceId);
			ps.executeUpdate();
			con.close();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}
	}

	
	/**
	 * Fetches invoices for a user.
	 *
	 * INPUT:
	 * - int userId
	 *
	 * PROCESS:
	 * - Retrieves invoices where user is business or customer
	 *
	 * OUTPUT:
	 * - List of invoices
	 */

	public List<Invoice> getInvoicesByUser(int userId) {

		List<Invoice> list = new ArrayList<Invoice>();
		Connection con = null;

		try {
			con = DBConnection.getConnection();

			String sql = "SELECT * FROM revpay_invoices "
					+ "WHERE business_user_id = ? OR customer_user_id = ?";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
			ps.setInt(2, userId);

			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				Invoice inv = new Invoice(rs.getInt("invoice_id"),
						rs.getInt("business_user_id"),
						rs.getInt("customer_user_id"), rs.getDouble("amount"),
						rs.getString("status"));
				list.add(inv);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}

		return list;
	}

	public Invoice getUnpaidInvoice(int invoiceId, int customerId) {

		String sql = "SELECT * FROM revpay_invoices "
				+ "WHERE invoice_id = ? AND customer_user_id = ? AND status = 'UNPAID'";

		Connection con = null;

		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, invoiceId);
			ps.setInt(2, customerId);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return new Invoice(rs.getInt("invoice_id"),
						rs.getInt("business_user_id"),
						rs.getInt("customer_user_id"), rs.getDouble("amount"),
						rs.getString("status"));
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}

		return null;
	}

}
