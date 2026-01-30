package com.revpay.dao;

import java.sql.*;
import com.revpay.config.DBConnection;
import org.apache.log4j.Logger;

import com.revpay.service.WalletService;
import com.revpay.util.LogUtil;
import com.revpay.util.ExceptionLogger;

public class WalletDAO {
	private static final Logger logger = LogUtil.getLogger(WalletService.class);

	public void createWallet(int userId) {

		String sql = "INSERT INTO revpay_wallet VALUES (?, 0)";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
			ps.executeUpdate();
			con.close();
		} catch (Exception e) {
			ExceptionLogger.log(logger, "Wallet operation failed", e);
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}
	}

	public double getBalance(int userId) {

		double balance = 0;
		String sql = "SELECT balance FROM revpay_wallet WHERE user_id=?";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();

			if (rs.next())
				balance = rs.getDouble(1);

			// con.close();
		} catch (Exception e) {
			ExceptionLogger.log(logger, "Wallet operation failed", e);
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}

		return balance;
	}

	public boolean updateBalance(int userId, double balance) {

		String sql = "UPDATE revpay_wallet SET balance=? WHERE user_id=?";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setDouble(1, balance);
			ps.setInt(2, userId);
			ps.executeUpdate();
			con.close();
			return true;
		} catch (Exception e) {
			ExceptionLogger.log(logger, "Wallet operation failed", e);
			return false;
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (Exception e) {
			}
		}
	}
}
