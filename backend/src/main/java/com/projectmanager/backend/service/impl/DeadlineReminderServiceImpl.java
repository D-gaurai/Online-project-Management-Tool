package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.entity.Task;
import com.projectmanager.backend.entity.TaskStatus;
import com.projectmanager.backend.repository.NotificationRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.service.DeadlineReminderService;
import com.projectmanager.backend.service.NotificationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DeadlineReminderServiceImpl implements DeadlineReminderService {

    private final TaskRepository taskRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    public DeadlineReminderServiceImpl(TaskRepository taskRepository,
                                       NotificationRepository notificationRepository,
                                       NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Scheduled(fixedRate = 3600000, initialDelay = 30000)
    @Transactional
    public void sendDeadlineReminders() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        List<Task> dueSoon = taskRepository.findByDeadlineBetween(today, tomorrow);

        for (Task task : dueSoon) {
            if (task.getAssignedTo() == null || task.getStatus() == TaskStatus.COMPLETED) {
                continue;
            }

            String when = task.getDeadline().equals(today) ? "today" : "tomorrow";
            String message = "Deadline " + when + ": " + task.getTitle();
            Long userId = task.getAssignedTo().getId();

            if (!notificationRepository.existsByUserIdAndMessage(userId, message)) {
                notificationService.notifyUser(task.getAssignedTo(), message);
            }
        }
    }
}
