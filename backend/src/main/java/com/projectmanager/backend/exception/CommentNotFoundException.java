package com.projectmanager.backend.exception;

public class CommentNotFoundException extends DomainNotFoundException {

    public CommentNotFoundException(Long id) {
        super("Comment not found with id: " + id, "COMMENT_NOT_FOUND");
    }
}
