package org.zvaryyka.app.view;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import org.zvaryyka.app.lab4.StreamOperation;

import java.util.EnumMap;
import java.util.Map;

public final class StreamPane extends TaskPane {
    private final ComboBox<StreamOperation> methods = new ComboBox<>();
    private final TextArea input = new TextArea();

    public StreamPane() {
        super("4. Методы Stream API", "Выполнить");
        methods.getItems().setAll(StreamOperation.values());
        methods.setMaxWidth(Double.MAX_VALUE);
        input.setId("stream-input");
        input.setWrapText(true);
        input.setPrefRowCount(4);

        Map<StreamOperation, String> drafts = new EnumMap<>(StreamOperation.class);
        methods.valueProperty().addListener((property, previous, current) -> {
            if (previous != null) {
                drafts.put(previous, input.getText());
            }
            if (current == null) {
                return;
            }
            input.setText(drafts.getOrDefault(current, ""));
            showResult("");
        });
        methods.getSelectionModel().selectFirst();
        inputs.getChildren().addAll(field("Метод", methods), field("Входные данные", input));
    }

    @Override
    protected void run() {
        runOperation(() -> methods.getValue().run(input.getText()));
    }
}
