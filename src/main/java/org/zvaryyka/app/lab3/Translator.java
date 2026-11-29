package org.zvaryyka.app.lab3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Translator {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+(?:['-][\\p{L}\\p{N}]+)*");
    private static final Pattern LINE_BREAK = Pattern.compile("\\R");

    private final Map<String, String> dictionary = new HashMap<>();
    private int maxWords = 1;

    public Translator(Path path) throws FileReadException, InvalidFileFormatException {
        String[] lines = readText(path).split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = i == 0 && lines[i].startsWith("\uFEFF") ? lines[i].substring(1) : lines[i];
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new InvalidFileFormatException("Неверный формат словаря, строка " + (i + 1) + ": " + line);
            }
            String key = parts[0].strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
            dictionary.put(key, parts[1].strip());
            maxWords = Math.max(maxWords, key.split(" ").length);
        }
    }

    public static String readText(Path path) throws FileReadException {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new FileReadException("Не удалось прочитать файл UTF-8: " + path, e);
        }
    }

    public String translate(String text) {
        StringBuilder result = new StringBuilder();
        Matcher breaks = LINE_BREAK.matcher(text);
        int start = 0;
        while (breaks.find()) {
            result.append(translateLine(text.substring(start, breaks.start()))).append(breaks.group());
            start = breaks.end();
        }
        return result.append(translateLine(text.substring(start))).toString();
    }

    private String translateLine(String line) {
        List<MatchResult> words = WORD.matcher(line).results().toList();
        StringBuilder result = new StringBuilder();
        int pos = 0;
        for (int i = 0; i < words.size(); ) {
            int n = Math.min(maxWords, words.size() - i);
            String key = phrase(line, words, i, n);
            while (n > 1 && !dictionary.containsKey(key)) {
                key = phrase(line, words, i, --n);
            }
            MatchResult first = words.get(i);
            result.append(line, pos, first.start()).append(dictionary.getOrDefault(key, first.group()));
            pos = words.get(i + n - 1).end();
            i += n;
        }
        return result.append(line.substring(pos)).toString();
    }

    private String phrase(String line, List<MatchResult> words, int from, int count) {
        StringJoiner joiner = new StringJoiner(" ");
        for (int j = from; j < from + count; j++) {
            if (j > from && !line.substring(words.get(j - 1).end(), words.get(j).start()).isBlank()) {
                return null;
            }
            joiner.add(words.get(j).group().toLowerCase(Locale.ROOT));
        }
        return joiner.toString();
    }
}
