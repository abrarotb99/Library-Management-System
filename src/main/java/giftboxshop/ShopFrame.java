package giftboxshop;

import java.awt.Dimension;
import java.io.IOException;
import javax.swing.*;

public class ShopFrame extends JFrame {
    private final GiftBoxClient client;
    private final ShoppingCart shoppingCart = new ShoppingCart();
    private final ReadyMadePanel readyMadePanel;
    private final CustomizedBoxesPanel customizedPanel;
    private final CartPanel cartPanel;
    private final OrdersPanel ordersPanel;

    public ShopFrame(GiftBoxClient client) {
        super("Gift Box Shop | Store");
        this.client = client;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        readyMadePanel = new ReadyMadePanel(this::addProductToCart);
        customizedPanel = new CustomizedBoxesPanel(this::addProductToCart);
        cartPanel = new CartPanel(shoppingCart);
        ordersPanel = new OrdersPanel();
        cartPanel.setOrderSender(message -> {
            try {
                client.sendMessage(message);
            } catch (IOException e) {
                cartPanel.orderRejected("Could not send order: " + e.getMessage());
            }
        });
        ordersPanel.setRefreshAction(() -> {
            try {
                client.sendMessage("GET_ORDERS");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Could not load orders: " + e.getMessage(),
                    "Orders Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        ordersPanel.setCancelAction(timestamp -> {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Cancel the order placed on " + Order.formatTimestamp(timestamp) + "?",
                "Cancel Order",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                client.sendMessage("CANCEL_ORDER|" + timestamp);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Could not cancel order: " + e.getMessage(),
                    "Cancellation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ready-Made Boxes", readyMadePanel);
        tabs.addTab("Customized Boxes", customizedPanel);
        tabs.addTab("Shopping Cart", cartPanel);
        tabs.addTab("My Orders", ordersPanel);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == cartPanel) {
                cartPanel.refreshCart();
                checkCartWithServer();
            } else if (tabs.getSelectedComponent() == ordersPanel) {
                ordersPanel.refreshOrders();
            }
        });
        setContentPane(tabs);
        try {
            client.sendMessage("GET_PRODUCTS");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not load inventory: " + e.getMessage());
        }
    }

    private void addProductToCart(Product product, int quantity) {
        if (!client.isConnected()) {
            throw new IllegalArgumentException("Server disconnected.");
        }
        if (cartPanel.isOrderPending()) {
            throw new IllegalArgumentException("Please wait for the current order to finish.");
        }
        shoppingCart.addItem(product, quantity);
        cartPanel.refreshCart();
    }

    private void checkCartWithServer() {
        if (!client.isConnected()) {
            return;
        }

        try {
            client.sendMessage(shoppingCart.toCartCheckMessage());
        } catch (IOException ex) {
            System.err.println("Cart validation unavailable: " + ex.getMessage());
        }
    }

    public void onServerMessage(String message) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> onServerMessage(message));
            return;
        }
        String[] parts = message.split("\\|", -1);
        try {
            switch (parts[0]) {
                case "PRODUCT":
                    if (parts.length >= 5) {
                        updateStock(parts[1], Integer.parseInt(parts[4]));
                    }
                    break;
                case "CART_CHECK":
                    if (parts.length == 2 && !parts[1].isEmpty()) {
                        for (String entry : parts[1].split(",")) {
                            String[] item = entry.split(":", -1);
                            if (item.length == 2) {
                                shoppingCart.setCheckedQuantity(item[0], Integer.parseInt(item[1]));
                            }
                        }
                    }
                    cartPanel.refreshCart();
                    break;
                case "CART_CHECK_ERROR":
                    System.err.println("Cart check rejected by server");
                    break;
                case "ORDER_CONFIRMED":
                    if (parts.length == 2) {
                        long timestamp = Long.parseLong(parts[1]);
                        cartPanel.orderConfirmed(timestamp);
                    }
                    break;
                case "ORDER_REJECTED":
                    cartPanel.orderRejected(parts.length > 1 ? parts[1] : "Order rejected");
                    break;
                case "ORDERS_BEGIN":
                case "ORDER_RECORD":
                case "ORDER_ITEM":
                case "ORDERS_END":
                case "ORDERS_ERROR":
                    ordersPanel.onServerMessage(message);
                    break;
                case "ORDER_CANCELLED":
                    JOptionPane.showMessageDialog(
                        this,
                        "Order cancelled successfully.",
                        "Cancellation Successful",
                        JOptionPane.INFORMATION_MESSAGE);
                    ordersPanel.refreshOrders();
                    break;
                case "CANCEL_REJECTED":
                    JOptionPane.showMessageDialog(
                        this,
                        parts.length > 1 ? parts[1] : "Could not cancel order.",
                        "Cancellation Failed",
                        JOptionPane.WARNING_MESSAGE);
                    break;
                default:
                    break;
            }
        } catch (NumberFormatException ex) {
            System.err.println("Bad server response: " + message);
        }
    }

    private void updateStock(String id, int stock) {
        readyMadePanel.updateStock(id, stock);
        customizedPanel.updateStock(id, stock);
        shoppingCart.adjustToStock(id, stock);
        cartPanel.refreshCart();
    }
}
