package com.projectmanager.backend.controller;

import com.projectmanager.backend.dto.TaskRequest;
import com.projectmanager.backend.dto.TaskResponse;
import com.projectmanager.backend.dto.TaskStatusUpdateRequest;
import com.projectmanager.backend.service.DataExportService;
import com.projectmanager.backend.service.TaskService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * [Student Academic Note - Task Controller & Interface Injection]:
 * REST Controller providing HTTP endpoints for Task management.
 *
 * Design features:
 * 1. Interface-based abstraction: Injects `TaskService` and `DataExportService` interfaces.
 * 2. Clean REST mapping: Uses POST for creation, GET for reading, PUT for full updates,
 *    PATCH for partial status/priority updates, and DELETE for removals.
 * 3. Validation: @Valid triggers Bean Validation on DTOs, throwing MethodArgumentNotValidException
 *    if fields violate constraints (@NotBlank, @NotNull, etc.).
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    // Depend on abstractions, not concrete implementations (DIP)
    private final TaskService taskService;
    private final DataExportService dataExportService;

    public TaskController(TaskService taskService, DataExportService dataExportService) {
        this.taskService = taskService;
        this.dataExportService = dataExportService;
    }

    // POST /api/tasks - Create task within a project
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        return new ResponseEntity<>(taskService.createTask(request), HttpStatus.CREATED);
    }

    // GET /api/tasks/project/{projectId} - Get project tasks with optional status & priority filters
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(
            @PathVariable Long projectId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {

        if (status != null || priority != null) {
            return ResponseEntity.ok(taskService.filterTasks(projectId, status, priority));
        }
        return ResponseEntity.ok(taskService.getTasksByProject(projectId));
    }

    // GET /api/tasks/my-tasks - Tasks assigned to currently logged-in user
    @GetMapping("/my-tasks")
    public ResponseEntity<List<TaskResponse>> getMyTasks() {
        return ResponseEntity.ok(taskService.getMyTasks());
    }

    // GET /api/tasks/search - Search tasks by title
    @GetMapping("/search")
    public ResponseEntity<List<TaskResponse>> searchTasks(@RequestParam String keyword) {
        return ResponseEntity.ok(taskService.searchTasks(keyword));
    }

    // GET /api/tasks/{id} - Get task by ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    // PUT /api/tasks/{id} - Update all task fields
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id,
                                                   @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    // PATCH /api/tasks/{id}/status - Update task status (TODO -> IN_PROGRESS -> COMPLETED)
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateStatus(@PathVariable Long id,
                                                     @Valid @RequestBody TaskStatusUpdateRequest request) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, request.getStatus()));
    }

    // PATCH /api/tasks/{id}/priority - Update task priority (LOW, MEDIUM, HIGH)
    @PatchMapping("/{id}/priority")
    public ResponseEntity<TaskResponse> updatePriority(@PathVariable Long id,
                                                       @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTaskPriority(id, request.getPriority()));
    }

    // DELETE /api/tasks/{id} - Delete task
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * [Student Note - Safe Streaming CSV Export for User Tasks]:
     * GET /api/tasks/my-tasks/export/csv
     * Streams all assigned tasks directly to browser download using try-with-resources.
     */
    @GetMapping("/my-tasks/export/csv")
    public void exportMyTasksCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"my_tasks.csv\"");
        dataExportService.exportMyTasksToCsv(response.getOutputStream());
    }
}
