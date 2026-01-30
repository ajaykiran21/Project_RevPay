package com.revpay.dao;

import java.util.List;
import java.util.ArrayList;
import com.revpay.model.MoneyRequest;

import java.sql.*;
import com.revpay.config.DBConnection;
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
public class MoneyRequestDAO {

	// Create request
	public void createRequest(int requesterId, int receiverId, double amount) {

		String sql = "INSERT INTO revpay_money_requests VALUES "
				+ "(revpay_req_seq.NEXTVAL, ?, ?, ?, 'PENDING', SYSDATE)";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, requesterId);
			ps.setInt(2, receiverId);
			ps.setDouble(3, amount);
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

	// View incoming requests
	public List<MoneyRequest> getIncomingRequests(int receiverId) {

		List<MoneyRequest> requests = new ArrayList<MoneyRequest>();
		Connection con = null;

		String sql = "SELECT request_id, requester_id, amount "
				+ "FROM revpay_money_requests "
				+ "WHERE receiver_id = ? AND status = 'PENDING'";

		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, receiverId);

			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				MoneyRequest req = new MoneyRequest(rs.getInt("request_id"),
						rs.getInt("requester_id"), receiverId,
						rs.getDouble("amount"));
				requests.add(req);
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

		return requests;
	}

	// Update request status
	public void updateStatus(int requestId, String status) {

		String sql = "UPDATE revpay_money_requests SET status=? WHERE request_id=?";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, status);
			ps.setInt(2, requestId);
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
}
