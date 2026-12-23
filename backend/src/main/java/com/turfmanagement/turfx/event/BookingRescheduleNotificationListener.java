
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
public class BookingRescheduleNotificationListener {

	private static final Logger logger = LoggerFactory.getLogger(BookingRescheduleNotificationListener.class);

	private final NotificationService notificationService;

	@Autowired
	public BookingRescheduleNotificationListener(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleBookingRescheduled(BookingRescheduledEvent event) {

		try {
			notificationService.createNotification(event.customerEmail(), "Booking Rescheduled Successfully!",
					"Your booking for " + event.turfName() + " has been rescheduled. Previous slot: " + event.oldDate()
							+ " from " + event.oldStartTime() + " to " + event.oldEndTime() + ". New slot: "
							+ event.newDate() + " from " + event.newStartTime() + " to " + event.newEndTime() + ".",
					NotificationType.BOOKING_RESCHEDULED);

			logger.info("Booking reschedule notification created for {}", event.customerEmail());

		} catch (Exception exception) {
			logger.error("Failed to create booking reschedule notification for {}", event.customerEmail(), exception);
		}
	}
}
