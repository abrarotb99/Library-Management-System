import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UserFrame extends JFrame implements ActionListener {// GUI class for entering user data.

    JLabel titleLabel, idLabel, nameLabel;
    JTextField idField, nameField;
    JButton addButton, searchButton, displayButton, removeButton, backButton;
    Container contentPane;

    public UserFrame() {// Creates the User Management window.

        contentPane = getContentPane();
        contentPane.setLayout(null);

        setTitle("User Menu");
        setSize(480, 420);
        setLocation(250, 150);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);// Closes only this window.

        titleLabel = new JLabel("User Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        titleLabel.setBounds(120, 20, 300, 40);
        contentPane.add(titleLabel);

        idLabel = new JLabel("User ID:");
        idLabel.setBounds(60, 90, 100, 30);
        contentPane.add(idLabel);

        idField = new JTextField();
        idField.setBounds(160, 90, 240, 30);
        contentPane.add(idField);

        nameLabel = new JLabel("Name:");
        nameLabel.setBounds(60, 140, 100, 30);
        contentPane.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(160, 140, 240, 30);
        contentPane.add(nameField);

        addButton = new JButton("Add User");
        addButton.setBounds(60, 200, 160, 35);
        contentPane.add(addButton);

        searchButton = new JButton("Search User");
        searchButton.setBounds(240, 200, 160, 35);
        contentPane.add(searchButton);

        displayButton = new JButton("Display Users");
        displayButton.setBounds(60, 250, 160, 35);
        contentPane.add(displayButton);

        removeButton = new JButton("Remove User");
        removeButton.setBounds(240, 250, 160, 35);
        contentPane.add(removeButton);

        backButton = new JButton("Back");
        backButton.setBounds(150, 300, 160, 35);
        contentPane.add(backButton);

        addButton.addActionListener(this);//Add User button action.
        searchButton.addActionListener(this);//Search User button action.
        displayButton.addActionListener(this);//Display Users button action.
        removeButton.addActionListener(this);//Remove User button action.
        backButton.addActionListener(this);//Back button action.
    }

    private double readDoubleRangeDialog(String message, double min, double max,
                                         String errorMessage) {// Reads a double value and checks its range.

        while (true) {

            try {
                String input = JOptionPane.showInputDialog(this, message);

                if (input == null) {// The user pressed Cancel.
                    throw new LibraryOperationException("Operation cancelled.");
                }

                if (input.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "This field cannot be empty.");
                    continue;
                }

                double value = Double.parseDouble(input.trim());

                if (value < min || value > max) {
                    JOptionPane.showMessageDialog(this, errorMessage);
                    continue;
                }

                return value;
            }

            catch (NumberFormatException ex) {// Unchecked exception handled in the same method.
                JOptionPane.showMessageDialog(this, "Invalid input. Numbers only.");
            }
        }
    }

    private int readIntRangeDialog(String message, int min, int max,
                                   String errorMessage) {//Reads an integer value and checks its range.

        while (true) {

            try {
                String input = JOptionPane.showInputDialog(this, message);

                if (input == null) {// The user pressed Cancel.
                    throw new LibraryOperationException("Operation cancelled.");
                }

                if (input.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "This field cannot be empty.");
                    continue;
                }

                int value = Integer.parseInt(input.trim());

                if (value < min || value > max) {
                    JOptionPane.showMessageDialog(this, errorMessage);
                    continue;
                }

                return value;
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input. Numbers only.");
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {// Handles all button events.

        if (e.getSource() == addButton) {//Adds a new user to the system.

            try {
                if (idField.getText().trim().isEmpty()) {//Checks if the User ID field is empty.
                    JOptionPane.showMessageDialog(this, "User ID cannot be empty.");
                    return;
                }

                if (nameField.getText().trim().isEmpty()) {//Checks if the Name field is empty.
                    JOptionPane.showMessageDialog(this, "Name cannot be empty.");
                    return;
                }

                int id = Integer.parseInt(idField.getText().trim());

                if (id < 100 || id > 999) {// Checks the User ID before asking for more data.
                    throw new InvalidLibraryDataException("User ID must be exactly 3 digits.");
                }

                String name = nameField.getText().trim();
                String[] types = {"Student", "Graduate Student", "Guest", "Librarian"};

                String type = (String) JOptionPane.showInputDialog(// Lets the user choose the user type.
                        this,
                        "Choose user type:",
                        "User Type",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        types,
                        types[0]);

                if (type == null) {
                    return;
                }

                User user = null;

                if (type.equals("Student")) {

                    int studentID = readIntRangeDialog("Enter Student ID:", 1000, 9999,
                            "Student ID must be exactly 4 digits.");

                    double gpa = readDoubleRangeDialog("Enter GPA:", 0, 5,
                            "GPA must be between 0 and 5.");

                    user = new Student(id, name, LibraryTest.library, studentID, gpa);
                }

                else if (type.equals("Graduate Student")) {

                    int studentID = readIntRangeDialog("Enter Student ID:", 1000, 9999,
                            "Student ID must be exactly 4 digits.");

                    double gpa = readDoubleRangeDialog("Enter GPA:", 0, 5,
                            "GPA must be between 0 and 5.");

                    String topic = JOptionPane.showInputDialog(this, "Enter Research Topic:");

                    if (topic == null || topic.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Research Topic cannot be empty.");
                        return;
                    }

                    user = new GraduateStudent(id, name, LibraryTest.library,
                            studentID, topic, gpa);
                }

                else if (type.equals("Guest")) {

                    int passDuration = readIntRangeDialog("Enter Pass Duration:", 1, 9999,
                            "Pass duration must be positive.");

                    user = new Guest(id, name, LibraryTest.library, passDuration);
                }

                else if (type.equals("Librarian")) {

                    int employeeID = readIntRangeDialog("Enter Employee ID:", 1000, 9999,
                            "Employee ID must be exactly 4 digits.");

                    user = new Librarian(id, name, LibraryTest.library, employeeID);
                }

                LibraryTest.library.addUser(user);//Adds the user to the library system.
                LibraryTest.library.saveUsersToFile();// Saves updated users into the file.

                JOptionPane.showMessageDialog(this, "User Added Successfully");
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID. Numbers only.");
            }

            catch (InvalidLibraryDataException | LibraryOperationException ex) {// Exceptions propagated from User classes and Library.
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        else if (e.getSource() == searchButton) {// Searches for a user using the ID.

            try {
                if (idField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "User ID cannot be empty.");
                    return;
                }

                int id = Integer.parseInt(idField.getText().trim());

                User user = LibraryTest.library.findUser(id);

                if (user != null) {
                    new ResultFrame("Search Result", user.toString()).setVisible(true);//Shows the user in the result window.
                } else {
                    JOptionPane.showMessageDialog(this, "User not found");
                }
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID. Numbers only.");
            }
        }

        else if (e.getSource() == displayButton) {// Displays all users in the result window.
            new ResultFrame("All Users", LibraryTest.library.getUsersText()).setVisible(true);
        }

        else if (e.getSource() == removeButton) {// Removes a user from the system.

            try {
                if (idField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "User ID cannot be empty.");
                    return;
                }

                int id = Integer.parseInt(idField.getText().trim());

                LibraryTest.library.removeUser(id);//Removes the selected user.
                LibraryTest.library.saveUsersToFile();//Saves updated users after removal.

                JOptionPane.showMessageDialog(this, "User Removed Successfully");
            }

            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID. Numbers only.");
            }

            catch (LibraryOperationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        else if (e.getSource() == backButton) {//Closes the current window.
            dispose();
        }
    }
}
