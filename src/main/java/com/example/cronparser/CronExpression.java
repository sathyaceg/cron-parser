package com.example.cronparser;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.SortedSet;

public class CronExpression {
    private final Map<CronFieldType, SortedSet<Integer>> fields;

    public CronExpression(Map<CronFieldType, SortedSet<Integer>> fields) {
        this.fields = Collections.unmodifiableMap(new EnumMap<>(fields));
    }

    public SortedSet<Integer> getValues(CronFieldType type) {
        return fields.get(type);
    }

    public Map<CronFieldType, SortedSet<Integer>> getFields() {
        return fields;
    }
}
