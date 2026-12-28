
package com.turfmanagement.turfx.event;

public record EmailVerificationOtpEmailEvent(
        String email,
        String customerName,
        String otp) {
}
