
package com.turfmanagement.turfx.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.turfmanagement.turfx.dto.LoginRequest;
import com.turfmanagement.turfx.dto.LoginResult;
import com.turfmanagement.turfx.dto.LoginResponse;
import com.turfmanagement.turfx.dto.RegisterAdminRequest;
import com.turfmanagement.turfx.dto.RegistrationResponse;
import com.turfmanagement.turfx.dto.ResendEmailOtpRequest;
import com.turfmanagement.turfx.dto.ResendLoginOtpRequest;
import com.turfmanagement.turfx.dto.UpdateCustomerRequest;
import com.turfmanagement.turfx.dto.VerifyEmailOtpRequest;
import com.turfmanagement.turfx.dto.VerifyLoginOtpRequest;
import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/registerCustomer")
    public RegistrationResponse registerCustomer(@Valid @RequestBody Customer customer) {
        return customerService.registerCustomer(customer);
    }

    @PostMapping("/verifyEmailOtp")
    public RegistrationResponse verifyEmailOtp(
            @Valid @RequestBody VerifyEmailOtpRequest request) {
        return customerService.verifyEmailOtp(request);
    }

    @PostMapping("/resendEmailOtp")
    public RegistrationResponse resendEmailOtp(
            @Valid @RequestBody ResendEmailOtpRequest request) {
        return customerService.resendEmailOtp(request);
    }

    @PostMapping("/verifyLoginOtp")
    public LoginResponse verifyLoginOtp(
            @Valid @RequestBody VerifyLoginOtpRequest request) {
        return customerService.verifyLoginOtp(request);
    }

    @PostMapping("/resendLoginOtp")
    public RegistrationResponse resendLoginOtp(
            @Valid @RequestBody ResendLoginOtpRequest request) {
        return customerService.resendLoginOtp(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAllCustomers")
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/getCustomerById/{id}")
    public Customer getCustomerById(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        return customerService.getCustomerById(id, authentication.getName(), isAdmin);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteCustomerById/{id}")
    public String deleteCustomerById(@PathVariable Long id) {
        customerService.deleteCustomerById(id);
        return "Customer Id Deleted Successfully";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/existsByEmail/{email}")
    public boolean existsByEmail(@PathVariable String email) {
        return customerService.existsByEmail(email);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getCustomerByEmail/{email}")
    public Customer getCustomerByEmail(@PathVariable String email) {
        return customerService.getCustomerByEmail(email);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/searchCustomersByName/{name}")
    public List<Customer> searchCustomersByName(@PathVariable String name) {
        return customerService.searchCustomersByName(name);
    }

    @PostMapping("/login")
    public LoginResult loginCustomer(@Valid @RequestBody LoginRequest request) {
        return customerService.loginCustomer(request);
    }

    @PutMapping("/updateCustomerById/{id}")
    public Customer updateCustomerById(
            @Valid @RequestBody Customer customer,
            @PathVariable Long id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        return customerService.updateCustomerById(
                customer, id, authentication.getName(), isAdmin);
    }

    @PutMapping("/updateMyProfile")
    public Customer updateMyProfile(
            @Valid @RequestBody UpdateCustomerRequest request,
            Authentication authentication) {
        return customerService.updateMyProfile(request, authentication.getName());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/registerAdmin")
    public Customer registerAdmin(@Valid @RequestBody RegisterAdminRequest request) {
        return customerService.registerAdmin(request);
    }
}
