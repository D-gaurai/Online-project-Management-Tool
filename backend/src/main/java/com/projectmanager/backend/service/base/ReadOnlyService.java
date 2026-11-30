package com.projectmanager.backend.service.base;

import java.util.List;

/**
 * [Student Academic Note - Interface-Based Abstraction]:
 * This generic base interface defines standard read-only operations across our domain.
 * Why I designed it this way:
 * 1. Interface-based abstraction decouples the caller (Controllers) from the concrete implementation.
 * 2. It demonstrates the 'O' and 'D' in SOLID principles:
 *    - Open/Closed Principle: easily extendable for new entities without modifying existing caller code.
 *    - Dependency Inversion Principle: high-level modules depend on abstractions, not concrete classes.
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
