
package com.turfmanagement.turfx.event;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingExpiredEvent(String customerEmail, String turfName, LocalDate bookingDate, LocalTime startTime,
		LocalTime endTime) {
}
