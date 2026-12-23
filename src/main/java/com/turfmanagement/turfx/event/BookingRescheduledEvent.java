
package com.turfmanagement.turfx.event;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRescheduledEvent(

		String customerEmail,

		String turfName,

		LocalDate oldDate, LocalTime oldStartTime, LocalTime oldEndTime,

		LocalDate newDate, LocalTime newStartTime, LocalTime newEndTime

) {
}
