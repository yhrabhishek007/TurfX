package com.turfmanagement.turfx.service;

import com.turfmanagement.turfx.dto.PaymentOrderResponse;
import com.turfmanagement.turfx.dto.VerifyPaymentRequest;

public interface PaymentService {

	PaymentOrderResponse createOrder(Long bookingId, String email);

	void verifyPayment(VerifyPaymentRequest request, String email);

	void handleWebhook(String payload, String signature);
}