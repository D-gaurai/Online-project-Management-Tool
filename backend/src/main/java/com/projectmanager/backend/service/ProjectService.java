package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.ProjectRequest;
import com.projectmanager.backend.dto.ProjectResponse;
import com.projectmanager.backend.dto.UserResponse;

import java.util.List;

/**
 * Interface contract defining project operations.
 * Demonstrates interface-based abstraction for the project domain.
 */
public interface ProjectService {

    ProjectResponse createProject(ProjectRequest request);

    List<ProjectResponse> getAllProjects();

    List<ProjectResponse> getMyProjects();

    List<ProjectResponse> searchProjects(String keyword);

    ProjectResponse getProjectById(Long id);

    ProjectResponse updateProject(Long id, ProjectRequest request);

    void updateProjectStatus(Long id, String status);

    void deleteProject(Long id);

    void addMember(Long projectId, Long userId);

    void removeMember(Long projectId, Long userId);

    List<UserResponse> getProjectMembers(Long projectId);
}
