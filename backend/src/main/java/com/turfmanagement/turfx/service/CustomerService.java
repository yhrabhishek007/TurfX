package com.turfmanagement.turfx.service;

import java.util.List;

import com.turfmanagement.turfx.dto.LoginRequest;
import com.turfmanagement.turfx.dto.LoginResponse;
import com.turfmanagement.turfx.dto.RegisterAdminRequest;
import com.turfmanagement.turfx.dto.UpdateCustomerRequest;
import com.turfmanagement.turfx.entity.Customer;

public interface CustomerService {

	Customer registerCustomer(Customer customer);

	Customer registerAdmin(RegisterAdminRequest request);

	List<Customer> getAllCustomers();

	Customer getCustomerById(Long id, String email, boolean isAdmin);

	Customer updateCustomerById(Customer customer, Long id, String email, boolean isAdmin);

	void deleteCustomerById(Long id);

	boolean existsByEmail(String email);

	Customer getCustomerByEmail(String email);

	List<Customer> searchCustomersByName(String name);

	LoginResponse loginCustomer(LoginRequest request);

	Customer updateMyProfile(UpdateCustomerRequest request, String email);
}