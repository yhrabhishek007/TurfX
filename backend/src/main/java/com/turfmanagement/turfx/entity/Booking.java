package com.turfmanagement.turfx.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long bookingId;

	@NotNull(message = "Customer is required")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@NotNull(message = "Turf is required")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "turf_id", nullable = false)
	private Turf turf;

	@NotNull(message = "Booking date is required")
	@Column(nullable = false)
	private LocalDate bookingDate;

	@NotNull(message = "Start time is required")
	@Column(nullable = false)
	private LocalTime startTime;

	@NotNull(message = "End time is required")
	@Column(nullable = false)
	private LocalTime endTime;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@NotNull(message = "Total amount is required")
	@DecimalMin(value = "0.01", message = "Total amount must be greater than zero")
	@Digits(integer = 8, fraction = 2, message = "Invalid total amount format")
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal totalAmount;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@NotNull(message = "Booking status is required")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private BookingStatus bookingStatus = BookingStatus.BOOKED;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@NotNull(message = "Payment status is required")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PaymentStatus paymentStatus = PaymentStatus.PENDING;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@JsonIgnore
	@Column(name = "razorpay_order_id", unique = true)
	private String razorpayOrderId;

	@JsonIgnore
	@Column(name = "razorpay_payment_id", unique = true)
	private String razorpayPaymentId;

	@PrePersist
	public void prePersist() {
		createdAt = LocalDateTime.now();
	}
}
