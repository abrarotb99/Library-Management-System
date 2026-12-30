package giftboxshop;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    private static final int PORT = 6000;
    private static final Map<String, Product> inventory = new ConcurrentHashMap<>();
    private static final ArrayList<Order> orders = new ArrayList<>();
    private static final java.util.List<ClientHandler> clients = new java.util.concurrent.CopyOnWriteArrayList<>();
    private static long lastOrderTimestamp = 0;

    static {
        inventory.put("BOX_01", new Product("BOX_01", "Birthday Box", 45.00, 6, "box_birthday.png"));
        inventory.put("BOX_02", new Product("BOX_02", "Graduation Box", 55.00, 4, "box_grad.png"));
        inventory.put("BOX_03", new Product("BOX_03", "Luxury Velvet Box", 70.00, 3, "box_luxury.png"));
        inventory.put("CUST_01", new Product("CUST_01", "Custom Mug", 25.00, 8, "custom_mug.png"));
        inventory.put("CUST_02", new Product("CUST_02", "Custom Keychain", 15.00, 10, "custom_keychain.png"));
        inventory.put("CUST_03", new Product("CUST_03", "Custom T-Shirt", 40.00, 5, "custom_tshirt.png"));
    }

    public static void main(String[] args) {
        System.out.println("Starting Gift Shop Server on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server is ready for connections.");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected from: " + clientSocket.getRemoteSocketAddress());
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                Thread clientThread = new Thread(clientHandler, "giftbox-client-handler");
                clientThread.start();
            }
        } catch (IOException e) {
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static long placeOrder(String username, Map<String, Integer> items) {
        synchronized (inventory) {
            for (Map.Entry<String, Integer> entry : items.entrySet()) {
                Product p = inventory.get(entry.getKey());
                if (p == null) {
                    throw new IllegalStateException("Unknown item");
                }
                if (entry.getValue() > p.getStock()) {
                    throw new IllegalStateException(p.getName() + " only has " + Math.max(0, p.getStock()) + " left");
                }
            }

            for (Map.Entry<String, Integer> entry : items.entrySet()) {
                Product p = inventory.get(entry.getKey());
                p.setStock(p.getStock() - entry.getValue());
            }

            long timestamp;
            try {
                timestamp = saveOrder(username, items);
            } catch (RuntimeException e) {
                for (Map.Entry<String, Integer> entry : items.entrySet()) {
                    Product p = inventory.get(entry.getKey());
                    p.setStock(p.getStock() + entry.getValue());
                }
                throw new IllegalStateException("Could not save the order");
            }

            for (String id : items.keySet()) {
                broadcastStock(id);
            }

            return timestamp;
        }
    }

    private static void restoreStock(Map<String, Integer> items) {
        synchronized (inventory) {
            for (Map.Entry<String, Integer> entry : items.entrySet()) {
                Product p = inventory.get(entry.getKey());
                if (p != null) {
                    p.setStock(p.getStock() + entry.getValue());
                }
            }

            for (String id : items.keySet()) {
                broadcastStock(id);
            }
        }
    }

    private static void broadcastStock(String productId) {
        Product p = inventory.get(productId);
        if (p == null) {
            return;
        }
        broadcast("PRODUCT|" + p.getId() + "|" + p.getName() + "|" + p.getPrice() + "|" + p.getStock() + "|" + p.getImagePath());
    }

    private static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    private static long saveOrder(String username, Map<String, Integer> confirmedItems) {
        synchronized (inventory) {
            if (username == null || username.trim().isEmpty() || confirmedItems == null || confirmedItems.isEmpty()) {
                throw new IllegalArgumentException("Invalid order data");
            }

            ArrayList<Order.OrderItem> orderItems = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : confirmedItems.entrySet()) {
                Product product = inventory.get(entry.getKey());
                Integer quantity = entry.getValue();
                if (product == null || quantity == null || quantity <= 0) {
                    throw new IllegalArgumentException("Invalid order item");
                }
                orderItems.add(new Order.OrderItem(product, quantity));
            }

            long timestamp = System.currentTimeMillis();
            if (timestamp <= lastOrderTimestamp) {
                timestamp = lastOrderTimestamp + 1;
            }
            lastOrderTimestamp = timestamp;
            orders.add(new Order(username, timestamp, orderItems));
            return timestamp;
        }
    }

    private static ArrayList<Order> getOrdersForUser(String username) {
        ArrayList<Order> userOrders = new ArrayList<>();
        synchronized (inventory) {
            for (Order order : orders) {
                if (order.getUsername().equals(username)) {
                    userOrders.add(order);
                }
            }
        }

        return userOrders;
    }

    public static class ClientHandler implements Runnable {
        private final Socket socket;
        private BufferedReader reader;
        private PrintWriter writer;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            } catch (IOException e) {
                System.err.println("Client setup error: " + e.getMessage());
            }
        }

        @Override
        public void run() {
            try {
                if (reader == null || writer == null) {
                    return;
                }

                String inputLine;
                while ((inputLine = reader.readLine()) != null) {
                    processClientMessage(inputLine);
                }
            } catch (IOException e) {
                System.out.println("Client connection ended: " + username);
            } finally {
                cleanup();
            }
        }

        private void processClientMessage(String message) {
            String[] parts = message.split("\\|", -1);
            String command = parts[0];
            switch (command) {
                case "CONNECT":
                    if (parts.length != 2 || parts[1].trim().isEmpty()) {
                        sendMessage("LOGIN_FAILED|Invalid username");
                        break;
                    }
                    username = parts[1].trim();
                    sendMessage("CONNECTED_SUCCESS|Welcome " + username);
                    if (!clients.contains(this)) {
                        clients.add(this);
                    }
                    System.out.println("User registered: " + username);
                    break;
                case "GET_PRODUCTS":
                    if (!requireLogin()) {
                        break;
                    }
                    synchronized (inventory) {
                        for (Product product : inventory.values()) {
                            sendMessage("PRODUCT|" + product.getId() + "|" + product.getName() + "|" + product.getPrice() + "|" + product.getStock() + "|" + product.getImagePath());
                        }
                    }
                    sendMessage("PRODUCTS_END");
                    break;
                case "CHECK_CART":
                    if (!requireLogin()) {
                        break;
                    }
                    if (parts.length != 2) {
                        sendMessage("CART_CHECK_ERROR|Invalid cart");
                        break;
                    }
                    checkCart(parts[1]);
                    break;
                case "ORDER":
                    if (!requireLogin()) {
                        break;
                    }
                    if (parts.length != 2) {
                        sendMessage("ORDER_REJECTED|Invalid order");
                        break;
                    }
                    confirmOrder(parts[1]);
                    break;
                case "GET_ORDERS":
                    if (!requireLogin()) {
                        break;
                    }
                    if (parts.length != 1) {
                        sendMessage("ORDERS_ERROR|Invalid request");
                        break;
                    }
                    sendOrders();
                    break;
                case "CANCEL_ORDER":
                    if (!requireLogin()) {
                        break;
                    }
                    if (parts.length != 2) {
                        sendMessage("CANCEL_REJECTED|Invalid cancellation request");
                        break;
                    }

                    try {
                        long timestamp = Long.parseLong(parts[1]);
                        cancelOrder(timestamp);
                    } catch (NumberFormatException e) {
                        sendMessage("CANCEL_REJECTED|Invalid order timestamp");
                    }
                    break;
                default:
                    sendMessage("UNKNOWN_COMMAND");
            }
        }

        private boolean requireLogin() {
            if (username != null) {
                return true;
            }
            sendMessage("ERROR|Please connect first");
            return false;
        }

        private void checkCart(String request) {
            java.util.Map<String, Integer> checked = new java.util.LinkedHashMap<>();
            try {
                if (!request.isEmpty()) {
                    for (String entry : request.split(",", -1)) {
                        String[] item = entry.split(":", -1);
                        if (item.length != 2 || !inventory.containsKey(item[0])) {
                            throw new IllegalArgumentException();
                        }

                        int wanted = Integer.parseInt(item[1]);
                        if (wanted <= 0 || wanted > 100000 || checked.containsKey(item[0])) {
                            throw new IllegalArgumentException();
                        }
                        checked.put(item[0], wanted);
                    }
                }
            } catch (IllegalArgumentException ex) {
                sendMessage("CART_CHECK_ERROR|Invalid cart");
                return;
            }
            StringBuilder result = new StringBuilder();
            synchronized (inventory) {
                for (java.util.Map.Entry<String, Integer> item : checked.entrySet()) {
                    int available = Math.max(0, inventory.get(item.getKey()).getStock());
                    int requested = item.getValue();
                    int adjusted = requested;
                    if (requested > available) {
                        adjusted = available;
                    }
                    if (result.length() > 0) {
                        result.append(",");
                    }
                    result.append(item.getKey()).append(":").append(adjusted);
                }
            }
            sendMessage("CART_CHECK|" + result);
        }

        private void confirmOrder(String request) {
            Map<String, Integer> orderItems = new java.util.LinkedHashMap<>();
            try {
                if (request == null || request.isEmpty()) {
                    throw new IllegalArgumentException();
                }

                for (String entry : request.split(",", -1)) {
                    String[] item = entry.split(":", -1);
                    if (item.length != 2 || !inventory.containsKey(item[0])) {
                        throw new IllegalArgumentException();
                    }

                    String productId = item[0];
                    int quantity = Integer.parseInt(item[1]);
                    if (quantity <= 0 || quantity > 100000 || orderItems.containsKey(productId)) {
                        throw new IllegalArgumentException();
                    }
                    orderItems.put(productId, quantity);
                }
            } catch (IllegalArgumentException e) {
                sendMessage("ORDER_REJECTED|Invalid order");
                return;
            }

            try {
                long timestamp = placeOrder(username, orderItems);
                sendMessage("ORDER_CONFIRMED|" + timestamp);
            } catch (IllegalStateException e) {
                sendMessage("ORDER_REJECTED|" + e.getMessage());
            } catch (UnsupportedOperationException e) {
                sendMessage("ORDER_REJECTED|Order processing not ready");
            }
        }

        private void cancelOrder(long timestamp) {
            synchronized (inventory) {
                Order selectedOrder = null;
                for (Order order : getOrdersForUser(username)) {
                    if (order.getTimestamp() == timestamp) {
                        selectedOrder = order;
                        break;
                    }
                }
                if (selectedOrder == null) {
                    sendMessage("CANCEL_REJECTED|Order not found");
                    return;
                }
                if (selectedOrder.isCancelled()) {
                    sendMessage("CANCEL_REJECTED|Order already cancelled");
                    return;
                }

                Map<String, Integer> items = new java.util.LinkedHashMap<>();
                for (Order.OrderItem item : selectedOrder.getItems()) {
                    items.merge(item.getProductId(), item.getQuantity(), Integer::sum);
                }
                selectedOrder.setCancelled(true);
                restoreStock(items);
            }
            sendMessage("ORDER_CANCELLED|" + timestamp);
        }

        private void sendOrders() {
            ArrayList<Order> userOrders = getOrdersForUser(username);
            sendMessage("ORDERS_BEGIN");
            for (Order order : userOrders) {
                String status = order.isCancelled() ? "CANCELLED" : "CONFIRMED";
                sendMessage("ORDER_RECORD|" + order.getTimestamp() + "|" + status + "|" + order.getTotal());
                for (Order.OrderItem item : order.getItems()) {
                    sendMessage("ORDER_ITEM|" + order.getTimestamp() + "|" + item.getProductId() + "|" + item.getProductName() + "|" + item.getPrice() + "|" + item.getQuantity());
                }
            }
            sendMessage("ORDERS_END");
        }

        public synchronized void sendMessage(String message) {
            if (writer != null) {
                writer.println(message);
            }
        }

        private void cleanup() {
            clients.remove(this);
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
            System.out.println("Client disconnected: " + username);
        }
    }
}
