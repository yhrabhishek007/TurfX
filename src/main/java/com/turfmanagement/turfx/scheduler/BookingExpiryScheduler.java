
package com.turfmanagement.turfx.scheduler;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.turfmanagement.turfx.entity.Booking;
import com.turfmanagement.turfx.entity.BookingStatus;
import com.turfmanagement.turfx.entity.PaymentStatus;
import com.turfmanagement.turfx.event.BookingExpiredEvent;
import com.turfmanagement.turfx.repository.BookingRepository;

@Component
public class BookingExpiryScheduler {

	private final BookingRepository bookingRepository;
	private final ApplicationEventPublisher eventPublisher;

	@Autowired
	public BookingExpiryScheduler(BookingRepository bookingRepository, ApplicationEventPublisher eventPublisher) {

		this.bookingRepository = bookingRepository;
		this.eventPublisher = eventPublisher;
	}

	@Scheduled(fixedRate = 60000)
	@Transactional
	public void expireUnpaidBookings() {

		LocalDateTime currentDateTime = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));

		List<Booking> pendingBookings = bookingRepository.findByBookingStatusAndPaymentStatus(BookingStatus.BOOKED,
				PaymentStatus.PENDING);

		for (Booking pendingBooking : pendingBookings) {

			// Retrieve the latest booking with a database lock
			Booking booking = bookingRepository.findByIdWithLock(pendingBooking.getBookingId()).orElse(null);

			if (booking == null) {
				continue;
			}

			// Recheck statuses after acquiring the lock
			if (booking.getBookingStatus() != BookingStatus.BOOKED
					|| booking.getPaymentStatus() != PaymentStatus.PENDING) {
				continue;
			}

			LocalDateTime gameStartDateTime = LocalDateTime.of(booking.getBookingDate(), booking.getStartTime());

			LocalDateTime paymentDeadline = gameStartDateTime.minusMinutes(30);

			if (!currentDateTime.isBefore(paymentDeadline)) {

				// Update booking status
				booking.setBookingStatus(BookingStatus.EXPIRED);

				// Save expired booking
				Booking savedBooking = bookingRepository.save(booking);

				// Publish booking expired event
				eventPublisher.publishEvent(new BookingExpiredEvent(savedBooking.getCustomer().getEmail(),
						savedBooking.getTurf().getTurfName(), savedBooking.getBookingDate(),
						savedBooking.getStartTime(), savedBooking.getEndTime()));
			}
		}
	}
}
