package com.turfmanagement.turfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.context.ApplicationEventPublisher;

import com.turfmanagement.turfx.dto.CreateBookingRequest;
import com.turfmanagement.turfx.entity.Booking;
import com.turfmanagement.turfx.entity.BookingStatus;
import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.entity.PaymentStatus;
import com.turfmanagement.turfx.entity.Turf;
import com.turfmanagement.turfx.exception.BadRequestException;
import com.turfmanagement.turfx.exception.BookingConflictException;
import com.turfmanagement.turfx.exception.ResourceNotFoundException;
import com.turfmanagement.turfx.repository.BookingRepository;
import com.turfmanagement.turfx.repository.CustomerRepository;
import com.turfmanagement.turfx.repository.TurfRepository;
import com.turfmanagement.turfx.service.BookingServiceImpl;
import com.turfmanagement.turfx.entity.SportType;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

	@Mock
	private BookingRepository bookingRepository;

	@Mock
	private TurfRepository turfRepository;

	@Mock
	private CustomerRepository customerRepository;

	@Mock
	private ApplicationEventPublisher eventPublisher;

	@InjectMocks
	private BookingServiceImpl bookingService;

	@Test
	void testGetBookingByIdWithInvalidId() {

		assertThrows(BadRequestException.class, () -> {
			bookingService.getBookingById(0L, "test@example.com", false);
		});

	}

	@Test
	void testGetBookingByIdWhenBookingDoesNotExist() {

		// Arrange
		when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

		// Act and Assert
		assertThrows(ResourceNotFoundException.class, () -> {
			bookingService.getBookingById(1L, "test@example.com", false);
		});

	}

	@Test
	void testCheckAvailabilityWhenSlotIsAlreadyBooked() {

		Turf turf = createActiveTurf();
		LocalDate bookingDate = LocalDate.now().plusDays(2);

		when(turfRepository.findById(1L)).thenReturn(Optional.of(turf));

		when(bookingRepository
				.existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThan(
						1L, bookingDate, BookingStatus.BOOKED,
						LocalTime.of(12, 0), LocalTime.of(10, 0)))
				.thenReturn(true);

		boolean available = bookingService.checkAvailability(
				1L, bookingDate, LocalTime.of(10, 0), LocalTime.of(12, 0));

		assertFalse(available);
	}

	@Test
	void testCheckAvailabilityWhenSlotIsFree() {

		Turf turf = createActiveTurf();
		LocalDate bookingDate = LocalDate.now().plusDays(2);

		when(turfRepository.findById(1L)).thenReturn(Optional.of(turf));

		when(bookingRepository
				.existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThan(
						1L, bookingDate, BookingStatus.BOOKED,
						LocalTime.of(12, 0), LocalTime.of(10, 0)))
				.thenReturn(false);

		boolean available = bookingService.checkAvailability(
				1L, bookingDate, LocalTime.of(10, 0), LocalTime.of(12, 0));

		assertTrue(available);
	}

	@Test
	void testCancelBookingWhenBookingDoesNotExist() {

		when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			bookingService.cancelBooking(1L, "test@example.com", false);
		});
	}

	@Test
	void testCancelBookingSuccessfully() {

		Booking booking = new Booking();

		Customer customer = new Customer();
		customer.setEmail("test@example.com");

		booking.setCustomer(customer);
		booking.setBookingStatus(BookingStatus.BOOKED);

		Turf turf = createActiveTurf();
		turf.setTurfName("Test Turf");
		booking.setTurf(turf);

		booking.setBookingDate(LocalDate.now().plusDays(2));
		booking.setStartTime(LocalTime.of(10, 0));
		booking.setEndTime(LocalTime.of(12, 0));

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		when(bookingRepository.save(booking)).thenReturn(booking);

		Booking cancelledBooking = bookingService.cancelBooking(1L, "test@example.com", false);

		assertEquals(BookingStatus.CANCELLED, cancelledBooking.getBookingStatus());

		verify(bookingRepository).save(booking);
	}

	@Test
	void testCustomerCannotCancelAnotherCustomersBooking() {

		Booking booking = new Booking();

		Customer customer = new Customer();
		customer.setEmail("owner@example.com");

		booking.setCustomer(customer);
		booking.setBookingStatus(BookingStatus.BOOKED);

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		assertThrows(AccessDeniedException.class, () -> {
			bookingService.cancelBooking(1L, "another@example.com", false);
		});

		verify(bookingRepository, never()).save(booking);
	}

	@Test
	void testAdminCanCancelAnotherCustomersBooking() {

		Booking booking = new Booking();

		Customer customer = new Customer();
		customer.setEmail("owner@example.com");

		booking.setCustomer(customer);
		booking.setBookingStatus(BookingStatus.BOOKED);

		Turf turf = createActiveTurf();
		turf.setTurfName("Test Turf");
		booking.setTurf(turf);

		// Add these three lines
		booking.setBookingDate(LocalDate.now().plusDays(2));
		booking.setStartTime(LocalTime.of(10, 0));
		booking.setEndTime(LocalTime.of(12, 0));

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		when(bookingRepository.save(booking)).thenReturn(booking);

		Booking cancelledBooking = bookingService.cancelBooking(1L, "admin@example.com", true);

		assertEquals(BookingStatus.CANCELLED, cancelledBooking.getBookingStatus());

		verify(bookingRepository).save(booking);
	}

	@Test
	void testCannotCancelAlreadyCancelledBooking() {

		Booking booking = new Booking();

		Customer customer = new Customer();
		customer.setEmail("test@example.com");

		booking.setCustomer(customer);
		booking.setBookingStatus(BookingStatus.CANCELLED);

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		assertThrows(BookingConflictException.class, () -> {
			bookingService.cancelBooking(1L, "test@example.com", false);
		});

		verify(bookingRepository, never()).save(booking);
	}

	@Test
	void testCancelBookingWithInvalidId() {

		assertThrows(BadRequestException.class, () -> {
			bookingService.cancelBooking(0L, "test@example.com", false);
		});

		verify(bookingRepository, never()).findById(0L);
	}

	private CreateBookingRequest createValidBookingRequest() {

		CreateBookingRequest request = new CreateBookingRequest();

		request.setTurfId(1L);
		request.setBookingDate(LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY)));
		request.setStartTime(LocalTime.of(10, 0));
		request.setEndTime(LocalTime.of(12, 0));

		return request;
	}

	private Customer createCustomer() {

		Customer customer = new Customer();

		customer.setEmail("test@example.com");

		return customer;
	}

	private Turf createActiveTurf() {

		Turf turf = new Turf();

		turf.setTurfId(1L);
		turf.setIsActive(true);
		turf.setSportType(SportType.CRICKET);
		turf.setOpeningTime(LocalTime.of(6, 0));
		turf.setClosingTime(LocalTime.of(23, 0));
		turf.setWeekdayPrice(new BigDecimal("100"));
		turf.setWeekendPrice(new BigDecimal("150"));

		return turf;
	}

	private void stubCustomerAndTurf(CreateBookingRequest request) {

		when(customerRepository.findByEmail("test@example.com")).thenReturn(Optional.of(createCustomer()));

		when(turfRepository.findTurfByIdWithLock(request.getTurfId())).thenReturn(Optional.of(createActiveTurf()));
	}

	private void stubBookingOverlap(CreateBookingRequest request, boolean overlap) {

		when(bookingRepository
				.existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThan(1L,
						request.getBookingDate(), BookingStatus.BOOKED, request.getEndTime(), request.getStartTime()))
				.thenReturn(overlap);
	}

	@Test
	void testCreateBookingSuccessfully() {

		CreateBookingRequest request = createValidBookingRequest();

		stubCustomerAndTurf(request);
		stubBookingOverlap(request, false);

		when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Booking booking = bookingService.createBooking(request, "test@example.com");

		assertEquals(BookingStatus.BOOKED, booking.getBookingStatus());
		assertEquals(PaymentStatus.PENDING, booking.getPaymentStatus());
		assertEquals(new BigDecimal("200.00"), booking.getTotalAmount());
	}

	@Test
	void testCreateBookingWhenCustomerDoesNotExist() {

		CreateBookingRequest request = createValidBookingRequest();

		when(customerRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWhenTurfDoesNotExist() {

		CreateBookingRequest request = createValidBookingRequest();

		when(customerRepository.findByEmail("test@example.com")).thenReturn(Optional.of(createCustomer()));

		when(turfRepository.findTurfByIdWithLock(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWhenTurfIsInactive() {

		CreateBookingRequest request = createValidBookingRequest();

		Turf turf = createActiveTurf();
		turf.setIsActive(false);

		when(customerRepository.findByEmail("test@example.com")).thenReturn(Optional.of(createCustomer()));

		when(turfRepository.findTurfByIdWithLock(1L)).thenReturn(Optional.of(turf));

		assertThrows(BadRequestException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWithPastDate() {

		CreateBookingRequest request = createValidBookingRequest();

		request.setBookingDate(LocalDate.now().minusDays(1));

		stubCustomerAndTurf(request);

		assertThrows(BadRequestException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWithPastTime() {

		CreateBookingRequest request = createValidBookingRequest();

		request.setBookingDate(LocalDate.now());
		request.setStartTime(LocalTime.MIDNIGHT);
		request.setEndTime(LocalTime.of(2, 0));

		stubCustomerAndTurf(request);

		assertThrows(BadRequestException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingOutsideOperatingHours() {

		CreateBookingRequest request = createValidBookingRequest();

		request.setStartTime(LocalTime.of(5, 0));
		request.setEndTime(LocalTime.of(7, 0));

		stubCustomerAndTurf(request);

		assertThrows(BadRequestException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWithInvalidTimeRange() {

		CreateBookingRequest request = createValidBookingRequest();

		request.setStartTime(LocalTime.of(12, 0));
		request.setEndTime(LocalTime.of(10, 0));

		stubCustomerAndTurf(request);

		assertThrows(BadRequestException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWithLessThanOneHourDuration() {

		CreateBookingRequest request = createValidBookingRequest();

		request.setStartTime(LocalTime.of(10, 0));
		request.setEndTime(LocalTime.of(10, 30));

		stubCustomerAndTurf(request);

		assertThrows(BadRequestException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWhenSlotIsAlreadyBooked() {

		CreateBookingRequest request = createValidBookingRequest();

		stubCustomerAndTurf(request);
		stubBookingOverlap(request, true);

		assertThrows(BookingConflictException.class, () -> {
			bookingService.createBooking(request, "test@example.com");
		});
	}

	@Test
	void testCreateBookingWithWeekendPrice() {

		CreateBookingRequest request = createValidBookingRequest();

		request.setBookingDate(LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SATURDAY)));

		stubCustomerAndTurf(request);
		stubBookingOverlap(request, false);

		when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Booking booking = bookingService.createBooking(request, "test@example.com");

		assertEquals(new BigDecimal("300.00"), booking.getTotalAmount());
	}

	private Booking createExistingBookingForReschedule() {

		Booking booking = new Booking();

		booking.setCustomer(createCustomer());
		booking.setTurf(createActiveTurf());
		booking.setBookingStatus(BookingStatus.BOOKED);

		booking.setBookingDate(LocalDate.now().plusDays(2));
		booking.setStartTime(LocalTime.of(10, 0));
		booking.setEndTime(LocalTime.of(12, 0));

		return booking;
	}

	private LocalDate getNextMonday() {

		return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
	}

	private LocalDate getNextSaturday() {

		return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
	}

	private void stubRescheduleBooking(Booking booking) {

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		when(turfRepository.findTurfByIdWithLock(1L)).thenReturn(Optional.of(createActiveTurf()));
	}

	private void stubRescheduleOverlap(Long bookingId, LocalDate date, LocalTime start, LocalTime end,
			boolean overlap) {

		when(bookingRepository
				.existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThanAndBookingIdNot(
						1L, date, BookingStatus.BOOKED, end, start, bookingId))
				.thenReturn(overlap);
	}

	@Test
	void testRescheduleBookingSuccessfully() {

		Booking booking = createExistingBookingForReschedule();

		LocalDate newDate = getNextMonday();

		stubRescheduleBooking(booking);
		stubRescheduleOverlap(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0), false);

		when(bookingRepository.save(booking)).thenReturn(booking);

		Booking updatedBooking = bookingService.rescheduleBooking(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0),
				"test@example.com", false);

		assertEquals(newDate, updatedBooking.getBookingDate());
		assertEquals(LocalTime.of(10, 0), updatedBooking.getStartTime());
		assertEquals(LocalTime.of(12, 0), updatedBooking.getEndTime());
		assertEquals(new BigDecimal("200.00"), updatedBooking.getTotalAmount());

		verify(bookingRepository).save(booking);
	}

	@Test
	void testRescheduleBookingWithInvalidId() {

		assertThrows(BadRequestException.class, () -> {
			bookingService.rescheduleBooking(0L, getNextMonday(), LocalTime.of(10, 0), LocalTime.of(12, 0),
					"test@example.com", false);
		});

		verify(bookingRepository, never()).findById(0L);
	}

	@Test
	void testRescheduleBookingWhenBookingDoesNotExist() {

		when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(10, 0), LocalTime.of(12, 0),
					"test@example.com", false);
		});
	}

	@Test
	void testCustomerCannotRescheduleAnotherCustomersBooking() {

		Booking booking = createExistingBookingForReschedule();

		booking.getCustomer().setEmail("owner@example.com");

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		assertThrows(AccessDeniedException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(10, 0), LocalTime.of(12, 0),
					"another@example.com", false);
		});

		verify(turfRepository, never()).findTurfByIdWithLock(1L);
	}

	@Test
	void testAdminCanRescheduleAnotherCustomersBooking() {

		Booking booking = createExistingBookingForReschedule();

		booking.getCustomer().setEmail("owner@example.com");

		LocalDate newDate = getNextMonday();

		stubRescheduleBooking(booking);
		stubRescheduleOverlap(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0), false);

		when(bookingRepository.save(booking)).thenReturn(booking);

		Booking updatedBooking = bookingService.rescheduleBooking(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0),
				"admin@example.com", true);

		assertEquals(newDate, updatedBooking.getBookingDate());
		assertEquals(new BigDecimal("200.00"), updatedBooking.getTotalAmount());

		verify(bookingRepository).save(booking);
	}

	@Test
	void testCannotRescheduleCancelledBooking() {

		Booking booking = createExistingBookingForReschedule();

		booking.setBookingStatus(BookingStatus.CANCELLED);

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		assertThrows(BookingConflictException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(10, 0), LocalTime.of(12, 0),
					"test@example.com", false);
		});

		verify(turfRepository, never()).findTurfByIdWithLock(1L);
	}

	@Test
	void testRescheduleBookingWhenTurfDoesNotExist() {

		Booking booking = createExistingBookingForReschedule();

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		when(turfRepository.findTurfByIdWithLock(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(10, 0), LocalTime.of(12, 0),
					"test@example.com", false);
		});
	}

	@Test
	void testRescheduleBookingWhenTurfIsInactive() {

		Booking booking = createExistingBookingForReschedule();

		Turf turf = createActiveTurf();
		turf.setIsActive(false);

		when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

		when(turfRepository.findTurfByIdWithLock(1L)).thenReturn(Optional.of(turf));

		assertThrows(BadRequestException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(10, 0), LocalTime.of(12, 0),
					"test@example.com", false);
		});
	}

	@Test
	void testRescheduleBookingWithPastDate() {

		Booking booking = createExistingBookingForReschedule();

		stubRescheduleBooking(booking);

		assertThrows(BadRequestException.class, () -> {
			bookingService.rescheduleBooking(1L, LocalDate.now().minusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0),
					"test@example.com", false);
		});
	}

	@Test
	void testRescheduleBookingWithPastTime() {

		Booking booking = createExistingBookingForReschedule();

		stubRescheduleBooking(booking);

		assertThrows(BadRequestException.class, () -> {
			bookingService.rescheduleBooking(1L, LocalDate.now(), LocalTime.MIDNIGHT, LocalTime.of(2, 0),
					"test@example.com", false);
		});
	}

	@Test
	void testRescheduleBookingWithInvalidTimeRange() {

		Booking booking = createExistingBookingForReschedule();

		stubRescheduleBooking(booking);

		assertThrows(BadRequestException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(12, 0), LocalTime.of(10, 0),
					"test@example.com", false);
		});
	}

	@Test
	void testRescheduleBookingOutsideOperatingHours() {

		Booking booking = createExistingBookingForReschedule();

		stubRescheduleBooking(booking);

		assertThrows(BadRequestException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(5, 0), LocalTime.of(7, 0),
					"test@example.com", false);
		});
	}

	@Test
	void testRescheduleBookingWithLessThanOneHourDuration() {

		Booking booking = createExistingBookingForReschedule();

		stubRescheduleBooking(booking);

		assertThrows(BadRequestException.class, () -> {
			bookingService.rescheduleBooking(1L, getNextMonday(), LocalTime.of(10, 0), LocalTime.of(10, 30),
					"test@example.com", false);
		});
	}

	@Test
	void testRescheduleBookingWhenNewSlotIsAlreadyBooked() {

		Booking booking = createExistingBookingForReschedule();

		LocalDate newDate = getNextMonday();

		stubRescheduleBooking(booking);
		stubRescheduleOverlap(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0), true);

		assertThrows(BookingConflictException.class, () -> {
			bookingService.rescheduleBooking(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0), "test@example.com",
					false);
		});

		verify(bookingRepository, never()).save(booking);
	}

	@Test
	void testRescheduleBookingWithWeekendPrice() {

		Booking booking = createExistingBookingForReschedule();

		LocalDate newDate = getNextSaturday();

		stubRescheduleBooking(booking);
		stubRescheduleOverlap(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0), false);

		when(bookingRepository.save(booking)).thenReturn(booking);

		Booking updatedBooking = bookingService.rescheduleBooking(1L, newDate, LocalTime.of(10, 0), LocalTime.of(12, 0),
				"test@example.com", false);

		assertEquals(newDate, updatedBooking.getBookingDate());
		assertEquals(new BigDecimal("300.00"), updatedBooking.getTotalAmount());

		verify(bookingRepository).save(booking);
	}

}