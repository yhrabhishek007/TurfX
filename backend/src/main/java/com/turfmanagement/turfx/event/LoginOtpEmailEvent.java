
package com.turfmanagement.turfx.event;

public record LoginOtpEmailEvent(
        String email,
        String customerName,
        String otp) {
}
