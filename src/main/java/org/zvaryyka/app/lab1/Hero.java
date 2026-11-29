package org.zvaryyka.app.lab1;

public class Hero {
    private final String name;
    private Point position;
    private MoveStrategy strategy;

    public Hero(String name, Point start, MoveStrategy strategy) {
        this.name = name;
        position = start;
        this.strategy = strategy;
    }

    public void setStrategy(MoveStrategy strategy) {
        this.strategy = strategy;
    }

    public String move(Point target) {
        String result = strategy.move(position, target);
        position = target;
        return name + ": " + result;
    }
}
