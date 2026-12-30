import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BookFrame extends JFrame implements ActionListener {// GUI class for entering book data.

    JLabel titleLabel, idLabel, titleBookLabel;
    JTextField idField, titleField;
    JButton addButton, searchButton, displayButton, removeButton, borrowButton, backButton;
    Container contentPane;

    public BookFrame() {// Creates the Book Management window.

        contentPane = getContentPane();
        contentPane.setLayout(null);

        setTitle("Book Menu");
        setSize(480, 420);
        setLocation(250, 150);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);// Closes only this window.

        titleLabel = new JLabel("Book Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        titleLabel.setBounds(120, 20, 300, 40);
        contentPane.add(titleLabel);

        idLabel = new JLabel("Book ID:");
        idLabel.setBounds(60, 90, 100, 30);
        contentPane.add(idLabel);

        idField = new JTextField();
        idField.setBounds(160, 90, 240, 30);
        contentPane.add(idField);

        titleBookLabel = new JLabel("Title:");
        titleBookLabel.setBounds(60, 140, 100, 30);
        contentPane.add(titleBookLabel);

        titleField = new JTextField();
        titleField.setBounds(160, 140, 240, 30);
        contentPane.add(titleField);

        addButton = new JButton("Add Book");
        addButton.setBounds(60, 200, 160, 35);
        contentPane.add(addButton);

        searchButton = new JButton("Search Book");
        searchButton.setBounds(240, 200, 160, 35);
        contentPane.add(searchButton);

        displayButton = new JButton("Display Books");
        displayButton.setBounds(60, 250, 160, 35);
        contentPane.add(displayButton);

        removeButton = new JButton("Remove Book");
        removeButton.setBounds(240, 250, 160, 35);
        contentPane.add(removeButton);

        borrowButton = new JButton("Borrow Book");
        borrowButton.setBounds(60, 300, 160, 35);
        contentPane.add(borrowButton);

        backButton = new JButton("Back");
        backButton.setBounds(240, 300, 160, 35);
        contentPane.add(backButton);

        addButton.addActionListener(this);//Add Book button action.
        searchButton.addActionListener(this);//Search Book button action.
        displayButton.addActionListener(this);//Display Books button action.
        removeButton.addActionListener(this);// Remove Book button action.
        borrowButton.addActionListener(this);//Borrow Book button action.
        backButton.addActionListener(this);//Back button action.
    }

    @Override
    public void actionPerformed(ActionEvent e) {// Handles all button events.

        if (e.getSource() == addButton) { // Adds a new book.

            try {
                if (idField.getText().trim().isEmpty()) {// Checks if the Book ID field is empty.
                    JOptionPane.showMessageDialog(this, "Book ID cannot be empty.");
                    return;
                }

                if (titleField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Book title cannot be empty.");
                    return;
                }

                int id = Integer.parseInt(idField.getText().trim());
                String title = titleField.getText().trim();

                Book book = new Book(id, title);// Creates a new book object.

                LibraryTest.library.addBook(book);// Adds the book to the library system.
                LibraryTest.library.saveBooksToFile();// Saves updated books into the file.

                JOptionPane.showMessageDialog(this, "Book Added Successfully");
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID. Numbers only.");
            }

            catch (InvalidLibraryDataException | LibraryOperationException ex) {// Exceptions propagated from Book and Library.
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        else if (e.getSource() == searchButton) {// Searches for a book using its ID.

            try {
                if (idField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Book ID cannot be empty.");
                    return;
                }

                int id = Integer.parseInt(idField.getText().trim());

                Book book = LibraryTest.library.findBook(id);// Finds the book in the library.

                if (book != null) {
                    new ResultFrame("Search Result", book.toString()).setVisible(true);// Shows the book in the result window.
                } else {
                    JOptionPane.showMessageDialog(this, "Book not found");
                }
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID. Numbers only.");
            }
        }

        else if (e.getSource() == displayButton) {// Displays all books in the result window.
            new ResultFrame("All Books", LibraryTest.library.getBooksText()).setVisible(true);
        }

        else if (e.getSource() == removeButton) {// Removes a book from the library

            try {
                if (idField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Book ID cannot be empty.");
                    return;
                }

                int id = Integer.parseInt(idField.getText().trim());

                LibraryTest.library.removeBook(id);// Removes the selected book.
                LibraryTest.library.saveBooksToFile();

                JOptionPane.showMessageDialog(this, "Book Removed Successfully");
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID. Numbers only.");
            }

            catch (LibraryOperationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        else if (e.getSource() == borrowButton) {// Borrows a book for a user.

            try {
                if (idField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Book ID cannot be empty.");
                    return;
                }

                int bookID = Integer.parseInt(idField.getText().trim());

                String userInput = JOptionPane.showInputDialog(this, "Enter User ID:");// Gets the user ID from the user.

                if (userInput == null || userInput.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "User ID cannot be empty.");
                    return;
                }

                int userID = Integer.parseInt(userInput.trim());

                User user = LibraryTest.library.findUser(userID);// Searches for the user.
                Book book = LibraryTest.library.findBook(bookID);

                if (user == null) {
                    throw new LibraryOperationException("User not found.");
                }

                if (book == null) {
                    throw new LibraryOperationException("Book not found.");
                }

                boolean borrowed = user.borrowBook(book);// Tries to borrow the selected book.
                LibraryTest.library.saveBooksToFile();

                if (borrowed) {
                    JOptionPane.showMessageDialog(this, "Book Borrowed Successfully");
                } else {
                    JOptionPane.showMessageDialog(this, "Borrowing Failed");
                }
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID. Numbers only.");
            }

            catch (LibraryOperationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        else if (e.getSource() == backButton) {// Closes the current window.
            dispose();
        }
    }
}
