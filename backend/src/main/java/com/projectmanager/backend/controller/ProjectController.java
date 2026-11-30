package com.projectmanager.backend.controller;

import com.projectmanager.backend.dto.AddMemberRequest;
import com.projectmanager.backend.dto.ProjectRequest;
import com.projectmanager.backend.dto.ProjectResponse;
import com.projectmanager.backend.dto.UserResponse;
import com.projectmanager.backend.service.DataExportService;
import com.projectmanager.backend.service.ProjectService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * [Student Academic Note - Controller & Interface-Based Abstraction]:
 * REST Controller exposing Project APIs.
 *
 * Why this adheres to OOP and Spring best practices:
 * 1. Interface-based abstraction: Notice that this controller injects `ProjectService` and
 *    `DataExportService` (the interfaces), NOT the concrete `ProjectServiceImpl`. This follows
 *    the Dependency Inversion Principle (DIP).
 * 2. Clean separation: The controller only handles HTTP concerns (status codes, JSON parsing,
 *    validation), delegating all actual business logic to the service layer.
 * 3. Validation: Uses @Valid to ensure client input meets constraints before touching the service.
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    // Injected Service Interfaces (Loose coupling)
    private final ProjectService projectService;
    private final DataExportService dataExportService;

    // Constructor injection: Spring Boot automatically autowires the @Service implementation
    public ProjectController(ProjectService projectService, DataExportService dataExportService) {
        this.projectService = projectService;
        this.dataExportService = dataExportService;
    }

    // POST /api/projects - Creates a new project (Manager/Admin only)
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        return new ResponseEntity<>(projectService.createProject(request), HttpStatus.CREATED);
    }

    // GET /api/projects/my - Retrieves projects the current user is a member of
    @GetMapping("/my")
    public ResponseEntity<List<ProjectResponse>> getMyProjects() {
        return ResponseEntity.ok(projectService.getMyProjects());
    }

    // GET /api/projects - Retrieves all projects (with optional search query)
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            @RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(projectService.searchProjects(search));
        }
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET /api/projects/{id} - Retrieves single project details
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // PUT /api/projects/{id} - Full update of project details
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id,
                                                         @Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    // PATCH /api/projects/{id}/status - Partial update for project status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        projectService.updateProjectStatus(id, status);
        return ResponseEntity.ok().build();
    }

    // DELETE /api/projects/{id} - Deletes project and cascades child entities
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/projects/{id}/members - Adds a member to project team
    @PostMapping("/{id}/members")
    public ResponseEntity<Void> addMember(@PathVariable Long id, @Valid @RequestBody AddMemberRequest request) {
        projectService.addMember(id, request.getUserId());
        return ResponseEntity.ok().build();
    }

    // DELETE /api/projects/{id}/members/{userId} - Removes member from project
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        projectService.removeMember(id, userId);
        return ResponseEntity.noContent().build();
    }

    // GET /api/projects/{id}/members - Lists all team members of a project
    @GetMapping("/{id}/members")
    public ResponseEntity<List<UserResponse>> getMembers(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectMembers(id));
    }

    /**
     * [Student Note - Safe Streaming CSV Export]:
     * GET /api/projects/{id}/export/csv
     * Streams CSV data directly to the client response stream.
     * Delegates to DataExportService which uses try-with-resources to prevent memory & connection leaks.
     */
    @GetMapping("/{id}/export/csv")
    public void exportTasksCsv(@PathVariable Long id, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"project_" + id + "_tasks.csv\"");
        dataExportService.exportProjectTasksToCsv(id, response.getOutputStream());
    }

    /**
     * [Student Note - Safe JDBC Stream Diagnostics]:
     * GET /api/projects/{id}/stats/safe-count
     * Demonstrates low-level JDBC query execution safely managed with try-with-resources.
     */
    @GetMapping("/{id}/stats/safe-count")
    public ResponseEntity<Long> getSafeTaskCount(@PathVariable Long id) {
        return ResponseEntity.ok(dataExportService.countTasksViaSafeJdbcStream(id));
    }
}
