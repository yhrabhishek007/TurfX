package com.turfmanagement.turfx.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrderResponse {

	private Long bookingId;

	private String razorpayOrderId;

	private String keyId;

	private Long amount;

	private String currency;

}