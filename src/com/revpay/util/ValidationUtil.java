package com.revpay.util;

public class ValidationUtil {

	public static boolean isValidEmail(String email) {

		if (email == null)
			return false;

		if (!email.contains("@"))
			return false;
		if (!email.contains("."))
			return false;
		if (email.contains(" "))
			return false;

		return true;
	}

	public static boolean isValidUserType(String type) {

		if (type == null)
			return false;

		return type.equalsIgnoreCase("PERSONAL")
				|| type.equalsIgnoreCase("BUSINESS");
	}

	// Phone number must be exactly 10 digits
	public static boolean isValidPhone(String phone) {
		if (phone == null)
			return false;
		return phone.matches("\\d{10}");
	}

	// Password must be at least 8 characters
	public static boolean isValidPassword(String password) {
		if (password == null)
			return false;
		return password.length() >= 8;
	}

	public static boolean isNotEmpty(String value) {
		return value != null && !value.trim().isEmpty();
	}

}
