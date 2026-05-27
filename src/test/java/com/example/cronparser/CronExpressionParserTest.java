package com.example.cronparser;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CronExpressionParserTest {
    private final CronExpressionParser parser = new CronExpressionParser(new CronFieldParser());

    @Test
    void parsesFullExpression() {
        CronExpression expression = parser.parse("*/15 0 1,15 * 1-5");

        assertEquals(List.of(0, 15, 30, 45), expression.getValues(CronFieldType.MINUTE).stream().toList());
        assertEquals(List.of(0), expression.getValues(CronFieldType.HOUR).stream().toList());
        assertEquals(List.of(1, 15), expression.getValues(CronFieldType.DAY_OF_MONTH).stream().toList());
        assertEquals(12, expression.getValues(CronFieldType.MONTH).size());
        assertEquals(List.of(1, 2, 3, 4, 5), expression.getValues(CronFieldType.DAY_OF_WEEK).stream().toList());
    }

    @Test
    void rejectsWrongFieldCount() {
        assertThrows(InvalidCronExpressionException.class,
                () -> parser.parse("*/15 0 1,15 *"));
    }
}
