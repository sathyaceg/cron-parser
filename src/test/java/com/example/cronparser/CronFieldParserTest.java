package com.example.cronparser;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.SortedSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CronFieldParserTest {
    private final CronFieldParser parser = new CronFieldParser();

    @Test
    void parsesWildcard() {
        SortedSet<Integer> values = parser.parse("*", CronFieldType.MINUTE);
        assertEquals(60, values.size());
        assertEquals(0, values.first());
        assertEquals(59, values.last());
    }

    @Test
    void parsesStepFromWildcard() {
        assertEquals(List.of(0, 15, 30, 45),
                parser.parse("*/15", CronFieldType.MINUTE).stream().toList());
    }

    @Test
    void parsesRange() {
        assertEquals(List.of(1, 2, 3, 4, 5),
                parser.parse("1-5", CronFieldType.DAY_OF_MONTH).stream().toList());
    }

    @Test
    void parsesRangeWithStep() {
        assertEquals(List.of(1, 4, 7, 10),
                parser.parse("1-10/3", CronFieldType.MINUTE).stream().toList());
    }

    @Test
    void parsesList() {
        assertEquals(List.of(1, 3, 5),
                parser.parse("1,3,5", CronFieldType.MINUTE).stream().toList());
    }

    @Test
    void mergesAndSortsMixedTokens() {
        assertEquals(List.of(0, 1, 2, 3, 4, 20, 40),
                parser.parse("1,2-4,*/20", CronFieldType.MINUTE).stream().toList());
    }

    @Test
    void rejectsOutOfRangeValue() {
        assertThrows(InvalidCronExpressionException.class,
                () -> parser.parse("60", CronFieldType.MINUTE));
    }

    @Test
    void rejectsInvalidDescendingRange() {
        assertThrows(InvalidCronExpressionException.class,
                () -> parser.parse("10-5", CronFieldType.MINUTE));
    }

    @Test
    void rejectsZeroStep() {
        assertThrows(InvalidCronExpressionException.class,
                () -> parser.parse("*/0", CronFieldType.MINUTE));
    }

    @Test
    void rejectsEmptyToken() {
        assertThrows(InvalidCronExpressionException.class,
                () -> parser.parse("1,,2", CronFieldType.MINUTE));
    }
}
