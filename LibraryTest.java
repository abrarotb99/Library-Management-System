import javax.swing.*;

// Main class that starts the library system.
public class LibraryTest {

    public static Library library = new Library();// Creates one library object for the whole system.

    public static void main(String[] args) {

        try {
            library.loadBooksFromFile();// Loads saved books from the file.
            library.loadUsersFromFile();// Loads saved users from the file.

            JOptionPane.showMessageDialog(null, "Library data is loaded.");// Shows a message that the data was loaded successfully.

            FirstFrame frame = new FirstFrame();// Creates the first GUI window.
            frame.setVisible(true);// Displays the GUI window.
        }

        catch (Exception e) {// Handles any unexpected errors.
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }
}
