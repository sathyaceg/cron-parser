package com.example.cronparser;

import java.util.SortedSet;
import java.util.stream.Collectors;

public class CronFormatPrinter {

    public String format(CronExpression expression) {
        StringBuilder builder = new StringBuilder();
        appendLine(builder, CronFieldType.MINUTE, expression.getValues(CronFieldType.MINUTE));
        appendLine(builder, CronFieldType.HOUR, expression.getValues(CronFieldType.HOUR));
        appendLine(builder, CronFieldType.DAY_OF_MONTH, expression.getValues(CronFieldType.DAY_OF_MONTH));
        appendLine(builder, CronFieldType.MONTH, expression.getValues(CronFieldType.MONTH));
        appendLine(builder, CronFieldType.DAY_OF_WEEK, expression.getValues(CronFieldType.DAY_OF_WEEK));
        return builder.toString();
    }

    private void appendLine(StringBuilder builder, CronFieldType type, SortedSet<Integer> values) {
        builder.append(String.format("%-14s %s%n", type.getLabel(),
                values.stream().map(String::valueOf).collect(Collectors.joining(" "))));
    }
}
