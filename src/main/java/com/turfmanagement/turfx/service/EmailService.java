
package com.turfmanagement.turfx.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	private final JavaMailSender mailSender;

	@Value("${spring.mail.username}")
	private String senderEmail;

	@Autowired
	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	// Send test email
	public void sendTestEmail(String recipient) {

		SimpleMailMessage message = new SimpleMailMessage();

		message.setFrom("TurfX <" + senderEmail + ">");
		message.setTo(recipient);
		message.setSubject("Welcome to TurfX - Email Verified");

		message.setText("Hello!\n\n" + "Congratulations!\n\n"
				+ "Your TurfX email notification service is now active and working successfully.\n\n"
				+ "Thank you for choosing TurfX!\n\n" + "Team TurfX");

		mailSender.send(message);
	}

	// Send booking creation email
	public void sendBookingCreatedEmail(String recipient, String customerName, String turfName, String sportType,
			String location, LocalDate bookingDate, LocalTime startTime, LocalTime endTime, BigDecimal totalAmount) {

		SimpleMailMessage message = new SimpleMailMessage();

		message.setFrom("TurfX <" + senderEmail + ">");
		message.setTo(recipient);

		message.setSubject("TurfX - Booking Received | Payment Pending");

		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

		message.setText("Hello " + customerName + ",\n\n" +

				"Your turf booking request has been received successfully!\n\n" +

				"BOOKING DETAILS\n" + "------------------------------\n" + "Turf Name: " + turfName + "\n" + "Sport: "
				+ sportType + "\n" + "Location: " + location + "\n" + "Booking Date: "
				+ bookingDate.format(dateFormatter) + "\n" + "Start Time: " + startTime.format(timeFormatter) + "\n"
				+ "End Time: " + endTime.format(timeFormatter) + "\n" + "Total Amount: Rs. " + totalAmount + "\n\n" +

				"PAYMENT STATUS: PENDING\n\n" +

				"Please complete your payment before the payment deadline " + "to retain your booking.\n\n" +

				"Thank you for choosing TurfX!\n\n" + "Team TurfX");

		mailSender.send(message);
	}

	public void sendPaymentSuccessfulEmail(String recipient, String customerName, String turfName, String sportType,
			String location, LocalDate bookingDate, LocalTime startTime, LocalTime endTime, BigDecimal totalAmount,
			String razorpayPaymentId) {

		SimpleMailMessage message = new SimpleMailMessage();

		message.setFrom("TurfX <" + senderEmail + ">");
		message.setTo(recipient);

		message.setSubject("TurfX - Payment Successful | Booking Confirmed");

		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

		message.setText("Hello " + customerName + ",\n\n" +

				"Great news! Your payment has been received successfully.\n"
				+ "Your TurfX booking is now CONFIRMED.\n\n" +

				"BOOKING DETAILS\n" + "--------------------------------\n" + "Turf Name: " + turfName + "\n" + "Sport: "
				+ sportType + "\n" + "Location: " + location + "\n" + "Booking Date: "
				+ bookingDate.format(dateFormatter) + "\n" + "Start Time: " + startTime.format(timeFormatter) + "\n"
				+ "End Time: " + endTime.format(timeFormatter) + "\n" + "Total Amount: Rs. " + totalAmount + "\n\n" +

				"PAYMENT DETAILS\n" + "--------------------------------\n" + "Payment Status: PAID\n" + "Payment ID: "
				+ razorpayPaymentId + "\n\n" +

				"Your playing slot is secured. Get ready for the game!\n\n" +

				"Thank you for choosing TurfX!\n\n" + "Team TurfX");

		mailSender.send(message);
	}

	public void sendBookingCancelledEmail(String recipient, String customerName, String turfName, String sportType,
			String location, LocalDate bookingDate, LocalTime startTime, LocalTime endTime, BigDecimal totalAmount,
			String paymentStatus) {

		SimpleMailMessage message = new SimpleMailMessage();

		message.setFrom("TurfX <" + senderEmail + ">");
		message.setTo(recipient);

		message.setSubject("TurfX - Booking Cancelled | Cancellation Confirmation");
		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

		message.setText("Hello " + customerName + ",\n\n" +

				"Your TurfX booking has been successfully cancelled.\n\n" +

				"CANCELLED BOOKING DETAILS\n" + "--------------------------------\n" + "Turf Name: " + turfName + "\n"
				+ "Sport: " + sportType + "\n" + "Location: " + location + "\n" + "Booking Date: "
				+ bookingDate.format(dateFormatter) + "\n" + "Start Time: " + startTime.format(timeFormatter) + "\n"
				+ "End Time: " + endTime.format(timeFormatter) + "\n" + "Booking Amount: Rs. " + totalAmount + "\n\n" +

				"PAYMENT DETAILS\n" + "--------------------------------\n" + "Payment Status: " + paymentStatus + "\n\n"
				+

				"If you have already completed payment, please contact our support team "
				+ "regarding the applicable refund process.\n\n" +

				"We hope to see you again at TurfX!\n\n" + "Thank you,\n" + "Team TurfX");

		mailSender.send(message);
	}

}
