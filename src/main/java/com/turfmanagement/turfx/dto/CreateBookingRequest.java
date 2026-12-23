package com.turfmanagement.turfx.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateBookingRequest {

//	@NotNull(message = "Customer ID is required")
//	private Long customerId;

	@NotNull(message = "Turf ID is required")
	@Positive(message = "Turf ID must be greater than zero")
	private Long turfId;

	@NotNull(message = "Booking date is required")
	private LocalDate bookingDate;

	@NotNull(message = "Start time is required")
	private LocalTime startTime;

	@NotNull(message = "End time is required")
	private LocalTime endTime;
}