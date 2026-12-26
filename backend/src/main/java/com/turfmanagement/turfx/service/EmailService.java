
package com.turfmanagement.turfx.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class EmailService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();


// Resend API Configuration
@Value("${RESEND_API_KEY:}")
private String resendApiKey;

@Value("${RESEND_FROM_EMAIL:onboarding@resend.dev}")
private String senderEmail;

    // Common method to send email through Resend API
    private void sendEmail(String recipient, String subject, String body) {

        if (resendApiKey == null || resendApiKey.isBlank()) {
            throw new IllegalStateException("RESEND_API_KEY is not configured.");
        }

        try {
            Map<String, Object> emailData = Map.of(
                    "from", senderEmail,
                    "to", new String[]{recipient},
                    "subject", subject,
                    "text", body
            );

            String requestBody = objectMapper.writeValueAsString(emailData);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.resend.com/emails"))
                    .header("Authorization", "Bearer " + resendApiKey)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Resend email failed. HTTP status: "
                                + response.statusCode()
                                + ", Response: " + response.body()
                );
            }

        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to prepare email request.", e);

        } catch (IOException e) {
            throw new IllegalStateException("Unable to connect to Resend API.", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Email sending was interrupted.", e);
        }
    }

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
