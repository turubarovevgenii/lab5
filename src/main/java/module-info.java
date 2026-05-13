module com.example.demo5 {
    requires javafx.controls;
    requires javafx.fxml;
    requires telegrambots.client;
    requires telegrambots.longpolling;
    requires telegrambots.meta;
    requires okhttp3;


    exports com.example.demo5.proceror;
    opens com.example.demo5.proceror to javafx.fxml;
}