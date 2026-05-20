package com.chat.server;

import com.chat.model.ChatMessage;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Multi-client TCP chat server.
 * Accepts connections, manages client handlers, broadcasts messages.
 */
public class ChatServer {

    public static final int DEFAULT_PORT = 9090;
    private static final int MAX_CLIENTS = 20;

    private final int port;
    private ServerSocket serverSocket;
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
    private final List<ServerEventListener> listeners = new ArrayList<>();
    private volatile boolean running = false;

    public interface ServerEventListener {
        void onClientJoined(String username);
        void onClientLeft(String username);
        void onMessageBroadcast(ChatMessage message);
        void onLog(String message);
    }

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        log("Server started on port " + port);

        Thread acceptThread = new Thread(this::acceptLoop, "ServerAcceptThread");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                if (clients.size() >= MAX_CLIENTS) {
                    socket.close();
                    continue;
                }
                ClientHandler handler = new ClientHandler(socket, this);
                Thread t = new Thread(handler, "Client-" + socket.getPort());
                t.setDaemon(true);
                t.start();
            } catch (IOException e) {
                if (running) log("Accept error: " + e.getMessage());
            }
        }
    }

    // Called by ClientHandler once username is confirmed
    void registerClient(String username, ClientHandler handler) {
        clients.put(username, handler);
        log(username + " joined. Online: " + clients.size());
        broadcast(ChatMessage.serverInfo("🟢 " + username + " joined the chat"));
        broadcastUserList();
        listeners.forEach(l -> l.onClientJoined(username));
    }

    void removeClient(String username) {
        if (clients.remove(username) != null) {
            log(username + " left. Online: " + clients.size());
            broadcast(ChatMessage.serverInfo("🔴 " + username + " left the chat"));
            broadcastUserList();
            listeners.forEach(l -> l.onClientLeft(username));
        }
    }

    void handleMessage(ChatMessage msg) {
        listeners.forEach(l -> l.onMessageBroadcast(msg));

        if (msg.getType() == ChatMessage.Type.WHISPER) {
            // Private message
            String target = msg.getRecipient();
            ClientHandler targetHandler = clients.get(target);
            if (targetHandler != null) {
                targetHandler.send(msg);
                // Echo back to sender too
                ClientHandler senderHandler = clients.get(msg.getSender());
                if (senderHandler != null) senderHandler.send(msg);
            } else {
                ClientHandler senderHandler = clients.get(msg.getSender());
                if (senderHandler != null)
                    senderHandler.send(ChatMessage.error("User '" + target + "' not found."));
            }
        } else {
            broadcast(msg);
        }
    }

    void broadcast(ChatMessage msg) {
        for (ClientHandler handler : clients.values()) {
            handler.send(msg);
        }
    }

    private void broadcastUserList() {
        String csv = String.join(",", clients.keySet());
        broadcast(ChatMessage.userList(csv));
    }

    boolean isUsernameTaken(String username) {
        return clients.containsKey(username);
    }

    public void stop() {
        running = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        clients.values().forEach(ClientHandler::disconnect);
        clients.clear();
        log("Server stopped.");
    }

    public int getClientCount() { return clients.size(); }
    public Set<String> getOnlineUsers() { return clients.keySet(); }
    public boolean isRunning() { return running; }

    public void addListener(ServerEventListener l) { listeners.add(l); }

    private void log(String msg) {
        listeners.forEach(l -> l.onLog(msg));
        System.out.println("[Server] " + msg);
    }
}
