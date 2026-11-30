package com.projectmanager.backend.service.base;

import java.util.List;

/**
 * Generic base interface for read-only service operations.
 * Decouples controllers from concrete service implementations (Dependency Inversion).
 *
 * @param <T>  The response DTO representation
 * @param <ID> The entity primary key type
 */
public interface ReadOnlyService<T, ID> {

    // Retrieve a single entity DTO by its primary key ID
    T getById(ID id);

    // Retrieve all entity DTOs in a list
    List<T> getAll();
}
