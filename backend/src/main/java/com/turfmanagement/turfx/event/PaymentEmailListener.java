
package com.turfmanagement.turfx.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.scheduling.annotation.Async;

import com.turfmanagement.turfx.enums.NotificationType;
import com.turfmanagement.turfx.service.EmailService;
import com.turfmanagement.turfx.service.NotificationService;

@Component
public class PaymentEmailListener {

	private static final Logger logger = LoggerFactory.getLogger(PaymentEmailListener.class);

	private final EmailService emailService;
	private final NotificationService notificationService;

	@Autowired
	public PaymentEmailListener(EmailService emailService, NotificationService notificationService) {

		this.emailService = emailService;
		this.notificationService = notificationService;
	}

	@Async
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handlePaymentSuccessful(PaymentSuccessfulEvent event) {

		// Send payment confirmation email
		try {

			emailService.sendPaymentSuccessfulEmail(event.customerEmail(), event.customerName(), event.turfName(),
					event.sportType(), event.location(), event.bookingDate(), event.startTime(), event.endTime(),
					event.totalAmount(), event.razorpayPaymentId());

			logger.info("Payment confirmation email sent successfully to {}", event.customerEmail());

		} catch (Exception exception) {

			logger.error("Failed to send payment confirmation email to {}", event.customerEmail(), exception);
		}

		// Create in-app payment notification
		try {

			notificationService.createNotification(event.customerEmail(), "Payment Successful!",
					"Your payment of Rs. " + event.totalAmount() + " for " + event.turfName()
							+ " has been received successfully. Your booking is confirmed.",
					NotificationType.PAYMENT_SUCCESSFUL);

			logger.info("Payment notification created successfully for {}", event.customerEmail());

		} catch (Exception exception) {

			logger.error("Failed to create payment notification for {}", event.customerEmail(), exception);
		}
	}
}
