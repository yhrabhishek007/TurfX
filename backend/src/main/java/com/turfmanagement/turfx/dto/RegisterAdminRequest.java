package com.turfmanagement.turfx.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterAdminRequest {

	@NotBlank(message = "Admin name is required")
	@Size(min = 3, max = 100)
	private String customerName;

	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email address")
	@Size(max = 100)
	private String email;

	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10-digit Indian mobile number")
	private String phone;

	@NotBlank(message = "Password is required")
	@Size(min = 12, max = 72, message = "Password must be between 12 and 72 characters")
	private String password;
}