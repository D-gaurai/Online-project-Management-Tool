package com.projectmanager.backend.service.base;

/**
 * Generic contract for full CRUD operations.
 * Demonstrates advanced OOP interface abstraction, polymorphism, and DIP (Dependency Inversion Principle).
 *
 * @param <RES> The Response DTO type
 * @param <REQ> The Request DTO type
 * @param <ID>  The primary key type
 */
public interface EntityService<RES, REQ, ID> extends ReadOnlyService<RES, ID> {

    RES create(REQ request);

    RES update(ID id, REQ request);

    void delete(ID id);
}
