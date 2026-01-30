package com.revpay.service;

import com.revpay.dao.NotificationDAO;

public class NotificationService {

	private static NotificationDAO notifDAO = new NotificationDAO();

	public static void notifyUser(int userId, String message) {
		notifDAO.addNotification(userId, message);
	}

	public static void showNotifications(int userId) {
		notifDAO.viewNotifications(userId);
		notifDAO.markAsRead(userId);
	}
}
