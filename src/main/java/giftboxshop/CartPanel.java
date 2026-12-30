package giftboxshop;

import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CartPanel extends JPanel {
    private static final Color CREAM = new Color(250, 248, 245);
    private static final Color PLUM_DARK = new Color(73, 40, 75);
    private static final Color PLUM = new Color(103, 60, 99);
    private final ShoppingCart cart;
    private final JPanel itemsPanel;
    private final JLabel totalLabel;
    private final JButton orderButton;
    private final JButton clearButton;
    private Consumer<String> orderSender;
    private boolean orderPending = false;

    public CartPanel(ShoppingCart cart) {
        this.cart = cart;
        setLayout(new BorderLayout(15, 15));
        setBackground(CREAM);
        setBorder(new EmptyBorder(25, 30, 25, 30));
        JLabel title = new JLabel("My Shopping Cart");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(PLUM_DARK);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);
        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        add(scrollPane, BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        bottomPanel.setBackground(CREAM);
        totalLabel = new JLabel();
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        totalLabel.setForeground(PLUM_DARK);
        clearButton = new JButton("Clear Cart");
        clearButton.setBackground(PLUM);
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> {
            if (orderPending) return;
            cart.clearCart();
            refreshCart();
        });
        orderButton = new JButton("Place Order");
        orderButton.setBackground(PLUM_DARK);
        orderButton.setForeground(Color.WHITE);
        orderButton.setFocusPainted(false);
        orderButton.addActionListener(e -> placeOrder());
        bottomPanel.add(totalLabel);
        bottomPanel.add(clearButton);
        bottomPanel.add(orderButton);
        add(bottomPanel, BorderLayout.SOUTH);
        refreshCart();
    }

    public void setOrderSender(Consumer<String> sender) {
        this.orderSender = sender;
    }

    private void placeOrder() {
        if (orderPending) return;
        if (cart.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "Order Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (orderSender == null) {
            JOptionPane.showMessageDialog(
                this,
                "Order service is not connected.",
                "Order Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        StringBuilder orderData = new StringBuilder();
        for (ShoppingCart.CartItem item : cart.getItems()) {
            if (orderData.length() > 0) {
                orderData.append(",");
            }
            orderData.append(item.getProduct().getId()).append(":").append(item.getQuantity());
        }
        orderPending = true;
        refreshCart();
        try {
            orderSender.accept("ORDER|" + orderData);
        } catch (RuntimeException ex) {
            orderPending = false;
            refreshCart();
            JOptionPane.showMessageDialog(this, "Could not send order.", "Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void orderConfirmed(long timestamp) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> orderConfirmed(timestamp));
            return;
        }
        if (!orderPending) return;
        cart.clearCart();
        orderPending = false;
        refreshCart();
        JOptionPane.showMessageDialog(
            this,
            "Order confirmed!\nPlaced on: " + Order.formatTimestamp(timestamp),
            "Order Confirmation",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public void orderRejected(String reason) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> orderRejected(reason));
            return;
        }
        orderPending = false;
        refreshCart();
        JOptionPane.showMessageDialog(this, "Order rejected: " + reason, "Order Error", JOptionPane.WARNING_MESSAGE);
    }

    public void refreshCart() {
        itemsPanel.removeAll();
        if (cart.getItems().isEmpty()) {
            JLabel emptyLabel = new JLabel("Your cart is empty!");
            emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            itemsPanel.add(emptyLabel);
        } else {
            for (ShoppingCart.CartItem item : cart.getItems()) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
                row.setBackground(Color.WHITE);
                JLabel name = new JLabel(item.getProduct().getName());
                JLabel quantity = new JLabel("Qty: " + item.getQuantity());
                JLabel subtotal = new JLabel(String.format("%.2f SAR", item.getSubtotal()));
                JButton removeButton = new JButton("Remove");
                removeButton.setEnabled(!orderPending);
                removeButton.addActionListener(e -> {
                    if (orderPending) return;
                    cart.removeItem(item.getProduct().getId());
                    refreshCart();
                });
                row.add(name);
                row.add(quantity);
                row.add(subtotal);
                row.add(removeButton);
                itemsPanel.add(row);
            }
        }
        totalLabel.setText(String.format("Total: %.2f SAR", cart.getTotal()));
        orderButton.setEnabled(!orderPending && !cart.getItems().isEmpty());
        clearButton.setEnabled(!orderPending && !cart.getItems().isEmpty());
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    public boolean isOrderPending() {
        return orderPending;
    }
}
