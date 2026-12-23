
package com.turfmanagement.turfx.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.entity.Notification;
import com.turfmanagement.turfx.enums.NotificationType;
import com.turfmanagement.turfx.repository.CustomerRepository;
import com.turfmanagement.turfx.repository.NotificationRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class NotificationService {

	private final NotificationRepository notificationRepository;
	private final CustomerRepository customerRepository;

	@Autowired
	public NotificationService(NotificationRepository notificationRepository, CustomerRepository customerRepository) {

		this.notificationRepository = notificationRepository;
		this.customerRepository = customerRepository;
	}

	// Create a notification for a customer
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public Notification createNotification(String customerEmail, String title, String message,
			NotificationType notificationType) {

		Customer customer = customerRepository.findByEmail(customerEmail)
				.orElseThrow(() -> new EntityNotFoundException("Customer not found"));

		Notification notification = new Notification();

		notification.setTitle(title);
		notification.setMessage(message);
		notification.setNotificationType(notificationType);
		notification.setRead(false);
		notification.setCustomer(customer);

		return notificationRepository.save(notification);
	}

	// Get all notifications of the logged-in customer
	@Transactional(readOnly = true)
	public List<Notification> getMyNotifications(String email) {

		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new EntityNotFoundException("Customer not found"));

		return notificationRepository.findByCustomerOrderByCreatedAtDesc(customer);
	}

	// Get unread notification count
	@Transactional(readOnly = true)
	public long getUnreadCount(String email) {

		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new EntityNotFoundException("Customer not found"));

		return notificationRepository.countByCustomerAndIsReadFalse(customer);
	}

	// Mark one notification as read
	@Transactional
	public Notification markAsRead(Long notificationId, String email) {

		Notification notification = notificationRepository.findById(notificationId)
				.orElseThrow(() -> new EntityNotFoundException("Notification not found"));

		if (!notification.getCustomer().getEmail().equals(email)) {
			throw new AccessDeniedException("You are not authorized to access this notification");
		}

		notification.setRead(true);

		return notificationRepository.save(notification);
	}

	// Mark all notifications as read
	@Transactional
	public void markAllAsRead(String email) {

		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new EntityNotFoundException("Customer not found"));

		List<Notification> notifications = notificationRepository.findByCustomerOrderByCreatedAtDesc(customer);

		for (Notification notification : notifications) {
			notification.setRead(true);
		}

		notificationRepository.saveAll(notifications);
	}
}
