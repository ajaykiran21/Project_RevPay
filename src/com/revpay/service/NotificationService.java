package com.revpay.service;

import com.revpay.dao.NotificationDAO;

/**
 * NotificationService
 * -------------------
 * This service class manages in-app notifications for users.
 *
 * Responsibilities:
 * - Create notifications for important events
 * - Display notifications to users
 *
 * Notifications are stored in database and can be viewed later.
 * This service does NOT send emails or SMS.
 */


public class NotificationService {

	private static NotificationDAO notifDAO = new NotificationDAO();

	
	/**
	 * Creates a new notification for a user.
	 *
	 * INPUT:
	 * - int userId     : ID of the user who should receive the notification.
	 * - String message: Notification message to display.
	 *
	 * PROCESS:
	 * - Saves notification in database with current date.
	 *
	 * OUTPUT:
	 * - No return value.
	 * - Notification stored for later viewing.
	 *
	 * USED BY:
	 * - WalletService (money added, low balance)
	 * - InvoiceService (invoice created / paid)
	 * - LoanService (loan applied / approved / paid)
	 */

	public static void notifyUser(int userId, String message) {
		notifDAO.addNotification(userId, message);
	}

	
	/**
	 * Displays all notifications for a user.
	 *
	 * INPUT:
	 * - int userId : Logged-in user's ID.
	 *
	 * PROCESS:
	 * - Fetches notifications from database.
	 * - Displays message and date.
	 *
	 * OUTPUT:
	 * - Prints notification list to console.
	 * - Shows "No notifications" if empty.
	 */

	public static void showNotifications(int userId) {
		notifDAO.viewNotifications(userId);
		notifDAO.markAsRead(userId);
	}
}
