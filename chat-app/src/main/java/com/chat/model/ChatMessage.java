package com.chat.model;

import java.io.Serializable;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Serializable message passed between server and clients over sockets.
 */
public class ChatMessage implements Serializable {

    public enum Type {
        USER_MESSAGE,   // Normal chat message
        SERVER_INFO,    // Server announcement (join/leave/etc)
        PRIVATE,        // Direct message to one user
        USER_LIST,      // Updated list of online users
        WHISPER,        // Whisper from another user
        ERROR           // Error from server
    }

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final Type type;
    private final String sender;
    private final String recipient; // null = broadcast
    private final String content;
    private final String timestamp;

    public ChatMessage(Type type, String sender, String recipient, String content) {
        this.type      = type;
        this.sender    = sender;
        this.recipient = recipient;
        this.content   = content;
        this.timestamp = LocalTime.now().format(TIME_FMT);
    }

    // Convenience constructors
    public static ChatMessage broadcast(String sender, String content) {
        return new ChatMessage(Type.USER_MESSAGE, sender, null, content);
    }

    public static ChatMessage serverInfo(String content) {
        return new ChatMessage(Type.SERVER_INFO, "Server", null, content);
    }

    public static ChatMessage whisper(String sender, String recipient, String content) {
        return new ChatMessage(Type.WHISPER, sender, recipient, content);
    }

    public static ChatMessage userList(String userListCsv) {
        return new ChatMessage(Type.USER_LIST, "Server", null, userListCsv);
    }

    public static ChatMessage error(String content) {
        return new ChatMessage(Type.ERROR, "Server", null, content);
    }

    public Type getType()      { return type; }
    public String getSender()  { return sender; }
    public String getRecipient(){ return recipient; }
    public String getContent() { return content; }
    public String getTimestamp(){ return timestamp; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + sender + ": " + content;
    }
}
