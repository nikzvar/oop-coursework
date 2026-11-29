package org.zvaryyka.app.view;

import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.Callable;

public abstract class TaskPane extends VBox {
    private final String title;
    private final TextArea output = new TextArea();
    protected final VBox inputs = new VBox(12);
    protected final HBox actions = new HBox(8);

    protected TaskPane(String title, String actionText) {
        this.title = title;
        getStyleClass().add("task-pane");
        setSpacing(14);

        Label heading = new Label(title);
        heading.getStyleClass().add("task-title");

        Button run = new Button(actionText);
        run.getStyleClass().add("primary-button");
        run.setDefaultButton(true);
        run.setOnAction(event -> run());
        actions.getChildren().add(run);

        output.setEditable(false);
        output.setWrapText(true);
        output.setPrefRowCount(6);
        output.setMinHeight(110);
        output.setPromptText("Здесь появится результат выполнения.");
        output.getStyleClass().add("result-area");

        Label outputLabel = new Label("Результат");
        outputLabel.getStyleClass().add("section-title");
        outputLabel.setLabelFor(output);
        VBox result = new VBox(6, outputLabel, output);
        VBox.setVgrow(output, Priority.ALWAYS);
        VBox.setVgrow(result, Priority.ALWAYS);
        getChildren().addAll(heading, inputs, actions, result);
    }

    public final String title() {
        return title;
    }

    protected abstract void run();

    protected final void runOperation(Callable<String> operation) {
        try {
            showResult(operation.call());
        } catch (Exception e) {
            showError(e);
        }
    }

    protected final void runInBackground(Callable<String> operation) {
        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return operation.call();
            }
        };
        setFormDisabled(true);
        task.setOnSucceeded(event -> {
            setFormDisabled(false);
            showResult(task.getValue());
        });
        task.setOnFailed(event -> {
            setFormDisabled(false);
            showError(task.getException());
        });
        showResult("Выполняется…");
        Thread thread = new Thread(task, "lab-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void setFormDisabled(boolean disabled) {
        inputs.setDisable(disabled);
        actions.setDisable(disabled);
    }

    protected final void showResult(String text) {
        output.setText(text);
        output.positionCaret(0);
        output.setScrollTop(0);
    }

    protected final void showError(Throwable error) {
        if (error instanceof InvocationTargetException invocation) {
            error = invocation.getTargetException();
        }
        String message = error.getMessage();
        showResult("Ошибка: " + (message == null || message.isBlank() ? error.getClass().getSimpleName() : message));
    }

    protected static VBox field(String title, Node control) {
        return field(title, control, control);
    }

    protected static VBox field(String title, Node content, Node labelTarget) {
        Label label = new Label(title);
        label.setLabelFor(labelTarget);
        return new VBox(5, label, content);
    }
}
