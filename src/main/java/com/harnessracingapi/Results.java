package com.harnessracingapi;

import java.util.Map;

/** Finished races, with every runner. Reached as {@code harness.results}. */
public final class Results {
    private final HarnessRacing client;

    Results(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/results/yesterday}: every race from yesterday, at each racecourse's own day, with every runner.
     * Plan: Free.
     *
     * @param options any of {@code country}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response yesterday(Map<String, ?> options) {
        return client.get("/v1/results/yesterday", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/results/yesterday}: every race from yesterday, at each racecourse's own day, with every runner.
     * Plan: Free.
     */
    public Response yesterday() { return yesterday(Map.of()); }

    /**
     * {@code GET /v1/results}: every finished race of a day, with every runner's place, km time and prize money.
     * Plan: Live.
     *
     * @param options any of {@code date}, {@code country}, {@code racecourse}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/results", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/results}: every finished race of a day, with every runner's place, km time and prize money.
     * Plan: Live.
     */
    public Response list() { return list(Map.of()); }

    /**
     * {@code GET /v1/results/latest}: results that came in since a time you give, newest first. Made for asking again
     * and again. Plan: Live.
     *
     * @param options any of {@code since}, {@code country}, {@code limit}
     */
    public Response latest(Map<String, ?> options) {
        return client.get("/v1/results/latest", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/results/latest}: results that came in since a time you give, newest first. Made for asking again
     * and again. Plan: Live.
     */
    public Response latest() { return latest(Map.of()); }

    /** {@code GET /v1/results/{race}}: one finished race with every runner, its times and prize money. Plan: Live. */
    public Response get(String race) {
        return client.get("/v1/results/{race}", HarnessRacing.with(null, "race", race));
    }
}
