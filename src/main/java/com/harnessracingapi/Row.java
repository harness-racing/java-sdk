package com.harnessracingapi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * One record of an answer. Fields are read by name, and a dot goes inside: {@code match.text("winner.name")}.
 *
 * <p>A field that is not there, or is null in the answer, comes back as null, and as an empty list or an empty Row from
 * {@link #rows} and {@link #row}. So a missing average never stops a program that did not need it.
 */
public final class Row {
    private final Map<String, Object> fields;

    Row(Map<String, Object> fields) { this.fields = Collections.unmodifiableMap(fields); }

    @SuppressWarnings("unchecked")
    static Row of(Object v) { return new Row(v instanceof Map ? (Map<String, Object>) v : Map.of()); }

    static List<Row> list(Object v) {
        List<Row> out = new ArrayList<>();
        if (v instanceof List) for (Object x : (List<?>) v) if (x instanceof Map) out.add(of(x));
        return Collections.unmodifiableList(out);
    }

    /** The field as it came: a String, Long, Double, Boolean, List, Map or null. A number in the path picks from a list: {@code "players.0.name"}. */
    public Object get(String path) {
        Object at = fields;
        for (String step : path.split("\\.")) {
            if (at instanceof Map) at = ((Map<?, ?>) at).get(step);
            else if (at instanceof List && step.matches("\\d{1,9}")) at = Integer.parseInt(step) < ((List<?>) at).size() ? ((List<?>) at).get(Integer.parseInt(step)) : null;
            else return null;
        }
        return at;
    }

    /** The field as text, or null. */
    public String text(String path) {
        Object v = get(path);
        return v == null ? null : v instanceof Map || v instanceof List ? Json.write(v) : String.valueOf(v);
    }

    /** The field as a whole number, or null when it is missing or not a number. A fraction is cut off. */
    public Long whole(String path) {
        Object v = get(path);
        return v instanceof Number ? ((Number) v).longValue() : null;
    }

    /** The field as a number with decimals, or null when it is missing or not a number. */
    public Double decimal(String path) {
        Object v = get(path);
        return v instanceof Number ? ((Number) v).doubleValue() : null;
    }

    /** True only when the field is true. */
    public boolean flag(String path) { return Boolean.TRUE.equals(get(path)); }

    /** The record inside a field, empty when there is none. */
    public Row row(String path) { return of(get(path)); }

    /** The records in a list, empty when there is none. */
    public List<Row> rows(String path) { return list(get(path)); }

    /** Whether the field is there and not null. */
    public boolean has(String path) { return get(path) != null; }

    public boolean isEmpty() { return fields.isEmpty(); }

    /** Every field, in the API's own order. */
    public Map<String, Object> toMap() { return fields; }

    /** The record as JSON, for a mapper of your own. */
    @Override public String toString() { return Json.write(fields); }
    @Override public boolean equals(Object o) { return o instanceof Row && ((Row) o).fields.equals(fields); }
    @Override public int hashCode() { return fields.hashCode(); }
}
