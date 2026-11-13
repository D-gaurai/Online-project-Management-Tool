package com.projectmanager.backend.service;

import com.projectmanager.backend.dto.CommentRequest;
import com.projectmanager.backend.dto.CommentResponse;

import java.util.List;

/**
 * Interface contract for comment operations.
 * Demonstrates interface-based abstraction.
 */
public interface CommentService {

    CommentResponse addComment(Long taskId, CommentRequest request);

    List<CommentResponse> getCommentsByTask(Long taskId);
}
