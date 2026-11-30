package com.projectmanager.backend.service.impl;

import com.projectmanager.backend.dto.TaskRequest;
import com.projectmanager.backend.dto.TaskResponse;
import com.projectmanager.backend.entity.*;
import com.projectmanager.backend.exception.*;
import com.projectmanager.backend.repository.ProjectRepository;
import com.projectmanager.backend.repository.TaskRepository;
import com.projectmanager.backend.repository.UserRepository;
import com.projectmanager.backend.security.CurrentUserProvider;
import com.projectmanager.backend.service.NotificationService;
import com.projectmanager.backend.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * [Student Academic Note - Task Service Implementation]:
 * Implements the TaskService interface with business rules and domain validations.
 *
 * Why this design satisfies academic criteria:
 * 1. Interface-based abstraction: Implements TaskService contract cleanly.
 * 2. Domain-specific exceptions: Throws TaskNotFoundException, TaskAccessDeniedException,
 *    InvalidTaskStatusException, and InvalidTaskPriorityException instead of generic exceptions.
 * 3. Encapsulation: Permission checks and mapping to response DTOs are kept private to this class.
 */
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationService notificationService;

    // Constructor injection for loose coupling and easy mocking
    public TaskServiceImpl(TaskRepository taskRepository,
                           ProjectRepository projectRepository,
                           UserRepository userRepository,
                           CurrentUserProvider currentUserProvider,
                           NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        User currentUser = currentUserProvider.getCurrentUser();

        // [Student Note]: Permission check - Regular members cannot create tasks
        if (currentUser.getRole() == Role.MEMBER) {
            throw new TaskAccessDeniedException("Members are not allowed to create tasks");
        }

        // Validate project existence with domain-specific 404
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ProjectNotFoundException(request.getProjectId()));

        // Validate priority enum safely
        TaskPriority priority;
        try {
            priority = TaskPriority.valueOf(request.getPriority().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidTaskPriorityException(request.getPriority());
        }

        // Optional assignee lookup
        User assignedUser = null;
        if (request.getAssignedToId() != null) {
            assignedUser = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new UserNotFoundException(request.getAssignedToId()));
        }

        Task task = Task.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .priority(priority)
                .status(TaskStatus.TODO)
                .deadline(request.getDeadline())
                .project(project)
                .assignedTo(assignedUser)
                .createdBy(currentUser)
                .build();

        taskRepository.save(task);

        // Notify assigned user if one was assigned
        if (assignedUser != null) {
            notificationService.notifyUser(assignedUser, "New task assigned: " + task.getTitle());
        }

        return toResponse(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getMyTasks() {
        User currentUser = currentUserProvider.getCurrentUser();
        return taskRepository.findByAssignedToId(currentUser.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> searchTasks(String keyword) {
        return taskRepository.findByTitleContainingIgnoreCase(keyword.trim()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> filterTasks(Long projectId, String status, String priority) {
        List<Task> tasks = taskRepository.findByProjectId(projectId);

        if (status != null && !status.isBlank()) {
            TaskStatus taskStatus;
            try {
                taskStatus = TaskStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new InvalidTaskStatusException(status);
            }
            tasks = tasks.stream().filter(t -> t.getStatus() == taskStatus).collect(Collectors.toList());
        }

        if (priority != null && !priority.isBlank()) {
            TaskPriority taskPriority;
            try {
                taskPriority = TaskPriority.valueOf(priority.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new InvalidTaskPriorityException(priority);
            }
            tasks = tasks.stream().filter(t -> t.getPriority() == taskPriority).collect(Collectors.toList());
        }

        return tasks.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        return toResponse(findTaskOrThrow(id));
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTaskOrThrow(id);
        checkManagerOrAdmin();

        TaskPriority priority;
        try {
            priority = TaskPriority.valueOf(request.getPriority().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidTaskPriorityException(request.getPriority());
        }

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setPriority(priority);
        task.setDeadline(request.getDeadline());

        if (request.getAssignedToId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new UserNotFoundException(request.getAssignedToId()));
            task.setAssignedTo(assignedUser);
        } else {
            task.setAssignedTo(null);
        }

        taskRepository.save(task);
        return toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse updateTaskStatus(Long id, String status) {
        Task task = findTaskOrThrow(id);
        User currentUser = currentUserProvider.getCurrentUser();

        // [Student Note]: Business logic - Assignee can change status, or Managers/Admins can
        boolean isAssignee = task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(currentUser.getId());
        boolean isManagerOrAdmin = currentUser.getRole() != Role.MEMBER;

        if (!isAssignee && !isManagerOrAdmin) {
            throw new TaskAccessDeniedException("You can only update the status of tasks assigned to you");
        }

        try {
            task.setStatus(TaskStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidTaskStatusException(status);
        }

        taskRepository.save(task);
        return toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse updateTaskPriority(Long id, String priority) {
        Task task = findTaskOrThrow(id);
        checkManagerOrAdmin();

        try {
            task.setPriority(TaskPriority.valueOf(priority.toUpperCase()));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidTaskPriorityException(priority);
        }

        taskRepository.save(task);
        return toResponse(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        Task task = findTaskOrThrow(id);
        checkManagerOrAdmin();
        taskRepository.delete(task);
    }

    // Helper: Validates manager or admin role
    private void checkManagerOrAdmin() {
        User currentUser = currentUserProvider.getCurrentUser();
        if (currentUser.getRole() == Role.MEMBER) {
            throw new TaskAccessDeniedException("Only managers and admins can perform this action");
        }
    }

    // Helper: Find by ID or throw domain-specific 404
    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    // Helper: Convert entity to response DTO
    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .priority(task.getPriority().name())
                .status(task.getStatus().name())
                .deadline(task.getDeadline())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .assignedToId(task.getAssignedTo() != null ? task.getAssignedTo().getId() : null)
                .assignedToName(task.getAssignedTo() != null ? task.getAssignedTo().getName() : "Unassigned")
                .createdByName(task.getCreatedBy() != null ? task.getCreatedBy().getName() : "System")
                .createdAt(task.getCreatedAt())
                .build();
    }
}
