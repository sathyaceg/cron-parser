package com.example.cronparser;

import java.util.EnumMap;
import java.util.Map;
import java.util.SortedSet;

public class CronExpressionParser {
    private static final CronFieldType[] ORDER = {
            CronFieldType.MINUTE,
            CronFieldType.HOUR,
            CronFieldType.DAY_OF_MONTH,
            CronFieldType.MONTH,
            CronFieldType.DAY_OF_WEEK
    };

    private final CronFieldParser fieldParser;

    public CronExpressionParser(CronFieldParser fieldParser) {
        this.fieldParser = fieldParser;
    }

    public CronExpression parse(String rawExpression) {
        if (rawExpression == null || rawExpression.isBlank()) {
            throw new InvalidCronExpressionException("Cron expression cannot be empty");
        }

        String[] parts = rawExpression.trim().split("\\s+");
        if (parts.length != ORDER.length) {
            throw new InvalidCronExpressionException(
                    "Expected " + ORDER.length + " fields but found " + parts.length);
        }

        Map<CronFieldType, SortedSet<Integer>> parsed = new EnumMap<>(CronFieldType.class);
        for (int i = 0; i < ORDER.length; i++) {
            parsed.put(ORDER[i], fieldParser.parse(parts[i], ORDER[i]));
        }

        return new CronExpression(parsed);
    }
}
