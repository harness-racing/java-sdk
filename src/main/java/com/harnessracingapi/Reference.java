package com.harnessracingapi;

import java.util.Map;

/** Countries, what is held, and how fresh it is. Reached as {@code harness.reference}. */
public final class Reference {
    private final HarnessRacing client;

    Reference(HarnessRacing client) { this.client = client; }

    /** {@code GET /v1/countries}: every country held, with its first day of results and what they carry. Plan: Free. */
    public Response countries() {
        return client.get("/v1/countries", HarnessRacing.with(null));
    }

    /**
     * {@code GET /v1/countries/{code}}: one country in full, with its racecourses and how fresh its results are.
     * Plan: Free.
     */
    public Response country(String code) {
        return client.get("/v1/countries/{code}", HarnessRacing.with(null, "code", code));
    }

    /**
     * {@code GET /v1/coverage}: what is held against what was raced, by country and season since 2015. Plan: Free.
     *
     * @param options any of {@code country}
     */
    public Response coverage(Map<String, ?> options) {
        return client.get("/v1/coverage", HarnessRacing.with(options));
    }

    /** {@code GET /v1/coverage}: what is held against what was raced, by country and season since 2015. Plan: Free. */
    public Response coverage() { return coverage(Map.of()); }

    /** {@code GET /v1/status}: whether results are arriving, and when each country's last came in. Plan: Free. */
    public Response status() {
        return client.get("/v1/status", HarnessRacing.with(null));
    }
}
