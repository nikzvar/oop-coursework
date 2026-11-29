package org.zvaryyka.app.lab1;

public class HorseRide implements MoveStrategy {
    @Override
    public String move(Point from, Point to) {
        return MoveStrategy.describe("едет верхом", from, to, 20);
    }
}
