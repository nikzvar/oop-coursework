package org.zvaryyka.app.view;

import javafx.scene.control.ComboBox;
import org.zvaryyka.app.lab2.Repeat;
import org.zvaryyka.app.lab2.RepeatRunner;
import org.zvaryyka.app.lab2.Sample;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;

public final class RepeatPane extends TaskPane {
    private final RepeatRunner runner = new RepeatRunner();
    private final ComboBox<MethodChoice> methods = new ComboBox<>();

    public RepeatPane() {
        super("2. Аннотации и рефлексия", "Выполнить");
        methods.getItems().add(new MethodChoice("Все аннотированные protected и private методы", null));
        for (Method method : runner.findMethods(Sample.class)) {
            String parameters = Arrays.stream(method.getParameterTypes())
                    .map(Class::getSimpleName)
                    .collect(Collectors.joining(", "));
            String label = "%s(%s) · %d выз.".formatted(
                    method.getName(), parameters, method.getAnnotation(Repeat.class).value());
            methods.getItems().add(new MethodChoice(label, method));
        }
        methods.getSelectionModel().selectFirst();
        methods.setMaxWidth(Double.MAX_VALUE);
        inputs.getChildren().add(field("Методы класса Sample", methods));
    }

    @Override
    protected void run() {
        Method selected = methods.getValue().method();
        runOperation(() -> runner.run(new Sample(), method -> selected == null || method.equals(selected)));
    }

    private record MethodChoice(String label, Method method) {
        @Override
        public String toString() {
            return label;
        }
    }
}
