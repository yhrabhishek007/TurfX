
package com.turfmanagement.turfx.service;

import java.math.BigDecimal;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.turfmanagement.turfx.dto.PaymentOrderResponse;
import com.turfmanagement.turfx.dto.VerifyPaymentRequest;
import com.turfmanagement.turfx.entity.Booking;
import com.turfmanagement.turfx.entity.BookingStatus;
import com.turfmanagement.turfx.entity.PaymentStatus;
import com.turfmanagement.turfx.event.PaymentSuccessfulEvent;
import com.turfmanagement.turfx.repository.BookingRepository;

@Service
public class PaymentServiceImpl implements PaymentService {

	private final RazorpayClient razorpayClient;
	private final BookingRepository bookingRepository;
	private final ApplicationEventPublisher eventPublisher;

	@Value("${razorpay.key.id}")
	private String keyId;

	@Value("${razorpay.key.secret}")
	private String keySecret;

	@Value("${razorpay.webhook.secret}")
	private String webhookSecret;

	@Autowired
	public PaymentServiceImpl(RazorpayClient razorpayClient, BookingRepository bookingRepository,
			ApplicationEventPublisher eventPublisher) {

		this.razorpayClient = razorpayClient;
		this.bookingRepository = bookingRepository;
		this.eventPublisher = eventPublisher;
	}

	// CREATE RAZORPAY ORDER
	@Override
	@Transactional
	public PaymentOrderResponse createOrder(Long bookingId, String email) {

		// 1. Find booking
		Booking booking = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new RuntimeException("Booking not found"));

		// 2. Verify ownership
		if (!booking.getCustomer().getEmail().equalsIgnoreCase(email)) {
			throw new RuntimeException("You are not authorized to pay for this booking");
		}

		// 3. Check booking status
		if (booking.getBookingStatus() != BookingStatus.BOOKED) {
			throw new RuntimeException("Booking is not active");
		}

		// 4. Check payment status
		if (booking.getPaymentStatus() != PaymentStatus.PENDING) {
			throw new RuntimeException("Payment is not pending");
		}

		try {
			// 5. Get amount from database
			BigDecimal amountInRupees = booking.getTotalAmount();

			long amountInPaise = amountInRupees.multiply(new BigDecimal("100")).longValueExact();

			if (amountInPaise <= 0) {
				throw new RuntimeException("Invalid payment amount");
			}

			// 6. Reuse an existing order if one was already created
			if (booking.getRazorpayOrderId() != null) {
				return new PaymentOrderResponse(bookingId, booking.getRazorpayOrderId(), keyId, amountInPaise, "INR");
			}

			// 7. Prepare Razorpay order
			JSONObject orderRequest = new JSONObject();

			orderRequest.put("amount", amountInPaise);
			orderRequest.put("currency", "INR");
			orderRequest.put("receipt", "booking_" + bookingId);

			// 8. Create order
			Order order = razorpayClient.orders.create(orderRequest);

			String razorpayOrderId = order.get("id");

			// 9. Save order ID
			booking.setRazorpayOrderId(razorpayOrderId);
			bookingRepository.save(booking);

			// 10. Return response
			return new PaymentOrderResponse(bookingId, razorpayOrderId, keyId, amountInPaise, "INR");

		} catch (RazorpayException e) {
			throw new RuntimeException("Failed to create Razorpay order", e);
		}
	}

	// VERIFY RAZORPAY PAYMENT
	@Override
	@Transactional
	public void verifyPayment(VerifyPaymentRequest request, String email) {

		// 1. Find booking using database lock
		Booking booking = bookingRepository.findByRazorpayOrderIdWithLock(request.getRazorpayOrderId())
				.orElseThrow(() -> new RuntimeException("Booking not found for this order"));

		// 2. Verify ownership
		if (!booking.getCustomer().getEmail().equalsIgnoreCase(email)) {
			throw new RuntimeException("You are not authorized to verify this payment");
		}

		try {
			// 3. Verify Razorpay signature
			JSONObject paymentDetails = new JSONObject();
			paymentDetails.put("razorpay_order_id", request.getRazorpayOrderId());
			paymentDetails.put("razorpay_payment_id", request.getRazorpayPaymentId());
			paymentDetails.put("razorpay_signature", request.getRazorpaySignature());

			boolean isValid = Utils.verifyPaymentSignature(paymentDetails, keySecret);

			if (!isValid) {
				throw new RuntimeException("Invalid Razorpay payment signature");
			}

			// 4. Prevent duplicate payment processing
			if (booking.getPaymentStatus() == PaymentStatus.PAID) {

				if (request.getRazorpayPaymentId().equals(booking.getRazorpayPaymentId())) {
					return;
				}

				throw new RuntimeException("Booking has already been paid");
			}

			// 5. Check booking status
			if (booking.getPaymentStatus() != PaymentStatus.PENDING) {
				throw new RuntimeException("Payment is not pending");
			}

			if (booking.getBookingStatus() != BookingStatus.BOOKED) {
				throw new RuntimeException("Booking is not active");
			}

			// 6. Fetch actual payment details from Razorpay
			Payment payment = razorpayClient.payments.fetch(request.getRazorpayPaymentId());

			// 7. Verify order association
			String actualOrderId = payment.get("order_id");

			if (!request.getRazorpayOrderId().equals(actualOrderId)
					|| !booking.getRazorpayOrderId().equals(actualOrderId)) {
				throw new RuntimeException("Payment does not belong to this booking");
			}

			// 8. Verify payment amount
			Number actualAmount = payment.get("amount");

			long expectedAmount = booking.getTotalAmount().multiply(new BigDecimal("100")).longValueExact();

			if (actualAmount.longValue() != expectedAmount) {
				throw new RuntimeException("Payment amount does not match booking amount");
			}

			// 9. Verify currency
			String currency = payment.get("currency");

			if (!"INR".equals(currency)) {
				throw new RuntimeException("Invalid payment currency");
			}

			// 10. Verify actual payment status
			String paymentStatus = payment.get("status");

			if (!"captured".equals(paymentStatus)) {
				throw new RuntimeException("Payment has not been captured yet");
			}

			// 11. Save verified payment
			booking.setRazorpayPaymentId(request.getRazorpayPaymentId());
			booking.setPaymentStatus(PaymentStatus.PAID);

			Booking savedBooking = bookingRepository.save(booking);

			// 12. Publish payment successful event
			eventPublisher.publishEvent(new PaymentSuccessfulEvent(savedBooking.getCustomer().getEmail(),
					savedBooking.getCustomer().getCustomerName(), savedBooking.getTurf().getTurfName(),
					savedBooking.getTurf().getSportType().name(), savedBooking.getTurf().getLocation(),
					savedBooking.getBookingDate(), savedBooking.getStartTime(), savedBooking.getEndTime(),
					savedBooking.getTotalAmount(), request.getRazorpayPaymentId()));

		} catch (RazorpayException e) {
			throw new RuntimeException("Payment verification failed", e);
		}
	}

	@Override
	@Transactional
	public void handleWebhook(String payload, String signature) {

		try {
			// 1. Verify webhook signature
			if (webhookSecret == null || webhookSecret.isBlank()) {
				throw new RuntimeException("Webhook secret is not configured");
			}

			boolean isValid = Utils.verifyWebhookSignature(payload, signature, webhookSecret);

			if (!isValid) {
				throw new RuntimeException("Invalid Razorpay webhook signature");
			}

			// 2. Read webhook event
			JSONObject event = new JSONObject(payload);

			String eventType = event.getString("event");

			// 3. Process only successful captured payments
			if (!"payment.captured".equals(eventType)) {
				return;
			}

			// 4. Extract payment details
			JSONObject paymentEntity = event.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity");

			String paymentId = paymentEntity.getString("id");
			String orderId = paymentEntity.getString("order_id");
			String status = paymentEntity.getString("status");
			String currency = paymentEntity.getString("currency");

			long actualAmount = paymentEntity.getLong("amount");

			// 5. Find booking with database lock
			Booking booking = bookingRepository.findByRazorpayOrderIdWithLock(orderId)
					.orElseThrow(() -> new RuntimeException("Booking not found for Razorpay order"));

			// 6. Verify payment details
			long expectedAmount = booking.getTotalAmount().multiply(new BigDecimal("100")).longValueExact();

			if (!"captured".equals(status) || !"INR".equals(currency) || actualAmount != expectedAmount) {

				throw new RuntimeException("Invalid webhook payment details");
			}

			// 7. Prevent duplicate processing
			if (booking.getPaymentStatus() == PaymentStatus.PAID) {

				if (paymentId.equals(booking.getRazorpayPaymentId())) {
					return;
				}

				throw new RuntimeException("Booking has already been paid");
			}

			// 8. Check booking status
			if (booking.getPaymentStatus() != PaymentStatus.PENDING
					|| booking.getBookingStatus() != BookingStatus.BOOKED) {

				throw new RuntimeException("Booking is not eligible for payment confirmation");
			}

			// 9. Update booking
			booking.setRazorpayPaymentId(paymentId);
			booking.setPaymentStatus(PaymentStatus.PAID);

			Booking savedBooking = bookingRepository.save(booking);

			// 10. Publish payment success event
			eventPublisher.publishEvent(new PaymentSuccessfulEvent(savedBooking.getCustomer().getEmail(),
					savedBooking.getCustomer().getCustomerName(), savedBooking.getTurf().getTurfName(),
					savedBooking.getTurf().getSportType().name(), savedBooking.getTurf().getLocation(),
					savedBooking.getBookingDate(), savedBooking.getStartTime(), savedBooking.getEndTime(),
					savedBooking.getTotalAmount(), paymentId));

		} catch (RazorpayException e) {
			throw new RuntimeException("Webhook signature verification failed", e);
		}
	}

}
