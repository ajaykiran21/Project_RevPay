package com.revpay.dao;

import java.sql.*;
import com.revpay.config.DBConnection;
import com.revpay.model.User;
import org.apache.log4j.Logger;
import com.revpay.util.LogUtil;
import com.revpay.util.ExceptionLogger;

/**
 * UserDAO
 * -------
 * Handles all database operations related to USERS.
 *
 * Responsibilities:
 * - Insert new users
 * - Authenticate users
 * - Check duplicate email / phone
 * - Password reset operations
 *
 * Interacts with:
 * - revpay_users table
 */
public class UserDAO {
	private static final Logger logger = LogUtil.getLogger(UserDAO.class);

	
	/**
	 * Inserts a new user into the database.
	 *
	 * INPUT:
	 * - User user : User object containing name, email, phone, password, type, security answer
	 *
	 * PROCESS:
	 * - Inserts user record into revpay_users table
	 * - Retrieves generated user_id using sequence
	 *
	 * OUTPUT:
	 * - Returns generated user_id
	 * - Returns 0 if registration fails
	 */

	public int registerUser(User user) {

		int userId = 0;
		Connection con = null;

		try {
			con = DBConnection.getConnection();

			// 1 Insert user
			String insertSql = "INSERT INTO revpay_users VALUES (revpay_user_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)";

			PreparedStatement ps = con.prepareStatement(insertSql);
			ps.setString(1, user.getFullName());
			ps.setString(2, user.getEmail());
			ps.setString(3, user.getPhone());
			ps.setString(4, user.getPassword());
			ps.setString(5, user.getUserType());
			ps.setString(6, user.getSecurityAnswer());
			ps.executeUpdate();

			// 2️ Get generated userId (same session)
			Statement st = con.createStatement();
			ResultSet rs = st
					.executeQuery("SELECT revpay_user_seq.CURRVAL FROM dual");

			if (rs.next()) {
				userId = rs.getInt(1);
			}

			// con.close();

		} catch (Exception e) {
			ExceptionLogger.log(logger, "Error in UserDAO", e);
			System.out.println("you have an sql exceptioin ");

		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
				ExceptionLogger.log(logger, "Error in UserDAO", e);

			}
		}

		return userId; 
	}

	
	/**
	 * Authenticates user using email or phone and password.
	 *
	 * INPUT:
	 * - String input    : Email or phone number
	 * - String password : User password
	 *
	 * PROCESS:
	 * - Queries database for matching user
	 *
	 * OUTPUT:
	 * - Returns User object if credentials are valid
	 * - Returns null if invalid
	 */

	public User login(String input, String password) {

		String sql = "SELECT user_id, full_name, email, phone, password, user_type, security_answer "
				+ "FROM revpay_users "
				+ "WHERE (email = ? OR phone = ?) AND password = ?";

		Connection con = null;

		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setString(1, input);
			ps.setString(2, input);
			ps.setString(3, password);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return new User(rs.getInt("user_id"),
						rs.getString("full_name"), rs.getString("email"),
						rs.getString("phone"), rs.getString("password"),
						rs.getString("user_type"),
						rs.getString("security_answer"));
			}

			// con.close();

		} catch (Exception e) {
			ExceptionLogger.log(logger, "Error in UserDAO", e);

		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
				ExceptionLogger.log(logger, "Error in UserDAO", e);

			}
		}

		return null;
	}

	
	/**
	 * Finds user ID using user ID or phone number.
	 *
	 * INPUT:
	 * - String input : User ID or phone number
	 *
	 * PROCESS:
	 * - Queries database for matching user
	 *
	 * OUTPUT:
	 * - Returns user_id if found
	 * - Returns 0 if not found
	 */

	public int findUserIdForPasswordReset(String input) {

		String sql = "SELECT user_id FROM revpay_users WHERE user_id = ? OR phone = ?";
		Connection con = null;

		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			// Try user_id
			ps.setString(1, input);
			ps.setString(2, input);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return rs.getInt("user_id");
			}

			con.close();

		} catch (Exception e) {
			ExceptionLogger.log(logger, "Error in UserDAO", e);

		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}

		return 0; // user not found
	}

	
	/**
	 * Retrieves security answer for a user.
	 *
	 * INPUT:
	 * - int userId : User ID
	 *
	 * PROCESS:
	 * - Fetches security answer from database
	 *
	 * OUTPUT:
	 * - Returns security answer
	 * - Returns null if not found
	 */

	public void resetPassword(int userId, String newPassword) {

		String sql = "UPDATE revpay_users SET password = ? WHERE user_id = ?";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setString(1, newPassword);
			ps.setInt(2, userId);

			ps.executeUpdate();
			con.close();

		} catch (Exception e) {
			ExceptionLogger.log(logger, "Error in UserDAO", e);

		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}
	}

	
	/**
	 * Checks whether email or phone already exists.
	 *
	 * INPUT:
	 * - String email
	 * - String phone
	 *
	 * PROCESS:
	 * - Queries database to check duplicates
	 *
	 * OUTPUT:
	 * - Returns "EMAIL" if email exists
	 * - Returns "PHONE" if phone exists
	 * - Returns "NONE" if no duplicates
	 */

	public String checkEmailOrPhoneExists(String email, String phone) {

		Connection con = null;

		try {
			con = DBConnection.getConnection();

			String emailSql = "SELECT COUNT(*) FROM revpay_users WHERE email = ?";
			PreparedStatement ps1 = con.prepareStatement(emailSql);
			ps1.setString(1, email);
			ResultSet rs1 = ps1.executeQuery();

			if (rs1.next() && rs1.getInt(1) > 0) {
				return "EMAIL";
			}

			String phoneSql = "SELECT COUNT(*) FROM revpay_users WHERE phone = ?";
			PreparedStatement ps2 = con.prepareStatement(phoneSql);
			ps2.setString(1, phone);
			ResultSet rs2 = ps2.executeQuery();

			if (rs2.next() && rs2.getInt(1) > 0) {
				return "PHONE";
			}

		} catch (Exception e) {
			System.out.println("Database connection issue. Please try again.");
			ExceptionLogger.log(logger, "Error in UserDAO", e);

		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
				// ignore
			}
		}

		return "NONE";
	}

	
	/**
	 * Finds user ID using user ID or phone number.
	 *
	 * INPUT:
	 * - String input : User ID or phone number
	 *
	 * PROCESS:
	 * - Queries database for matching user
	 *
	 * OUTPUT:
	 * - Returns user_id if found
	 * - Returns 0 if not found
	 */

	public String getSecurityAnswerByUser(int userId) {

		Connection con = null;
		String answer = null;

		try {
			con = DBConnection.getConnection();

			String sql = "SELECT security_answer FROM revpay_users WHERE user_id = ?";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				answer = rs.getString("security_answer");
			}

		} catch (Exception e) {
			System.out.println("Database temporarily unavailable");
			ExceptionLogger.log(logger, "Error in UserDAO", e);

		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}

		return answer;
	}

	public boolean isUserExists(int userId) {

		String sql = "SELECT COUNT(*) FROM revpay_users WHERE user_id = ?";

		try {
			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return rs.getInt(1) > 0;
			}

		} catch (Exception e) {
			ExceptionLogger.log(logger, "Error in UserDAO", e);

		}

		return false;
	}
	
	


}
