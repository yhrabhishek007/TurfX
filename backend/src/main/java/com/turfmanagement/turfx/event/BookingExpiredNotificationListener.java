
package com.turfmanagement.turfx.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.turfmanagement.turfx.enums.NotificationType;
import com.turfmanagement.turfx.service.NotificationService;

@Component
public class BookingExpiredNotificationListener {

	private static final Logger logger = LoggerFactory.getLogger(BookingExpiredNotificationListener.class);

	private final NotificationService notificationService;

	@Autowired
	public BookingExpiredNotificationListener(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleBookingExpired(BookingExpiredEvent event) {

		try {
			notificationService.createNotification(event.customerEmail(), "Booking Expired",
					"Your booking for " + event.turfName() + " on " + event.bookingDate() + " from " + event.startTime()
							+ " to " + event.endTime()
							+ " has expired because payment was not completed before the deadline.",
					NotificationType.BOOKING_EXPIRED);

			logger.info("Booking expiration notification created for {}", event.customerEmail());

		} catch (Exception exception) {
			logger.error("Failed to create booking expiration notification for {}", event.customerEmail(), exception);
		}
	}
}
