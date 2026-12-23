
package com.turfmanagement.turfx.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turfmanagement.turfx.dto.CreateBookingRequest;
import com.turfmanagement.turfx.entity.Booking;
import com.turfmanagement.turfx.entity.BookingStatus;
import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.entity.PaymentStatus;
import com.turfmanagement.turfx.entity.Turf;
import com.turfmanagement.turfx.event.BookingCancelledEvent;
import com.turfmanagement.turfx.event.BookingCreatedEvent;
import com.turfmanagement.turfx.event.BookingRescheduledEvent;
import com.turfmanagement.turfx.exception.BadRequestException;
import com.turfmanagement.turfx.exception.BookingConflictException;
import com.turfmanagement.turfx.exception.ResourceNotFoundException;
import com.turfmanagement.turfx.repository.BookingRepository;
import com.turfmanagement.turfx.repository.CustomerRepository;
import com.turfmanagement.turfx.repository.TurfRepository;

@Service
public class BookingServiceImpl implements BookingService {

	private final BookingRepository bookingRepository;
	private final TurfRepository turfRepository;
	private final CustomerRepository customerRepository;
	private final ApplicationEventPublisher eventPublisher;

	private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

	@Autowired
	public BookingServiceImpl(BookingRepository bookingRepository, TurfRepository turfRepository,
			CustomerRepository customerRepository, ApplicationEventPublisher eventPublisher) {

		this.bookingRepository = bookingRepository;
		this.turfRepository = turfRepository;
		this.customerRepository = customerRepository;
		this.eventPublisher = eventPublisher;
	}

	@Transactional
	@Override
	public Booking createBooking(CreateBookingRequest request, String email) {

		// Step 1: Retrieve logged-in customer
		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		// Step 2: Retrieve turf with database lock
		Turf turf = turfRepository.findTurfByIdWithLock(request.getTurfId())
				.orElseThrow(() -> new ResourceNotFoundException("Turf not found"));

		Booking booking = new Booking();

		booking.setCustomer(customer);
		booking.setTurf(turf);
		booking.setBookingDate(request.getBookingDate());
		booking.setStartTime(request.getStartTime());
		booking.setEndTime(request.getEndTime());

		// Step 3: Check whether turf is active
		if (!Boolean.TRUE.equals(turf.getIsActive())) {
			throw new BadRequestException("This turf is currently unavailable");
		}

		// Step 4: Validate booking date
		if (booking.getBookingDate().isBefore(LocalDate.now(INDIA_ZONE))) {
			throw new BadRequestException("Booking date cannot be in the past");
		}

		// Step 5: Validate booking time
		if (booking.getBookingDate().isEqual(LocalDate.now(INDIA_ZONE))
				&& booking.getStartTime().isBefore(LocalTime.now(INDIA_ZONE))) {
			throw new BadRequestException("Cannot book a time slot in the past");
		}

		// Step 6: Get operating hours
		LocalTime openingTime = turf.getOpeningTime();
		LocalTime closingTime = turf.getClosingTime();

		LocalTime requestedStart = booking.getStartTime();
		LocalTime requestedEnd = booking.getEndTime();

		// Step 7: Validate start and end times
		if (!requestedStart.isBefore(requestedEnd)) {
			throw new BadRequestException("Start time must be before end time");
		}

		// Step 8: Validate operating hours
		if (requestedStart.isBefore(openingTime) || requestedEnd.isAfter(closingTime)) {
			throw new BadRequestException("Booking is outside operating hours");
		}

		// Step 9: Calculate duration
		long durationInMinutes = Duration.between(requestedStart, requestedEnd).toMinutes();

		if (durationInMinutes < 60) {
			throw new BadRequestException("Minimum booking duration is 1 hour");
		}

		// Step 10: Check overlapping booking
		boolean isAlreadyBooked = existsOverlappingBooking(turf.getTurfId(), booking.getBookingDate(), requestedStart,
				requestedEnd);

		if (isAlreadyBooked) {
			throw new BookingConflictException("This time slot is already booked");
		}

		// Step 11: Get booking day
		DayOfWeek day = booking.getBookingDate().getDayOfWeek();

		// Step 12: Select weekday or weekend price
		BigDecimal hourlyPrice;

		if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
			hourlyPrice = turf.getWeekendPrice();
		} else {
			hourlyPrice = turf.getWeekdayPrice();
		}

		// Step 13: Calculate total amount
		BigDecimal totalAmount = hourlyPrice.multiply(BigDecimal.valueOf(durationInMinutes))
				.divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

		booking.setTotalAmount(totalAmount);

		// Step 14: Set initial statuses
		booking.setBookingStatus(BookingStatus.BOOKED);
		booking.setPaymentStatus(PaymentStatus.PENDING);

		// Step 15: Save booking
		Booking savedBooking = bookingRepository.save(booking);

		// Step 16: Publish booking created event
		eventPublisher.publishEvent(new BookingCreatedEvent(savedBooking.getCustomer().getEmail(),
				savedBooking.getCustomer().getCustomerName(), savedBooking.getTurf().getTurfName(),
				savedBooking.getTurf().getSportType().name(), savedBooking.getTurf().getLocation(),
				savedBooking.getBookingDate(), savedBooking.getStartTime(), savedBooking.getEndTime(),
				savedBooking.getTotalAmount()));

		return savedBooking;
	}

	@Override
	public List<Booking> getAllBookings() {
		return bookingRepository.findAll();
	}

	@Override
	public Booking getBookingById(Long id, String email, boolean isAdmin) {

		if (id == null || id <= 0) {
			throw new BadRequestException("Booking ID must be greater than zero");
		}

		Booking booking = bookingRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking Id not found"));

		if (isAdmin) {
			return booking;
		}

		if (!booking.getCustomer().getEmail().equals(email)) {
			throw new org.springframework.security.access.AccessDeniedException(
					"You are not authorized to view this booking");
		}

		return booking;
	}

	@Transactional
	@Override
	public Booking cancelBooking(Long id, String email, boolean isAdmin) {

		// Step 1: Validate booking ID
		if (id == null || id <= 0) {
			throw new BadRequestException("Booking ID must be greater than zero");
		}

		// Step 2: Find booking
		Booking booking = bookingRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking Id not found"));

		// Step 3: Verify ownership
		if (!isAdmin && !booking.getCustomer().getEmail().equals(email)) {
			throw new org.springframework.security.access.AccessDeniedException(
					"You are not authorized to cancel this booking");
		}

		// Step 4: Check booking status
		if (booking.getBookingStatus() != BookingStatus.BOOKED) {
			throw new BookingConflictException("Only booked reservations can be cancelled");
		}

		// Step 5: Calculate game start date and time
		LocalDateTime gameStartDateTime = LocalDateTime.of(booking.getBookingDate(), booking.getStartTime());

		// Step 6: Get current date and time in India
		LocalDateTime currentDateTime = LocalDateTime.now(INDIA_ZONE);

		// Step 7: Prevent cancellation after game has started
		if (!currentDateTime.isBefore(gameStartDateTime)) {
			throw new BookingConflictException(
					"This booking cannot be cancelled because the game has already started or the start time has passed");
		}

		// Step 8: Cancel booking
		booking.setBookingStatus(BookingStatus.CANCELLED);

		// Step 9: Save updated booking
		Booking savedBooking = bookingRepository.save(booking);

		// Step 10: Publish cancellation event
		eventPublisher.publishEvent(new BookingCancelledEvent(savedBooking.getCustomer().getEmail(),
				savedBooking.getCustomer().getCustomerName(), savedBooking.getTurf().getTurfName(),
				savedBooking.getTurf().getSportType().name(), savedBooking.getTurf().getLocation(),
				savedBooking.getBookingDate(), savedBooking.getStartTime(), savedBooking.getEndTime(),
				savedBooking.getTotalAmount(), savedBooking.getPaymentStatus().name()));

		return savedBooking;
	}

	@Override
	public List<Booking> getBookingsByCustomerId(Long customerId, String email, boolean isAdmin) {

		if (customerId == null || customerId <= 0) {
			throw new BadRequestException("Customer ID must be greater than zero");
		}

		if (isAdmin) {
			return bookingRepository.findByCustomer_CustomerId(customerId);
		}

		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		if (!customer.getCustomerId().equals(customerId)) {
			throw new org.springframework.security.access.AccessDeniedException(
					"You are not authorized to view these bookings");
		}

		return bookingRepository.findByCustomer_CustomerId(customerId);
	}

	@Override
	public List<Booking> getBookingsByTurfId(Long turfId) {

		if (turfId == null || turfId <= 0) {
			throw new BadRequestException("Turf ID must be greater than zero");
		}

		return bookingRepository.findByTurf_TurfId(turfId);
	}

	@Override
	public boolean existsOverlappingBooking(Long turfId, LocalDate bookingDate, LocalTime requestedStart,
			LocalTime requestedEnd) {

		if (turfId == null || turfId <= 0 || bookingDate == null || requestedStart == null || requestedEnd == null) {
			throw new BadRequestException("Invalid booking details");
		}

		if (!requestedStart.isBefore(requestedEnd)) {
			throw new BadRequestException("Start time must be before end time");
		}

		return bookingRepository
				.existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThan(turfId,
						bookingDate, BookingStatus.BOOKED, requestedEnd, requestedStart);
	}

	@Override
	public boolean checkAvailability(Long turfId, LocalDate bookingDate, LocalTime requestedStart,
			LocalTime requestedEnd) {

		// Step 1: Validate parameters
		if (turfId == null || turfId <= 0 || bookingDate == null || requestedStart == null || requestedEnd == null) {
			throw new BadRequestException("Invalid availability request");
		}

		// Step 2: Retrieve turf
		Turf turf = turfRepository.findById(turfId).orElseThrow(() -> new ResourceNotFoundException("Turf not found"));

		// Step 3: Check turf active status
		if (!Boolean.TRUE.equals(turf.getIsActive())) {
			throw new BadRequestException("This turf is currently unavailable");
		}

		// Step 4: Validate booking date
		if (bookingDate.isBefore(LocalDate.now(INDIA_ZONE))) {
			throw new BadRequestException("Booking date cannot be in the past");
		}

		// Step 5: Validate booking time
		if (bookingDate.isEqual(LocalDate.now(INDIA_ZONE)) && requestedStart.isBefore(LocalTime.now(INDIA_ZONE))) {
			throw new BadRequestException("Cannot book a time slot in the past");
		}

		// Step 6: Validate start and end times
		if (!requestedStart.isBefore(requestedEnd)) {
			throw new BadRequestException("Start time must be before end time");
		}

		// Step 7: Validate operating hours
		if (requestedStart.isBefore(turf.getOpeningTime()) || requestedEnd.isAfter(turf.getClosingTime())) {
			throw new BadRequestException("Booking is outside operating hours");
		}

		// Step 8: Validate minimum duration
		long durationInMinutes = Duration.between(requestedStart, requestedEnd).toMinutes();

		if (durationInMinutes < 60) {
			throw new BadRequestException("Minimum booking duration is 1 hour");
		}

		// Step 9: Check overlapping bookings
		boolean isAlreadyBooked = existsOverlappingBooking(turfId, bookingDate, requestedStart, requestedEnd);

		return !isAlreadyBooked;
	}

	@Transactional
	@Override
	public Booking rescheduleBooking(Long bookingId, LocalDate newDate, LocalTime newStartTime, LocalTime newEndTime,
			String email, boolean isAdmin) {

		// Step 1: Validate booking ID
		if (bookingId == null || bookingId <= 0) {
			throw new BadRequestException("Booking ID must be greater than zero");
		}

		// Step 2: Retrieve existing booking
		Booking booking = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new ResourceNotFoundException("Booking Id not found"));

		// Step 3: Verify ownership
		if (!isAdmin && !booking.getCustomer().getEmail().equals(email)) {
			throw new org.springframework.security.access.AccessDeniedException(
					"You are not authorized to reschedule this booking");
		}

		// Step 4: Check booking status
		if (booking.getBookingStatus() != BookingStatus.BOOKED) {
			throw new BookingConflictException("Only booked reservations can be rescheduled");
		}

		// Step 5: Capture original booking details BEFORE updating
		LocalDate oldDate = booking.getBookingDate();
		LocalTime oldStartTime = booking.getStartTime();
		LocalTime oldEndTime = booking.getEndTime();

		// Step 6: Prevent rescheduling after original game has started
		LocalDateTime oldGameStartDateTime = LocalDateTime.of(oldDate, oldStartTime);
		LocalDateTime currentDateTime = LocalDateTime.now(INDIA_ZONE);

		if (!currentDateTime.isBefore(oldGameStartDateTime)) {
			throw new BookingConflictException(
					"This booking cannot be rescheduled because the game has already started or the start time has passed");
		}

		// Step 7: Retrieve associated turf with lock
		Turf turf = turfRepository.findTurfByIdWithLock(booking.getTurf().getTurfId())
				.orElseThrow(() -> new ResourceNotFoundException("Turf not found"));

		if (!Boolean.TRUE.equals(turf.getIsActive())) {
			throw new BadRequestException("This turf is currently unavailable");
		}

		// Step 8: Validate new booking date
		if (newDate == null || newDate.isBefore(LocalDate.now(INDIA_ZONE))) {
			throw new BadRequestException("Booking date cannot be in the past");
		}

		// Step 9: Validate new booking time
		if (newStartTime == null || newEndTime == null) {
			throw new BadRequestException("Booking start time and end time are required");
		}

		if (newDate.isEqual(LocalDate.now(INDIA_ZONE)) && newStartTime.isBefore(LocalTime.now(INDIA_ZONE))) {
			throw new BadRequestException("Cannot book a time slot in the past");
		}

		// Step 10: Validate start and end times
		if (!newStartTime.isBefore(newEndTime)) {
			throw new BadRequestException("Start time must be before end time");
		}

		// Step 11: Validate operating hours
		if (newStartTime.isBefore(turf.getOpeningTime()) || newEndTime.isAfter(turf.getClosingTime())) {
			throw new BadRequestException("Booking is outside operating hours");
		}

		// Step 12: Validate minimum duration
		long durationInMinutes = Duration.between(newStartTime, newEndTime).toMinutes();

		if (durationInMinutes < 60) {
			throw new BadRequestException("Minimum booking duration is 1 hour");
		}

		// Step 13: Check overlapping bookings, excluding current booking
		boolean isAlreadyBooked = bookingRepository
				.existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThanAndBookingIdNot(
						turf.getTurfId(), newDate, BookingStatus.BOOKED, newEndTime, newStartTime, bookingId);

		if (isAlreadyBooked) {
			throw new BookingConflictException("This time slot is already booked");
		}

		// Step 14: Calculate weekday or weekend price
		DayOfWeek day = newDate.getDayOfWeek();

		BigDecimal hourlyPrice;

		if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
			hourlyPrice = turf.getWeekendPrice();
		} else {
			hourlyPrice = turf.getWeekdayPrice();
		}

		// Step 15: Calculate new total amount
		BigDecimal totalAmount = hourlyPrice.multiply(BigDecimal.valueOf(durationInMinutes))
				.divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

		// Step 16: Update booking details
		booking.setBookingDate(newDate);
		booking.setStartTime(newStartTime);
		booking.setEndTime(newEndTime);
		booking.setTotalAmount(totalAmount);

		// Step 17: Save updated booking
		Booking savedBooking = bookingRepository.save(booking);

		// Step 18: Publish rescheduled event
		eventPublisher.publishEvent(new BookingRescheduledEvent(savedBooking.getCustomer().getEmail(),
				savedBooking.getTurf().getTurfName(), oldDate, oldStartTime, oldEndTime, savedBooking.getBookingDate(),
				savedBooking.getStartTime(), savedBooking.getEndTime()));

		return savedBooking;
	}
}
