
package com.turfmanagement.turfx.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String senderEmail;

    @Value("${app.mail.sender-name:TurfX}")
    private String senderName;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Common method to send emails through Gmail SMTP
    private void sendEmail(String recipient, String subject, String body) {

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

            helper.setFrom(senderEmail, senderName);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(body, false);

            mailSender.send(message);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to send email to " + recipient, e);
        }
    }

    /*
     * FUTURE UPGRADE: RESEND EMAIL IMPLEMENTATION
     *
     * Original Resend implementation is preserved here.
     * To reactivate Resend in the future, restore its imports,
     * configuration and HTTP request implementation.
     *
     * Resend API endpoint:
     * https://api.resend.com/emails
     *
     * Authentication:
     * Bearer RESEND_API_KEY
     */

    // Send test email
    public void sendTestEmail(String recipient) {

        String subject = "Welcome to TurfX - Email Verified";

        String body = "Hello!\n\n"
                + "Congratulations!\n\n"
                + "Your TurfX email notification service is now active and working successfully.\n\n"
                + "Thank you for choosing TurfX!\n\n"
                + "Team TurfX";

        sendEmail(recipient, subject, body);
    }

    // Send booking creation email
    public void sendBookingCreatedEmail(
            String recipient,
            String customerName,
            String turfName,
            String sportType,
            String location,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            BigDecimal totalAmount) {

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        String subject = "TurfX - Booking Received | Payment Pending";

        String body = "Hello " + customerName + ",\n\n"
                + "Your turf booking request has been received successfully!\n\n"
                + "BOOKING DETAILS\n"
                + "------------------------------\n"
                + "Turf Name: " + turfName + "\n"
                + "Sport: " + sportType + "\n"
                + "Location: " + location + "\n"
                + "Booking Date: " + bookingDate.format(dateFormatter) + "\n"
                + "Start Time: " + startTime.format(timeFormatter) + "\n"
                + "End Time: " + endTime.format(timeFormatter) + "\n"
                + "Total Amount: Rs. " + totalAmount + "\n\n"
                + "PAYMENT STATUS: PENDING\n\n"
                + "Please complete your payment before the payment deadline "
                + "to retain your booking.\n\n"
                + "Thank you for choosing TurfX!\n\n"
                + "Team TurfX";

        sendEmail(recipient, subject, body);
    }

    // Send payment successful email
    public void sendPaymentSuccessfulEmail(
            String recipient,
            String customerName,
            String turfName,
            String sportType,
            String location,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            BigDecimal totalAmount,
            String razorpayPaymentId) {

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        String subject = "TurfX - Payment Successful | Booking Confirmed";

        String body = "Hello " + customerName + ",\n\n"
                + "Great news! Your payment has been received successfully.\n"
                + "Your TurfX booking is now CONFIRMED.\n\n"
                + "BOOKING DETAILS\n"
                + "--------------------------------\n"
                + "Turf Name: " + turfName + "\n"
                + "Sport: " + sportType + "\n"
                + "Location: " + location + "\n"
                + "Booking Date: " + bookingDate.format(dateFormatter) + "\n"
                + "Start Time: " + startTime.format(timeFormatter) + "\n"
                + "End Time: " + endTime.format(timeFormatter) + "\n"
                + "Total Amount: Rs. " + totalAmount + "\n\n"
                + "PAYMENT DETAILS\n"
                + "--------------------------------\n"
                + "Payment Status: PAID\n"
                + "Payment ID: " + razorpayPaymentId
                + "\n\n"
                + "Your playing slot is secured. Get ready for the game!\n\n"
                + "Thank you for choosing TurfX!\n\n"
                + "Team TurfX";

        sendEmail(recipient, subject, body);
    }

    // Send booking cancelled email
    public void sendBookingCancelledEmail(
            String recipient,
            String customerName,
            String turfName,
            String sportType,
            String location,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            BigDecimal totalAmount,
            String paymentStatus) {

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        String subject = "TurfX - Booking Cancelled | Cancellation Confirmation";

        String body = "Hello " + customerName + ",\n\n"
                + "Your TurfX booking has been successfully cancelled.\n\n"
                + "CANCELLED BOOKING DETAILS\n"
                + "--------------------------------\n"
                + "Turf Name: " + turfName + "\n"
                + "Sport: " + sportType + "\n"
                + "Location: " + location + "\n"
                + "Booking Date: " + bookingDate.format(dateFormatter) + "\n"
                + "Start Time: " + startTime.format(timeFormatter) + "\n"
                + "End Time: " + endTime.format(timeFormatter) + "\n"
                + "Booking Amount: Rs. " + totalAmount + "\n\n"
                + "PAYMENT DETAILS\n"
                + "--------------------------------\n"
                + "Payment Status: " + paymentStatus
                + "\n\n"
                + "If you have already completed payment, please contact our support team "
                + "regarding the applicable refund process.\n\n"
                + "We hope to see you again at TurfX!\n\n"
                + "Thank you,\n"
                + "Team TurfX";

        sendEmail(recipient, subject, body);
    }

    // Send email verification OTP
    public void sendEmailVerificationOtp(
            String recipient,
            String customerName,
            String otp) {

        String subject = "TurfX - Verify Your Email Address";

        String body = "Hello " + customerName + ",\n\n"
                + "Welcome to TurfX!\n\n"
                + "Use the following OTP to verify your email address:\n\n"
                + "Your OTP: " + otp + "\n\n"
                + "This OTP is valid for 5 minutes.\n"
                + "Please do not share this OTP with anyone.\n\n"
                + "If you did not request this verification, please ignore this email.\n\n"
                + "Thank you for choosing TurfX!\n\n"
                + "Team TurfX";

        sendEmail(recipient, subject, body);
    }

    // Send login OTP
    public void sendLoginOtp(
            String recipient,
            String customerName,
            String otp) {

        String subject = "TurfX - Login Verification OTP";

        String body = "Hello " + customerName + ",\n\n"
                + "We received a login request for your TurfX account.\n\n"
                + "Use the following OTP to complete your login:\n\n"
                + "Your OTP: " + otp + "\n\n"
                + "This OTP is valid for 5 minutes.\n"
                + "You have a maximum of 5 verification attempts.\n\n"
                + "If you did not request this login, please ignore this email.\n\n"
                + "Thank you,\n"
                + "Team TurfX";

        sendEmail(recipient, subject, body);
    }
}
