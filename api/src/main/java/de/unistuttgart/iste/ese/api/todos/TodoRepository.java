package de.unistuttgart.iste.ese.api.todos;

import org.springframework.data.repository.CrudRepository;
/**
 * Repository interface for managing todos.
 */
public interface TodoRepository extends CrudRepository<Todo, Long> {

    /**
     * Finds a todo entity by its unique id
     *
     * @param id id of todo to retrieve
     *
     * @return todo entity with the specified id, or
     * null if no such entity exists.
     */
    Todo findById(long id);

    /**
     * Deletes a todo entity by its unique id
     *
     * @param id id of the todo to delete
     */
    void deleteById(long id);

}
