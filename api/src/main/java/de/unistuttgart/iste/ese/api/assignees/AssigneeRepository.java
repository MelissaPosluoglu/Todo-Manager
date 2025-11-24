package de.unistuttgart.iste.ese.api.assignees;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository interface for managing Assignees
 */
public interface AssigneeRepository extends CrudRepository<Assignee, Long> {

    /**
     * Finds an Assignee by its id
     *
     * @param id id of the Assignee
     * @return Assignee with the specified id, or null if not found
     */
    Assignee findById(long id);

    /**
     * Deletes an Assignee by its id
     *
     * @param id id of Assignee to delete
     */
    void deleteById(long id);
}
