
package com.turfmanagement.turfx.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.turfmanagement.turfx.dto.NotificationResponse;
import com.turfmanagement.turfx.entity.Notification;
import com.turfmanagement.turfx.service.NotificationService;

@RestController
@RequestMapping("/notification")
public class NotificationController {

	private final NotificationService notificationService;

	@Autowired
	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	// Get all notifications of the logged-in customer
	@GetMapping("/myNotifications")
	public ResponseEntity<List<NotificationResponse>> getMyNotifications(Authentication authentication) {

		List<NotificationResponse> notifications = notificationService.getMyNotifications(authentication.getName())
				.stream().map(this::convertToResponse).toList();

		return ResponseEntity.ok(notifications);
	}

	// Get unread notification count
	@GetMapping("/unreadCount")
	public ResponseEntity<Long> getUnreadCount(Authentication authentication) {

		long count = notificationService.getUnreadCount(authentication.getName());

		return ResponseEntity.ok(count);
	}

	// Mark one notification as read
	@PatchMapping("/markAsRead/{notificationId}")
	public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long notificationId,
			Authentication authentication) {

		Notification notification = notificationService.markAsRead(notificationId, authentication.getName());

		return ResponseEntity.ok(convertToResponse(notification));
	}

	// Mark all notifications as read
	@PatchMapping("/markAllAsRead")
	public ResponseEntity<String> markAllAsRead(Authentication authentication) {

		notificationService.markAllAsRead(authentication.getName());

		return ResponseEntity.ok("All notifications marked as read");
	}

	// Convert Notification entity into NotificationResponse DTO
	private NotificationResponse convertToResponse(Notification notification) {

		return new NotificationResponse(notification.getNotificationId(), notification.getTitle(),
				notification.getMessage(), notification.getNotificationType(), notification.isRead(),
				notification.getCreatedAt());
	}
}
