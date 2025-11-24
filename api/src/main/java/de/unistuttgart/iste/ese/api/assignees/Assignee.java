package de.unistuttgart.iste.ese.api.assignees;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Represents Assignee with unique id, name, and email
 */
@Entity
@Table(name = "assignees")
public class Assignee {

    /**
     * Auto-generated unique id for Assignee
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * First name of Assignee (1-100 characters, not null)
     */
    @NotNull(message = "Prename cannot be null")
    @Column(name = "prename")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String prename;

    /**
     * Last name of Assignee (1-100 characters, not null)
     */
    @NotNull(message = "Name cannot be null")
    @Column(name = "name")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String name;

    /**
     * Email of Assignee (valid, ends with '@uni-stuttgart.de')
     */
    @NotNull(message = "Email cannot be null")
    @Email(regexp = "^.*\\.uni-stuttgart.de$", message = "Email must end with '@uni-stuttgart.de'")
    @Column(name = "email")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String email;


    /**
     * Default constructor for JPA
     */
    public Assignee() {}

    /**
     * Creates an Assignee with specified details
     *
     * @param prename assignee's first name.
     * @param name    assignee's last name.
     * @param email   assignee's email address.
     */
    public Assignee(String prename, String name, String email) {
        this.prename = prename;
        this.name = name;
        this.email = email;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPrename() {
        return prename;
    }

    public void setPrename(String prename) {
        this.prename = prename;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
