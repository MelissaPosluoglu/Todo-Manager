package de.unistuttgart.iste.ese.api.assignees;

import jakarta.validation.Valid;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import de.unistuttgart.iste.ese.api.ApiVersion1;
import de.unistuttgart.iste.ese.api.todos.TodoRepository;
import de.unistuttgart.iste.ese.api.todos.Todo;

import java.util.List;
import java.util.Iterator;

/**
 * REST controller for managing Assignees in the system.
 */
@RestController
@ApiVersion1
public class AssigneeController {

    @Autowired
    private AssigneeRepository assigneeRepository;

    @Autowired
    private TodoRepository todoRepository;

    /**
     * Initializes sample data if the database is empty after startup.
     */
    @PostConstruct
    public void initializeAssignees() {
        long numberOfAssignees = assigneeRepository.count();
        if (numberOfAssignees == 0) {
            Assignee testAssignee = new Assignee("AssigneePrename", "AssigneeName", "AssigneeEmail@iste.uni-stuttgart.de");
            assigneeRepository.save(testAssignee);
        }
    }


    /**
     * Retrieves all Assignees
     *
     * @return List of all Assignees
     */
    @GetMapping("/assignees")
    public List<Assignee> getAssignees() {
        List<Assignee> allAssignees = (List<Assignee>) assigneeRepository.findAll();
        return allAssignees;
    }

    /**
     * Retrieves a specific Assignee by id
     *
     * @param id id of the Assignee
     * @return requested Assignee if found
     * @throws ResponseStatusException If  Assignee is not found
     */
    @GetMapping("/assignees/{id}")
    public Assignee getAssignee(@PathVariable("id") long id) {

        Assignee searchedAssignee = assigneeRepository.findById(id);
        if (searchedAssignee != null) {
            return searchedAssignee;
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
            String.format("Assignee with ID %s not found!", id));
    }

    /**
     * Creates a new Assignee
     *
     * @param requestBody Assignee data
     * @return created Assignee
     */
    @PostMapping("/assignees")
    @ResponseStatus(HttpStatus.CREATED)
    public Assignee createAssignee(@Valid @RequestBody Assignee requestBody) {
        Assignee assignee = new Assignee(requestBody.getPrename(), requestBody.getName(), requestBody.getEmail());
        Assignee savedAssignee = assigneeRepository.save(assignee);
        return savedAssignee;
    }


    /**
     * Updates an existing Assignee by id
     *
     * @param id id of the Assignee to update
     * @param requestBody updated Assignee data
     * @return updated Assignee
     * @throws ResponseStatusException If the Assignee is not found
     */
    @PutMapping("/assignees/{id}")
    public Assignee updateAssignee(@PathVariable("id") long id, @Valid @RequestBody Assignee requestBody) {
        requestBody.setId(id);
        Assignee assigneeToUpdate = assigneeRepository.findById(id);
        if (assigneeToUpdate != null) {
            Assignee savedAssignee = assigneeRepository.save(requestBody);
            return savedAssignee;
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
            String.format("Assignee with ID %s not found!", id));
    }


    /**
     * Deletes an Assignee by id.
     * Ensures that the Assignee is detached from all associated Todos
     *
     * @param id id of the Assignee to delete
     * @return deleted Assignee
     * @throws ResponseStatusException If the Assignee is not found
     */
    @DeleteMapping("/assignees/{id}")
    public Assignee deleteAssignee(@PathVariable("id") long id) {
        Assignee assigneeToDelete = assigneeRepository.findById(id);
        if (assigneeToDelete == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Assignee with ID " + id + " not found!");
        }

        for (Todo todo : todoRepository.findAll()) {
            detachAssigneeFromTodo(todo, id);
        }

        assigneeRepository.deleteById(id);
        return assigneeToDelete;
    }


    /**
     * Detaches an Assignee from given Todo.
     * Saves the Todo if modifications were made
     *
     * @param todo Todo to update.
     * @param assigneeId id of the Assignee to detach
     */
    private void detachAssigneeFromTodo(Todo todo, long assigneeId) {
        List<Assignee> assignees = todo.getAssigneeList();
        boolean isModified = false;

        Iterator<Assignee> iterator = assignees.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == assigneeId) {
                iterator.remove();
                isModified = true;
            }
        }

        if (isModified) {
            todoRepository.save(todo);
        }
    }



}
