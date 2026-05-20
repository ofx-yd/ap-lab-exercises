package com.chat;

import com.chat.ui.LoginDialog;
import javafx.application.Application;
import javafx.stage.Stage;

public class ChatApp extends Application {

    @Override
    public void start(Stage stage) {
        LoginDialog login = new LoginDialog(stage);
        login.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
