package com.revpay.service;

import java.util.Scanner;


import com.revpay.dao.BusinessProfileDAO;
import com.revpay.dao.UserDAO;
import com.revpay.dao.WalletDAO;
import com.revpay.model.BusinessProfile;
import com.revpay.model.User;
import com.revpay.service.UserService;
import com.revpay.util.ValidationUtil;
import org.apache.log4j.Logger;
import com.revpay.util.LogUtil;


/**
 * Registers a new user in the system.
 *
 * INPUT:
 * - Scanner sc : Used to read user input from the console.
 *   Takes the following details interactively:
 *   - User Name
 *   - Email
 *   - Phone number
 *   - Password
 *   - User type (PERSONAL or BUSINESS)
 *   - Security question answer
 *
 * PROCESS:
 * - Validates all inputs (non-empty, format checks).
 * - Checks if email or phone already exists in the database.
 * - Creates a User object.
 * - Saves user data using UserDAO.
 * - Creates a wallet for the user.
 * - If user type is BUSINESS, collects and saves business details.
 *
 * OUTPUT:
 * - Prints success message with generated User ID if registration succeeds.
 * - Prints error messages if validation or registration fails.
 *
 * DATABASE INTERACTION:
 * - UserDAO.registerUser()
 * - WalletDAO.createWallet()
 * - BusinessProfileDAO.saveBusinessProfile() (only for BUSINESS users)
 */

public class AuthService {

	private static UserDAO userDAO = new UserDAO();
	private static final Logger logger = LogUtil.getLogger(AuthService.class);

	
	/**
	 * Registers a new user in the system.
	 *
	 * INPUT:
	 * - Scanner sc : Used to read user input from the console.
	 *   Takes the following details interactively:
	 *   - User Name
	 *   - Email
	 *   - Phone number
	 *   - Password
	 *   - User type (PERSONAL or BUSINESS)
	 *   - Security question answer
	 *
	 * PROCESS:
	 * - Validates all inputs (non-empty, format checks).
	 * - Checks if email or phone already exists in the database.
	 * - Creates a User object.
	 * - Saves user data using UserDAO.
	 * - Creates a wallet for the user.
	 * - If user type is BUSINESS, collects and saves business details.
	 *
	 * OUTPUT:
	 * - Prints success message with generated User ID if registration succeeds.
	 * - Prints error messages if validation or registration fails.
	 *
	 * DATABASE INTERACTION:
	 * - UserDAO.registerUser()
	 * - WalletDAO.createWallet()
	 * - BusinessProfileDAO.saveBusinessProfile() (only for BUSINESS users)
	 */

	public static void register(Scanner sc) {

		String name, email, phone, password, type;
		logger.info("User registration started");
		
		//USERNAME
		while (true) {
			System.out.print("User Name: ");
			name = sc.nextLine();

			if (ValidationUtil.isNotEmpty(name)) {
				break;
			} else {
				System.out.println("❌ User name cannot be empty");
			}
		}

		// EMAIL VALIDATION LOOP
		while (true) {
			System.out.print("Email: ");
			email = sc.nextLine();

			if (!ValidationUtil.isNotEmpty(email)) {
				System.out.println("❌ Email cannot be empty");
			} else if (!ValidationUtil.isValidEmail(email)) {
				System.out
						.println("❌ Invalid email. Email must contain @ and .");
			} else {
				break;
			}
		}
		//PHONE NUMBER LOOP
		while (true) {
			System.out.print("Phone (10 digits): ");
			phone = sc.nextLine();

			if (!ValidationUtil.isNotEmpty(phone)) {
				System.out.println("❌ Phone number cannot be empty");
			} else if (!ValidationUtil.isValidPhone(phone)) {
				System.out
						.println("❌ Invalid phone number. Enter exactly 10 digits.");
			} else {
				break;
			}
		}

		// PASSWORD VALIDATION LOOP
		while (true) {
			System.out.print("Password (minimum 8 characters): ");
			password = sc.nextLine();

			if (!ValidationUtil.isNotEmpty(password)) {
				System.out.println("❌ Password cannot be empty");
			} else if (!ValidationUtil.isValidPassword(password)) {
				System.out
						.println("❌ Invalid password. Must contain at least 8 characters.");
			} else {
				break;
			}
		}

		// USER TYPE VALIDATION LOOP
		while (true) {
			System.out.print("User Type (PERSONAL/BUSINESS): ");
			type = sc.nextLine().toUpperCase();

			if (!ValidationUtil.isNotEmpty(type)) {
				System.out.println("❌ User type cannot be empty");
			} else if (!ValidationUtil.isValidUserType(type)) {
				System.out
						.println("❌ Invalid user type. Enter PERSONAL or BUSINESS only.");
			} else {
				break;
			}
		}

		// 🔴 DUPLICATE EMAIL / PHONE CHECK (ADD HERE)
		String exists = userDAO.checkEmailOrPhoneExists(email, phone);

		if (exists.equals("EMAIL")) {
			System.out.println("Email already exists");
			return;
		}

		if (exists.equals("PHONE")) {
			System.out.println("Phone number already exists");
			return;
		}
		
		//SECURITY QUESTION
		String securityAnswer;
		while (true) {
			System.out
					.print("Security Question: What is your favorite color? ");
			securityAnswer = sc.nextLine();

			if (ValidationUtil.isNotEmpty(securityAnswer)) {
				break;
			} else {
				System.out.println("❌ Security answer cannot be empty");
			}
		}
		
		//CREATE USER OBJECT

		User user = new User(0, name, email, phone, password, type,
				securityAnswer);
		
		//SAVE USER TO DATABASE
		int userId = userDAO.registerUser(user);

		if (userId > 0) {
			//CREATE WALLET
			WalletDAO walletDAO = new WalletDAO();
			walletDAO.createWallet(userId);

			// 🔵 PHASE-2: BUSINESS DETAILS
			if (type.equals("BUSINESS")) {

				String bName, bType, taxId, address, doc;

				// 🔹 Business Name
				while (true) {
					System.out.print("Business Name: ");
					bName = sc.nextLine();

					if (ValidationUtil.isNotEmpty(bName)) {
						break;
					} else {
						System.out.println("❌ Business name cannot be empty");
					}
				}

				// 🔹 Business Type
				while (true) {
					System.out.print("Business Type: ");
					bType = sc.nextLine();

					if (ValidationUtil.isNotEmpty(bType)) {
						break;
					} else {
						System.out.println("❌ Business type cannot be empty");
					}
				}

				// 🔹 Tax ID
				while (true) {
					System.out.print("Tax ID: ");
					taxId = sc.nextLine();

					if (ValidationUtil.isNotEmpty(taxId)) {
						break;
					} else {
						System.out.println("❌ Tax ID cannot be empty");
					}
				}

				// 🔹 Address
				while (true) {
					System.out.print("Address: ");
					address = sc.nextLine();

					if (ValidationUtil.isNotEmpty(address)) {
						break;
					} else {
						System.out.println("❌ Address cannot be empty");
					}
				}

				// 🔹 Verification Document
				while (true) {
					System.out.print("Verification Document: ");
					doc = sc.nextLine();

					if (ValidationUtil.isNotEmpty(doc)) {
						break;
					} else {
						System.out
								.println("❌ Verification document cannot be empty");
					}
				}

				BusinessProfile bp = new BusinessProfile(userId, bName, bType,
						taxId, address, doc);

				BusinessProfileDAO bpDAO = new BusinessProfileDAO();
				bpDAO.saveBusinessProfile(bp);
			}

			logger.info("User registered successfully with ID: " + userId);
			System.out.println("Registration successful. User ID: " + userId);

		} else {
			logger.error("Registration failed");
			System.out.println("Registration failed");
		}

	}

	
	
	/**
	 * Authenticates an existing user and logs them into the system.
	 *
	 * INPUT:
	 * - Scanner sc : Reads login credentials from the console.
	 *   - Email OR Phone number
	 *   - Password
	 *
	 * PROCESS:
	 * - Validates credentials against the database.
	 * - Fetches the corresponding User object using UserDAO.
	 * - Determines user type (PERSONAL or BUSINESS).
	 * - Redirects user to the appropriate menu using UserService.
	 *
	 * OUTPUT:
	 * - Displays welcome message on successful login.
	 * - Displays "Invalid credentials" on failure.
	 *
	 * DATABASE INTERACTION:
	 * - UserDAO.login()
	 *
	 * FLOW:
	 * AuthService → UserDAO → UserService
	 */

	//LOGIN METHOD
	public static void login(Scanner sc) {

		System.out.print("Email or Phone: ");
		String input = sc.nextLine();

		System.out.print("Password: ");
		String pwd = sc.nextLine();
		
		// Authenticate via DAO
		User user = userDAO.login(input, pwd);

		if (user != null) {
			logger.info("User login successful: " + user.getUserId());
			System.out.println("Login successful. Welcome "
					+ user.getFullName());
			UserService.userMenu(sc, user);
		} else {
			logger.warn("Invalid login attempt with input: " + input);
			System.out.println("Invalid credentials");
		}
	}

	
	
	
	/**
	 * Allows a user to reset their password using a security question.
	 *
	 * INPUT:
	 * - Scanner sc : Reads input from the console.
	 *   - User ID or Phone number
	 *   - Security question answer
	 *   - New password
	 *
	 * PROCESS:
	 * - Verifies if the user exists.
	 * - Fetches stored security answer from the database.
	 * - Compares user-provided answer with stored answer.
	 * - Validates new password.
	 * - Updates password in the database.
	 *
	 * OUTPUT:
	 * - Confirms password update on success.
	 * - Displays appropriate error messages on failure.
	 *
	 * DATABASE INTERACTION:
	 * - UserDAO.findUserIdForPasswordReset()
	 * - UserDAO.getSecurityAnswerByUser()
	 * - UserDAO.resetPassword()
	 */

	public static void forgotPassword(Scanner sc) {

		UserDAO userDAO = new UserDAO();

		System.out.print("Enter User ID or Phone Number: ");
		String input = sc.nextLine();
		
		//Identify user
		int userId = userDAO.findUserIdForPasswordReset(input);

		// THIS IS THE CHECK YOU ARE ASKING ABOUT
		if (userId == 0) {
			System.out.println("User does not exist");
			return;
		}
		// 🔐 SECURITY QUESTION VERIFICATION
		System.out.print("Security Question: What is your favorite color? ");
		String answer = sc.nextLine();

		
		// Fetch stored answer from DB
		String actualAnswer = userDAO.getSecurityAnswerByUser(userId);

		// NEW CHECK (VERY IMPORTANT)
		if (actualAnswer == null) {
			System.out.println("System busy. Please try again later.");
			return;
		}

		//  ACTUAL SECURITY CHECK
		if (!answer.equalsIgnoreCase(actualAnswer)) {
			System.out.println("Incorrect security answer");
			return;
		}

		String newPassword;
		while (true) {
			System.out.print("Enter New Password (minimum 8 characters): ");
			newPassword = sc.nextLine();

			if (ValidationUtil.isValidPassword(newPassword)) {
				break;
			} else {
				System.out
						.println("Invalid password. Must contain at least 8 characters.");
			}
		}

		userDAO.resetPassword(userId, newPassword);

		System.out.println("Password updated successfully");
	}

}
