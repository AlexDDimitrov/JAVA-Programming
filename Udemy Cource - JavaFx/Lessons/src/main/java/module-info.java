module com.example.udemycourcejavafx {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.udemycourcejavafx to javafx.fxml;
    exports com.example.udemycourcejavafx;
}