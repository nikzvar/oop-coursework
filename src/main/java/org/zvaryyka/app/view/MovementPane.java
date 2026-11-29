package org.zvaryyka.app.view;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.zvaryyka.app.lab1.Fly;
import org.zvaryyka.app.lab1.Hero;
import org.zvaryyka.app.lab1.HorseRide;
import org.zvaryyka.app.lab1.MoveStrategy;
import org.zvaryyka.app.lab1.Point;
import org.zvaryyka.app.lab1.Walk;

import java.util.StringJoiner;

public final class MovementPane extends TaskPane {
    private final TextField name = new TextField("Герой");
    private final ComboBox<Movement> strategy = new ComboBox<>();
    private final TextField targetX = new TextField("3");
    private final TextField targetY = new TextField("4");
    private StringJoiner history = new StringJoiner("\n");
    private Hero hero;

    public MovementPane() {
        super("1. Перемещение героя", "Переместить");

        strategy.getItems().setAll(Movement.values());
        strategy.getSelectionModel().selectFirst();
        strategy.setMaxWidth(Double.MAX_VALUE);
        VBox xField = field("Координата X", targetX);
        VBox yField = field("Координата Y", targetY);
        HBox.setHgrow(xField, Priority.ALWAYS);
        HBox.setHgrow(yField, Priority.ALWAYS);
        inputs.getChildren().addAll(field("Имя героя", name), field("Способ перемещения", strategy),
                new HBox(12, xField, yField));

        Button reset = new Button("Сбросить героя");
        reset.setOnAction(event -> {
            hero = null;
            history = new StringJoiner("\n");
            name.setEditable(true);
            showResult("");
            name.requestFocus();
        });
        actions.getChildren().add(reset);
    }

    @Override
    protected void run() {
        runOperation(() -> {
            Point target = new Point(coordinate(targetX, "X"), coordinate(targetY, "Y"));
            MoveStrategy movement = strategy.getValue().implementation;
            if (hero == null) {
                String heroName = name.getText().strip();
                if (heroName.isEmpty()) {
                    throw new IllegalArgumentException("Введите имя героя.");
                }
                Hero newHero = new Hero(heroName, new Point(0, 0), movement);
                history.add(newHero.move(target));
                hero = newHero;
                name.setEditable(false);
            } else {
                hero.setStrategy(movement);
                history.add(hero.move(target));
            }
            return history.toString();
        });
    }

    private static double coordinate(TextField input, String axis) {
        try {
            double value = Double.parseDouble(input.getText().strip().replace(',', '.'));
            if (Double.isFinite(value)) {
                return value;
            }
        } catch (NumberFormatException ignored) {

        }
        throw new IllegalArgumentException("Введите конечное число для координаты " + axis + ".");
    }

    private enum Movement {
        WALK("Пешком", new Walk()),
        HORSE("Верхом", new HorseRide()),
        FLY("Полёт", new Fly());

        private final String title;
        private final MoveStrategy implementation;

        Movement(String title, MoveStrategy implementation) {
            this.title = title;
            this.implementation = implementation;
        }

        @Override
        public String toString() {
            return title;
        }
    }
}
