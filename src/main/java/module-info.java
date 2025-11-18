module org.example.bankclient {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.rmi;
    requires com.google.gson;


    opens org.example.bank to javafx.fxml;
    exports org.example.bank;
}