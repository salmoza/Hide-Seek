module com.example.hideseek {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.hideseek to javafx.fxml;
    exports com.example.hideseek;
}