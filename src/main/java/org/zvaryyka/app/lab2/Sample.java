package org.zvaryyka.app.lab2;

import java.util.ArrayList;

public class Sample {
    @Repeat(5)
    public String greet(String name) {
        return "public greet: name='" + name + "'";
    }

    public int sum(int a, int b) {
        return a + b;
    }

    @Repeat(2)
    protected String log(String message, int level) {
        return "protected log: message='" + message + "', level=" + level;
    }

    @Repeat(3)
    protected String toggle(boolean flag) {
        return "protected toggle: flag=" + flag;
    }

    protected double scale(double value, double factor) {
        return value * factor;
    }

    @Repeat(1)
    private String store(long id, double[] values, ArrayList<String> tags) {
        return "private store: id=" + id + ", values=" + values.length + ", tags=" + tags;
    }

    @Repeat(2)
    private String report(StringBuilder text, int code) {
        return "private report: text='" + text + "', code=" + code;
    }

    private String join(String first, String second) {
        return first + second;
    }
}
