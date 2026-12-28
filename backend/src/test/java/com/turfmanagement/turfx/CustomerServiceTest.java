package com.turfmanagement.turfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.mockito.ArgumentMatchers.eq;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.context.ApplicationEventPublisher;

import com.turfmanagement.turfx.dto.LoginRequest;
import com.turfmanagement.turfx.dto.LoginResponse;
import com.turfmanagement.turfx.dto.LoginResult;
import com.turfmanagement.turfx.dto.RegistrationResponse;
import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.entity.EmailVerificationOtp;
import com.turfmanagement.turfx.event.EmailVerificationOtpEmailEvent;
import com.turfmanagement.turfx.event.LoginOtpEmailEvent;
import com.turfmanagement.turfx.exception.BadRequestException;
import com.turfmanagement.turfx.exception.BookingConflictException;
import com.turfmanagement.turfx.exception.ResourceNotFoundException;
import com.turfmanagement.turfx.repository.BookingRepository;
import com.turfmanagement.turfx.repository.CustomerRepository;
import com.turfmanagement.turfx.repository.EmailVerificationOtpRepository;
import com.turfmanagement.turfx.repository.LoginOtpRepository;
import com.turfmanagement.turfx.security.JwtService;
import com.turfmanagement.turfx.service.CustomerServiceImpl;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

	@Mock
	private CustomerRepository customerRepository;

	@Mock
	private BookingRepository bookingRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtService jwtService;

	@Mock
	private EmailVerificationOtpRepository otpRepository;

	@Mock
	private LoginOtpRepository loginOtpRepository;

	@Mock
	private ApplicationEventPublisher eventPublisher;

	@InjectMocks
	private CustomerServiceImpl customerService;

	// Helper method
	private Customer createValidCustomer() {
		Customer customer = new Customer();

		customer.setCustomerName("Abhishek");
		customer.setEmail("abhishek@gmail.com");
		customer.setPhone("9876543210");
		customer.setPasswordHash("password123");

		return customer;
	}

	// Test 1: Successful customer registration
	@Test
	void testRegisterCustomerSuccessfully() {

		Customer customer = createValidCustomer();

		when(customerRepository.existsByEmail(customer.getEmail())).thenReturn(false);

		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

		when(customerRepository.save(any(Customer.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		RegistrationResponse response = customerService.registerCustomer(customer);

		assertNotNull(response);
		assertEquals("abhishek@gmail.com", response.getEmail());
		assertTrue(response.getMessage().contains("Registration successful"));

		assertEquals("CUSTOMER", customer.getRole());
		assertFalse(customer.isEmailVerified());
		assertEquals("encodedPassword", customer.getPasswordHash());

		verify(customerRepository).existsByEmail("abhishek@gmail.com");
		verify(passwordEncoder).encode("password123");
		verify(customerRepository).save(customer);
		verify(otpRepository).save(any(EmailVerificationOtp.class));

		verify(eventPublisher).publishEvent(
				any(EmailVerificationOtpEmailEvent.class));
	}

	// Test 2: Customer role should automatically be CUSTOMER
	@Test
	void testRegisterCustomerAssignsCustomerRole() {

		Customer customer = createValidCustomer();

		when(customerRepository.existsByEmail(customer.getEmail())).thenReturn(false);
		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
		when(customerRepository.save(any(Customer.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		RegistrationResponse response = customerService.registerCustomer(customer);

		assertNotNull(response);
		assertEquals("CUSTOMER", customer.getRole());
		assertFalse(customer.isEmailVerified());
	}

	// Test 3: Password should be encoded before saving
	@Test
	void testRegisterCustomerEncodesPassword() {

		Customer customer = createValidCustomer();

		when(customerRepository.existsByEmail(customer.getEmail())).thenReturn(false);
		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
		when(customerRepository.save(any(Customer.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		customerService.registerCustomer(customer);

		ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);

		verify(customerRepository).save(captor.capture());

		Customer savedCustomer = captor.getValue();

		assertEquals("encodedPassword", savedCustomer.getPasswordHash());
		verify(passwordEncoder, times(2)).encode(anyString());
	}

	// Test 4: Duplicate email should throw BookingConflictException
	@Test
	void testRegisterCustomerWithExistingEmail() {

		Customer customer = createValidCustomer();

		when(customerRepository.existsByEmail(customer.getEmail())).thenReturn(true);

		assertThrows(BookingConflictException.class, () -> customerService.registerCustomer(customer));

		verify(customerRepository).existsByEmail("abhishek@gmail.com");

		verify(passwordEncoder, never()).encode(anyString());

		verify(customerRepository, never()).save(any(Customer.class));
	}

	// Test 5: Verify email check happens before saving
	@Test
	void testRegisterCustomerChecksEmailBeforeSaving() {

		Customer customer = createValidCustomer();

		when(customerRepository.existsByEmail(customer.getEmail())).thenReturn(false);

		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

		when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

		customerService.registerCustomer(customer);

		var inOrder = inOrder(customerRepository, passwordEncoder);

		inOrder.verify(customerRepository).existsByEmail("abhishek@gmail.com");

		verify(passwordEncoder, times(2)).encode(anyString());

		inOrder.verify(customerRepository).save(customer);
	}

	// Test 6: Successful customer login
	// Test 6: Successful customer login sends OTP
	@Test
	void testLoginCustomerSuccessfully() {

		Customer customer = createValidCustomer();
		customer.setCustomerId(1L);
		customer.setRole("CUSTOMER");
		customer.setEmailVerified(true);

		LoginRequest request = new LoginRequest();
		request.setEmail("abhishek@gmail.com");
		request.setPassword("password123");

		when(customerRepository.findByEmail("abhishek@gmail.com"))
				.thenReturn(Optional.of(customer));

		when(passwordEncoder.matches("password123", "password123"))
				.thenReturn(true);

		when(passwordEncoder.encode(anyString()))
				.thenReturn("encodedOtpHash");

		LoginResult response = customerService.loginCustomer(request);

		assertNotNull(response);
		assertTrue(response.isOtpRequired());
		assertEquals("abhishek@gmail.com", response.getEmail());
		assertNotNull(response.getChallengeToken());
		assertEquals(null, response.getToken());

		verify(eventPublisher).publishEvent(
				any(LoginOtpEmailEvent.class));

		verify(jwtService, never()).generateToken(anyString());
	}

	// Test 7: Login with email that does not exist
	@Test
	void testLoginCustomerWithInvalidEmail() {

		LoginRequest request = new LoginRequest();
		request.setEmail("wrong@gmail.com");
		request.setPassword("password123");

		when(customerRepository.findByEmail("wrong@gmail.com")).thenReturn(Optional.empty());

		assertThrows(BadRequestException.class, () -> customerService.loginCustomer(request));

		verify(passwordEncoder, never()).matches(anyString(), anyString());
		verify(jwtService, never()).generateToken(anyString());
	}

	// Test 8: Login with incorrect password
	@Test
	void testLoginCustomerWithIncorrectPassword() {

		Customer customer = createValidCustomer();

		LoginRequest request = new LoginRequest();
		request.setEmail("abhishek@gmail.com");
		request.setPassword("wrongPassword");

		when(customerRepository.findByEmail("abhishek@gmail.com")).thenReturn(Optional.of(customer));

		when(passwordEncoder.matches("wrongPassword", "password123")).thenReturn(false);

		assertThrows(BadRequestException.class, () -> customerService.loginCustomer(request));

		verify(jwtService, never()).generateToken(anyString());
	}

	// Test 9: Admin login generates JWT immediately
	@Test
	void testAdminLoginGeneratesJwtToken() {

		Customer customer = createValidCustomer();
		customer.setRole("ADMIN");
		customer.setCustomerId(1L);

		LoginRequest request = new LoginRequest();
		request.setEmail("abhishek@gmail.com");
		request.setPassword("password123");

		when(customerRepository.findByEmail("abhishek@gmail.com"))
				.thenReturn(Optional.of(customer));

		when(passwordEncoder.matches("password123", "password123"))
				.thenReturn(true);

		when(jwtService.generateToken("abhishek@gmail.com"))
				.thenReturn("generated.jwt.token");

		LoginResult response = customerService.loginCustomer(request);

		assertNotNull(response);
		assertFalse(response.isOtpRequired());
		assertEquals("generated.jwt.token", response.getToken());

		verify(jwtService).generateToken("abhishek@gmail.com");
	}

	// Test 10: Admin login response should contain correct token expiry
	@Test
	void testLoginCustomerReturnsCorrectTokenExpiry() {

		Customer customer = createValidCustomer();
		customer.setRole("ADMIN");

		LoginRequest request = new LoginRequest();
		request.setEmail("abhishek@gmail.com");
		request.setPassword("password123");

		when(customerRepository.findByEmail("abhishek@gmail.com"))
				.thenReturn(Optional.of(customer));

		when(passwordEncoder.matches("password123", "password123"))
				.thenReturn(true);

		when(jwtService.generateToken("abhishek@gmail.com"))
				.thenReturn("generated.jwt.token");

		ReflectionTestUtils.setField(customerService, "jwtExpiration", 86400000L);

		LoginResult response = customerService.loginCustomer(request);

		assertEquals(86400L, response.getExpiresIn());
		assertEquals("generated.jwt.token", response.getToken());
	}

	// Test 11: Get all customers successfully
	@Test
	void testGetAllCustomersSuccessfully() {

		List<Customer> customers = List.of(createValidCustomer(), createValidCustomer());

		when(customerRepository.findAll()).thenReturn(customers);

		List<Customer> result = customerService.getAllCustomers();

		assertNotNull(result);
		assertEquals(2, result.size());

		verify(customerRepository).findAll();
	}

	// Test 12: Customer can retrieve their own profile
	@Test
	void testGetCustomerByIdSuccessfully() {

		Customer customer = createValidCustomer();
		customer.setCustomerId(1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

		Customer result = customerService.getCustomerById(1L, "abhishek@gmail.com", false);

		assertNotNull(result);
		assertEquals(1L, result.getCustomerId());
		assertEquals("abhishek@gmail.com", result.getEmail());

		verify(customerRepository).findById(1L);
	}

	// Test 13: Admin can retrieve any customer's profile
	@Test
	void testAdminCanGetAnyCustomerById() {

		Customer customer = createValidCustomer();
		customer.setCustomerId(1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

		Customer result = customerService.getCustomerById(1L, "admin@gmail.com", true);

		assertNotNull(result);
		assertEquals("abhishek@gmail.com", result.getEmail());
	}

	// Test 14: Invalid customer ID
	@Test
	void testGetCustomerByIdWithInvalidId() {

		assertThrows(BadRequestException.class, () -> customerService.getCustomerById(0L, "abhishek@gmail.com", false));

		verify(customerRepository, never()).findById(anyLong());
	}

	// Test 15: Customer not found
	@Test
	void testGetCustomerByIdWhenCustomerNotFound() {

		when(customerRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> customerService.getCustomerById(100L, "abhishek@gmail.com", false));
	}

	// Test 16: Customer cannot access another customer's profile
	@Test
	void testCustomerCannotAccessAnotherCustomersProfile() {

		Customer customer = createValidCustomer();
		customer.setCustomerId(1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

		assertThrows(org.springframework.security.access.AccessDeniedException.class,
				() -> customerService.getCustomerById(1L, "another@gmail.com", false));
	}

	// Test 17: Successfully update customer details
	@Test
	void testUpdateCustomerSuccessfully() {

		Customer existingCustomer = createValidCustomer();
		existingCustomer.setCustomerId(1L);
		existingCustomer.setRole("CUSTOMER");

		Customer updatedCustomer = createValidCustomer();
		updatedCustomer.setCustomerName("Abhishek Updated");
		updatedCustomer.setEmail("updated@gmail.com");
		updatedCustomer.setPhone("9876543211");

		when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));

		when(customerRepository.existsByEmailAndCustomerIdNot("updated@gmail.com", 1L)).thenReturn(false);

		when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Customer result = customerService.updateCustomerById(updatedCustomer, 1L, "abhishek@gmail.com", false);

		assertEquals("Abhishek Updated", result.getCustomerName());
		assertEquals("updated@gmail.com", result.getEmail());
		assertEquals("9876543211", result.getPhone());

		verify(customerRepository).save(existingCustomer);
	}

	// Test 18: Update with invalid customer ID
	@Test
	void testUpdateCustomerWithInvalidId() {

		Customer customer = createValidCustomer();

		assertThrows(BadRequestException.class,
				() -> customerService.updateCustomerById(customer, 0L, "abhishek@gmail.com", false));

		verify(customerRepository, never()).findById(anyLong());
	}

	// Test 19: Customer not found during update
	@Test
	void testUpdateCustomerWhenCustomerNotFound() {

		Customer customer = createValidCustomer();

		when(customerRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> customerService.updateCustomerById(customer, 100L, "abhishek@gmail.com", false));
	}

	// Test 20: Customer cannot update another customer's profile
	@Test
	void testCustomerCannotUpdateAnotherCustomersProfile() {

		Customer existingCustomer = createValidCustomer();
		existingCustomer.setCustomerId(1L);

		Customer updatedCustomer = createValidCustomer();

		when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));

		assertThrows(org.springframework.security.access.AccessDeniedException.class,
				() -> customerService.updateCustomerById(updatedCustomer, 1L, "another@gmail.com", false));

		verify(customerRepository, never()).save(any(Customer.class));
	}

	// Test 21: Admin can update any customer's profile
	@Test
	void testAdminCanUpdateAnyCustomer() {

		Customer existingCustomer = createValidCustomer();
		existingCustomer.setCustomerId(1L);
		existingCustomer.setRole("CUSTOMER");

		Customer updatedCustomer = createValidCustomer();
		updatedCustomer.setCustomerName("Updated By Admin");
		updatedCustomer.setEmail("newemail@gmail.com");

		when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));

		when(customerRepository.existsByEmailAndCustomerIdNot("newemail@gmail.com", 1L)).thenReturn(false);

		when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Customer result = customerService.updateCustomerById(updatedCustomer, 1L, "admin@gmail.com", true);

		assertEquals("Updated By Admin", result.getCustomerName());
		assertEquals("newemail@gmail.com", result.getEmail());
	}

	// Test 22: Prevent updating with another customer's email
	@Test
	void testUpdateCustomerWithDuplicateEmail() {

		Customer existingCustomer = createValidCustomer();
		existingCustomer.setCustomerId(1L);

		Customer updatedCustomer = createValidCustomer();
		updatedCustomer.setEmail("existing@gmail.com");

		when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));

		when(customerRepository.existsByEmailAndCustomerIdNot("existing@gmail.com", 1L)).thenReturn(true);

		assertThrows(BookingConflictException.class,
				() -> customerService.updateCustomerById(updatedCustomer, 1L, "abhishek@gmail.com", false));

		verify(customerRepository, never()).save(any(Customer.class));
	}

	// Test 23: Customer role must remain unchanged after update
	@Test
	void testUpdateCustomerCannotChangeRole() {

		Customer existingCustomer = createValidCustomer();
		existingCustomer.setCustomerId(1L);
		existingCustomer.setRole("CUSTOMER");

		Customer updatedCustomer = createValidCustomer();
		updatedCustomer.setRole("ADMIN");

		when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));

		when(customerRepository.existsByEmailAndCustomerIdNot("abhishek@gmail.com", 1L)).thenReturn(false);

		when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Customer result = customerService.updateCustomerById(updatedCustomer, 1L, "abhishek@gmail.com", false);

		assertEquals("CUSTOMER", result.getRole());
	}

	// Test 24: Successfully delete customer
	@Test
	void testDeleteCustomerSuccessfully() {

		Customer customer = createValidCustomer();
		customer.setCustomerId(1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

		when(bookingRepository.existsByCustomer_CustomerId(1L)).thenReturn(false);

		customerService.deleteCustomerById(1L);

		verify(customerRepository).delete(customer);
	}

	// Test 25: Delete customer with invalid ID
	@Test
	void testDeleteCustomerWithInvalidId() {

		assertThrows(BadRequestException.class, () -> customerService.deleteCustomerById(0L));

		verify(customerRepository, never()).findById(anyLong());
	}

	// Test 26: Delete customer who does not exist
	@Test
	void testDeleteCustomerWhenNotFound() {

		when(customerRepository.findById(100L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> customerService.deleteCustomerById(100L));

		verify(customerRepository, never()).delete(any(Customer.class));
	}

	// Test 27: Prevent deletion when booking history exists
	@Test
	void testDeleteCustomerWithExistingBookings() {

		Customer customer = createValidCustomer();
		customer.setCustomerId(1L);

		when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

		when(bookingRepository.existsByCustomer_CustomerId(1L)).thenReturn(true);

		assertThrows(BookingConflictException.class, () -> customerService.deleteCustomerById(1L));

		verify(customerRepository, never()).delete(any(Customer.class));
	}

	// Test 28: Check whether email exists
	@Test
	void testExistsByEmailReturnsTrue() {

		when(customerRepository.existsByEmail("abhishek@gmail.com")).thenReturn(true);

		boolean result = customerService.existsByEmail("abhishek@gmail.com");

		assertTrue(result);

		verify(customerRepository).existsByEmail("abhishek@gmail.com");
	}

	// Test 29: Check whether email does not exist
	@Test
	void testExistsByEmailReturnsFalse() {

		when(customerRepository.existsByEmail("new@gmail.com")).thenReturn(false);

		boolean result = customerService.existsByEmail("new@gmail.com");

		assertFalse(result);

		verify(customerRepository).existsByEmail("new@gmail.com");
	}

	// Test 30: Get customer by email successfully
	@Test
	void testGetCustomerByEmailSuccessfully() {

		Customer customer = createValidCustomer();

		when(customerRepository.findByEmail("abhishek@gmail.com")).thenReturn(Optional.of(customer));

		Customer result = customerService.getCustomerByEmail("abhishek@gmail.com");

		assertNotNull(result);
		assertEquals("Abhishek", result.getCustomerName());
		assertEquals("abhishek@gmail.com", result.getEmail());

		verify(customerRepository).findByEmail("abhishek@gmail.com");
	}

	// Test 31: Get customer by email when customer does not exist
	@Test
	void testGetCustomerByEmailWhenNotFound() {

		when(customerRepository.findByEmail("unknown@gmail.com")).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> customerService.getCustomerByEmail("unknown@gmail.com"));
	}

	// Test 32: Search customers by name
	@Test
	void testSearchCustomersByNameSuccessfully() {

		List<Customer> customers = List.of(createValidCustomer(), createValidCustomer());

		when(customerRepository.findByCustomerNameContainingIgnoreCase("Abhi")).thenReturn(customers);

		List<Customer> result = customerService.searchCustomersByName("Abhi");

		assertNotNull(result);
		assertEquals(2, result.size());

		verify(customerRepository).findByCustomerNameContainingIgnoreCase("Abhi");
	}

	// Test 33: Generate password hash
	@Test
	void testGeneratePasswordHashSuccessfully() {

		when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

		String result = customerService.generatePasswordHash("password123");

		assertNotNull(result);
		assertEquals("encodedPassword", result);

		verify(passwordEncoder).encode("password123");
	}

}
