package com.projectmanager.backend.service.base;

/**
 * [Student Academic Note - Generic CRUD Contract]:
 * Extends ReadOnlyService to add write capabilities (Create, Update, Delete).
 * Why I separated this from ReadOnlyService:
 * - Interface Segregation Principle (ISP): Clients that only need read access are not
 *   forced to depend on write or delete methods they never use.
 * - Promotes polymorphic code reuse across all main entities (Projects, Tasks, Users).
 *
 * @param <RES> The Response DTO type
 * @param <REQ> The Request DTO type
 * @param <ID>  The primary key type
 */
public interface EntityService<RES, REQ, ID> extends ReadOnlyService<RES, ID> {

    // Create a new entity from validated request DTO
    RES create(REQ request);

    // Update existing entity by ID
    RES update(ID id, REQ request);

    // Remove entity by ID
    void delete(ID id);
}
