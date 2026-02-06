module com.example.streamingplatform {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.streamingplatform.ui to javafx.fxml;
    exports com.example.streamingplatform;
    opens com.example.streamingplatform.service to javafx.fxml;


}