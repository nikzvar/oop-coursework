package org.zvaryyka.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class CourseworkApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(CourseworkApplication.class.getResource("coursework-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
        stage.setTitle("Курсовая работа");
        stage.setMinWidth(740);
        stage.setMinHeight(540);
        stage.setScene(scene);
        stage.show();
    }
}
