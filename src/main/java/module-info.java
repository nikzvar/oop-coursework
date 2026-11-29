module org.zvaryyka.app {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.zvaryyka.app to javafx.fxml;
    exports org.zvaryyka.app;
}
