
package com.turfmanagement.turfx.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.turfmanagement.turfx.entity.LoginOtp;

@Repository
public interface LoginOtpRepository extends JpaRepository<LoginOtp, Long> {

	Optional<LoginOtp> findByChallengeToken(String challengeToken);

	Optional<LoginOtp> findByCustomerCustomerId(Long customerId);

	void deleteByCustomerCustomerId(Long customerId);
}
