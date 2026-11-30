package com.projectmanager.backend.service.base;

/**
 * Generic contract for full CRUD operations, extending ReadOnlyService.
 * Follows the Interface Segregation Principle (ISP) so read-only clients
 * are not forced to depend on mutator methods.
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
