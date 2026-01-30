package com.revpay.dao;

import java.sql.*;
import com.revpay.config.DBConnection;

/**
 * TransactionDAO
 * --------------
 * Handles all transaction-related database operations.
 *
 * Responsibilities:
 * - Save transactions
 * - Fetch transaction history
 * - Filter transactions
 *
 * Interacts with:
 * - revpay_transactions table
 */
public class TransactionDAO {

	
	/**
	 * Saves a transaction record.
	 *
	 * INPUT:
	 * - int fromUserId
	 * - int toUserId
	 * - double amount
	 * - String type
	 *
	 * PROCESS:
	 * - Inserts transaction into database
	 *
	 * OUTPUT:
	 * - Transaction recorded
	 */

	public void saveTransaction(int senderId, int receiverId, double amount,
			String type) {

		String sql = "INSERT INTO revpay_transactions VALUES (revpay_txn_seq.NEXTVAL, ?, ?, ?, ?, SYSDATE)";

		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, senderId);
			ps.setInt(2, receiverId);
			ps.setDouble(3, amount);
			ps.setString(4, type);

			ps.executeUpdate();
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	/**
	 * Fetches transaction history for a user.
	 *
	 * INPUT:
	 * - int userId
	 *
	 * PROCESS:
	 * - Queries transactions where user is sender or receiver
	 *
	 * OUTPUT:
	 * - Returns ResultSet of transactions
	 */

	public void viewTransactionHistory(int userId) {

		String sql = "SELECT txn_id, sender_id, receiver_id, amount, txn_type, created_at "
				+ "FROM revpay_transactions "
				+ "WHERE sender_id = ? OR receiver_id = ? "
				+ "ORDER BY created_at DESC";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, userId);
			ps.setInt(2, userId);

			ResultSet rs = ps.executeQuery();

			System.out.println("\n--- TRANSACTION HISTORY ---");

			boolean hasData = false;

			while (rs.next()) {
				hasData = true;

				System.out.println("Txn ID: " + rs.getInt("txn_id")
						+ " | From: " + rs.getInt("sender_id") + " | To: "
						+ rs.getInt("receiver_id") + " | Amount: "
						+ rs.getDouble("amount") + " | Type: "
						+ rs.getString("txn_type") + " | Date: "
						+ rs.getDate("created_at"));
			}

			if (!hasData) {
				System.out.println("No transactions found.");
			}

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

	public static void filterByType(int userId, String type) {

		Connection con = null;

		try {
			con = DBConnection.getConnection();

			String sql = "SELECT * FROM revpay_transactions "
					+ "WHERE (sender_id = ? OR receiver_id = ?) "
					+ "AND txn_type = ?";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
			ps.setInt(2, userId);
			ps.setString(3, type);

			ResultSet rs = ps.executeQuery();

			boolean found = false;

			while (rs.next()) {
				found = true;
				System.out.println("Txn ID: " + rs.getInt("txn_id")
						+ " | Type: " + rs.getString("txn_type")
						+ " | Amount: " + rs.getDouble("amount") + " | Date: "
						+ rs.getDate("created_at"));
			}

			if (!found) {
				System.out.println("No transactions found for type: " + type);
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
	}

	public static void filterByAmount(int userId, double min, double max) {

		Connection con = null;

		try {
			con = DBConnection.getConnection();

			String sql = "SELECT * FROM revpay_transactions "
					+ "WHERE (sender_id = ? OR receiver_id = ?) "
					+ "AND amount BETWEEN ? AND ?";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
			ps.setInt(2, userId);
			ps.setDouble(3, min);
			ps.setDouble(4, max);

			ResultSet rs = ps.executeQuery();

			boolean found = false;

			while (rs.next()) {
				found = true;
				System.out.println("Txn ID: " + rs.getInt("txn_id")
						+ " | Type: " + rs.getString("txn_type")
						+ " | Amount: " + rs.getDouble("amount") + " | Date: "
						+ rs.getDate("created_at"));
			}

			if (!found) {
				System.out.println("No transactions in this amount range");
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
	}

}
