package com.turfmanagement.turfx;

import java.util.Scanner;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

	public static void main(String[] args) {

		Scanner scanner = new Scanner(System.in);

		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

		System.out.print("Enter your admin password: ");
		String password = scanner.nextLine();

		if (password.length() < 12) {
			System.out.println("Password must contain at least 12 characters.");
			scanner.close();
			return;
		}

		String hashedPassword = encoder.encode(password);

		System.out.println("\nGenerated BCrypt Hash:");
		System.out.println(hashedPassword);

		System.out.println("\nPassword Match: " + encoder.matches(password, hashedPassword));

		scanner.close();
	}
}