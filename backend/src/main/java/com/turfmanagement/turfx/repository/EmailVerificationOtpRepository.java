
package com.turfmanagement.turfx.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.turfmanagement.turfx.entity.EmailVerificationOtp;

@Repository
public interface EmailVerificationOtpRepository extends JpaRepository<EmailVerificationOtp, Long> {

	Optional<EmailVerificationOtp> findByCustomerCustomerId(Long customerId);

	void deleteByCustomerCustomerId(Long customerId);
}
