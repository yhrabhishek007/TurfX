package com.turfmanagement.turfx.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.turfmanagement.turfx.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

	boolean existsByEmail(String email);

	Optional<Customer> findByEmail(String email);

	List<Customer> findByCustomerNameContainingIgnoreCase(String name);

	boolean existsByEmailAndCustomerIdNot(String email, Long customerId);
}
