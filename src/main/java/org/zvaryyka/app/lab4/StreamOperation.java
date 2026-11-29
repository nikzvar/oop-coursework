package org.zvaryyka.app.lab4;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

public enum StreamOperation {
    AVERAGE("Среднее значение",
            input -> StreamMethods.average(numbers(input))),
    UPPERCASE("Верхний регистр и префикс",
            input -> StreamMethods.uppercaseWithPrefix(lines(input))),
    SQUARES("Квадраты неповторяющихся чисел",
            input -> StreamMethods.squaresOfUnique(numbers(input))),
    LAST("Последний элемент",
            input -> StreamMethods.lastElement(lines(input))),
    SUM_EVEN("Сумма чётных чисел",
            input -> StreamMethods.sumEven(numbers(input).stream().mapToInt(Integer::intValue).toArray())),
    TO_MAP("Преобразование в Map",
            input -> StreamMethods.toMap(lines(input)));

    private static final Pattern NUMBER_SEPARATOR = Pattern.compile("[\\s,;]+");

    private final String title;
    private final Function<String, ?> function;

    StreamOperation(String title, Function<String, ?> function) {
        this.title = title;
        this.function = function;
    }

    public String run(String input) {
        try {
            return title + ": " + function.apply(input);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Результат не помещается в диапазон целых чисел int.", e);
        }
    }

    private static List<Integer> numbers(String text) {
        return NUMBER_SEPARATOR.splitAsStream(text)
                .filter(token -> !token.isEmpty())
                .map(StreamOperation::parseNumber)
                .toList();
    }

    private static Integer parseNumber(String token) {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Не является целым числом int: " + token, e);
        }
    }

    private static List<String> lines(String text) {
        return text.lines().filter(line -> !line.isBlank()).toList();
    }

    @Override
    public String toString() {
        return title;
    }
}
