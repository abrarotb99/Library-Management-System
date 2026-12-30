package giftboxshop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;

public class LoginPanel extends JFrame {
    private static final Color PLUM = new Color(103, 60, 99);
    private static final Color PLUM_DARK = new Color(73, 40, 75);
    private static final Color CREAM = new Color(255, 249, 245);
    private static final Color MUTED = new Color(119, 108, 119);
    private static final Color BORDER = new Color(225, 213, 222);
    private final JTextField usernameField = field("");
    private final JTextField hostField = field("localhost");
    private final JTextField portField = field("6000");
    private final JButton connectButton = new RoundedButton("Connect to Shop  →");
    private final JLabel statusLabel = new JLabel("●  Not connected");
    private final JTextArea messagesArea = new JTextArea();
    private final GiftBoxClient client = new GiftBoxClient();
    private boolean shopOpened = false;
    private ShopFrame shopFrame;

    public LoginPanel() {
        super("Gift Box Shop | Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(830, 590));
        setSize(940, 650);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(buildMain(), BorderLayout.CENTER);
        connectButton.addActionListener(e -> connectToServer());
        getRootPane().setDefaultButton(connectButton);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                client.close();
            }
        });
    }

    private JPanel buildMain() {
        JPanel base = new JPanel(new GridBagLayout());
        base.setBackground(CREAM);
        base.setBorder(new EmptyBorder(28, 28, 28, 28));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0;
        c.weightx =.44;
        base.add(new HeroPanel(), c);
        c.gridx = 1;
        c.weightx =.56;
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(40, 47, 35, 47));
        base.add(right, c);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel eyebrow = label("YOUR GIFTING JOURNEY STARTS HERE", 11, Font.BOLD, PLUM);
        JLabel heading = label("Welcome back", 30, Font.BOLD, PLUM_DARK);
        JLabel subheading = label("Connect to explore thoughtful gift boxes.", 13, Font.PLAIN, MUTED);
        form.add(eyebrow);
        form.add(Box.createVerticalStrut(13));
        form.add(heading);
        form.add(Box.createVerticalStrut(7));
        form.add(subheading);
        form.add(Box.createVerticalStrut(31));
        addField(form, "Username", usernameField);
        addField(form, "Server IP / Host", hostField);
        addField(form, "Port", portField);
        form.add(Box.createVerticalStrut(12));
        connectButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        connectButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        connectButton.setPreferredSize(new Dimension(330, 46));
        form.add(connectButton);
        form.add(Box.createVerticalStrut(18));
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(18));
        form.add(label("CONNECTION ACTIVITY", 11, Font.BOLD, PLUM));
        form.add(Box.createVerticalStrut(9));
        messagesArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        messagesArea.setText("Ready to connect to the gift shop server.\n");
        messagesArea.setEditable(false);
        messagesArea.setLineWrap(true);
        messagesArea.setWrapStyleWord(true);
        messagesArea.setForeground(PLUM_DARK);
        messagesArea.setBackground(new Color(251, 247, 250));
        messagesArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        JScrollPane scroll = new JScrollPane(messagesArea);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.setPreferredSize(new Dimension(320, 95));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(scroll);
        right.add(form, BorderLayout.CENTER);
        return base;
    }

    private void addField(JPanel form, String title, JTextField input) {
        JLabel label = label(title, 12, Font.BOLD, PLUM_DARK);
        form.add(label);
        form.add(Box.createVerticalStrut(7));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        input.setPreferredSize(new Dimension(320, 43));
        form.add(input);
        form.add(Box.createVerticalStrut(17));
    }

    private static JLabel label(String text, int size, int weight, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", weight, size));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JTextField field(String value) {
        JTextField f = new JTextField(value);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setForeground(PLUM_DARK);
        f.setBackground(Color.WHITE);
        f.setCaretColor(PLUM);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(8, 13, 8, 13)));
        return f;
    }

    private void setStatus(String text, Color color) {
        statusLabel.setText("●  " + text);
        statusLabel.setForeground(color);
    }

    private void connectToServer() {
        String username = usernameField.getText().trim();
        String host = hostField.getText().trim();
        int port;
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username.");
            return;
        }
        if (username.contains("|") || username.contains("\n") || username.contains("\r")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid username.");
            return;
        }
        if (host.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the server IP address.");
            return;
        }

        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid port (1-65535).");
            return;
        }
        connectButton.setEnabled(false);
        setStatus("Connecting...", PLUM);
        messagesArea.append("Connecting to " + host + ":" + port + " ...\n");
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws IOException {
                client.connect(host, port, username, message -> SwingUtilities.invokeLater(() -> {
                    messagesArea.append("Server: " + message + "\n");
                    if (shopFrame != null) shopFrame.onServerMessage(message);
                    messagesArea.setCaretPosition(messagesArea.getDocument().getLength());
                    if (message.startsWith("CONNECTED_SUCCESS|")) {
                        setStatus("Connected successfully", new Color(39, 133, 89));
                        openShop();
                    } else if (message.startsWith("LOGIN_FAILED|")) {
                        setStatus("Login failed", new Color(183, 75, 87));
                        connectButton.setEnabled(true);
                        JOptionPane.showMessageDialog(
                            LoginPanel.this,
                            message.substring("LOGIN_FAILED|".length()),
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
                ), reason -> SwingUtilities.invokeLater(() -> {
                    setStatus("Disconnected", new Color(183, 75, 87));
                    messagesArea.append(reason + "\n");
                    connectButton.setEnabled(true);
                }
                ));
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (client.isConnected() && !shopOpened) {
                        setStatus("Socket connected", new Color(39, 133, 89));
                        messagesArea.append("TCP connection established. " + "Waiting for server login confirmation.\n");
                    }
                } catch (Exception e) {
                    setStatus("Connection failed", new Color(183, 75, 87));
                    String reason = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    messagesArea.append("Could not connect: " + reason + "\n");
                    connectButton.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void openShop() {
        if (shopOpened) {
            return;
        }
        shopOpened = true;
        shopFrame = new ShopFrame(client);
        shopFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        shopFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                client.close();
                LoginPanel.this.dispose();
            }
        });
        shopFrame.setVisible(true);
        setVisible(false);
    }

    public GiftBoxClient getClient() {
        return client;
    }

    private static class RoundedButton extends JButton {
        RoundedButton(String text) {
            super(text);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? (getModel().isRollover() ? PLUM_DARK : PLUM) : MUTED);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class HeroPanel extends JPanel {
        HeroPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(132, 83, 120), w, h, new Color(82, 47, 87)));
            g2.fill(new RoundRectangle2D.Float(0, 0, w + 18, h, 28, 28));
            g2.setColor(new Color(255, 255, 255, 19));
            g2.fillOval(-90, -85, 280, 280);
            g2.fillOval(w - 150, h - 180, 290, 290);
            int midX = w / 2;
            int boxW = Math.min(174, w / 2);
            int boxH = 111;
            int left = midX - boxW / 2;
            int top = h / 2 - 62;
            g2.setColor(new Color(253, 224, 220));
            g2.fillRoundRect(left, top + 19, boxW, boxH, 15, 15);
            g2.setColor(new Color(255, 242, 234));
            g2.fillRoundRect(left - 11, top, boxW + 22, 38, 12, 12);
            g2.setColor(new Color(166, 90, 121));
            g2.fillRect(midX - 12, top, 24, boxH + 19);
            g2.fillRect(left - 11, top + 12, boxW + 22, 13);
            g2.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(midX - 53, top - 41, 56, 52, 20, 285);
            g2.drawArc(midX - 3, top - 41, 56, 52, -120, 285);
            g2.setColor(Color.WHITE);
            Font headingFont = new Font("SansSerif", Font.BOLD, 30);
            FontMetrics fm = g2.getFontMetrics(headingFont);
            String heading = "Gift Box Shop";
            g2.setFont(headingFont);
            g2.drawString(heading, midX - fm.stringWidth(heading) / 2, Math.max(77, top - 95));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            String tagline = "Little gifts. Big smiles.";
            fm = g2.getFontMetrics();
            g2.drawString(tagline, midX - fm.stringWidth(tagline) / 2, top + boxH + 86);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPanel().setVisible(true));
    }
}
