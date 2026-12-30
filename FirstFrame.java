import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class FirstFrame extends JFrame implements ActionListener {// Main GUI window for the library system.

    JButton userButton, bookButton, exitButton;
    JLabel titleLabel;
    Container contentPane;

    public FirstFrame() {// Creates the first window of the system.

        contentPane = getContentPane();
        contentPane.setLayout(null);// Uses manual positions for GUI components.

        setTitle("Library Management System");// Sets the window title.
        setSize(650, 450);
        setLocation(250, 150);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);// Closes the program when the window is closed.

        titleLabel = new JLabel("Welcome to Library System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setBounds(120, 50, 450, 50);
        contentPane.add(titleLabel);

        userButton = new JButton("User Menu");
        userButton.setBounds(230, 150, 170, 40);
        contentPane.add(userButton);
        userButton.addActionListener(this);// Handles User Menu button action.

        bookButton = new JButton("Book Menu");
        bookButton.setBounds(230, 210, 170, 40);
        contentPane.add(bookButton);
        bookButton.addActionListener(this);// Handles Book Menu button action.

        exitButton = new JButton("Exit");
        exitButton.setBounds(230, 270, 170, 40);
        contentPane.add(exitButton);
        exitButton.addActionListener(this);// Handles Exit button action.
    }

    @Override
    public void actionPerformed(ActionEvent e) {// Handles all button events.

        if (e.getSource() == userButton) {// Opens the UserFrame window.
            new UserFrame().setVisible(true);// Displays the user management window.
        }

        else if (e.getSource() == bookButton) {// Opens the BookFrame window.
            new BookFrame().setVisible(true);// Displays the book management window.
        }

        else if (e.getSource() == exitButton) {// Exits the program.
            JOptionPane.showMessageDialog(this, "Goodbye!");
            System.exit(0);// Stops the application completely.
        }
    }
}
