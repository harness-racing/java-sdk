package com.harnessracingapi;

import java.util.Map;

/** The key's limits as an answer reported them. A figure is null where the answer did not say. */
public final class RateLimit {
    private final Map<String, String> headers;

    RateLimit(Map<String, String> headers) { this.headers = headers; }

    /** Calls a minute on this plan. */
    public Long limit() { return number("x-ratelimit-limit"); }
    /** Calls left this minute. */
    public Long remaining() { return number("x-ratelimit-remaining"); }
    /** When the minute's limit starts again, as the API sent it. */
    public Long reset() { return number("x-ratelimit-reset"); }
    /** Calls left today. */
    public Long quotaRemaining() { return number("x-quota-remaining"); }

    private Long number(String name) {
        String v = headers.get(name);
        return v != null && v.matches("\\d{1,18}") ? Long.valueOf(v) : null;
    }

    @Override public String toString() {
        return remaining() + " of " + limit() + " calls left this minute, " + quotaRemaining() + " today";
    }
}
