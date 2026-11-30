package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.ProjectRequest;
import com.projectmanager.backend.dto.ProjectResponse;
import com.projectmanager.backend.dto.UserResponse;

import java.util.List;

/**
 * Service interface for project lifecycle management.
 * Decouples controllers from concrete database and business operations.
 */
public interface ProjectService {

    // Creates a new project and automatically adds creator as first member
    ProjectResponse createProject(ProjectRequest request);

    // Returns all projects (for manager/admin views)
    List<ProjectResponse> getAllProjects();

    // Returns projects where current logged-in user is creator or assigned member
    List<ProjectResponse> getMyProjects();

    // Case-insensitive search by project name
    List<ProjectResponse> searchProjects(String keyword);

    // Retrieve single project by ID or throws ProjectNotFoundException
    ProjectResponse getProjectById(Long id);

    // Update project details (restricted to managers and admins)
    ProjectResponse updateProject(Long id, ProjectRequest request);

    // Change status: ACTIVE, COMPLETED, ON_HOLD
    void updateProjectStatus(Long id, String status);

    // Cascades deletion of project, its tasks, and comments
    void deleteProject(Long id);

    // Adds a user as a project member (prevents duplicates)
    void addMember(Long projectId, Long userId);

    // Removes a user from a project
    void removeMember(Long projectId, Long userId);

    // Lists all active members assigned to this project
    List<UserResponse> getProjectMembers(Long projectId);
}
