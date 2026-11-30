package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.CommentRequest;
import com.projectmanager.backend.dto.CommentResponse;

import java.util.List;

/**
 * Service interface for task comments and discussion threads.
 */
public interface CommentService {

    // Adds a comment to the specified task by the logged-in user
    CommentResponse addComment(Long taskId, CommentRequest request);

    // Retrieves all chronological comments for a specific task
    List<CommentResponse> getCommentsByTask(Long taskId);
}
