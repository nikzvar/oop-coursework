package org.zvaryyka.app.lab1;

public class Walk implements MoveStrategy {
    @Override
    public String move(Point from, Point to) {
        return MoveStrategy.describe("идёт пешком", from, to, 5);
    }
}
