package com.chat.ui;

import com.chat.client.ChatClient;
import com.chat.model.ChatMessage;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.util.Arrays;

/**
 * Client chat window with message history, online users panel,
 * whisper support, and emoji shortcuts.
 */
public class ClientWindow {

    private final Stage stage;
    private final ChatClient client;
    private String username;

    private final VBox messageBox   = new VBox(6);
    private final ScrollPane scroll = new ScrollPane(messageBox);
    private final ListView<String> onlineUsers = new ListView<>();
    private final TextField inputField = new TextField();
    private final Label statusBar   = new Label("Connecting...");
    private final Label titleLabel  = new Label("Chat");

    public ClientWindow(Stage stage, ChatClient client) {
        this.stage  = stage;
        this.client = client;
        build();
        setupClientListeners();
    }

    private void build() {
        stage.setTitle("Chat Client");

        // ── Title bar ─────────────────────────────────────────────────────
        titleLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.WHITE);

        statusBar.setFont(Font.font("Georgia", 11));
        statusBar.setTextFill(Color.rgb(150, 200, 150));

        HBox titleBar = new HBox(10, titleLabel, new Separator(), statusBar);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(8, 12, 8, 12));
        titleBar.setStyle("-fx-background-color:#0f1e30;-fx-border-color:#1a3a5a;-fx-border-width:0 0 1 0;");

        // ── Message area ──────────────────────────────────────────────────
        messageBox.setPadding(new Insets(10, 10, 10, 10));
        messageBox.setStyle("-fx-background-color:#0a1520;");
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:#0a1520;-fx-background:#0a1520;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        // ── Online users ──────────────────────────────────────────────────
        onlineUsers.setStyle("-fx-background-color:#0a1520;-fx-control-inner-background:#0a1520;");
        onlineUsers.setPrefWidth(150);
        onlineUsers.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText("🟢 " + item);
                setStyle("-fx-text-fill:#88ee88;-fx-font-family:'Courier New';-fx-font-size:12;" +
                         "-fx-background-color:transparent;-fx-padding:4 6;");
            }
        });
        // Double-click to whisper
        onlineUsers.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                String selected = onlineUsers.getSelectionModel().getSelectedItem();
                if (selected != null && !selected.equals(username)) {
                    inputField.setText("/w " + selected + " ");
                    inputField.requestFocus();
                    inputField.positionCaret(inputField.getText().length());
                }
            }
        });

        Label usersTitle = new Label("Online");
        usersTitle.setStyle("-fx-text-fill:#88cc88;-fx-font-family:Georgia;-fx-font-weight:bold;-fx-padding:0 0 4 0;");
        Label whisperHint = new Label("↑ dbl-click to whisper");
        whisperHint.setStyle("-fx-text-fill:#556677;-fx-font-size:10;-fx-font-family:Georgia;");

        VBox usersPanel = new VBox(4, usersTitle, onlineUsers, whisperHint);
        VBox.setVgrow(onlineUsers, Priority.ALWAYS);
        usersPanel.setPadding(new Insets(8, 8, 8, 6));
        usersPanel.setStyle("-fx-background-color:#0c1828;-fx-border-color:#1a3a5a;-fx-border-width:0 0 0 1;");
        usersPanel.setPrefWidth(165);

        // ── Input bar ─────────────────────────────────────────────────────
        inputField.setPromptText("Type a message… (/w username msg for whisper)");
        inputField.setStyle("-fx-background-color:#0d1e30;-fx-text-fill:white;" +
                "-fx-prompt-text-fill:#445566;-fx-font-family:'Courier New';-fx-font-size:13;" +
                "-fx-border-color:#1a3a5a;-fx-border-width:1;-fx-background-radius:6;-fx-border-radius:6;-fx-padding:8;");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button sendBtn = new Button("Send ➤");
        sendBtn.setStyle("-fx-background-color:#1a5a3a;-fx-text-fill:white;-fx-font-family:Georgia;" +
                "-fx-font-weight:bold;-fx-font-size:13;-fx-padding:8 16;-fx-background-radius:6;-fx-cursor:hand;");
        sendBtn.setOnMouseEntered(e -> sendBtn.setStyle(sendBtn.getStyle().replace("#1a5a3a","#20804a")));
        sendBtn.setOnMouseExited(e  -> sendBtn.setStyle(sendBtn.getStyle().replace("#20804a","#1a5a3a")));

        // Emoji shortcuts bar
        String[] emojis = {"😀","😂","👍","❤️","🔥","😎","🤔","👏"};
        HBox emojiBar = new HBox(4);
        emojiBar.setPadding(new Insets(4, 0, 0, 0));
        for (String emoji : emojis) {
            Button eb = new Button(emoji);
            eb.setStyle("-fx-background-color:#0d1e30;-fx-font-size:14;-fx-padding:2 6;" +
                    "-fx-background-radius:4;-fx-cursor:hand;-fx-border-color:#1a3a5a;-fx-border-radius:4;");
            eb.setOnAction(e -> { inputField.appendText(emoji); inputField.requestFocus(); });
            emojiBar.getChildren().add(eb);
        }

        HBox inputRow = new HBox(8, inputField, sendBtn);
        inputRow.setAlignment(Pos.CENTER);

        VBox inputBox = new VBox(4, emojiBar, inputRow);
        inputBox.setPadding(new Insets(8, 10, 10, 10));
        inputBox.setStyle("-fx-background-color:#0c1828;-fx-border-color:#1a3a5a;-fx-border-width:1 0 0 0;");

        // ── Main layout ───────────────────────────────────────────────────
        HBox centerRow = new HBox(scroll, usersPanel);
        HBox.setHgrow(scroll, Priority.ALWAYS);
        VBox.setVgrow(centerRow, Priority.ALWAYS);

        VBox root = new VBox(titleBar, centerRow, inputBox);
        VBox.setVgrow(centerRow, Priority.ALWAYS);
        root.setStyle("-fx-background-color:#0a1520;");

        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.setMinWidth(600);
        stage.setMinHeight(440);

        // Send on Enter
        inputField.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) doSend(); });
        sendBtn.setOnAction(e -> doSend());

        stage.setOnCloseRequest(e -> client.disconnect("Window closed"));
    }

    private void doSend() {
        String text = inputField.getText().trim();
        if (text.isEmpty() || !client.isConnected()) return;
        client.sendMessage(text);
        inputField.clear();
    }

    private void setupClientListeners() {
        client.addListener(new ChatClient.MessageListener() {
            @Override public void onConnected(String uname) {
                Platform.runLater(() -> {
                    username = uname;
                    stage.setTitle("Chat — " + uname);
                    titleLabel.setText("💬 " + uname);
                    statusBar.setText("Connected");
                    statusBar.setStyle("-fx-text-fill:#44ee88;-fx-font-family:Georgia;");
                });
            }
            @Override public void onMessage(ChatMessage msg) {
                Platform.runLater(() -> displayMessage(msg));
            }
            @Override public void onDisconnected(String reason) {
                Platform.runLater(() -> {
                    statusBar.setText("Disconnected: " + reason);
                    statusBar.setStyle("-fx-text-fill:#ff6666;-fx-font-family:Georgia;");
                    inputField.setDisable(true);
                    addSystemMessage("⚠ Disconnected: " + reason);
                });
            }
            @Override public void onError(String error) {
                Platform.runLater(() -> addSystemMessage("⚠ " + error));
            }
        });
    }

    private void displayMessage(ChatMessage msg) {
        switch (msg.getType()) {
            case USER_MESSAGE -> addChatBubble(msg.getSender(), msg.getContent(),
                    msg.getSender().equals(username), msg.getTimestamp(), false);
            case WHISPER     -> addChatBubble(msg.getSender(), "🔒 " + msg.getContent(),
                    msg.getSender().equals(username), msg.getTimestamp(), true);
            case SERVER_INFO -> addSystemMessage(msg.getContent());
            case ERROR       -> addSystemMessage("⚠ " + msg.getContent());
            case USER_LIST   -> updateUserList(msg.getContent());
            default -> {}
        }
    }

    private void addChatBubble(String sender, String text, boolean isMe, String time, boolean isWhisper) {
        // Sender label
        Label senderLbl = new Label(isMe ? "You" : sender);
        senderLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 11));
        senderLbl.setTextFill(isMe ? Color.rgb(100, 200, 255) : Color.rgb(150, 220, 150));

        // Time label
        Label timeLbl = new Label(time);
        timeLbl.setFont(Font.font("Courier New", 10));
        timeLbl.setTextFill(Color.rgb(100, 120, 140));

        // Message text
        Text msgText = new Text(text);
        msgText.setFont(Font.font("Georgia", 13));
        msgText.setFill(isWhisper ? Color.rgb(255, 200, 100) : Color.WHITE);
        msgText.setWrappingWidth(420);

        TextFlow flow = new TextFlow(msgText);

        HBox header = new HBox(6, senderLbl, timeLbl);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox bubble = new VBox(3, header, flow);
        bubble.setPadding(new Insets(8, 12, 8, 12));
        bubble.setMaxWidth(480);

        String bubbleBg = isWhisper ? "#1a1500" : (isMe ? "#0d2a40" : "#0d1e14");
        String borderColor = isWhisper ? "#5a4000" : (isMe ? "#1a5a8a" : "#1a4a2a");
        bubble.setStyle("-fx-background-color:" + bubbleBg + ";-fx-background-radius:10;" +
                "-fx-border-color:" + borderColor + ";-fx-border-radius:10;-fx-border-width:1;");

        HBox row = new HBox(bubble);
        row.setPadding(new Insets(2, 10, 2, 10));
        row.setAlignment(isMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        messageBox.getChildren().add(row);
        scrollToBottom();
    }

    private void addSystemMessage(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Georgia", FontPosture.ITALIC, 12));
        lbl.setTextFill(Color.rgb(150, 170, 150));
        lbl.setStyle("-fx-padding:2 10;");
        lbl.setWrapText(true);
        HBox row = new HBox(lbl);
        row.setAlignment(Pos.CENTER);
        messageBox.getChildren().add(row);
        scrollToBottom();
    }

    private void updateUserList(String csv) {
        onlineUsers.getItems().clear();
        if (!csv.isBlank()) {
            Arrays.stream(csv.split(","))
                  .map(String::trim)
                  .filter(s -> !s.isEmpty())
                  .forEach(onlineUsers.getItems()::add);
        }
    }

    private void scrollToBottom() {
        Platform.runLater(() -> scroll.setVvalue(1.0));
    }

    public void show() { stage.show(); }
}
