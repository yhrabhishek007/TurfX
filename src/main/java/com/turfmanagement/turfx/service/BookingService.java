package com.turfmanagement.turfx.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.turfmanagement.turfx.dto.CreateBookingRequest;
import com.turfmanagement.turfx.entity.Booking;

public interface BookingService {

	Booking createBooking(CreateBookingRequest request, String email);

	List<Booking> getAllBookings();

	Booking getBookingById(Long id, String email, boolean isAdmin);

	// Get all bookings for a particular customer
	List<Booking> getBookingsByCustomerId(Long customerId, String email, boolean isAdmin);

	// Get all bookings for a particular turf
	List<Booking> getBookingsByTurfId(Long turfId);

	// Cancel an existing booking
	Booking cancelBooking(Long id, String email, boolean isAdmin);

	boolean existsOverlappingBooking(Long turfId, LocalDate bookingDate, LocalTime requestedStart,
			LocalTime requestedEnd);

	boolean checkAvailability(Long turfId, LocalDate bookingDate, LocalTime requestedStart, LocalTime requestedEnd);

	Booking rescheduleBooking(Long bookingId, LocalDate newDate, LocalTime newStartTime, LocalTime newEndTime,
			String email, boolean isAdmin);
}
