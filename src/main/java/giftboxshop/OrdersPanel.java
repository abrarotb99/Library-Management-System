package giftboxshop;

import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class OrdersPanel extends JPanel {
    private static final Color CREAM = new Color(250, 248, 245);
    private static final Color PLUM_DARK = new Color(73, 40, 75);
    private static final Color PLUM = new Color(103, 60, 99);
    private final JPanel ordersList;
    private Runnable refreshAction;
    private Consumer<Long> cancelAction;
    private JPanel currentItemsPanel;
    private long currentTimestamp;
    private int orderCount;

    public OrdersPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(CREAM);
        setBorder(new EmptyBorder(25, 30, 25, 30));
        JLabel title = new JLabel("My Orders");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(PLUM_DARK);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);
        ordersList = new JPanel();
        ordersList.setLayout(new BoxLayout(ordersList, BoxLayout.Y_AXIS));
        ordersList.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(ordersList);
        add(scrollPane, BorderLayout.CENTER);
        showMessage("Open My Orders to load your order history.");
    }

    public void setRefreshAction(Runnable action) {
        this.refreshAction = action;
    }

    public void refreshOrders() {
        if (refreshAction != null) {
            refreshAction.run();
        }
    }

    public void setCancelAction(Consumer<Long> action) {
        this.cancelAction = action;
    }

    public void onServerMessage(String message) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> onServerMessage(message));
            return;
        }
        String[] parts = message.split("\\|", -1);
        try {
            switch (parts[0]) {
                case "ORDERS_BEGIN":
                    ordersList.removeAll();
                    currentItemsPanel = null;
                    currentTimestamp = -1;
                    orderCount = 0;
                    updateDisplay();
                    break;
                case "ORDER_RECORD":
                    if (parts.length == 4 && !"CANCELLED".equalsIgnoreCase(parts[2])) {
                        addOrder(Long.parseLong(parts[1]), parts[2], Double.parseDouble(parts[3]));
                    }
                    break;
                case "ORDER_ITEM":
                    if (parts.length == 6) {
                        addItem(
                            Long.parseLong(parts[1]),
                            parts[3],
                            Double.parseDouble(parts[4]),
                            Integer.parseInt(parts[5]));
                    }
                    break;
                case "ORDERS_END":
                    if (orderCount == 0) {
                        showMessage("You have no orders yet.");
                    }
                    updateDisplay();
                    break;
                case "ORDERS_ERROR":
                    JOptionPane.showMessageDialog(
                        this,
                        parts.length > 1 ? parts[1] : "Could not load orders.",
                        "Orders Error",
                        JOptionPane.WARNING_MESSAGE);
                    break;
                default:
                    break;
            }
        } catch (NumberFormatException ex) {
            System.err.println("Invalid order response: " + message);
        }
    }

    private void addOrder(long timestamp, String status, double total) {
        JPanel orderCard = new JPanel(new BorderLayout(10, 10));
        orderCard.setBackground(Color.WHITE);
        orderCard.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(220, 210, 220)), new EmptyBorder(12, 15, 12, 15)));
        orderCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel header = new JPanel(new BorderLayout(10, 5));
        header.setBackground(Color.WHITE);
        JLabel orderLabel = new JLabel("Placed on: " + Order.formatTimestamp(timestamp));
        orderLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        orderLabel.setForeground(PLUM_DARK);
        header.add(orderLabel, BorderLayout.WEST);
        JLabel statusLabel = new JLabel(status);
        statusLabel.setForeground(PLUM_DARK);
        header.add(statusLabel, BorderLayout.EAST);
        orderCard.add(header, BorderLayout.NORTH);
        currentItemsPanel = new JPanel();
        currentItemsPanel.setLayout(new BoxLayout(currentItemsPanel, BoxLayout.Y_AXIS));
        currentItemsPanel.setBackground(Color.WHITE);
        orderCard.add(currentItemsPanel, BorderLayout.CENTER);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        footer.setBackground(Color.WHITE);
        JLabel totalLabel = new JLabel(String.format("Total: %.2f SAR", total));
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLabel.setForeground(PLUM_DARK);
        footer.add(totalLabel);
        JButton cancelButton = new JButton("Cancel Order");
        cancelButton.setBackground(PLUM);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setEnabled(!"CANCELLED".equalsIgnoreCase(status));
        cancelButton.addActionListener(e -> {
            if (cancelAction != null) {
                cancelAction.accept(timestamp);
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Cancellation is not connected yet.",
                    "Cancel Order",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
        footer.add(cancelButton);
        orderCard.add(footer, BorderLayout.SOUTH);
        ordersList.add(orderCard);
        ordersList.add(Box.createVerticalStrut(12));
        currentTimestamp = timestamp;
        orderCount++;
        updateDisplay();
    }

    private void addItem(long timestamp, String productName, double price, int quantity) {
        if (currentItemsPanel == null || currentTimestamp != timestamp) {
            return;
        }
        JLabel itemLabel = new JLabel(productName + "  |  Qty: " + quantity + "  |  " + String.format("%.2f SAR", price * quantity));
        itemLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        itemLabel.setBorder(new EmptyBorder(3, 5, 3, 5));
        currentItemsPanel.add(itemLabel);
        updateDisplay();
    }

    private void showMessage(String message) {
        ordersList.removeAll();
        JLabel label = new JLabel(message);
        label.setFont(new Font("SansSerif", Font.PLAIN, 16));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        ordersList.add(label);
        updateDisplay();
    }

    private void updateDisplay() {
        ordersList.revalidate();
        ordersList.repaint();
    }
}
