package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.NotificationResponse;
import com.projectmanager.backend.entity.User;

import java.util.List;

/**
 * Service interface for user notifications.
 * Manages notification dispatch, inbox retrieval, and read status updates.
 */
public interface NotificationService {

    // Dispatches a notification to a specific target user
    void notifyUser(User user, String message);

    // Retrieves all notifications for the current authenticated user in reverse chronological order
    List<NotificationResponse> getMyNotifications();

    // Returns the count of unread notifications for badge display
    long getUnreadCount();

    // Marks a specific notification as read by its unique ID
    void markAsRead(Long id);

    // Marks all unread notifications as read in a single batch operation
    void markAllAsRead();
}
