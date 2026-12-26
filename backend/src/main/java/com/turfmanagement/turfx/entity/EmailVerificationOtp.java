package com.turfmanagement.turfx.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "email_verification_otps")
@Getter
@Setter
@NoArgsConstructor
public class EmailVerificationOtp {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long otpId;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false, unique = true)
	private Customer customer;

	@Column(nullable = false, length = 255)
	private String otpHash;

	@Column(nullable = false)
	private LocalDateTime expiresAt;

	@Column(nullable = false)
	private int attempts = 0;

	@Column(nullable = false)
	private LocalDateTime lastSentAt;

	@PrePersist
	public void prePersist() {
		if (lastSentAt == null) {
			lastSentAt = LocalDateTime.now();
		}
	}
}
