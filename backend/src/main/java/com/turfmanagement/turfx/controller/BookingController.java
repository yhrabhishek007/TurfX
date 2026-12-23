package com.turfmanagement.turfx.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turfmanagement.turfx.dto.CreateBookingRequest;
import com.turfmanagement.turfx.dto.RescheduleBookingRequest;
import com.turfmanagement.turfx.entity.Booking;
import com.turfmanagement.turfx.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/booking")
public class BookingController {

	
	private final BookingService bookingService;

	@Autowired
	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	@PostMapping("/createBooking")
	public Booking createBooking(@Valid @RequestBody CreateBookingRequest request, Authentication authentication) {

		// Get the logged-in customer's email from JWT authentication
		String email = authentication.getName();

		return bookingService.createBooking(request, email);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/getAllBookings")
	public List<Booking> getAllBookings() {
		return bookingService.getAllBookings();
	}

	@GetMapping("/getBookingById/{id}")
	public Booking getBookingById(@PathVariable Long id, Authentication authentication) {

		// Check whether the logged-in user is ADMIN
		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

		return bookingService.getBookingById(id, authentication.getName(), isAdmin);
	}

	@GetMapping("/getBookingsByCustomerId/{customerId}")
	public List<Booking> getBookingsByCustomerId(@PathVariable Long customerId, Authentication authentication) {

		// Check whether the logged-in user is ADMIN
		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

		return bookingService.getBookingsByCustomerId(customerId, authentication.getName(), isAdmin);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/getBookingsByTurfId/{turfId}")
	public List<Booking> getBookingsByTurfId(@PathVariable Long turfId) {
		return bookingService.getBookingsByTurfId(turfId);
	}

	@PatchMapping("/cancelBooking/{id}")
	public Booking cancelBooking(@PathVariable Long id, Authentication authentication) {

		// Check whether the logged-in user is ADMIN
		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

		return bookingService.cancelBooking(id, authentication.getName(), isAdmin);
	}

	@GetMapping("/checkAvailability")
	public boolean checkAvailability(@RequestParam Long turfId, @RequestParam LocalDate bookingDate,
			@RequestParam LocalTime requestedStart, @RequestParam LocalTime requestedEnd) {

		return bookingService.checkAvailability(turfId, bookingDate, requestedStart, requestedEnd);
	}

	@PutMapping("/rescheduleBooking/{bookingId}")
	public Booking rescheduleBooking(@PathVariable Long bookingId, @Valid @RequestBody RescheduleBookingRequest request,
			Authentication authentication) {

		// Check whether the logged-in user is ADMIN
		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

		return bookingService.rescheduleBooking(bookingId, request.getNewDate(), request.getNewStartTime(),
				request.getNewEndTime(), authentication.getName(), isAdmin);
	}

}
