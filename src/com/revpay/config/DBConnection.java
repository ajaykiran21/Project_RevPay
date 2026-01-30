package com.revpay.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

	private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
	private static final String USER = "system";
	private static final String PASS = "system";

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, USER, PASS);
	}
}