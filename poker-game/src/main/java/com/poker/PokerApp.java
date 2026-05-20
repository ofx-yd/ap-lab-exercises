package com.poker;

import com.poker.engine.GameEngine;
import com.poker.ui.GameTable;
import com.poker.ui.SetupScreen;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

public class PokerApp extends Application {

    private Stage primaryStage;
    private GameEngine gameEngine;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Texas Hold'em Poker");
        stage.setMinWidth(800);
        stage.setMinHeight(650);
        stage.setResizable(true);   // allow user to resize
        showSetupScreen();
        stage.show();
    }

    private void showSetupScreen() {
        SetupScreen setup = new SetupScreen(this::startGame);
        Scene scene = new Scene(setup, 900, 680);
        primaryStage.setScene(scene);
        primaryStage.setWidth(900);
        primaryStage.setHeight(680);
    }

    private void startGame(int numOpponents) {
        gameEngine = new GameEngine();
        gameEngine.setupGame(numOpponents);

        GameTable table = new GameTable(gameEngine);
        table.initializeSeats();

        Scene scene = new Scene(table);
        primaryStage.setScene(scene);
        primaryStage.setWidth(1100);
        primaryStage.setHeight(800);
        primaryStage.centerOnScreen();

        PauseTransition delay = new PauseTransition(Duration.millis(600));
        delay.setOnFinished(e -> gameEngine.startNewHand());
        delay.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
