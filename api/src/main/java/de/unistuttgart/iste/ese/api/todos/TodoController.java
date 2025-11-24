package de.unistuttgart.iste.ese.api.todos;

import de.unistuttgart.iste.ese.api.ApiVersion1;
import de.unistuttgart.iste.ese.api.assignees.Assignee;
import de.unistuttgart.iste.ese.api.assignees.AssigneeRepository;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Controller for managing Todo-related REST API requests.
 */
@RestController
@ApiVersion1
public class TodoController {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private AssigneeRepository assigneeRepository;

    private final TodoModel classificationModel = new TodoModel("api/src/main/java/de/unistuttgart/iste/ese/api/model.pmml");

    /**
     * Populates the repository with initial Todo data.
     */
    @PostConstruct
    private void initializeTodos() {
            IntStream.range(0, 10).forEach(index -> {
            Todo sampleTodo = new Todo();
            sampleTodo.setTitle("Sample Title " + index);
            sampleTodo.setDescription("Sample Description " + index);
            sampleTodo.setDueDate(new Date());
            todoRepository.save(sampleTodo);
        });
    }

    /**
     * Gets all Todo entries.
     *
     * @return List of all Todo items.
     */
    @GetMapping("/todos")
    public List<Todo> getTodos() {
        List<Todo> allTodos = (List<Todo>) todoRepository.findAll();
        return allTodos;
    }

    /**
     * Gets a specific Todo by its id.
     *
     * @param todoId id of the Todo.
     * @return The requested Todo.
     */
    @GetMapping("/todos/{id}")
    public Todo getTodo(@PathVariable("id") long todoId) {

        Todo searchedTodo = todoRepository.findById(todoId);
        if (searchedTodo != null) {
            return searchedTodo;
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
            String.format("Todo with ID %s not found!", todoId));
    }


    /**
     * Creates a new Todo item.
     *
     * @param requestBody Details of the new Todo.
     * @return Created Todo object.
     */
    @PostMapping("/todos")
    @ResponseStatus(HttpStatus.CREATED)
    public Todo createTodo(@Validated @RequestBody Todo requestBody) {
        Todo newTodo = new Todo(requestBody.getTitle(), requestBody.getDescription(), requestBody.getDueDate());

        // Predict and set the category for the Todo
        String assignedCategory = classificationModel.predictCategory(requestBody.getTitle());
        newTodo.setCategory(assignedCategory);

        if (requestBody.getAssigneeIdList() != null) {
            assignAssignees(newTodo, requestBody.getAssigneeIdList());
        }

        return todoRepository.save(newTodo);
    }

    /**
     * Assigns a list of assignees to a Todo, ensuring no duplicates and all ids are valid
     *
     * @param todo Todo object to which assignees are being added
     * @param assigneeIds list of assignee ids to associate with the Todo
     */
    private void assignAssignees(Todo todo, List<Long> assigneeIds) {
        Map<Long, Boolean> idTracker = new HashMap<>();

        for (Long id : assigneeIds) {
            if (idTracker.putIfAbsent(id, true) != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate assignee ids detected");
            }

            Assignee assignee = assigneeRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid assignee id: " + id));
            todo.getAssigneeList().add(assignee);
        }
    }

    /**
     * Updates an existing Todo item.
     *
     * @param todoId id of the Todo to update.
     * @param requestBody Updated Todo details.
     * @return The updated Todo.
     */
    @PutMapping("/todos/{id}")
    public Todo updateTodo(@PathVariable("id") long todoId, @Valid @RequestBody Todo requestBody) {
        Todo todoToUpdate = todoRepository.findById(todoId);
        if (todoToUpdate == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo item not found");
        }

        todoToUpdate.setTitle(requestBody.getTitle());

        String predictedCategory = classificationModel.predictCategory(requestBody.getTitle());
        todoToUpdate.setCategory(predictedCategory);

        todoToUpdate.setDescription(requestBody.getDescription());

        if (requestBody.isFinished()) {
            todoToUpdate.setFinished(true);
            todoToUpdate.setFinishedDate(new Date());
        }

        if (requestBody.getAssigneeIdList() != null) {
            updateAssigneeList(todoToUpdate, requestBody.getAssigneeIdList());
        }

        return todoRepository.save(todoToUpdate);
    }

    /**
     * Updates the assignee list for a Todo item, ensuring no duplicates and valid assignee id.
     *
     * @param todo The Todo item being updated.
     * @param assigneeIds The list of assignee IDs to associate with the Todo.
     */
    private void updateAssigneeList(Todo todo, List<Long> assigneeIds) {
        if (assigneeIds == null) {
            return;
        }

        Map<Long, Boolean> uniqueIds = new HashMap<>();
        for (Long id : assigneeIds) {
            if (uniqueIds.putIfAbsent(id, true) != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate assignee id detected: " + id);
            }

            Assignee assignee = assigneeRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid assignee id: " + id));
            todo.getAssigneeList().add(assignee);
        }
    }


    /**
     * Deletes a Todo item by its id.
     *
     * @param todoId id of the Todo to delete.
     */
    @DeleteMapping("/todos/{id}")
    public void deleteTodo(@PathVariable("id") long todoId) {
        Todo todoToDelete = todoRepository.findById(todoId);
        if (todoToDelete != null) {
            todoRepository.deleteById(todoId);
            return;
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
            String.format("Todo with id %s not found!", todoId));
    }

    /**
     * Exports all Todos to a CSV file.
     *
     * @param httpResponse HttpServletResponse to write the CSV file.
     */
    @GetMapping("/csv-downloads/todos")
    public void csvDownload(HttpServletResponse httpResponse) {
        prepareCsvResponse(httpResponse);

        try (PrintWriter writer = httpResponse.getWriter();
             CSVPrinter printer = createCsvPrinter(writer)) {

            Iterable<Todo> todos = todoRepository.findAll();
            for (Todo task : todos) {
                String assigneeNames = formatAssigneeNames(task.getAssigneeList());
                String createdDate = formatOptionalDate(task.getCreatedDate());
                String dueDate = formatOptionalDate(task.getDueDate());
                String finishedDate = formatOptionalDate(task.getFinishedDate());

                writeTodoRecord(printer, task, assigneeNames, createdDate, dueDate, finishedDate);
            }

            printer.flush();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error generating CSV file.");
        }
    }


    /**
     * Prepares the HTTP response for CSV download.
     *
     * @param response the HTTP response to configure.
     */
    private void prepareCsvResponse(HttpServletResponse response) {
        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=todo_list.csv");
    }

    /**
     * Creates and configures a CSVPrinter instance
     *
     * @param writer PrintWriter to use for writing CSV content
     * @return a configured CSVPrinter
     * @throws IOException if an IOException occurs
     */
    private CSVPrinter createCsvPrinter(PrintWriter writer) throws IOException {
        return new CSVPrinter(writer, CSVFormat.DEFAULT
            .withHeader("id", "title", "description", "finished", "assignees", "createdDate", "dueDate", "finishedDate", "category"));
    }

    /**
     * Formats the names of assignees as a single string
     *
     * @param assignees list of assignees to format
     * @return a formatted string of assignee names
     */
    private String formatAssigneeNames(List<Assignee> assignees) {
        StringBuilder formattedNames = new StringBuilder();
        for (Assignee assignee : assignees) {
            if (formattedNames.length() > 0) {
                formattedNames.append("+");
            }
            formattedNames.append(assignee.getPrename()).append(" ").append(assignee.getName());
        }
        return formattedNames.toString();
    }

    /**
     * Formats a date as a string, or returns an empty string if the date is null
     *
     * @param date the date to format
     * @return a formatted date string or an empty string
     */
    private String formatOptionalDate(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return (date != null) ? formatter.format(date) : "";
    }

    /**
     * Writes a single Todo record to the CSV printer
     *
     * @param printer CSVPrinter to write to
     * @param task Todo object to write
     * @param assigneeNames formatted assignee names
     * @param createdDate formatted creation date
     * @param dueDate formatted due date
     * @param finishedDate formatted finished date
     * @throws IOException if an I/O error occurs
     */
    private void writeTodoRecord(CSVPrinter printer, Todo task, String assigneeNames, String createdDate, String dueDate, String finishedDate) throws IOException {
        printer.printRecord(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.isFinished(),
            assigneeNames,
            createdDate,
            dueDate,
            finishedDate,
            task.getCategory()
        );
    }

}
