package com.revpay.model;

public class User {

	private int userId;
	private String fullName;
	private String email;
	private String phone;
	private String password;
	private String userType;
	private String securityAnswer;

	public User(int userId, String fullName, String email, String phone,
			String password, String userType, String securityAnswer) {

		this.userId = userId;
		this.fullName = fullName;
		this.email = email;
		this.phone = phone;
		this.password = password;
		this.userType = userType;
		this.securityAnswer = securityAnswer;
	}

	public int getUserId() {
		return userId;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public String getPhone() {
		return phone;
	}

	public String getPassword() {
		return password;
	}

	public String getUserType() {
		return userType;
	}

	public String getSecurityAnswer() {
		return securityAnswer;
	}
}
