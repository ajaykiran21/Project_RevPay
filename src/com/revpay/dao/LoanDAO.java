package com.revpay.dao;

import com.revpay.model.*;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

import com.revpay.config.DBConnection;
import com.revpay.model.Loan;
import java.util.List;
import com.revpay.model.Loan;

/**
 * LoanDAO
 * -------
 * Handles all loan-related database operations.
 *
 * Responsibilities:
 * - Apply loan
 * - Fetch loans
 * - Update loan status and remaining amount
 *
 * Interacts with:
 * - revpay_loans table
 */
public class LoanDAO {

	
	/**
	 * Marks an invoice as PAID.
	 *
	 * INPUT:
	 * - int invoiceId
	 *
	 * PROCESS:
	 * - Updates invoice status
	 *
	 * OUTPUT:
	 * - Invoice marked as PAID
	 */

	public void applyLoan(Loan loan) {
		Connection con = null;
		String sql = "INSERT INTO revpay_loans VALUES "
				+ "(revpay_loan_seq.NEXTVAL, ?, ?, ?, 'APPLIED', SYSDATE, ?)";

		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, loan.getBusinessUserId());
			ps.setDouble(2, loan.getAmount());
			ps.setString(3, loan.getPurpose());
			ps.setDouble(4, loan.getRemainingAmount());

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
	 * Fetches all loans of a business user.
	 *
	 * INPUT:
	 * - int businessUserId
	 *
	 * PROCESS:
	 * - Queries loan table
	 *
	 * OUTPUT:
	 * - List of loans
	 */

	public List<Loan> getLoansByUser(int businessUserId) {

		List<Loan> loans = new ArrayList<Loan>();
		Connection con = null;

		try {
			con = DBConnection.getConnection();

			String sql = "SELECT * FROM revpay_loans WHERE business_user_id = ?";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, businessUserId);

			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				Loan loan = new Loan(rs.getInt("loan_id"),
						rs.getInt("business_user_id"), rs.getDouble("amount"),
						rs.getDouble("remaining_amount"),
						rs.getString("status"));

				loans.add(loan);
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

		return loans;
	}

	public Loan getApprovedLoanById(int loanId, int businessUserId) {

		String sql = "SELECT * FROM revpay_loans WHERE loan_id = ? "
				+ "AND business_user_id = ? AND status = 'APPROVED'";

		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, loanId);
			ps.setInt(2, businessUserId);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return new Loan(rs.getInt("loan_id"),
						rs.getInt("business_user_id"), rs.getDouble("amount"),
						rs.getDouble("remaining_amount"),
						rs.getString("status"));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public void payLoan(int loanId) {

		String sql = "UPDATE revpay_loans SET remaining_amount = 0, status = 'PAID' "
				+ "WHERE loan_id = ?";

		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, loanId);
			ps.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public Loan getLoanById(int loanId, int businessUserId) {

		String sql = "SELECT * FROM revpay_loans WHERE loan_id = ? AND business_user_id = ?";

		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, loanId);
			ps.setInt(2, businessUserId);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return new Loan(rs.getInt("loan_id"),
						rs.getInt("business_user_id"), rs.getDouble("amount"),
						rs.getDouble("remaining_amount"),
						rs.getString("status"));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	public void updateRemainingAmount(int loanId, double remainingAmount) {

		String sql = "UPDATE revpay_loans SET remaining_amount = ? WHERE loan_id = ?";

		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setDouble(1, remainingAmount);
			ps.setInt(2, loanId);

			ps.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void closeLoan(int loanId) {

	    String sql = "UPDATE revpay_loans SET status = 'CLOSED' WHERE loan_id = ?";

	    try {Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql);

	        ps.setInt(1, loanId);
	        ps.executeUpdate();

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

}
