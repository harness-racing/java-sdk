package com.harnessracingapi;

import java.util.Map;

/** Trainers: their record and where they win. Reached as {@code harness.trainers}. */
public final class Trainers {
    private final HarnessRacing client;

    Trainers(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/trainers}: trainers by country, with their runners and wins. Plan: Archive.
     *
     * @param options any of {@code country}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/trainers", HarnessRacing.with(options));
    }

    /** {@code GET /v1/trainers}: trainers by country, with their runners and wins. Plan: Archive. */
    public Response list() { return list(Map.of()); }

    /** {@code GET /v1/trainers/{id}}: a trainer's profile and record. Plan: Archive. */
    public Response get(String id) {
        return client.get("/v1/trainers/{id}", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/trainers/{id}/starts}: every runner a trainer sent out between two days, newest first. Plan:
     * Archive.
     *
     * @param options any of {@code page}, {@code cursor}, {@code limit}
     */
    public Response starts(String id, String from, String to, Map<String, ?> options) {
        return client.get("/v1/trainers/{id}/starts", HarnessRacing.with(options, "id", id, "from", from, "to", to));
    }

    /**
     * {@code GET /v1/trainers/{id}/starts}: every runner a trainer sent out between two days, newest first. Plan:
     * Archive.
     */
    public Response starts(String id, String from, String to) { return starts(id, from, to, Map.of()); }

    /**
     * {@code GET /v1/stats/trainers/{id}}: a trainer's strike rate and place rate, for the season and the last 14 and
     * 30 days. Plan: Analyst.
     *
     * @param options any of {@code season}
     */
    public Response stats(String id, Map<String, ?> options) {
        return client.get("/v1/stats/trainers/{id}", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/stats/trainers/{id}}: a trainer's strike rate and place rate, for the season and the last 14 and
     * 30 days. Plan: Analyst.
     */
    public Response stats(String id) { return stats(id, Map.of()); }

    /**
     * {@code GET /v1/stats/trainers/{id}/racecourses}: how a trainer's runners do at each racecourse. Plan: Analyst.
     *
     * @param options any of {@code season}, {@code country}, {@code page}, {@code limit}
     */
    public Response racecourses(String id, Map<String, ?> options) {
        return client.get("/v1/stats/trainers/{id}/racecourses", HarnessRacing.with(options, "id", id));
    }

    /** {@code GET /v1/stats/trainers/{id}/racecourses}: how a trainer's runners do at each racecourse. Plan: Analyst. */
    public Response racecourses(String id) { return racecourses(id, Map.of()); }

    /**
     * {@code GET /v1/stats/trainers/{id}/rest}: how a trainer's horses run after a break, by the days since their
     * last start. Plan: Analyst.
     *
     * @param options any of {@code season}, {@code country}
     */
    public Response rest(String id, Map<String, ?> options) {
        return client.get("/v1/stats/trainers/{id}/rest", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/stats/trainers/{id}/rest}: how a trainer's horses run after a break, by the days since their
     * last start. Plan: Analyst.
     */
    public Response rest(String id) { return rest(id, Map.of()); }
}
