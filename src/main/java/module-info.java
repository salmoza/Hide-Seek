module com.example.hideseek {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.example.lpsolver;
    requires org.controlsfx.controls;


    opens com.example.hideseek to javafx.fxml;
    exports com.example.hideseek;
}