
package com.turfmanagement.turfx.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.turfmanagement.turfx.service.EmailService;

@Component
public class EmailVerificationOtpEmailListener {

    private static final Logger logger = LoggerFactory.getLogger(EmailVerificationOtpEmailListener.class);

    private final EmailService emailService;

    public EmailVerificationOtpEmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEmailVerificationOtp(
            EmailVerificationOtpEmailEvent event) {

        try {

            emailService.sendEmailVerificationOtp(
                    event.email(),
                    event.customerName(),
                    event.otp());

            logger.info("Email verification OTP sent successfully.");

        } catch (Exception exception) {

            logger.error(
                    "Failed to send email verification OTP.",
                    exception);
        }
    }
}
