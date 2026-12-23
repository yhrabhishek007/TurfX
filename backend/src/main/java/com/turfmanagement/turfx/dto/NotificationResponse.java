
package com.turfmanagement.turfx.dto;

import java.time.LocalDateTime;

import com.turfmanagement.turfx.enums.NotificationType;

public record NotificationResponse(

		Long notificationId,

		String title,

		String message,

		NotificationType notificationType,

		boolean isRead,

		LocalDateTime createdAt

) {
}
