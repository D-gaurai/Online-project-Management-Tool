package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.TaskRequest;
import com.projectmanager.backend.dto.TaskResponse;

import java.util.List;

/**
 * Interface contract defining task lifecycle operations.
 * Demonstrates interface-based abstraction for task management.
 */
public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    List<TaskResponse> getTasksByProject(Long projectId);

    List<TaskResponse> getMyTasks();

    List<TaskResponse> searchTasks(String keyword);

    List<TaskResponse> filterTasks(Long projectId, String status, String priority);

    TaskResponse getTaskById(Long id);

    TaskResponse updateTask(Long id, TaskRequest request);

    TaskResponse updateTaskStatus(Long id, String status);

    TaskResponse updateTaskPriority(Long id, String priority);

    void deleteTask(Long id);
}
