package de.unistuttgart.iste.ese.api.todos;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.unistuttgart.iste.ese.api.assignees.Assignee;
import jakarta.persistence.*;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a Todo with details such as title,
 * description, due date, and associated assignees.
 */

@Entity
@Table(name = "todos")
public class Todo {

    /**
     * Auto-generated primary key for the Todo
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    /**
     * The title of the Todo
     * It is required and has a max length of 40 characters
     */
    @NotNull(message = "Title cannot be null")
    @Size(min = 1, max = 40)
    @Column(name = "title")
    private String title;

    /**
     * Description of the Todo
     * It is required and has a max length of 200 characters
     */
    @NotNull(message = "Description cannot be null")
    @Size(min = 1, max = 200)
    @Column(name = "description")
    private String description;

    /**
     * Boolean value showing if the Todo is finished
     */
    @Column(name = "finished")
    private boolean finished;

    /**
     * List of Assignees associated with this Todo
     */
    @ManyToMany
    private List<Assignee> assigneeList;

    /**
     * List of Assignee ids for write-only purposes
     */
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Long> assigneeIdList;

    /**
     * Creation date of the Todo
     */
    @Column(name = "createdDate")
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date createdDate;

    /**
     * Due date by which the Todo should be completed
     */
    @Column(name = "dueDate")
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date dueDate;

    /**
     * Date when Todo was marked as finished
     */
    @Column(name = "finishedDate")
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date finishedDate;

    /**
     * Represents the category of the Todo
     */
    @Column(name="category")
    private String category;

    /**
     * Default constructor for JPA
     */
    public Todo() {
    }

    /**
     * Constructs a new Todo object with the specified details
     *
     * @param title title of the Todo. Must not be null or empty
     * @param description description of the Todo. Must not be null or empty
     * @param dueDate due date of the Todo. Must not be null
     */

    public Todo(String title, String description, Date dueDate) {
        this.title = title;
        this.description = description;
        this.finished = false;
        this.assigneeList = new ArrayList<>();
        this.createdDate = new Date();
        this.dueDate = dueDate;
        this.finishedDate = null;

    }

    /**
     * Getter and Setter
     */
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public boolean isFinished() {
        return finished;
    }
    public void setFinished(boolean finished) {
        this.finished = finished;
    }
    public List<Assignee> getAssigneeList() {
        return assigneeList;
    }
    public void setAssigneeList(List<Assignee> assigneeList) {
        this.assigneeList = assigneeList;
    }
    public List<Long> getAssigneeIdList() {
        return assigneeIdList;
    }
    public void setAssigneeIdList(List<Long> assigneeIdList) {
        this.assigneeIdList = assigneeIdList;
    }
    public Date getCreatedDate() {return createdDate;}
    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
    public Date getDueDate() {
        return dueDate;
    }
    public void setDueDate(Date dueDate) {this.dueDate = dueDate;}
    public Date getFinishedDate() {
        return finishedDate;
    }
    public void setFinishedDate(Date finishedDate) {
        this.finishedDate = finishedDate;
    }
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

}
