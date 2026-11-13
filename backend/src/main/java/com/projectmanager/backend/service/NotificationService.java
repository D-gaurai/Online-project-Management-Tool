package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.NotificationResponse;
import com.projectmanager.backend.entity.User;

import java.util.List;

/**
 * Interface contract for notification services.
 * Demonstrates interface-based abstraction.
 */
public interface NotificationService {

    void notifyUser(User user, String message);

    List<NotificationResponse> getMyNotifications();

    long getUnreadCount();

    void markAsRead(Long id);

    void markAllAsRead();
}
