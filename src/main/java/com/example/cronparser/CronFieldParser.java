package com.example.cronparser;

import java.util.SortedSet;
import java.util.TreeSet;

public class CronFieldParser {

    public SortedSet<Integer> parse(String expression, CronFieldType type) {
        if (expression == null || expression.isBlank()) {
            throw new InvalidCronExpressionException("Empty expression for " + type.getLabel());
        }

        SortedSet<Integer> values = new TreeSet<>();
        String[] tokens = expression.split(",", -1);

        for (String rawToken : tokens) {
            String token = rawToken.trim();
            if (token.isEmpty()) {
                throw new InvalidCronExpressionException("Empty token in " + type.getLabel());
            }
            parseToken(token, type, values);
        }

        return values;
    }

    private void parseToken(String token, CronFieldType type, SortedSet<Integer> values) {
        if (token.contains("/")) {
            parseStepToken(token, type, values);
            return;
        }

        if ("*".equals(token)) {
            addRange(type.getMin(), type.getMax(), 1, type, values);
            return;
        }

        if (token.contains("-")) {
            int[] range = parseRange(token, type);
            addRange(range[0], range[1], 1, type, values);
            return;
        }

        int value = parseNumber(token, type, "single value");
        validateBounds(value, type);
        values.add(value);
    }

    private void parseStepToken(String token, CronFieldType type, SortedSet<Integer> values) {
        String[] parts = token.split("/", -1);
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            throw new InvalidCronExpressionException("Invalid step token '" + token + "' in " + type.getLabel());
        }

        int step = parseNumber(parts[1], type, "step");
        if (step <= 0) {
            throw new InvalidCronExpressionException("Step must be > 0 in token '" + token + "'");
        }

        int start;
        int end;
        String base = parts[0];

        if ("*".equals(base)) {
            start = type.getMin();
            end = type.getMax();
        } else if (base.contains("-")) {
            int[] range = parseRange(base, type);
            start = range[0];
            end = range[1];
        } else {
            start = parseNumber(base, type, "step base");
            validateBounds(start, type);
            end = type.getMax();
        }

        addRange(start, end, step, type, values);
    }

    private int[] parseRange(String token, CronFieldType type) {
        String[] bounds = token.split("-", -1);
        if (bounds.length != 2 || bounds[0].isEmpty() || bounds[1].isEmpty()) {
            throw new InvalidCronExpressionException("Invalid range token '" + token + "' in " + type.getLabel());
        }

        int start = parseNumber(bounds[0], type, "range start");
        int end = parseNumber(bounds[1], type, "range end");
        validateBounds(start, type);
        validateBounds(end, type);

        if (start > end) {
            throw new InvalidCronExpressionException("Range start > end in token '" + token + "'");
        }

        return new int[]{start, end};
    }

    private void addRange(int start, int end, int step, CronFieldType type, SortedSet<Integer> values) {
        validateBounds(start, type);
        validateBounds(end, type);
        if (step <= 0) {
            throw new InvalidCronExpressionException("Step must be > 0");
        }

        for (int value = start; value <= end; value += step) {
            values.add(value);
        }
    }

    private int parseNumber(String token, CronFieldType type, String context) {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException ex) {
            throw new InvalidCronExpressionException(
                    "Invalid number for " + type.getLabel() + " (" + context + "): '" + token + "'");
        }
    }

    private void validateBounds(int value, CronFieldType type) {
        if (value < type.getMin() || value > type.getMax()) {
            throw new InvalidCronExpressionException(
                    "Value " + value + " out of bounds for " + type.getLabel()
                            + " (" + type.getMin() + "-" + type.getMax() + ")");
        }
    }
}
