
package com.turfmanagement.turfx.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record PaymentSuccessfulEvent(

        String customerEmail,
        String customerName,
        String turfName,
        String sportType,
        String location,
        LocalDate bookingDate,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal totalAmount,
        String razorpayPaymentId

) {}
