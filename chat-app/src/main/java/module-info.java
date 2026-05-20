module com.chat {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.base;

    exports com.chat;
    exports com.chat.model;
    exports com.chat.server;
    exports com.chat.client;
    exports com.chat.ui;
}
