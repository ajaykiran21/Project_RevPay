package com.revpay.model;

public class Notification {

	private int notificationId;
	private int userId;
	private String message;
	private String isRead;

	public Notification(int userId, String message) {
		this.userId = userId;
		this.message = message;
		this.isRead = "N";
	}

	public int getUserId() {
		return userId;
	}

	public String getMessage() {
		return message;
	}
}
