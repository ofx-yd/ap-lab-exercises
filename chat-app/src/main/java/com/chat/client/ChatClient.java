package com.chat.client;

import com.chat.model.ChatMessage;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Client-side network connection to the chat server.
 * Runs a background thread to receive messages.
 */
public class ChatClient {

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;
    private volatile boolean connected = false;
    private final List<MessageListener> listeners = new CopyOnWriteArrayList<>();

    public interface MessageListener {
        void onMessage(ChatMessage message);
        void onConnected(String username);
        void onDisconnected(String reason);
        void onError(String error);
    }

    public void addListener(MessageListener l) { listeners.add(l); }

    /**
     * Connect to server and send handshake.
     * Throws IOException if connection fails.
     */
    public void connect(String host, int port, String username) throws IOException {
        this.username = username.trim();
        socket = new Socket(host, port);
        socket.setSoTimeout(0); // blocking reads

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in  = new ObjectInputStream(socket.getInputStream());

        // Send handshake — server reads username from first message
        sendRaw(ChatMessage.broadcast(this.username, "CONNECT"));

        connected = true;

        // Start receive loop
        Thread recvThread = new Thread(this::receiveLoop, "ClientRecvThread");
        recvThread.setDaemon(true);
        recvThread.start();
    }

    private void receiveLoop() {
        try {
            while (connected) {
                ChatMessage msg = (ChatMessage) in.readObject();
                if (msg == null) continue;

                // Check for username-taken error
                if (msg.getType() == ChatMessage.Type.ERROR) {
                    listeners.forEach(l -> l.onError(msg.getContent()));
                    if (msg.getContent().contains("already taken") ||
                        msg.getContent().contains("1–20")) {
                        disconnect("Server rejected connection");
                        return;
                    }
                }

                // Detect first non-error = connected confirmed
                if (!isConfirmed && msg.getType() == ChatMessage.Type.SERVER_INFO
                        && msg.getContent().contains("joined")) {
                    isConfirmed = true;
                    final String u = username;
                    listeners.forEach(l -> l.onConnected(u));
                }

                final ChatMessage finalMsg = msg;
                listeners.forEach(l -> l.onMessage(finalMsg));
            }
        } catch (EOFException | java.net.SocketException e) {
            if (connected) disconnect("Connection lost");
        } catch (Exception e) {
            if (connected) {
                listeners.forEach(l -> l.onError("Network error: " + e.getMessage()));
                disconnect("Error");
            }
        }
    }

    private boolean isConfirmed = false;

    public void sendMessage(String text) {
        if (!connected || text == null || text.isBlank()) return;
        text = text.trim();

        // /w username message  →  whisper
        if (text.startsWith("/w ")) {
            String[] parts = text.split(" ", 3);
            if (parts.length == 3) {
                sendRaw(ChatMessage.whisper(username, parts[1], parts[2]));
                return;
            }
        }
        sendRaw(ChatMessage.broadcast(username, text));
    }

    private synchronized void sendRaw(ChatMessage msg) {
        try {
            if (out != null) { out.writeObject(msg); out.flush(); out.reset(); }
        } catch (IOException e) {
            listeners.forEach(l -> l.onError("Send failed: " + e.getMessage()));
        }
    }

    public void disconnect(String reason) {
        connected = false;
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        final String r = reason;
        listeners.forEach(l -> l.onDisconnected(r));
    }

    public boolean isConnected() { return connected; }
    public String getUsername()  { return username; }
}
