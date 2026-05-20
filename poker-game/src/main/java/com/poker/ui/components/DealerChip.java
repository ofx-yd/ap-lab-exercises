package com.poker.ui.components;

import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * The dealer button chip — a white circle with "D" shown next to the dealer's seat.
 */
public class DealerChip extends StackPane {

    public DealerChip() {
        Circle outer = new Circle(16);
        outer.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.WHITE),
                new Stop(0.5, Color.rgb(240, 240, 240)),
                new Stop(1, Color.rgb(200, 200, 200))));
        outer.setStroke(Color.rgb(60, 60, 60));
        outer.setStrokeWidth(2.5);

        Circle inner = new Circle(11);
        inner.setFill(Color.TRANSPARENT);
        inner.setStroke(Color.rgb(150, 150, 150));
        inner.setStrokeWidth(1);

        Text label = new Text("D");
        label.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        label.setFill(Color.rgb(30, 30, 30));

        DropShadow shadow = new DropShadow(6, Color.rgb(0, 0, 0, 0.5));
        Glow glow = new Glow(0.2);
        shadow.setInput(glow);
        outer.setEffect(shadow);

        getChildren().addAll(outer, inner, label);
        setAlignment(Pos.CENTER);
        setMaxSize(36, 36);
        setMinSize(36, 36);
    }

    /** Pop animation when dealer moves to a new seat. */
    public void animateMove() {
        setScaleX(0.3); setScaleY(0.3);
        ScaleTransition st = new ScaleTransition(Duration.millis(350), this);
        st.setFromX(0.3); st.setToX(1.1);
        st.setFromY(0.3); st.setToY(1.1);
        st.setOnFinished(e -> {
            ScaleTransition st2 = new ScaleTransition(Duration.millis(120), this);
            st2.setToX(1.0); st2.setToY(1.0);
            st2.play();
        });
        st.play();
    }
}
