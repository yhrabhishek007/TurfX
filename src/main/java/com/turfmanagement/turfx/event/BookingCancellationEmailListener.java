
package com.turfmanagement.turfx.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.turfmanagement.turfx.enums.NotificationType;
import com.turfmanagement.turfx.service.EmailService;
import com.turfmanagement.turfx.service.NotificationService;

@Component
public class BookingCancellationEmailListener {

	private static final Logger logger = LoggerFactory.getLogger(BookingCancellationEmailListener.class);

	private final EmailService emailService;
	private final NotificationService notificationService;

	@Autowired
	public BookingCancellationEmailListener(EmailService emailService, NotificationService notificationService) {

		this.emailService = emailService;
		this.notificationService = notificationService;
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleBookingCancelled(BookingCancelledEvent event) {

		// Send cancellation email
		try {

			emailService.sendBookingCancelledEmail(event.customerEmail(), event.customerName(), event.turfName(),
					event.sportType(), event.location(), event.bookingDate(), event.startTime(), event.endTime(),
					event.totalAmount(), event.paymentStatus());

			logger.info("Booking cancellation email sent successfully to {}", event.customerEmail());

		} catch (Exception exception) {

			logger.error("Failed to send booking cancellation email to {}", event.customerEmail(), exception);
		}

		// Create in-app cancellation notification
		try {

			notificationService
					.createNotification(event.customerEmail(), "Booking Cancelled",
							"Your booking for " + event.turfName() + " on " + event.bookingDate() + " from "
									+ event.startTime() + " to " + event.endTime() + " has been cancelled.",
							NotificationType.BOOKING_CANCELLED);

			logger.info("Booking cancellation notification created for {}", event.customerEmail());

		} catch (Exception exception) {

			logger.error("Failed to create cancellation notification for {}", event.customerEmail(), exception);
		}
	}
}
