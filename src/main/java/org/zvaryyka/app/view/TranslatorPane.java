package org.zvaryyka.app.view;

import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import org.zvaryyka.app.lab3.Translator;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public final class TranslatorPane extends TaskPane {
    private final FilePicker dictionary = new FilePicker("Выберите файл словаря", "dictionary-path");
    private final FilePicker textFile = new FilePicker("Выберите файл для перевода", "source-path");
    private final RadioButton manual = new RadioButton("Ввести вручную");
    private final RadioButton fromFile = new RadioButton("Прочитать из файла");
    private final TextArea text = new TextArea();

    public TranslatorPane() {
        super("3. Переводчик", "Перевести");

        ToggleGroup sources = new ToggleGroup();
        manual.setToggleGroup(sources);
        fromFile.setToggleGroup(sources);
        manual.setSelected(true);
        text.setId("source-text");
        text.setWrapText(true);
        text.setPrefRowCount(4);

        var manualField = field("Исходный текст", text);
        manualField.visibleProperty().bind(manual.selectedProperty());
        manualField.managedProperty().bind(manualField.visibleProperty());
        var fileField = field("Файл текста (UTF-8)", textFile, textFile.display);
        fileField.visibleProperty().bind(fromFile.selectedProperty());
        fileField.managedProperty().bind(fileField.visibleProperty());
        inputs.getChildren().addAll(field("Файл словаря (UTF-8)", dictionary, dictionary.display),
                field("Источник текста", new HBox(18, manual, fromFile), manual), manualField, fileField);
    }

    @Override
    protected void run() {
        try {
            Path dictionaryPath = dictionary.path();
            if (dictionaryPath == null) {
                throw new IllegalArgumentException("Выберите файл словаря.");
            }
            boolean useFile = fromFile.isSelected();
            Path sourcePath = useFile ? textFile.path() : null;
            String manualText = text.getText();
            if ((useFile && sourcePath == null) || (!useFile && manualText.isBlank())) {
                throw new IllegalArgumentException(useFile ? "Выберите файл текста." : "Введите текст для перевода.");
            }

            runInBackground(() -> {
                Translator translator = new Translator(dictionaryPath);
                String source = useFile ? Translator.readText(sourcePath) : manualText;
                if (source.isBlank()) {
                    throw new IllegalArgumentException("В выбранном файле нет текста для перевода.");
                }
                return translator.translate(source);
            });
        } catch (InvalidPathException e) {
            showError(new IllegalArgumentException("Недопустимый путь к файлу: " + e.getInput(), e));
        } catch (IllegalArgumentException e) {
            showError(e);
        }
    }

    private static final class FilePicker extends HBox {
        private final TextField display = new TextField();

        private FilePicker(String title, String inputId) {
            super(8);
            display.setId(inputId);
            display.setPromptText("Выберите файл или введите путь");
            HBox.setHgrow(display, Priority.ALWAYS);

            Button browse = new Button("Выбрать файл…");
            browse.setAccessibleText(title);
            browse.setOnAction(event -> {
                FileChooser chooser = new FileChooser();
                chooser.setTitle(title);
                chooser.getExtensionFilters().addAll(
                        new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt"),
                        new FileChooser.ExtensionFilter("Все файлы", "*"));
                setInitialDirectory(chooser);
                File selected = chooser.showOpenDialog(getScene().getWindow());
                if (selected != null) {
                    display.setText(selected.getAbsolutePath());
                }
            });
            getChildren().addAll(display, browse);
        }

        private Path path() {
            return display.getText().isBlank() ? null : Path.of(display.getText());
        }

        private void setInitialDirectory(FileChooser chooser) {
            try {
                Path current = path();
                Path parent = current == null ? null : current.toAbsolutePath().getParent();
                if (parent != null && Files.isDirectory(parent)) {
                    chooser.setInitialDirectory(parent.toFile());
                }
            } catch (InvalidPathException ignored) {

            }
        }
    }
}
