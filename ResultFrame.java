import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ResultFrame extends JFrame implements ActionListener {// Window used only to display results.

    JLabel titleLabel;
    JTextArea resultArea;
    JButton closeButton;
    Container contentPane;

    public ResultFrame(String title, String result) {// Creates the result window with a title and the text to show.

        contentPane = getContentPane();
        contentPane.setLayout(null);// Uses manual positions for GUI components.

        setTitle(title);
        setSize(600, 450);
        setLocation(300, 180);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);// Closes only this window, not the program.

        titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBounds(30, 15, 500, 35);
        contentPane.add(titleLabel);

        resultArea = new JTextArea(result);
        resultArea.setEditable(false);// The user can read the results but cannot change them.
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setLineWrap(true);// Long lines continue on the next line.
        resultArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(resultArea);// Adds scroll bars when the text is long.
        scrollPane.setBounds(30, 60, 530, 280);
        contentPane.add(scrollPane);

        closeButton = new JButton("Close");
        closeButton.setBounds(240, 355, 110, 35);
        contentPane.add(closeButton);
        closeButton.addActionListener(this);// Handles Close button action.
    }

    @Override
    public void actionPerformed(ActionEvent e) {// Handles the Close button event.
        if (e.getSource() == closeButton) {
            dispose();// Closes the result window.
        }
    }
}
