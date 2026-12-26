
package com.turfmanagement.turfx.service;

import java.util.List;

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

public interface CustomerService {

    RegistrationResponse registerCustomer(Customer customer);

    RegistrationResponse verifyEmailOtp(VerifyEmailOtpRequest request);

    RegistrationResponse resendEmailOtp(ResendEmailOtpRequest request);

    Customer registerAdmin(RegisterAdminRequest request);

    List<Customer> getAllCustomers();

    Customer getCustomerById(Long id, String email, boolean isAdmin);

    Customer updateCustomerById(Customer customer, Long id, String email, boolean isAdmin);

    void deleteCustomerById(Long id);

    boolean existsByEmail(String email);

    Customer getCustomerByEmail(String email);

    List<Customer> searchCustomersByName(String name);

    LoginResult loginCustomer(LoginRequest request);

    LoginResponse verifyLoginOtp(VerifyLoginOtpRequest request);

    RegistrationResponse resendLoginOtp(ResendLoginOtpRequest request);

    Customer updateMyProfile(UpdateCustomerRequest request, String email);
}
