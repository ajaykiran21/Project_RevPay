package com.revpay.dao;

import java.sql.*;
import com.revpay.config.DBConnection;

public class NotificationDAO {

	// Add notification
	public void addNotification(int userId, String message) {

		String sql = "INSERT INTO revpay_notifications "
				+ "VALUES (revpay_notif_seq.NEXTVAL, ?, ?, 'N', SYSDATE)";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
			ps.setString(2, message);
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

	// View notifications
	public void viewNotifications(int userId) {

		String sql = "SELECT notification_id, message, created_at "
				+ "FROM revpay_notifications "
				+ "WHERE user_id=? AND is_read='N' "
				+ "ORDER BY created_at DESC";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);

			ResultSet rs = ps.executeQuery();

			boolean found = false;
			System.out.println("\n--- NOTIFICATIONS ---");

			while (rs.next()) {
				found = true;
				System.out.println(rs.getInt(1) + " | " + rs.getString(2)
						+ " | " + rs.getDate(3));
			}

			if (!found) {
				System.out.println("No new notifications");
			}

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

	// Mark notifications as read
	public void markAsRead(int userId) {

		String sql = "UPDATE revpay_notifications SET is_read='Y' WHERE user_id=?";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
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
