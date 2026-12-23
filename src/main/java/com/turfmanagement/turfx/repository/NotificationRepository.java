
package com.turfmanagement.turfx.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.turfmanagement.turfx.entity.Notification;
import com.turfmanagement.turfx.entity.Customer;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

	// Get all notifications of a customer, newest first
	List<Notification> findByCustomerOrderByCreatedAtDesc(Customer customer);

	// Count unread notifications
	long countByCustomerAndIsReadFalse(Customer customer);
}
