package com.turfmanagement.turfx.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long customerId;

	@NotBlank(message = "Customer name is required")
	@Size(min = 3, max = 100, message = "Customer name must be between 3 and 100 characters")
	@Column(nullable = false, length = 100)
	private String customerName;

	@NotBlank(message = "Email is required")
	@Email(message = "Please provide a valid email address")
	@Size(max = 100, message = "Email cannot exceed 100 characters")
	@Column(nullable = false, unique = true, length = 100)
	private String email;

	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^[6-9][0-9]{9}$", message = "Please provide a valid 10-digit Indian mobile number")
	@Column(nullable = false, length = 15)
	private String phone;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@NotBlank(message = "Password is required")
	@Column(nullable = false)
	private String passwordHash;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@Column(nullable = false, length = 20)
	private String role = "CUSTOMER";

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
@Column(name = "email_verified", nullable = false)
private boolean emailVerified = true;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	public void prePersist() {
		createdAt = LocalDateTime.now();
	}
}
