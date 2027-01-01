package com.harnessracingapi;

import java.util.Map;

/** Horses: their record, every start, form and ratings. Reached as {@code harness.horses}. */
public final class Horses {
    private final HarnessRacing client;

    Horses(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/horses}: horses by country, sex or year of birth. Plan: Archive.
     *
     * @param options any of {@code country}, {@code born}, {@code sex}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/horses", HarnessRacing.with(options));
    }

    /** {@code GET /v1/horses}: horses by country, sex or year of birth. Plan: Archive. */
    public Response list() { return list(Map.of()); }

    /** {@code GET /v1/horses/{id}}: a horse's profile, with its record and best km time. Plan: Archive. */
    public Response get(String id) {
        return client.get("/v1/horses/{id}", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/horses/{id}/starts}: every start of a horse's career, newest first, with its place, driver and
     * km time. Plan: Archive.
     *
     * @param options any of {@code from}, {@code to}, {@code racecourse}, {@code country}, {@code distance_min},
     * {@code distance_max}, {@code start}, {@code gait}, {@code going}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response starts(String id, Map<String, ?> options) {
        return client.get("/v1/horses/{id}/starts", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/horses/{id}/starts}: every start of a horse's career, newest first, with its place, driver and
     * km time. Plan: Archive.
     */
    public Response starts(String id) { return starts(id, Map.of()); }

    /** {@code GET /v1/horses/{id}/earnings}: a horse's prize money year by year, with starts and wins. Plan: Archive. */
    public Response earnings(String id) {
        return client.get("/v1/horses/{id}/earnings", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/stats/horses/{id}/form}: a horse's form line, rolling km time and consistency over its last
     * starts. Plan: Analyst.
     *
     * @param options any of {@code starts}
     */
    public Response form(String id, Map<String, ?> options) {
        return client.get("/v1/stats/horses/{id}/form", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/stats/horses/{id}/form}: a horse's form line, rolling km time and consistency over its last
     * starts. Plan: Analyst.
     */
    public Response form(String id) { return form(id, Map.of()); }

    /**
     * {@code GET /v1/stats/horses/{id}/km-curve}: a horse's km time start by start over its career, with the fitted
     * trend. Plan: Analyst.
     */
    public Response kmCurve(String id) {
        return client.get("/v1/stats/horses/{id}/km-curve", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/stats/horses/{id}/distances}: a horse's win rate, place rate and km time for each distance band.
     * Plan: Analyst.
     */
    public Response distances(String id) {
        return client.get("/v1/stats/horses/{id}/distances", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/stats/horses/{id}/racecourses}: a horse's win rate, place rate and km time at each racecourse.
     * Plan: Analyst.
     */
    public Response racecourses(String id) {
        return client.get("/v1/stats/horses/{id}/racecourses", HarnessRacing.with(null, "id", id));
    }

    /** {@code GET /v1/stats/horses/{id}/rest}: how a horse runs by the days since its last start. Plan: Analyst. */
    public Response rest(String id) {
        return client.get("/v1/stats/horses/{id}/rest", HarnessRacing.with(null, "id", id));
    }

    /** {@code GET /v1/stats/head-to-head}: every race two horses met in, and who finished in front. Plan: Analyst. */
    public Response headToHead(String a, String b) {
        return client.get("/v1/stats/head-to-head", HarnessRacing.with(null, "a", a, "b", b));
    }

    /**
     * {@code GET /v1/ratings/horses}: one comparable rating for every horse still racing, highest first. It is the
     * average of the best 3 of its last 6 speed figures in a year. Plan: Analyst.
     *
     * @param options any of {@code country}, {@code horse}, {@code active}, {@code min_figures}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response ratings(Map<String, ?> options) {
        return client.get("/v1/ratings/horses", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/ratings/horses}: one comparable rating for every horse still racing, highest first. It is the
     * average of the best 3 of its last 6 speed figures in a year. Plan: Analyst.
     */
    public Response ratings() { return ratings(Map.of()); }
}
