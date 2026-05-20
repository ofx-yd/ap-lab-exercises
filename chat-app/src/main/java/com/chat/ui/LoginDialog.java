package com.chat.ui;

import com.chat.client.ChatClient;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

/**
 * Login dialog: choose Server or Client mode, enter username and server details.
 */
public class LoginDialog {

    private final Stage stage;

    public LoginDialog(Stage stage) {
        this.stage = stage;
        build();
    }

    private void build() {
        stage.setTitle("Chat App");
        stage.setResizable(false);

        // Title
        Text title = new Text("💬 JavaFX Chat");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        title.setFill(Color.WHITE);

        Text sub = new Text("Multi-Client Messaging");
        sub.setFont(Font.font("Georgia", FontPosture.ITALIC, 14));
        sub.setFill(Color.rgb(150, 200, 150));

        // Mode toggle
        ToggleGroup modeGroup = new ToggleGroup();
        ToggleButton serverMode = new ToggleButton("🖥  Run Server");
        ToggleButton clientMode = new ToggleButton("💬  Join as Client");
        serverMode.setToggleGroup(modeGroup);
        clientMode.setToggleGroup(modeGroup);
        clientMode.setSelected(true);
        styleToggle(serverMode); styleToggle(clientMode);

        HBox modeRow = new HBox(8, serverMode, clientMode);
        modeRow.setAlignment(Pos.CENTER);

        // Fields
        TextField usernameField = new TextField();
        usernameField.setPromptText("Your username");
        styleField(usernameField);

        TextField hostField = new TextField("localhost");
        styleField(hostField);

        TextField portField = new TextField("9090");
        styleField(portField);

        Label usernameLabel = labelFor("Username:");
        Label hostLabel     = labelFor("Server Host:");
        Label portLabel     = labelFor("Port:");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.add(usernameLabel, 0, 0); grid.add(usernameField, 1, 0);
        grid.add(hostLabel,     0, 1); grid.add(hostField,     1, 1);
        grid.add(portLabel,     0, 2); grid.add(portField,     1, 2);

        // Show/hide host field based on mode
        clientMode.selectedProperty().addListener((o, ov, nv) -> {
            hostLabel.setVisible(nv); hostField.setVisible(nv);
            usernameLabel.setVisible(nv); usernameField.setVisible(nv);
        });
        serverMode.selectedProperty().addListener((o, ov, nv) -> {
            hostLabel.setVisible(!nv); hostField.setVisible(!nv);
            usernameLabel.setVisible(!nv); usernameField.setVisible(!nv);
        });

        // Connect / Start button
        Button connectBtn = new Button("Connect");
        connectBtn.setPrefWidth(200);
        connectBtn.setStyle("-fx-background-color:#1a5a3a;-fx-text-fill:white;" +
                "-fx-font-family:Georgia;-fx-font-weight:bold;-fx-font-size:14;" +
                "-fx-padding:10 20;-fx-background-radius:8;-fx-cursor:hand;");
        connectBtn.setOnMouseEntered(e -> connectBtn.setStyle(connectBtn.getStyle().replace("#1a5a3a","#20804a")));
        connectBtn.setOnMouseExited(e  -> connectBtn.setStyle(connectBtn.getStyle().replace("#20804a","#1a5a3a")));

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill:#ff6666;-fx-font-family:Georgia;");

        modeGroup.selectedToggleProperty().addListener((o, ov, nv) -> {
            if (serverMode.isSelected()) connectBtn.setText("Start Server");
            else connectBtn.setText("Connect");
        });

        connectBtn.setOnAction(e -> {
            errorLabel.setText("");
            int port;
            try { port = Integer.parseInt(portField.getText().trim()); }
            catch (NumberFormatException ex) { errorLabel.setText("Invalid port."); return; }

            if (serverMode.isSelected()) {
                // Open server window
                Stage serverStage = new Stage();
                ServerWindow sw = new ServerWindow(serverStage);
                sw.show();
                // Auto-start on the given port is handled inside ServerWindow
            } else {
                String uname = usernameField.getText().trim();
                String host  = hostField.getText().trim();
                if (uname.isEmpty()) { errorLabel.setText("Enter a username."); return; }
                if (host.isEmpty())  { errorLabel.setText("Enter a host."); return; }

                ChatClient client = new ChatClient();
                Stage clientStage = new Stage();
                ClientWindow cw = new ClientWindow(clientStage, client);
                cw.show();

                // Connect in background
                new Thread(() -> {
                    try {
                        client.connect(host, port, uname);
                    } catch (Exception ex) {
                        javafx.application.Platform.runLater(() ->
                                errorLabel.setText("Failed: " + ex.getMessage()));
                    }
                }, "ConnectThread").start();
            }
        });

        // Enter key connects
        portField.setOnAction(e -> connectBtn.fire());
        usernameField.setOnAction(e -> connectBtn.fire());

        VBox card = new VBox(14, title, sub, new Separator(), modeRow, grid, connectBtn, errorLabel);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30, 40, 30, 40));
        card.setStyle("-fx-background-color:#0d1a2a;-fx-background-radius:12;" +
                "-fx-border-color:#1a4a6a;-fx-border-radius:12;-fx-border-width:1;");
        card.setMaxWidth(400);

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color:#080e18;");
        root.setPadding(new Insets(30));

        stage.setScene(new Scene(root, 480, 520));
    }

    private Label labelFor(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:#aacccc;-fx-font-family:Georgia;-fx-font-size:13;");
        return l;
    }

    private void styleField(TextField f) {
        f.setPrefWidth(220);
        f.setStyle("-fx-background-color:#0a1828;-fx-text-fill:white;" +
                "-fx-prompt-text-fill:#445566;-fx-font-family:'Courier New';" +
                "-fx-border-color:#1a3a5a;-fx-border-radius:5;-fx-background-radius:5;-fx-padding:7;");
    }

    private void styleToggle(ToggleButton b) {
        b.setPrefWidth(160);
        String base = "-fx-font-family:Georgia;-fx-font-size:13;-fx-padding:8 14;" +
                "-fx-background-radius:7;-fx-cursor:hand;";
        b.setStyle(base + "-fx-background-color:#0a1828;-fx-text-fill:#aacccc;");
        b.selectedProperty().addListener((o, ov, nv) ->
                b.setStyle(base + (nv
                        ? "-fx-background-color:#1a4a8a;-fx-text-fill:white;-fx-border-color:#2a6aaa;-fx-border-radius:7;-fx-border-width:1;"
                        : "-fx-background-color:#0a1828;-fx-text-fill:#aacccc;")));
    }

    public void show() { stage.show(); }
}
