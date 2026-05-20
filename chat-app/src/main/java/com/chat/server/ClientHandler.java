package com.chat.server;

import com.chat.model.ChatMessage;

import java.io.*;
import java.net.Socket;

/**
 * Handles one connected client: reads messages in a loop,
 * validates username on connect, and relays to the server.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ChatServer server;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;
    private volatile boolean connected = false;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in  = new ObjectInputStream(socket.getInputStream());

            // First message must be a handshake with the username
            ChatMessage handshake = (ChatMessage) in.readObject();
            username = handshake.getSender().trim();

            if (username.isEmpty() || username.length() > 20) {
                send(ChatMessage.error("Username must be 1–20 characters."));
                socket.close();
                return;
            }
            if (server.isUsernameTaken(username)) {
                send(ChatMessage.error("Username '" + username + "' is already taken."));
                socket.close();
                return;
            }

            connected = true;
            server.registerClient(username, this);

            // Main read loop
            while (connected) {
                ChatMessage msg = (ChatMessage) in.readObject();
                if (msg != null) server.handleMessage(msg);
            }

        } catch (EOFException | java.net.SocketException e) {
            // Client disconnected cleanly
        } catch (Exception e) {
            System.err.println("[ClientHandler] Error: " + e.getMessage());
        } finally {
            disconnect();
            if (username != null) server.removeClient(username);
        }
    }

    public synchronized void send(ChatMessage msg) {
        try {
            if (out != null) {
                out.writeObject(msg);
                out.flush();
                out.reset(); // prevent memory leak for repeated sends
            }
        } catch (IOException e) {
            disconnect();
        }
    }

    public void disconnect() {
        connected = false;
        try { if (socket != null && !socket.isClosed()) socket.close(); } catch (IOException ignored) {}
    }

    public String getUsername() { return username; }
}
