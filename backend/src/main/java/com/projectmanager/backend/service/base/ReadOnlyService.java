package com.projectmanager.backend.service.base;

import java.util.List;

/**
 * Generic contract for read operations.
 * Demonstrates advanced OOP interface abstraction and reusable contract design.
 *
 * @param <T>  The response DTO representation
 * @param <ID> The entity primary key type
 */
public interface ReadOnlyService<T, ID> {

    T getById(ID id);

    List<T> getAll();
}
