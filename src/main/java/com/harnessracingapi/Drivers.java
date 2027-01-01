package com.harnessracingapi;

import java.util.Map;

/** Drivers: their record and where they win. Reached as {@code harness.drivers}. */
public final class Drivers {
    private final HarnessRacing client;

    Drivers(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/drivers}: drivers by country, with their starts and wins. Plan: Archive.
     *
     * @param options any of {@code country}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/drivers", HarnessRacing.with(options));
    }

    /** {@code GET /v1/drivers}: drivers by country, with their starts and wins. Plan: Archive. */
    public Response list() { return list(Map.of()); }

    /** {@code GET /v1/drivers/{id}}: a driver's profile and record. Plan: Archive. */
    public Response get(String id) {
        return client.get("/v1/drivers/{id}", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/drivers/{id}/starts}: every runner a driver drove between two days, newest first. Plan: Archive.
     *
     * @param options any of {@code page}, {@code cursor}, {@code limit}
     */
    public Response starts(String id, String from, String to, Map<String, ?> options) {
        return client.get("/v1/drivers/{id}/starts", HarnessRacing.with(options, "id", id, "from", from, "to", to));
    }

    /** {@code GET /v1/drivers/{id}/starts}: every runner a driver drove between two days, newest first. Plan: Archive. */
    public Response starts(String id, String from, String to) { return starts(id, from, to, Map.of()); }

    /**
     * {@code GET /v1/stats/drivers/{id}}: a driver's strike rate and place rate, for the season and the last 14 and
     * 30 days. Plan: Analyst.
     *
     * @param options any of {@code season}
     */
    public Response stats(String id, Map<String, ?> options) {
        return client.get("/v1/stats/drivers/{id}", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/stats/drivers/{id}}: a driver's strike rate and place rate, for the season and the last 14 and
     * 30 days. Plan: Analyst.
     */
    public Response stats(String id) { return stats(id, Map.of()); }

    /**
     * {@code GET /v1/stats/drivers/{id}/racecourses}: a driver's strike rate at each racecourse. Plan: Analyst.
     *
     * @param options any of {@code season}
     */
    public Response racecourses(String id, Map<String, ?> options) {
        return client.get("/v1/stats/drivers/{id}/racecourses", HarnessRacing.with(options, "id", id));
    }

    /** {@code GET /v1/stats/drivers/{id}/racecourses}: a driver's strike rate at each racecourse. Plan: Analyst. */
    public Response racecourses(String id) { return racecourses(id, Map.of()); }

    /**
     * {@code GET /v1/stats/drivers/{id}/distances}: a driver's strike rate, place rate and average km time for each
     * distance band. Plan: Analyst.
     *
     * @param options any of {@code season}, {@code racecourse}
     */
    public Response distances(String id, Map<String, ?> options) {
        return client.get("/v1/stats/drivers/{id}/distances", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/stats/drivers/{id}/distances}: a driver's strike rate, place rate and average km time for each
     * distance band. Plan: Analyst.
     */
    public Response distances(String id) { return distances(id, Map.of()); }
}
