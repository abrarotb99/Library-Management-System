package giftboxshop;

import java.util.ArrayList;
import java.util.List;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Order {
    public static class OrderItem {
        private final String productId;
        private final String productName;
        private final double price;
        private final int quantity;

        public OrderItem(Product product, int quantity) {
            if (product == null || quantity <= 0) {
                throw new IllegalArgumentException("Invalid order item.");
            }
            this.productId = product.getId();
            this.productName = product.getName();
            this.price = product.getPrice();
            this.quantity = quantity;
        }

        public String getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public double getPrice() {
            return price;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getSubtotal() {
            return price * quantity;
        }
    }

    private final String username;
    private final long timestamp;
    private final ArrayList<OrderItem> items;
    private volatile boolean cancelled;

    public Order(String username, long timestamp, List<OrderItem> orderItems) {
        if (username == null || username.trim().isEmpty() || timestamp <= 0 || orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("Invalid order data.");
        }

        for (OrderItem item : orderItems) {
            if (item == null) {
                throw new IllegalArgumentException("Invalid order item.");
            }
        }
        this.username = username;
        this.timestamp = timestamp;
        this.items = new ArrayList<>(orderItems);
        this.cancelled = false;
    }

    public String getUsername() {
        return username;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public ArrayList<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern(
        "d/M/yyyy h:mm a",
        Locale.ENGLISH).withZone(ZoneId.systemDefault());

    public static String formatTimestamp(long timestamp) {
        return DISPLAY_TIME.format(Instant.ofEpochMilli(timestamp));
    }
}
