package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.TaskRequest;
import com.projectmanager.backend.dto.TaskResponse;

import java.util.List;

/**
 * [Student Academic Note - Interface-Based Abstraction]:
 * Interface defining all task operations.
 *
 * Why an Interface is used:
 * 1. Dependency Inversion: Controllers depend on this TaskService interface rather than TaskServiceImpl.
 * 2. Polymorphic Extension: Supports different implementation strategies (e.g. standard vs cached).
 * 3. Contract Enforcement: Declares the inputs and return DTOs clearly without cluttering with DB logic.
 */
public interface TaskService {

    // Creates a new task inside a project and sends notification to assignee
    TaskResponse createTask(TaskRequest request);

    // Retrieves all tasks for a specific project
    List<TaskResponse> getTasksByProject(Long projectId);

    // Retrieves tasks assigned to the currently logged in user
    List<TaskResponse> getMyTasks();

    // Searches tasks across title keywords
    List<TaskResponse> searchTasks(String keyword);

    // Filters tasks by status (TODO, IN_PROGRESS, COMPLETED) and priority (LOW, MEDIUM, HIGH)
    List<TaskResponse> filterTasks(Long projectId, String status, String priority);

    // Retrieves a single task or throws TaskNotFoundException
    TaskResponse getTaskById(Long id);

    // Updates task title, description, priority, deadline, and assignee
    TaskResponse updateTask(Long id, TaskRequest request);

    // Updates task status (allowed for assigned user OR manager/admin)
    TaskResponse updateTaskStatus(Long id, String status);

    // Updates task priority (manager/admin only)
    TaskResponse updateTaskPriority(Long id, String priority);

    // Deletes task from project
    void deleteTask(Long id);
}
