package org.zvaryyka.app.lab1;

public class Fly implements MoveStrategy {
    @Override
    public String move(Point from, Point to) {
        return MoveStrategy.describe("летит", from, to, 60);
    }
}
