package com.poker.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.function.Consumer;

/**
 * Welcome/setup screen allowing player to configure the game.
 */
public class SetupScreen extends StackPane {

    private final Consumer<Integer> onStartGame;

    public SetupScreen(Consumer<Integer> onStartGame) {
        this.onStartGame = onStartGame;
        build();
    }

    private void build() {
        // Dark background
        setStyle("-fx-background-color: #070c16;");
        setMinSize(900, 680);

        // Felt-textured center card
        Rectangle card = new Rectangle(500, 520);
        card.setArcWidth(24);
        card.setArcHeight(24);
        card.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(12, 35, 20)),
                new Stop(1, Color.rgb(8, 25, 50))));
        card.setStroke(Color.rgb(255, 215, 0, 0.4));
        card.setStrokeWidth(2);
        DropShadow ds = new DropShadow(40, Color.rgb(0, 0, 0, 0.8));
        Glow glow = new Glow(0.15);
        ds.setInput(glow);
        card.setEffect(ds);

        // Title
        Text title = new Text("TEXAS HOLD'EM");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 42));
        title.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 200, 50)),
                new Stop(0.5, Color.WHITE),
                new Stop(1, Color.rgb(255, 200, 50))));

        Text subtitle = new Text("POKER");
        subtitle.setFont(Font.font("Georgia", FontWeight.BOLD, 64));
        subtitle.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 180, 0)),
                new Stop(0.5, Color.rgb(255, 240, 150)),
                new Stop(1, Color.rgb(255, 180, 0))));
        DropShadow textShadow = new DropShadow(15, Color.rgb(255, 200, 0, 0.4));
        subtitle.setEffect(textShadow);

        // Suit decorations
        Text suits = new Text("♠  ♥  ♦  ♣");
        suits.setFont(Font.font("Arial", 28));
        suits.setFill(Color.rgb(200, 200, 200, 0.6));

        // Player count
        Label playerLabel = new Label("Number of Opponents");
        playerLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        playerLabel.setTextFill(Color.rgb(200, 220, 200));

        ToggleGroup tg = new ToggleGroup();
        HBox opponentButtons = new HBox(12);
        opponentButtons.setAlignment(Pos.CENTER);

        int[] counts = {1, 2, 3, 4, 5};
        for (int count : counts) {
            ToggleButton tb = new ToggleButton(String.valueOf(count));
            tb.setToggleGroup(tg);
            tb.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
            tb.setPrefSize(52, 52);
            styleToggleButton(tb);
            final int c = count;
            tb.setOnAction(e -> {});
            if (count == 3) tb.setSelected(true);
            opponentButtons.getChildren().add(tb);
        }

        // Chip info
        Label chipInfo = new Label("Starting chips: $1,000  •  Blinds: $10/$20");
        chipInfo.setFont(Font.font("Courier New", 13));
        chipInfo.setTextFill(Color.rgb(150, 180, 150));
        chipInfo.setTextAlignment(TextAlignment.CENTER);

        // AI info
        Label aiInfo = new Label("Face AI opponents: Conservative, Balanced & Aggressive");
        aiInfo.setFont(Font.font("Georgia", 12));
        aiInfo.setTextFill(Color.rgb(130, 160, 200));
        aiInfo.setWrapText(true);
        aiInfo.setTextAlignment(TextAlignment.CENTER);
        aiInfo.setMaxWidth(380);

        // Start button
        Button startBtn = new Button("DEAL ME IN");
        startBtn.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        startBtn.setPrefSize(260, 56);
        startBtn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #c8971e, #8b6010);" +
                "-fx-text-fill: #0a0a0a;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
        );
        startBtn.setOnMouseEntered(e -> startBtn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #ffd700, #c8971e);" +
                "-fx-text-fill: #0a0a0a;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
        ));
        startBtn.setOnMouseExited(e -> startBtn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #c8971e, #8b6010);" +
                "-fx-text-fill: #0a0a0a;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
        ));

        DropShadow btnGlow = new DropShadow(20, Color.rgb(255, 200, 0, 0.5));
        startBtn.setEffect(btnGlow);

        startBtn.setOnAction(e -> {
            Toggle selected = tg.getSelectedToggle();
            int numOpponents = selected != null
                    ? Integer.parseInt(((ToggleButton) selected).getText())
                    : 3;
            onStartGame.accept(numOpponents);
        });

        VBox content = new VBox(18, title, subtitle, suits,
                new Separator(), playerLabel, opponentButtons,
                chipInfo, aiInfo, startBtn);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(460);
        content.setPadding(new Insets(40, 30, 40, 30));

        getChildren().addAll(card, content);
    }

    private void styleToggleButton(ToggleButton tb) {
        String normal = "-fx-background-color: #1a2a3a; -fx-text-fill: #a0c0e0; " +
                "-fx-font-size: 18px; -fx-background-radius: 8; -fx-cursor: hand; " +
                "-fx-border-color: #2a4a6a; -fx-border-radius: 8; -fx-border-width: 1.5;";
        String selected = "-fx-background-color: #c8971e; -fx-text-fill: #0a0a0a; " +
                "-fx-font-size: 18px; -fx-background-radius: 8; -fx-cursor: hand; " +
                "-fx-border-color: #ffd700; -fx-border-radius: 8; -fx-border-width: 2;";

        tb.setStyle(normal);
        tb.selectedProperty().addListener((obs, ov, nv) ->
                tb.setStyle(nv ? selected : normal));
    }
}
