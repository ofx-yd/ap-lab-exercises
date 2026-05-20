package com.poker.ui.components;

import com.poker.model.Card;
import javafx.animation.FadeTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * JavaFX component rendering a single playing card with flip animation.
 */
public class CardView extends StackPane {

    private static final double CARD_WIDTH = 70;
    private static final double CARD_HEIGHT = 100;
    private static final double CORNER_RADIUS = 10;

    private final Card card;
    private final boolean compact;

    public CardView(Card card) {
        this(card, false);
    }

    public CardView(Card card, boolean compact) {
        this.card = card;
        this.compact = compact;
        render();
    }

    private void render() {
        getChildren().clear();

        double w = compact ? CARD_WIDTH * 0.8 : CARD_WIDTH;
        double h = compact ? CARD_HEIGHT * 0.8 : CARD_HEIGHT;

        if (card == null || card.isFaceDown()) {
            renderBack(w, h);
        } else {
            renderFront(w, h);
        }
    }

    private void renderFront(double w, double h) {
        // Card background
        Rectangle bg = new Rectangle(w, h);
        bg.setArcWidth(CORNER_RADIUS * 2);
        bg.setArcHeight(CORNER_RADIUS * 2);
        bg.setFill(Color.WHITE);
        bg.setStroke(Color.rgb(200, 200, 210));
        bg.setStrokeWidth(1.5);

        // Drop shadow effect
        bg.setEffect(new javafx.scene.effect.DropShadow(8, 2, 3, Color.rgb(0, 0, 0, 0.3)));

        boolean isRed = card.getSuit().isRed();
        Color cardColor = isRed ? Color.rgb(200, 30, 30) : Color.rgb(20, 20, 30);

        // Rank text (top-left)
        Text rankText = new Text(card.getRank().getDisplay());
        rankText.setFont(Font.font("Georgia", FontWeight.BOLD, compact ? 14 : 18));
        rankText.setFill(cardColor);

        // Suit symbol (center)
        Text suitText = new Text(card.getSuit().getSymbol());
        suitText.setFont(Font.font("Arial", compact ? 22 : 30));
        suitText.setFill(cardColor);

        // Small rank+suit bottom-right (rotated)
        Text rankSmall = new Text(card.getRank().getDisplay());
        rankSmall.setFont(Font.font("Georgia", FontWeight.BOLD, compact ? 10 : 13));
        rankSmall.setFill(cardColor);

        Text suitSmall = new Text(card.getSuit().getSymbol());
        suitSmall.setFont(Font.font("Arial", compact ? 10 : 13));
        suitSmall.setFill(cardColor);

        // Layout
        VBox topLeft = new VBox(0, rankText, suitSmall);
        topLeft.setAlignment(Pos.TOP_LEFT);

        StackPane center = new StackPane(suitText);
        center.setAlignment(Pos.CENTER);

        VBox layout = new VBox(2);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(topLeft, center);
        layout.setMaxSize(w - 8, h - 8);
        layout.setPadding(new javafx.geometry.Insets(4));

        getChildren().addAll(bg, layout);
        setPrefSize(w, h);
        setMaxSize(w, h);
    }

    private void renderBack(double w, double h) {
        Rectangle bg = new Rectangle(w, h);
        bg.setArcWidth(CORNER_RADIUS * 2);
        bg.setArcHeight(CORNER_RADIUS * 2);

        LinearGradient grad = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(15, 50, 100)),
                new Stop(0.5, Color.rgb(30, 80, 160)),
                new Stop(1, Color.rgb(15, 50, 100)));
        bg.setFill(grad);
        bg.setStroke(Color.rgb(255, 215, 0, 0.6));
        bg.setStrokeWidth(1.5);
        bg.setEffect(new javafx.scene.effect.DropShadow(8, 2, 3, Color.rgb(0, 0, 0, 0.4)));

        // Pattern overlay
        Rectangle inner = new Rectangle(w - 10, h - 10);
        inner.setArcWidth(8);
        inner.setArcHeight(8);
        inner.setFill(Color.TRANSPARENT);
        inner.setStroke(Color.rgb(255, 215, 0, 0.4));
        inner.setStrokeWidth(1);

        Text diamond = new Text("♦");
        diamond.setFont(Font.font("Arial", compact ? 18 : 24));
        diamond.setFill(Color.rgb(255, 215, 0, 0.5));

        getChildren().addAll(bg, inner, diamond);
        setPrefSize(w, h);
        setMaxSize(w, h);
    }

    public void flipReveal() {
        ScaleTransition st1 = new ScaleTransition(Duration.millis(150), this);
        st1.setFromX(1.0);
        st1.setToX(0.0);
        st1.setOnFinished(e -> {
            render();
            ScaleTransition st2 = new ScaleTransition(Duration.millis(150), this);
            st2.setFromX(0.0);
            st2.setToX(1.0);
            st2.play();
        });
        st1.play();
    }

    public void animateDeal() {
        setOpacity(0);
        setScaleX(0.5);
        setScaleY(0.5);
        FadeTransition ft = new FadeTransition(Duration.millis(300), this);
        ft.setFromValue(0);
        ft.setToValue(1);
        ScaleTransition sc = new ScaleTransition(Duration.millis(300), this);
        sc.setFromX(0.5);
        sc.setToX(1.0);
        sc.setFromY(0.5);
        sc.setToY(1.0);
        ft.play();
        sc.play();
    }

    public Card getCard() { return card; }
}
