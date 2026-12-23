package com.turfmanagement.turfx.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.turfmanagement.turfx.dto.PaymentOrderResponse;
import com.turfmanagement.turfx.dto.VerifyPaymentRequest;
import com.turfmanagement.turfx.service.PaymentService;

@RestController
@RequestMapping("/payment")
public class PaymentController {

	private final PaymentService paymentService;

	@Autowired
	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	// Create Razorpay Order
	@PostMapping("/createOrder/{bookingId}")
	public PaymentOrderResponse createOrder(@PathVariable Long bookingId, Authentication authentication) {

		String email = authentication.getName();

		return paymentService.createOrder(bookingId, email);
	}

	// Verify Razorpay Payment
	@PostMapping("/verifyPayment")
	public ResponseEntity<String> verifyPayment(@RequestBody VerifyPaymentRequest request,
			Authentication authentication) {

		String email = authentication.getName();

		paymentService.verifyPayment(request, email);

		return ResponseEntity.ok("Payment verified successfully");
	}

	@PostMapping("/webhook")
	public ResponseEntity<String> handleWebhook(@RequestBody String payload,
			@RequestHeader("X-Razorpay-Signature") String signature) {

		paymentService.handleWebhook(payload, signature);

		return ResponseEntity.ok("Webhook processed successfully");
	}

}