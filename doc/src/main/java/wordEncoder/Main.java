package wordEncoder;

import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import java.util.List;

/**
 * Demonstrates usage of LetterDao for various operations
 * including building a word, retrieving IDs for specific letters, and calculating
 * the average id value
 */
public class Main {
    public static void main(String[] args) {
        String databaseUrl = "jdbc:mariadb://bilbao.informatik.uni-stuttgart.de/pe2-db-a1";
        String username = "pe2-nutzer";
        String password = "esJLtFm6ksCT4mCyOS";

        try (ConnectionSource connectionSource = new JdbcConnectionSource(databaseUrl, username, password)) {
            LetterDao letterDao = new LetterDao(connectionSource);

            // Build a word from an array of letter ids
            int[] arrayIndexes = {20, 44, 50, 13, 17, 33, 41, 68, 77, 44, 29, 72, 48, 71, 37, 48, 11, 69, 5, 65, 65};
            String word = letterDao.buildWord(arrayIndexes);
            System.out.println("Das Lösungswort ist: " + word);

            // Retrieve ids for specific letters ('V', 'b', and 't')
            List<Integer> idsForV = letterDao.retrieveIdsForLetters('V');
            List<Integer> idsForB = letterDao.retrieveIdsForLetters('b');
            List<Integer> idsForT = letterDao.retrieveIdsForLetters('t');

            // Display the IDs for the letters 'V', 'b', and 't' in the specified format
            System.out.println("IDs für 'V' = " + idsForV);
            System.out.println("IDs für 'b' = " + idsForB);
            System.out.println("IDs für 't' = " + idsForT);

            // Calculate and display the sum and average of all letter ids
            int sum = letterDao.calculateSum();
            double average = letterDao.calculateAv();

            // Display the results in the required format
            System.out.println("Summe = " + sum);
            System.out.println("Durchschnittswert = " + average);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
