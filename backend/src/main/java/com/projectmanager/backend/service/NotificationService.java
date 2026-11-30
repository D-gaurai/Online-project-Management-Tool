package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.NotificationResponse;
import com.projectmanager.backend.entity.User;

import java.util.List;

/**
 * [Student Academic Note - Interface-Based Abstraction for In-App Notifications]:
 * This interface defines the contract for real-time notification dispatch and user inbox management.
 *
 * Why an Interface is used:
 * 1. Open/Closed Principle: Can support multiple notification sinks (WebSocket STOMP, email dispatchers,
 *    mobile push) under the same contract without disturbing business callers.
 * 2. Testability: In-memory notification service can be substituted in tests without database writes.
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
