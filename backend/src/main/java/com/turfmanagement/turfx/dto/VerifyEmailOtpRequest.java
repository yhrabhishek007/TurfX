
package com.turfmanagement.turfx.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class VerifyEmailOtpRequest {

	@NotBlank(message = "Email is required")
	@Email(message = "Please provide a valid email address")
	private String email;

	@NotBlank(message = "OTP is required")
	@Pattern(regexp = "^[0-9]{6}$", message = "OTP must contain exactly 6 digits")
	private String otp;
}
