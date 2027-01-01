package com.harnessracingapi;

import java.util.Map;

/** Racecourses, and what a track does to a race. Reached as {@code harness.racecourses}. */
public final class Racecourses {
    private final HarnessRacing client;

    Racecourses(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/racecourses}: every racecourse with results, by country. Plan: Free.
     *
     * @param options any of {@code country}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/racecourses", HarnessRacing.with(options));
    }

    /** {@code GET /v1/racecourses}: every racecourse with results, by country. Plan: Free. */
    public Response list() { return list(Map.of()); }

    /**
     * {@code GET /v1/racecourses/{id}}: one racecourse: its lap, surface, direction and home straight where
     * published, and how many races are held. Plan: Free.
     */
    public Response get(String id) {
        return client.get("/v1/racecourses/{id}", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/stats/draw-bias}: the share of wins from each starting position at a racecourse, for a distance
     * and a start method. Plan: Analyst.
     *
     * @param options any of {@code distance}, {@code start}, {@code years}
     */
    public Response drawBias(String racecourse, Map<String, ?> options) {
        return client.get("/v1/stats/draw-bias", HarnessRacing.with(options, "racecourse", racecourse));
    }

    /**
     * {@code GET /v1/stats/draw-bias}: the share of wins from each starting position at a racecourse, for a distance
     * and a start method. Plan: Analyst.
     */
    public Response drawBias(String racecourse) { return drawBias(racecourse, Map.of()); }

    /**
     * {@code GET /v1/stats/start-method}: autostart against standing start at a racecourse: wins, breaks and km
     * times. Plan: Analyst.
     *
     * @param options any of {@code distance}
     */
    public Response startMethod(String racecourse, Map<String, ?> options) {
        return client.get("/v1/stats/start-method", HarnessRacing.with(options, "racecourse", racecourse));
    }

    /**
     * {@code GET /v1/stats/start-method}: autostart against standing start at a racecourse: wins, breaks and km
     * times. Plan: Analyst.
     */
    public Response startMethod(String racecourse) { return startMethod(racecourse, Map.of()); }

    /**
     * {@code GET /v1/stats/racecourses/{id}/par}: the par winning km time at a racecourse, by distance and month.
     * Plan: Analyst.
     */
    public Response parTimes(String id) {
        return client.get("/v1/stats/racecourses/{id}/par", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/stats/racecourses/{id}/records}: the fastest winning km time at each distance and start, with
     * the horse that set it. Plan: Analyst.
     */
    public Response trackRecords(String id) {
        return client.get("/v1/stats/racecourses/{id}/records", HarnessRacing.with(null, "id", id));
    }
}
