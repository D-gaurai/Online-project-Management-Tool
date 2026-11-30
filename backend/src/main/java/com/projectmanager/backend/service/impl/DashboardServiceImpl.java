package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.dto.ActivityResponse;
import com.projectmanager.backend.dto.DashboardResponse;
import com.projectmanager.backend.dto.TaskResponse;
import com.projectmanager.backend.entity.*;
import com.projectmanager.backend.repository.CommentRepository;
import com.projectmanager.backend.repository.ProjectRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete implementation of DashboardService.
 * Aggregates statistics, task counts, upcoming deadlines, and recent activities.
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private static final int MAX_ACTIVITY_ITEMS = 8;

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;
    private final CurrentUserProvider currentUserProvider;

    public DashboardServiceImpl(ProjectRepository projectRepository,
                                TaskRepository taskRepository,
                                CommentRepository commentRepository,
                                CurrentUserProvider currentUserProvider) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        User currentUser = currentUserProvider.getCurrentUser();

        // Count active and completed projects
        List<Project> allProjects = projectRepository.findAll();
        long activeProjects = allProjects.stream().filter(p -> p.getStatus() == ProjectStatus.ACTIVE).count();
        long completedProjects = allProjects.stream().filter(p -> p.getStatus() == ProjectStatus.COMPLETED).count();

        // Tasks assigned to logged in user
        List<Task> myTasks = taskRepository.findByAssignedToId(currentUser.getId());
        long pendingTasks = myTasks.stream().filter(t -> t.getStatus() != TaskStatus.COMPLETED).count();
        long completedTasks = myTasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long todoTasks = myTasks.stream().filter(t -> t.getStatus() == TaskStatus.TODO).count();
        long inProgressTasks = myTasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();

        // Upcoming 7-day deadlines
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);

        List<TaskResponse> upcoming = myTasks.stream()
                .filter(t -> t.getDeadline() != null
                        && !t.getDeadline().isBefore(today)
                        && !t.getDeadline().isAfter(nextWeek)
                        && t.getStatus() != TaskStatus.COMPLETED)
                .map(t -> TaskResponse.builder()
                        .id(t.getId())
                        .title(t.getTitle())
                        .priority(t.getPriority().name())
                        .status(t.getStatus().name())
                        .deadline(t.getDeadline())
                        .projectName(t.getProject() != null ? t.getProject().getName() : "N/A")
                        .build())
                .collect(Collectors.toList());

        return DashboardResponse.builder()
                .totalProjects(allProjects.size())
                .activeProjects(activeProjects)
                .completedProjects(completedProjects)
                .totalTasks(myTasks.size())
                .pendingTasks(pendingTasks)
                .completedTasks(completedTasks)
                .todoTasks(todoTasks)
                .inProgressTasks(inProgressTasks)
                .upcomingDeadlines(upcoming)
                .recentActivity(buildRecentActivity(allProjects))
                .build();
    }

    // Merge recent project, task, and comment events into a unified activity feed
    private List<ActivityResponse> buildRecentActivity(List<Project> allProjects) {
        List<ActivityResponse> activity = new ArrayList<>();

        for (Project p : allProjects) {
            String creatorName = p.getCreatedBy() != null ? p.getCreatedBy().getName() : "System";
            activity.add(ActivityResponse.builder()
                    .description(creatorName + " created project \"" + p.getName() + "\"")
                    .timestamp(p.getCreatedAt())
                    .build());
        }

        List<Task> allTasks = taskRepository.findAll();
        for (Task t : allTasks) {
            String creatorName = t.getCreatedBy() != null ? t.getCreatedBy().getName() : "System";
            String projectName = t.getProject() != null ? t.getProject().getName() : "N/A";
            activity.add(ActivityResponse.builder()
                    .description(creatorName + " created task \"" + t.getTitle() + "\" in " + projectName)
                    .timestamp(t.getCreatedAt())
                    .build());

            if (t.getStatus() == TaskStatus.COMPLETED) {
                activity.add(ActivityResponse.builder()
                        .description("Task \"" + t.getTitle() + "\" was marked completed")
                        .timestamp(t.getUpdatedAt())
                        .build());
            }
        }

        List<Comment> allComments = commentRepository.findAll();
        for (Comment c : allComments) {
            String authorName = c.getAuthor() != null ? c.getAuthor().getName() : "Anonymous";
            String taskTitle = c.getTask() != null ? c.getTask().getTitle() : "Task";
            activity.add(ActivityResponse.builder()
                    .description(authorName + " commented on \"" + taskTitle + "\"")
                    .timestamp(c.getCreatedAt())
                    .build());
        }

        return activity.stream()
                .filter(a -> a.getTimestamp() != null)
                .sorted(Comparator.comparing(ActivityResponse::getTimestamp).reversed())
                .limit(MAX_ACTIVITY_ITEMS)
                .collect(Collectors.toList());
    }
}
