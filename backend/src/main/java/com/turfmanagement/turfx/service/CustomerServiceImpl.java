
package com.turfmanagement.turfx.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turfmanagement.turfx.dto.LoginRequest;
import com.turfmanagement.turfx.dto.LoginResponse;
import com.turfmanagement.turfx.dto.LoginResult;
import com.turfmanagement.turfx.dto.RegisterAdminRequest;
import com.turfmanagement.turfx.dto.RegistrationResponse;
import com.turfmanagement.turfx.dto.ResendEmailOtpRequest;
import com.turfmanagement.turfx.dto.ResendLoginOtpRequest;
import com.turfmanagement.turfx.dto.UpdateCustomerRequest;
import com.turfmanagement.turfx.dto.VerifyEmailOtpRequest;
import com.turfmanagement.turfx.dto.VerifyLoginOtpRequest;
import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.entity.EmailVerificationOtp;
import com.turfmanagement.turfx.entity.LoginOtp;
import com.turfmanagement.turfx.exception.BadRequestException;
import com.turfmanagement.turfx.exception.BookingConflictException;
import com.turfmanagement.turfx.exception.ResourceNotFoundException;
import com.turfmanagement.turfx.repository.BookingRepository;
import com.turfmanagement.turfx.repository.CustomerRepository;
import com.turfmanagement.turfx.repository.EmailVerificationOtpRepository;
import com.turfmanagement.turfx.repository.LoginOtpRepository;
import com.turfmanagement.turfx.security.JwtService;
import com.turfmanagement.turfx.event.LoginOtpEmailEvent;
import com.turfmanagement.turfx.event.EmailVerificationOtpEmailEvent;

@Service
public class CustomerServiceImpl implements CustomerService {

	private final CustomerRepository customerRepository;
	private final BookingRepository bookingRepository;
	private final PasswordEncoder passwordEncoder;
	private final EmailVerificationOtpRepository otpRepository;
	private final LoginOtpRepository loginOtpRepository;
	private final JwtService jwtService;
	private final ApplicationEventPublisher eventPublisher;

	private final SecureRandom secureRandom = new SecureRandom();

	@Autowired
	public CustomerServiceImpl(
			CustomerRepository customerRepository,
			BookingRepository bookingRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			EmailVerificationOtpRepository otpRepository,
			LoginOtpRepository loginOtpRepository,
			ApplicationEventPublisher eventPublisher) {

		this.customerRepository = customerRepository;
		this.bookingRepository = bookingRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.otpRepository = otpRepository;
		this.loginOtpRepository = loginOtpRepository;
		this.eventPublisher = eventPublisher;
	}

	@Value("${app.jwt.expiration}")
	private long jwtExpiration;

	private static final int OTP_LENGTH = 6;
	private static final int OTP_EXPIRY_MINUTES = 5;
	private static final int OTP_RESEND_COOLDOWN_SECONDS = 60;
	private static final int MAX_OTP_ATTEMPTS = 5;

	private String generateOtp() {
		return String.format("%0" + OTP_LENGTH + "d",
				secureRandom.nextInt(1_000_000));
	}

	private String generateChallengeToken() {
		return UUID.randomUUID().toString();
	}

	@Override
	@Transactional
	public RegistrationResponse registerCustomer(Customer customer) {

		// 1. Check whether the email is already registered.
		if (customerRepository.existsByEmail(customer.getEmail())) {
			throw new BookingConflictException("Email is already registered");
		}

		// 2. Ensure the database generates a fresh customer ID.
		customer.setCustomerId(null);

		// 3. Assign customer role and securely hash the password.
		customer.setRole("CUSTOMER");
		customer.setPasswordHash(
				passwordEncoder.encode(customer.getPasswordHash()));

		// 4. New customers must verify their email.
		customer.setEmailVerified(false);

		// 5. Save the unverified customer.
		Customer savedCustomer = customerRepository.save(customer);

		// 6. Generate the email verification OTP.
		String otp = generateOtp();

		EmailVerificationOtp otpRecord = new EmailVerificationOtp();
		otpRecord.setCustomer(savedCustomer);
		otpRecord.setOtpHash(passwordEncoder.encode(otp));
		otpRecord.setExpiresAt(
				LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
		otpRecord.setAttempts(0);
		otpRecord.setLastSentAt(LocalDateTime.now());

		// 7. Save the OTP.
		otpRepository.save(otpRecord);

		// 8. Send the OTP to the customer's email.
		eventPublisher.publishEvent(
				new EmailVerificationOtpEmailEvent(
						savedCustomer.getEmail(),
						savedCustomer.getCustomerName(),
						otp));

		// 9. Return registration response.
		return new RegistrationResponse(
				"Registration successful. Please verify your email using the OTP sent to your inbox.",
				savedCustomer.getEmail());
	}

	@Override
	public List<Customer> getAllCustomers() {
		return customerRepository.findAll();
	}

	@Override
	public RegistrationResponse verifyEmailOtp(VerifyEmailOtpRequest request) {

		Customer customer = customerRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		if (customer.isEmailVerified()) {
			throw new BadRequestException("Email is already verified");
		}

		EmailVerificationOtp otpRecord = otpRepository
				.findByCustomerCustomerId(customer.getCustomerId())
				.orElseThrow(() -> new BadRequestException(
						"OTP not found. Please request a new OTP"));

		if (otpRecord.getAttempts() >= MAX_OTP_ATTEMPTS) {
			throw new BadRequestException(
					"Maximum OTP attempts exceeded. Please request a new OTP");
		}

		if (LocalDateTime.now().isAfter(otpRecord.getExpiresAt())) {
			throw new BadRequestException(
					"OTP has expired. Please request a new OTP");
		}

		if (!passwordEncoder.matches(request.getOtp(), otpRecord.getOtpHash())) {
			otpRecord.setAttempts(otpRecord.getAttempts() + 1);
			otpRepository.save(otpRecord);

			throw new BadRequestException("Invalid OTP. Please try again");
		}

		customer.setEmailVerified(true);
		customerRepository.save(customer);

		otpRepository.delete(otpRecord);

		return new RegistrationResponse(
				"Email verified successfully! You can now log in to TurfX.",
				customer.getEmail());
	}

	@Override
	@Transactional
	public RegistrationResponse resendEmailOtp(ResendEmailOtpRequest request) {

		Customer customer = customerRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		if (customer.isEmailVerified()) {
			throw new BadRequestException("Email is already verified");
		}

		EmailVerificationOtp otpRecord = otpRepository
				.findByCustomerCustomerId(customer.getCustomerId())
				.orElse(null);

		if (otpRecord != null) {

			LocalDateTime nextAllowedTime = otpRecord.getLastSentAt()
					.plusSeconds(OTP_RESEND_COOLDOWN_SECONDS);

			if (LocalDateTime.now().isBefore(nextAllowedTime)) {
				throw new BadRequestException(
						"Please wait before requesting another OTP");
			}

		} else {
			otpRecord = new EmailVerificationOtp();
			otpRecord.setCustomer(customer);
		}

		String otp = generateOtp();

		otpRecord.setOtpHash(passwordEncoder.encode(otp));
		otpRecord.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
		otpRecord.setAttempts(0);
		otpRecord.setLastSentAt(LocalDateTime.now());

		otpRepository.save(otpRecord);

		eventPublisher.publishEvent(
				new EmailVerificationOtpEmailEvent(
						customer.getEmail(),
						customer.getCustomerName(),
						otp));

		return new RegistrationResponse(
				"A new verification OTP has been sent to your email.",
				customer.getEmail());
	}

	@Override
	public Customer getCustomerById(Long id, String email, boolean isAdmin) {

		// Step 1: Validate customer ID
		if (id == null || id <= 0) {
			throw new BadRequestException("Customer ID must be greater than zero");
		}

		// Step 2: Retrieve customer from database
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		// Step 3: Allow ADMIN to view any customer
		if (isAdmin) {
			return customer;
		}

		// Step 4: Verify CUSTOMER ownership
		if (!customer.getEmail().equals(email)) {
			throw new org.springframework.security.access.AccessDeniedException(
					"You are not authorized to view this customer");
		}

		// Step 5: Return customer details
		return customer;
	}

	@Override
	public Customer updateCustomerById(Customer customer, Long id, String email, boolean isAdmin) {

		// Step 1: Validate customer ID
		if (id == null || id <= 0) {
			throw new BadRequestException("Customer ID must be greater than zero");
		}

		// Step 2: Retrieve existing customer
		Customer customerFromDb = customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		// Step 3: Verify ownership
		if (!isAdmin && !customerFromDb.getEmail().equals(email)) {
			throw new org.springframework.security.access.AccessDeniedException(
					"You are not authorized to update this customer");
		}

		// Step 4: Check duplicate email
		if (customerRepository.existsByEmailAndCustomerIdNot(customer.getEmail(), id)) {
			throw new BookingConflictException("Email is already registered with another customer");
		}

		// Step 5: Update customer details
		customerFromDb.setCustomerName(customer.getCustomerName());
		customerFromDb.setEmail(customer.getEmail());
		customerFromDb.setPhone(customer.getPhone());

		// Step 6: Prevent CUSTOMER from changing their role
		// Keep the existing database role unchanged.
		// Role is deliberately not updated from the request body.

		// Step 7: Save updated customer
		return customerRepository.save(customerFromDb);
	}

	@Override
	public void deleteCustomerById(Long id) {

		// Step 1: Validate customer ID
		if (id == null || id <= 0) {
			throw new BadRequestException("Customer ID must be greater than zero");
		}

		// Step 2: Retrieve customer
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

		// Step 3: Prevent deletion if booking history exists
		if (bookingRepository.existsByCustomer_CustomerId(id)) {
			throw new BookingConflictException("Cannot delete customer because booking history exists");
		}

		// Step 4: Delete customer
		customerRepository.delete(customer);
	}

	@Override
	public boolean existsByEmail(String email) {
		return customerRepository.existsByEmail(email);
	}

	@Override
	public Customer getCustomerByEmail(String email) {

		return customerRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
	}

	@Override
	public List<Customer> searchCustomersByName(String name) {
		return customerRepository.findByCustomerNameContainingIgnoreCase(name);
	}

	@Override
	@Transactional
	public LoginResult loginCustomer(LoginRequest request) {

		Customer customer = customerRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new BadRequestException("Invalid email or password"));

		if (!passwordEncoder.matches(request.getPassword(), customer.getPasswordHash())) {
			throw new BadRequestException("Invalid email or password");
		}

		// ADMIN accounts receive JWT immediately.
		if ("ADMIN".equals(customer.getRole())) {

			String token = jwtService.generateToken(customer.getEmail());

			return new LoginResult(
					"Login successful",
					customer.getEmail(),
					false,
					null,
					token,
					"Bearer",
					jwtExpiration / 1000,
					customer.getCustomerId(),
					customer.getCustomerName(),
					customer.getRole());
		}

		// Only CUSTOMER accounts are allowed through this login flow.
		if (!"CUSTOMER".equals(customer.getRole())) {
			throw new BadRequestException("Unauthorized user role");
		}

		if (!customer.isEmailVerified()) {
			throw new BadRequestException("Please verify your email before logging in");
		}

		// Generate login OTP.
		String otp = generateOtp();
		String challengeToken = generateChallengeToken();

		// Find the existing OTP record for this customer.
		// Create a new record only if one does not exist.
		LoginOtp otpRecord = loginOtpRepository
				.findByCustomerCustomerId(customer.getCustomerId())
				.orElseGet(() -> {
					LoginOtp newRecord = new LoginOtp();
					newRecord.setCustomer(customer);
					return newRecord;
				});

		// Update the existing or newly created OTP record.
		otpRecord.setOtpHash(passwordEncoder.encode(otp));
		otpRecord.setChallengeToken(challengeToken);
		otpRecord.setExpiresAt(
				LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
		otpRecord.setAttempts(0);
		otpRecord.setLastSentAt(LocalDateTime.now());

		loginOtpRepository.save(otpRecord);

		eventPublisher.publishEvent(
				new LoginOtpEmailEvent(
						customer.getEmail(),
						customer.getCustomerName(),
						otp));

		// No JWT is returned until OTP verification succeeds.
		return new LoginResult(
				"Login OTP sent successfully",
				customer.getEmail(),
				true,
				challengeToken,
				null,
				null,
				0,
				customer.getCustomerId(),
				customer.getCustomerName(),
				customer.getRole());
	}

	@Override
	public LoginResponse verifyLoginOtp(VerifyLoginOtpRequest request) {

		LoginOtp otpRecord = loginOtpRepository
				.findByChallengeToken(request.getChallengeToken())
				.orElseThrow(() -> new BadRequestException("Invalid login challenge"));

		Customer customer = otpRecord.getCustomer();

		if (otpRecord.getAttempts() >= MAX_OTP_ATTEMPTS) {
			loginOtpRepository.delete(otpRecord);
			throw new BadRequestException("Maximum OTP attempts exceeded. Please log in again");
		}

		if (LocalDateTime.now().isAfter(otpRecord.getExpiresAt())) {
			loginOtpRepository.delete(otpRecord);
			throw new BadRequestException("Login OTP has expired. Please log in again");
		}

		if (!passwordEncoder.matches(request.getOtp(), otpRecord.getOtpHash())) {
			otpRecord.setAttempts(otpRecord.getAttempts() + 1);
			loginOtpRepository.save(otpRecord);

			throw new BadRequestException("Invalid OTP. Please try again");
		}

		String token = jwtService.generateToken(customer.getEmail());

		loginOtpRepository.delete(otpRecord);

		return new LoginResponse(
				token,
				"Bearer",
				jwtExpiration / 1000,
				customer.getCustomerId(),
				customer.getCustomerName(),
				customer.getEmail(),
				customer.getRole());
	}

	@Override
	@Transactional
	public RegistrationResponse resendLoginOtp(ResendLoginOtpRequest request) {

		LoginOtp otpRecord = loginOtpRepository
				.findByChallengeToken(request.getChallengeToken())
				.orElseThrow(() -> new BadRequestException("Invalid login challenge"));

		if (otpRecord.getAttempts() >= MAX_OTP_ATTEMPTS
				|| LocalDateTime.now().isAfter(otpRecord.getExpiresAt())) {

			loginOtpRepository.delete(otpRecord);

			throw new BadRequestException("Login OTP expired or maximum attempts exceeded. Please log in again");
		}

		LocalDateTime nextAllowedTime = otpRecord.getLastSentAt()
				.plusSeconds(OTP_RESEND_COOLDOWN_SECONDS);

		if (LocalDateTime.now().isBefore(nextAllowedTime)) {
			throw new BadRequestException("Please wait before requesting another OTP");
		}

		Customer customer = otpRecord.getCustomer();

		String otp = generateOtp();

		otpRecord.setOtpHash(passwordEncoder.encode(otp));
		otpRecord.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
		otpRecord.setAttempts(0);
		otpRecord.setLastSentAt(LocalDateTime.now());

		loginOtpRepository.save(otpRecord);

		eventPublisher.publishEvent(
				new LoginOtpEmailEvent(
						customer.getEmail(),
						customer.getCustomerName(),
						otp));

		return new RegistrationResponse(
				"A new login OTP has been sent to your email.",
				customer.getEmail());
	}

	public String generatePasswordHash(String password) {
		return passwordEncoder.encode(password);
	}

	@Override
	public Customer updateMyProfile(UpdateCustomerRequest request, String email) {
		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
		customer.setCustomerName(request.getCustomerName());
		customer.setPhone(request.getPhone());
		return customerRepository.save(customer);
	}

	@Override
	public Customer registerAdmin(RegisterAdminRequest request) {

		// Step 1: Check whether email already exists
		if (customerRepository.existsByEmail(request.getEmail())) {
			throw new BookingConflictException("Email is already registered");
		}

		// Step 2: Create new admin
		Customer admin = new Customer();

		admin.setCustomerName(request.getCustomerName());
		admin.setEmail(request.getEmail());
		admin.setPhone(request.getPhone());

		// Step 3: Encrypt password using BCrypt
		admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));

		// Step 4: Assign ADMIN role
		admin.setRole("ADMIN");

		// Step 5: Save admin
		return customerRepository.save(admin);
	}

}
