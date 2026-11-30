package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.dto.NotificationResponse;
import com.projectmanager.backend.entity.Notification;
import com.projectmanager.backend.entity.User;
import com.projectmanager.backend.exception.NotificationNotFoundException;
import com.projectmanager.backend.repository.NotificationRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * [Student Academic Note - Concrete Notification Service]:
 * Concrete implementation of the `NotificationService` interface.
 *
 * Concepts Demonstrated for Viva:
 * 1. Interface-based abstraction: Implements `NotificationService` contract.
 * 2. Domain-Specific Exception: Throws `NotificationNotFoundException` (404) when an invalid notification ID is requested.
 * 3. Batch Persistence: Uses `saveAll` for bulk state updates rather than individual queries.
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final CurrentUserProvider currentUserProvider;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   CurrentUserProvider currentUserProvider) {
        this.notificationRepository = notificationRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public void notifyUser(User user, String message) {
        // [Student Note]: Encapsulates notification creation and persistence
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .read(false)
                .emailSent(false)
                .build();
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications() {
        User currentUser = currentUserProvider.getCurrentUser();
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        User currentUser = currentUserProvider.getCurrentUser();
        return notificationRepository.countByUserIdAndReadFalse(currentUser.getId());
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        // [Student Note - Domain Exception]: Throws 404 domain exception if notification does not exist
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        User currentUser = currentUserProvider.getCurrentUser();
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(currentUser.getId());
        for (Notification n : unread) {
            n.setRead(true);
        }
        // [Student Note - Performance]: Batch update reduces database round-trips
        notificationRepository.saveAll(unread);
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .message(n.getMessage())
                .read(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
