
package com.turfmanagement.turfx.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResult {

	private String message;
	private String email;
	private boolean otpRequired;
	private String challengeToken;

	private String token;
	private String tokenType;
	private long expiresIn;

	private Long customerId;
	private String customerName;
	private String role;
}
