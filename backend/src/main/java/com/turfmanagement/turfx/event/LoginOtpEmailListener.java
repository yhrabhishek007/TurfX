
package com.turfmanagement.turfx.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.turfmanagement.turfx.service.EmailService;

@Component
public class LoginOtpEmailListener {

    private static final Logger logger = LoggerFactory.getLogger(LoginOtpEmailListener.class);

    private final EmailService emailService;

    public LoginOtpEmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLoginOtpEmail(LoginOtpEmailEvent event) {

        try {

            emailService.sendLoginOtp(
                    event.email(),
                    event.customerName(),
                    event.otp());

            logger.info("Login OTP email sent successfully to customer.");

        } catch (Exception exception) {

            logger.error(
                    "Failed to send login OTP email.",
                    exception);
        }
    }
}
