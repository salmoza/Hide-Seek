module com.example.hideseek {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.example.lpsolver;

    exports com.example.hideseek;
    exports com.example.hideseek.ui;
    exports com.example.hideseek.ui.LP;
    exports com.example.hideseek.controller;
    exports com.example.hideseek.model;
    exports com.example.hideseek.ui.config;

    opens com.example.hideseek to javafx.fxml;
    opens com.example.hideseek.ui to javafx.fxml;
}