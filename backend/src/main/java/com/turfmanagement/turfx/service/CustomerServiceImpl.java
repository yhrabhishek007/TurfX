package com.turfmanagement.turfx.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.turfmanagement.turfx.dto.LoginRequest;
import com.turfmanagement.turfx.dto.LoginResponse;
import com.turfmanagement.turfx.dto.RegisterAdminRequest;
import com.turfmanagement.turfx.dto.UpdateCustomerRequest;
import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.exception.BadRequestException;
import com.turfmanagement.turfx.exception.BookingConflictException;
import com.turfmanagement.turfx.exception.ResourceNotFoundException;
import com.turfmanagement.turfx.repository.BookingRepository;
import com.turfmanagement.turfx.repository.CustomerRepository;
import com.turfmanagement.turfx.security.JwtService;

@Service
public class CustomerServiceImpl implements CustomerService {

	private final CustomerRepository customerRepository;
	private final BookingRepository bookingRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	@Autowired
	public CustomerServiceImpl(CustomerRepository customerRepository, BookingRepository bookingRepository,
			PasswordEncoder passwordEncoder, JwtService jwtService) {

		this.customerRepository = customerRepository;
		this.bookingRepository = bookingRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Value("${app.jwt.expiration}")
	private long jwtExpiration;

	@Override
	public Customer registerCustomer(Customer customer) {

		// Step 1: Check whether email is already registered
		if (customerRepository.existsByEmail(customer.getEmail())) {
			throw new BookingConflictException("Email is already registered");
		}

		// Step 2: Assign CUSTOMER role during public registration
		customer.setRole("CUSTOMER");

		// Step 3: Hash the customer's password before saving
		customer.setPasswordHash(passwordEncoder.encode(customer.getPasswordHash()));

		// Step 4: Save customer with hashed password
		return customerRepository.save(customer);
	}

	@Override
	public List<Customer> getAllCustomers() {
		return customerRepository.findAll();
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
	public LoginResponse loginCustomer(LoginRequest request) {

		// Step 1: Find customer using email
		Customer customer = customerRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new BadRequestException("Invalid email or password"));

		// Step 2: Verify entered password against stored BCrypt hash
		if (!passwordEncoder.matches(request.getPassword(), customer.getPasswordHash())) {
			throw new BadRequestException("Invalid email or password");
		}

		// Step 3: Generate JWT token after successful login
		String token = jwtService.generateToken(customer.getEmail());

		// Step 4: Return token and customer details
		return new LoginResponse(token, "Bearer", jwtExpiration / 1000, customer.getCustomerId(),
				customer.getCustomerName(), customer.getEmail(), customer.getRole());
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
		return null;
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
