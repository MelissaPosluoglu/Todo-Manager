package wordEncoder;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides methods to build words,
 * retrieve letter IDs as well as calculate ID statistics
 */
public class LetterDao {
    private final Dao<Letter, Integer> letterDao;

    /**
     * Initializes the LetterDao with connection to database
     * @param connectionSource database connection source
     * @throws SQLException if database access error occurs
     */
    public LetterDao(ConnectionSource connectionSource) throws SQLException {
        letterDao = DaoManager.createDao(connectionSource, Letter.class);
    }

    /**
     * Builds word from array of letter ids
     * by retrieving each letter from database
     * @param arrayIndexes array of letter ids
     * @return constructed word from the ids
     * @throws SQLException if database access error occurs
     */
    public String buildWord(int[] arrayIndexes) throws SQLException {
        StringBuilder word = new StringBuilder();
        for (int id : arrayIndexes) {
            // Retrieve the letter for the given id
            Letter letter = letterDao.queryForId(id);
            if (letter != null) {
                // If Letter found, add the letter to the word
                word.append(letter.getLetter());
            }
        }
        return word.toString();
    }

    /**
     * Retrieves ids from database for specified letters
     * @param letters characters for which to retrieve ids
     * @return list of ids for the specified letters
     * @throws SQLException if database access error occurs
     */
    public List<Integer> retrieveIdsForLetters(char... letters) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        // Iterate through the passed letters and get ids
        for (char character : letters) {
            // Query for the current letter
            List<Letter> matchingLetters = letterDao.queryForEq("letter", String.valueOf(character));
            // Add ids of the letters found
            for (Letter letterEntry : matchingLetters) {
                ids.add(letterEntry.getId());
            }
        }
        return ids;
    }

    /**
     * Calculates sum of all letter ids
     * @return sum of all letter ids
     * @throws SQLException if database access error occurs
     */
    public int calculateSum() throws SQLException {
        List<Letter> allLetters = letterDao.queryForAll();
        int sum = 0;
        for (Letter letter : allLetters) {
            sum += letter.getId();
        }
        return sum;
    }

    /**
     * Calculates average of all letter ids
     * @return average of all letter ids
     * @throws SQLException if database access error occurs
     */
    public double calculateAv() throws SQLException {
        // Use calculateSum() method to get the total sum
        int sum = calculateSum();
        List<Letter> allLetters = letterDao.queryForAll();

        // Avoid division by zero by returning 0 if there are no letters
        if (allLetters.isEmpty()) {
            return 0;
        }

        // Calculate and return the average
        return sum / (double) allLetters.size();
    }

}
