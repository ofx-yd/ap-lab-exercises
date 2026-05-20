package com.poker.ui.components;

import com.poker.model.Card;
import com.poker.model.Player;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.List;

/**
 * Displays a player's seat: avatar, name, chips, status, and hole cards.
 */
public class PlayerSeatView extends VBox {

    private final Player player;
    private final boolean isHuman;

    private final Label nameLabel;
    private final Label chipsLabel;
    private final Label statusLabel;
    private final HBox cardContainer;
    private final DealerChip dealerChip = new DealerChip();
    private final Label betLabel;
    private final StackPane avatarPane;
    private final Rectangle seatBg;

    public PlayerSeatView(Player player) {
        this.player = player;
        this.isHuman = player.isHuman();

        seatBg = new Rectangle();
        nameLabel = new Label(player.getName());
        chipsLabel = new Label("$" + player.getChips());
        statusLabel = new Label("");
        cardContainer = new HBox(4);
        betLabel = new Label("");
        avatarPane = createAvatar();

        build();
        refresh();
    }

    private void build() {
        setAlignment(Pos.CENTER);
        setSpacing(4);
        setPadding(new Insets(8));

        // Seat background
        seatBg.setWidth(130);
        seatBg.setHeight(isHuman ? 170 : 148);
        seatBg.setArcWidth(16);
        seatBg.setArcHeight(16);

        // Avatar circle
        avatarPane.setPrefSize(44, 44);

        // Labels
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, isHuman ? 14 : 12));
        nameLabel.setTextFill(Color.WHITE);

        chipsLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 13));
        chipsLabel.setTextFill(Color.rgb(255, 215, 0));

        statusLabel.setFont(Font.font("Arial", 10));
        statusLabel.setTextFill(Color.rgb(180, 220, 180));

        betLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 11));
        betLabel.setTextFill(Color.rgb(255, 180, 50));

        cardContainer.setAlignment(Pos.CENTER);

        VBox infoBox = new VBox(2, nameLabel, chipsLabel, statusLabel, betLabel);
        infoBox.setAlignment(Pos.CENTER);

        // Dealer chip - shown top-right of the seat
        dealerChip.setVisible(false);
        StackPane.setAlignment(dealerChip, Pos.TOP_RIGHT);
        StackPane.setMargin(dealerChip, new javafx.geometry.Insets(-14, -14, 0, 0));

        StackPane root = new StackPane();
        VBox content = new VBox(4, avatarPane, infoBox, cardContainer);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(5));

        root.getChildren().addAll(seatBg, content, dealerChip);
        getChildren().add(root);
    }

    private StackPane createAvatar() {
        Circle circle = new Circle(18);
        String initial = player.getName().substring(0, 1).toUpperCase();

        Color[] avatarColors = {
            Color.rgb(100, 60, 180),
            Color.rgb(60, 120, 200),
            Color.rgb(180, 80, 80),
            Color.rgb(80, 160, 80),
            Color.rgb(200, 120, 40),
            Color.rgb(160, 60, 120)
        };
        Color avatarColor = avatarColors[Math.abs(player.getName().hashCode()) % avatarColors.length];
        circle.setFill(avatarColor);
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(2);

        Label initLabel = new Label(initial);
        initLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        initLabel.setTextFill(Color.WHITE);

        StackPane pane = new StackPane(circle, initLabel);
        pane.setAlignment(Pos.CENTER);
        return pane;
    }

    public void refresh() {
        // Chips
        chipsLabel.setText("$" + player.getChips());

        // Status label
        String statusText = switch (player.getStatus()) {
            case FOLDED -> "Folded";
            case ALL_IN -> "All-In!";
            case ELIMINATED -> "Out";
            default -> player.getLastAction().isEmpty() ? "" : player.getLastAction();
        };
        statusLabel.setText(statusText);

        // Bet
        int bet = player.getCurrentBet();
        betLabel.setText(bet > 0 ? "Bet: $" + bet : "");

        // Background
        Color bg;
        if (player.isEliminated()) {
            bg = Color.rgb(40, 40, 40, 0.7);
        } else if (player.isFolded()) {
            bg = Color.rgb(60, 60, 60, 0.8);
        } else if (isHuman) {
            bg = Color.rgb(20, 60, 30, 0.95);
        } else {
            bg = Color.rgb(20, 30, 60, 0.95);
        }
        seatBg.setFill(bg);
        seatBg.setStroke(isHuman ? Color.rgb(100, 220, 100, 0.7) : Color.rgb(80, 100, 180, 0.5));
        seatBg.setStrokeWidth(isHuman ? 2.0 : 1.5);
    }

    public void setActive(boolean active) {
        if (active) {
            seatBg.setStroke(Color.rgb(255, 215, 0));
            seatBg.setStrokeWidth(3);
            Glow glow = new Glow(0.4);
            DropShadow ds = new DropShadow(15, Color.rgb(255, 215, 0, 0.6));
            ds.setInput(glow);
            seatBg.setEffect(ds);
        } else {
            seatBg.setEffect(null);
            refresh();
        }
    }

    public void updateCards() {
        cardContainer.getChildren().clear();
        List<Card> cards = player.getHoleCards();

        for (Card card : cards) {
            // Always hide opponent cards unless explicitly revealed (showdown sets faceDown=false)
            if (!isHuman) {
                Card faceDown = new Card(card.getSuit(), card.getRank());
                faceDown.setFaceDown(true);
                CardView cv = new CardView(faceDown, true);
                cv.animateDeal();
                cardContainer.getChildren().add(cv);
            } else {
                CardView cv = new CardView(card, true);
                cv.animateDeal();
                cardContainer.getChildren().add(cv);
            }
        }
    }

    /** Reveal all cards face-up at showdown. */
    public void revealCards() {
        cardContainer.getChildren().clear();
        for (Card card : player.getHoleCards()) {
            CardView cv = new CardView(card, true);
            cv.animateDeal();
            cardContainer.getChildren().add(cv);
        }
    }

    public void clearCards() {
        cardContainer.getChildren().clear();
    }

    public void showActionPulse(String actionText) {
        statusLabel.setText(actionText);
        FadeTransition ft = new FadeTransition(Duration.millis(200), statusLabel);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    public void showDealerChip(boolean show) {
        dealerChip.setVisible(show);
        if (show) dealerChip.animateMove();
    }

    public Player getPlayer() { return player; }
}
