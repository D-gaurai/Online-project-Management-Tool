package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.CommentRequest;
import com.projectmanager.backend.dto.CommentResponse;

import java.util.List;

/**
 * [Student Academic Note - Interface-Based Abstraction for Task Comments]:
 * This interface defines the contract for task discussions and commentary.
 *
 * Why an Interface is used:
 * 1. Interface Segregation Principle (ISP): Keeps comment operations isolated from Task lifecycle operations.
 * 2. Polymorphic Architecture: Can be implemented via JPA persistence, caching solutions (Redis),
 *    or event-driven websockets without changing the calling controllers.
 */
public interface CommentService {

    // Adds a comment to the specified task by the logged-in user
    CommentResponse addComment(Long taskId, CommentRequest request);

    // Retrieves all chronological comments for a specific task
    List<CommentResponse> getCommentsByTask(Long taskId);
}
