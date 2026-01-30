package com.revpay.main;

import java.util.Scanner;

import com.revpay.service.AdminService;
import com.revpay.service.AuthService;

public class RevPayApp {

	public static void main(String[] args) {

		Scanner sc = new Scanner(System.in);

		while (true) {
			System.out.println("\n==== REV PAY ====");
			System.out.println("1. Register");
			System.out.println("2. Login");
			System.out.println("3. Forgot Password");
			System.out.println("4. Admin Login");
			System.out.println("5. Exit");
			String input = sc.nextLine();
			int choice;

			try {
				choice = Integer.parseInt(input);
			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Enter numbers only.");
				continue;
			}

			if (choice == 1) {
				AuthService.register(sc);
			} else if (choice == 2) {
				AuthService.login(sc);
			} else if (choice == 3) {
				AuthService.forgotPassword(sc);
			} else if (choice == 4) {
				AdminService.adminLogin(sc);
			} else if (choice == 5) {
				System.out.println("Thank you for using RevPay");
				break;
			} else {
				System.out.println("Invalid choice");
			}
		}

		sc.close();
	}
}
