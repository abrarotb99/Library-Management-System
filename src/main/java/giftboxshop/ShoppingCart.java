package giftboxshop;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {
    public static class CartItem {
        private final Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getSubtotal() {
            return product.getPrice() * quantity;
        }
    }

    private final List<CartItem> items = new ArrayList<>();

    public void addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) {
            throw new IllegalArgumentException("Please select a valid product and quantity.");
        }

        for (CartItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                int newQuantity = item.quantity + quantity;
                if (newQuantity > product.getStock()) {
                    throw new IllegalArgumentException("Not enough stock!");
                }
                item.quantity = newQuantity;
                return;
            }
        }
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException("Not enough stock!");
        }
        items.add(new CartItem(product, quantity));
    }

    public void removeItem(String productId) {
        items.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    public void adjustToStock(String productId, int availableStock) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                item.getProduct().setStock(Math.max(0, availableStock));
                int safeStock = Math.max(0, availableStock);
                if (item.quantity > safeStock) {
                    item.quantity = safeStock;
                }
            }
        }
        items.removeIf(item -> item.quantity == 0);
    }

    public void setCheckedQuantity(String productId, int quantity) {
        int safeQuantity = Math.max(0, quantity);
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                if (item.quantity > safeQuantity) {
                    item.quantity = safeQuantity;
                }
            }
        }
        items.removeIf(item -> item.quantity == 0);
    }

    public String toCartCheckMessage() {
        StringBuilder message = new StringBuilder("CHECK_CART|");
        for (CartItem item : items) {
            if (message.length() > "CHECK_CART|".length()) message.append(",");
            message.append(item.getProduct().getId()).append(":").append(item.quantity);
        }

        return message.toString();
    }

    public void clearCart() {
        items.clear();
    }
}
