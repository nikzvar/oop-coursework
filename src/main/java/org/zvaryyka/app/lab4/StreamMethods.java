package org.zvaryyka.app.lab4;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class StreamMethods {
    private StreamMethods() {
    }

    public static double average(List<Integer> numbers) {
        return numbers.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElseThrow(() -> new NoSuchElementException("Список чисел пуст."));
    }

    public static List<String> uppercaseWithPrefix(List<String> strings) {
        return strings.stream()
                .map(value -> "_new_" + value.toUpperCase(Locale.ROOT))
                .toList();
    }

    public static List<Integer> squaresOfUnique(List<Integer> numbers) {
        Map<Integer, Long> frequencies = numbers.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return numbers.stream()
                .filter(number -> frequencies.get(number) == 1L)
                .map(number -> Math.multiplyExact(number, number))
                .toList();
    }

    public static <T> T lastElement(Collection<T> collection) {
        return collection.stream()
                .reduce((previous, current) -> current)
                .orElseThrow(() -> new NoSuchElementException("Коллекция пуста."));
    }

    public static int sumEven(int[] numbers) {
        return Math.toIntExact(Arrays.stream(numbers)
                .filter(number -> number % 2 == 0)
                .asLongStream()
                .sum());
    }

    public static Map<Character, String> toMap(List<String> strings) {
        return strings.stream()
                .collect(Collectors.toMap(StreamMethods::firstCharacter, value -> value.substring(1),
                        (first, second) -> {
                            throw new IllegalArgumentException("Первые символы строк должны быть уникальны.");
                        }, LinkedHashMap::new));
    }

    private static char firstCharacter(String value) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Нельзя получить ключ из пустой строки.");
        }
        return value.charAt(0);
    }
}
