package com.turfmanagement.turfx.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.turfmanagement.turfx.entity.Booking;
import com.turfmanagement.turfx.entity.BookingStatus;
import com.turfmanagement.turfx.entity.PaymentStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

	List<Booking> findByCustomer_CustomerId(Long customerId);

	List<Booking> findByTurf_TurfId(Long turfId);

	boolean existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThan(Long turfId,
			LocalDate bookingDate, BookingStatus bookingStatus, LocalTime requestedEnd, LocalTime requestedStart);

	boolean existsByTurf_TurfIdAndBookingDateAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThanAndBookingIdNot(
			Long turfId, LocalDate bookingDate, BookingStatus bookingStatus, LocalTime requestedEnd,
			LocalTime requestedStart, Long bookingId);

	boolean existsByTurf_TurfId(Long turfId);

	boolean existsByCustomer_CustomerId(Long customerId);

	Optional<Booking> findByRazorpayOrderId(String razorpayOrderId);

	List<Booking> findByBookingStatusAndPaymentStatus(BookingStatus bookingStatus, PaymentStatus paymentStatus);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT b FROM Booking b WHERE b.bookingId = :bookingId")
	Optional<Booking> findByIdWithLock(@Param("bookingId") Long bookingId);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT b FROM Booking b WHERE b.razorpayOrderId = :orderId")
	Optional<Booking> findByRazorpayOrderIdWithLock(
	        @Param("orderId") String orderId
	);
}
