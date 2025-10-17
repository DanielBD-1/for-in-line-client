module com.jetbrains.forinlineclient {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;


    opens client to javafx.fxml;
    exports client;
}