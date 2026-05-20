package com.chat.ui;

import com.chat.model.ChatMessage;
import com.chat.server.ChatServer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

/**
 * Server dashboard window — start/stop server, view connections and log.
 */
public class ServerWindow {

    private final Stage stage;
    private ChatServer server;

    private final TextArea logArea    = new TextArea();
    private final ListView<String> userList = new ListView<>();
    private final Label statusLabel   = new Label("● Stopped");
    private final Label countLabel    = new Label("0 clients");
    private final Button startBtn     = new Button("Start Server");
    private final Button stopBtn      = new Button("Stop Server");
    private final TextField portField = new TextField(String.valueOf(ChatServer.DEFAULT_PORT));

    public ServerWindow(Stage stage) {
        this.stage = stage;
        build();
    }

    private void build() {
        stage.setTitle("Chat Server");

        // ── Top bar ────────────────────────────────────────────────────────
        Label portLabel = new Label("Port:");
        portLabel.setStyle("-fx-text-fill:white;-fx-font-family:Georgia;");
        portField.setPrefWidth(70);
        portField.setStyle("-fx-background-color:#1a2a3a;-fx-text-fill:white;-fx-font-family:'Courier New';");

        statusLabel.setStyle("-fx-text-fill:#44ff44;-fx-font-weight:bold;-fx-font-family:Georgia;");
        countLabel.setStyle("-fx-text-fill:#aaaaaa;-fx-font-family:Georgia;");

        styleBtn(startBtn, "#155215", "#208020");
        styleBtn(stopBtn,  "#7a1515", "#b02020");
        stopBtn.setDisable(true);

        startBtn.setOnAction(e -> startServer());
        stopBtn.setOnAction(e  -> stopServer());

        HBox topBar = new HBox(10, portLabel, portField, startBtn, stopBtn,
                new Separator(), statusLabel, countLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 12, 10, 12));
        topBar.setStyle("-fx-background-color:#0d1a2a;-fx-border-color:#1a3a2a;-fx-border-width:0 0 1 0;");

        // ── Center: log + user list ────────────────────────────────────────
        logArea.setEditable(false);
        logArea.setWrapText(true);
        logArea.setStyle("-fx-control-inner-background:#0a1018;-fx-text-fill:#a0e0a0;" +
                "-fx-font-family:'Courier New';-fx-font-size:12;");
        VBox.setVgrow(logArea, Priority.ALWAYS);

        Label logTitle = new Label("Server Log");
        logTitle.setStyle("-fx-text-fill:#88cc88;-fx-font-family:Georgia;-fx-font-weight:bold;");

        Label usersTitle = new Label("Online Users");
        usersTitle.setStyle("-fx-text-fill:#88cc88;-fx-font-family:Georgia;-fx-font-weight:bold;");

        userList.setStyle("-fx-background-color:#0a1018;-fx-control-inner-background:#0a1018;");
        userList.setPrefWidth(160);

        VBox logBox = new VBox(4, logTitle, logArea);
        VBox.setVgrow(logBox, Priority.ALWAYS);
        HBox.setHgrow(logBox, Priority.ALWAYS);

        VBox usersBox = new VBox(4, usersTitle, userList);
        VBox.setVgrow(userList, Priority.ALWAYS);
        usersBox.setPrefWidth(170);
        usersBox.setPadding(new Insets(0, 0, 0, 8));

        HBox center = new HBox(10, logBox, usersBox);
        center.setPadding(new Insets(10, 12, 10, 12));
        center.setStyle("-fx-background-color:#0d1a2a;");
        VBox.setVgrow(center, Priority.ALWAYS);

        // ── Root ──────────────────────────────────────────────────────────
        VBox root = new VBox(topBar, center);
        VBox.setVgrow(center, Priority.ALWAYS);
        root.setStyle("-fx-background-color:#0d1a2a;");

        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.setMinWidth(500);
        stage.setMinHeight(380);
    }

    private void startServer() {
        int port;
        try { port = Integer.parseInt(portField.getText().trim()); }
        catch (NumberFormatException e) { appendLog("Invalid port number."); return; }

        server = new ChatServer(port);
        server.addListener(new ChatServer.ServerEventListener() {
            @Override public void onClientJoined(String u) {
                Platform.runLater(() -> { userList.getItems().add(u); updateCount(); });
            }
            @Override public void onClientLeft(String u) {
                Platform.runLater(() -> { userList.getItems().remove(u); updateCount(); });
            }
            @Override public void onMessageBroadcast(ChatMessage m) {
                Platform.runLater(() -> appendLog("[MSG] " + m.getSender() + ": " + m.getContent()));
            }
            @Override public void onLog(String msg) {
                Platform.runLater(() -> appendLog(msg));
            }
        });

        try {
            server.start();
            startBtn.setDisable(true);
            stopBtn.setDisable(false);
            portField.setDisable(true);
            statusLabel.setText("● Running");
            statusLabel.setStyle("-fx-text-fill:#44ff44;-fx-font-weight:bold;-fx-font-family:Georgia;");
        } catch (Exception e) {
            appendLog("Failed to start: " + e.getMessage());
        }
    }

    private void stopServer() {
        if (server != null) server.stop();
        userList.getItems().clear();
        startBtn.setDisable(false);
        stopBtn.setDisable(true);
        portField.setDisable(false);
        statusLabel.setText("● Stopped");
        statusLabel.setStyle("-fx-text-fill:#ff4444;-fx-font-weight:bold;-fx-font-family:Georgia;");
        updateCount();
    }

    private void updateCount() {
        int n = server != null ? server.getClientCount() : 0;
        countLabel.setText(n + " client" + (n == 1 ? "" : "s"));
    }

    private void appendLog(String msg) {
        logArea.appendText(msg + "\n");
    }

    private void styleBtn(Button b, String normal, String hover) {
        String t = "-fx-background-color:%s;-fx-text-fill:white;-fx-font-size:12px;" +
                   "-fx-font-family:Georgia;-fx-font-weight:bold;-fx-padding:6 14;" +
                   "-fx-background-radius:6;-fx-cursor:hand;";
        b.setStyle(String.format(t, normal));
        b.setOnMouseEntered(e -> b.setStyle(String.format(t, hover)));
        b.setOnMouseExited(e  -> b.setStyle(String.format(t, normal)));
    }

    public void show() { stage.show(); }
}
