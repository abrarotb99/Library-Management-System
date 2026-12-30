package giftboxshop;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class GiftBoxClient {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private Thread listenerThread;

    public synchronized void connect(String host, int port, String username, Consumer<String> onMessage, Consumer<String> onDisconnect) throws IOException {
        if (isConnected()) {
            throw new IOException("Already connected to the server.");
        }
        Socket newSocket = new Socket(host, port);
        try {
            BufferedReader newReader = new BufferedReader(new InputStreamReader(newSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter newWriter = new PrintWriter(newSocket.getOutputStream(), true, StandardCharsets.UTF_8);
            socket = newSocket;
            reader = newReader;
            writer = newWriter;
            writer.println("CONNECT|" + username);
            if (writer.checkError()) {
                throw new IOException("Could not send the username to the server.");
            }
            listenerThread = new Thread(() -> {
                String reason = "Server disconnected.";
                try {
                    String line;
                    while ((line = newReader.readLine()) != null) {
                        onMessage.accept(line);
                    }
                } catch (IOException ex) {
                    reason = "Connection lost: " + ex.getMessage();
                } finally {
                    close();
                    onDisconnect.accept(reason);
                }
            }
            , "giftbox-server-listener");
            listenerThread.setDaemon(true);
            listenerThread.start();
        } catch (IOException | RuntimeException ex) {
            close();
            throw ex;
        }
    }

    public synchronized boolean isConnected() {
        return socket != null && !socket.isClosed();
    }

    public synchronized void sendMessage(String message) throws IOException {
        if (!isConnected() || writer == null) {
            throw new IOException("Not connected to the server.");
        }
        writer.println(message);
        if (writer.checkError()) {
            throw new IOException("Could not send message to the server.");
        }
    }

    public synchronized void close() {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
        socket = null;
        reader = null;
        writer = null;
    }
}
