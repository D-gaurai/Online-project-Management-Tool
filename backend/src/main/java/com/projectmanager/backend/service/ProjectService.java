package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.ProjectRequest;
import com.projectmanager.backend.dto.ProjectResponse;
import com.projectmanager.backend.dto.UserResponse;

import java.util.List;

/**
 * [Student Academic Note - Interface-Based Abstraction]:
 * This interface defines the contract for project lifecycle management.
 *
 * Why an Interface is used here instead of a concrete class directly:
 * 1. Abstraction & Loose Coupling: Controllers depend on this interface, not the implementation
 *    (Dependency Inversion Principle - DIP).
 * 2. Maintainability & Testing: Allows easy swapping with mock implementations during unit testing.
 * 3. Clean Separation of Concerns: The interface exposes WHAT operations exist, while
 *    ProjectServiceImpl implements HOW they work.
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

    // Lists all members participating in a project
    List<UserResponse> getProjectMembers(Long projectId);
}
