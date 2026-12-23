package com.turfmanagement.turfx.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RescheduleBookingRequest {

	@NotNull(message = "New booking date is required")
	private LocalDate newDate;

	@NotNull(message = "New start time is required")
	private LocalTime newStartTime;

	@NotNull(message = "New end time is required")
	private LocalTime newEndTime;
}