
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
public class BookingEmailListener {

	private static final Logger logger = LoggerFactory.getLogger(BookingEmailListener.class);

	private final EmailService emailService;
	private final NotificationService notificationService;

	@Autowired
	public BookingEmailListener(EmailService emailService, NotificationService notificationService) {

		this.emailService = emailService;
		this.notificationService = notificationService;
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleBookingCreated(BookingCreatedEvent event) {

		logger.info("BOOKING CREATED EVENT RECEIVED for customer: {}", event.customerEmail());

		// Keep your existing code below.
		try {

			emailService.sendBookingCreatedEmail(event.customerEmail(), event.customerName(), event.turfName(),
					event.sportType(), event.location(), event.bookingDate(), event.startTime(), event.endTime(),
					event.totalAmount());

			logger.info("Booking creation email sent successfully to {}", event.customerEmail());

		} catch (Exception exception) {

			logger.error("Failed to send booking creation email to {}", event.customerEmail(), exception);
		}

		// Create in-app booking notification
		try {

			notificationService.createNotification(event.customerEmail(), "Booking Created Successfully!",
					"Your booking for " + event.turfName() + " on " + event.bookingDate() + " from " + event.startTime()
							+ " to " + event.endTime()
							+ " has been created. Please complete your payment to confirm it.",
					NotificationType.BOOKING_CREATED);

			logger.info("Booking notification created successfully for {}", event.customerEmail());

		} catch (Exception exception) {

			logger.error("Failed to create booking notification for {}", event.customerEmail(), exception);
		}
	}
}
