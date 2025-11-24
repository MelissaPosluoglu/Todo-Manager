package wordEncoder;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

/**
 * Represents a letter entity where
 * each letter has a unique id and a
 * character representing the letter
 */
@DatabaseTable(tableName = "letters")
public class Letter {

    @DatabaseField(id = true)
    private Integer id;

    @DatabaseField(canBeNull = false)
    private String letter;

    /**
     * Default no-argument constructor for ORMLite
     */
    public Letter() {}

    /**
     * Gets id of the letter
     * @return letter id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Sets id of the letter
     * @param id letter id to set
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Gets character representation of the letter
     * @return letter character
     */
    public String getLetter() {
        return letter;
    }

    /**
     * Sets character representation of the letter
     * @param letter letter character to set
     */
    public void setLetter(String letter) {
        this.letter = letter;
    }
}
