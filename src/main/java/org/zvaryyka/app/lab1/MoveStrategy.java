package org.zvaryyka.app.lab1;

import java.util.Locale;

public interface MoveStrategy {
    String move(Point from, Point to);

    static String describe(String action, Point from, Point to, double speed) {
        double time = from.distanceTo(to) / speed;
        if (!Double.isFinite(time)) {
            throw new IllegalArgumentException("Расстояние между точками слишком велико.");
        }
        return String.format(Locale.ROOT, "%s из %s в %s, время: %.1f ч", action, from, to, time);
    }
}
