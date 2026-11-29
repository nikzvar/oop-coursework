package org.zvaryyka.app;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import org.zvaryyka.app.view.MovementPane;
import org.zvaryyka.app.view.RepeatPane;
import org.zvaryyka.app.view.StreamPane;
import org.zvaryyka.app.view.TaskPane;
import org.zvaryyka.app.view.TranslatorPane;

public class CourseworkController {
    @FXML
    private ListView<String> taskList;
    @FXML
    private ScrollPane taskHost;

    @FXML
    private void initialize() {
        TaskPane[] tasks = {new MovementPane(), new RepeatPane(), new TranslatorPane(), new StreamPane()};
        for (TaskPane task : tasks) {
            taskList.getItems().add(task.title());
        }
        taskList.getSelectionModel().selectedIndexProperty().addListener((property, previous, current) -> {
            if (current.intValue() >= 0) {
                taskHost.setContent(tasks[current.intValue()]);
                taskHost.setVvalue(0);
            }
        });
        taskList.getSelectionModel().selectFirst();
    }
}
