
package com.turfmanagement.turfx.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginOtpResponse {

	private String message;
	private String email;
	private boolean otpRequired;
}
