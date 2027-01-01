package com.harnessracingapi;

import java.util.Map;

/** Results and meetings as far back as each country goes. Reached as {@code harness.archive}. */
public final class Archive {
    private final HarnessRacing client;

    Archive(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/archive/results}: every result between two days, by country, racecourse, gait, distance, start
     * or going. Plan: Archive.
     *
     * @param options any of {@code country}, {@code racecourse}, {@code gait}, {@code distance_min}, {@code distance_max}, {@code start}, {@code going}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response results(String from, String to, Map<String, ?> options) {
        return client.get("/v1/archive/results", HarnessRacing.with(options, "from", from, "to", to));
    }

    /**
     * {@code GET /v1/archive/results}: every result between two days, by country, racecourse, gait, distance, start
     * or going. Plan: Archive.
     */
    public Response results(String from, String to) { return results(from, to, Map.of()); }

    /**
     * {@code GET /v1/archive/meetings}: every meeting between two days, with its number of races. Plan: Archive.
     *
     * @param options any of {@code country}, {@code racecourse}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response meetings(String from, String to, Map<String, ?> options) {
        return client.get("/v1/archive/meetings", HarnessRacing.with(options, "from", from, "to", to));
    }

    /** {@code GET /v1/archive/meetings}: every meeting between two days, with its number of races. Plan: Archive. */
    public Response meetings(String from, String to) { return meetings(from, to, Map.of()); }

    /**
     * {@code GET /v1/archive/changes}: races of any year that were added, filled in, corrected or removed since a
     * time, oldest first. For keeping a copy of your own up to date. Plan: Archive.
     *
     * @param options any of {@code updated_since}, {@code country}, {@code racecourse}, {@code kind}, {@code cursor},
     * {@code limit}
     */
    public Response changes(Map<String, ?> options) {
        return client.get("/v1/archive/changes", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/archive/changes}: races of any year that were added, filled in, corrected or removed since a
     * time, oldest first. For keeping a copy of your own up to date. Plan: Archive.
     */
    public Response changes() { return changes(Map.of()); }

    /**
     * {@code GET /v1/search}: horses, drivers, trainers and racecourses by name. Plan: Archive.
     *
     * @param options any of {@code type}, {@code country}, {@code limit}
     */
    public Response search(String q, Map<String, ?> options) {
        return client.get("/v1/search", HarnessRacing.with(options, "q", q));
    }

    /** {@code GET /v1/search}: horses, drivers, trainers and racecourses by name. Plan: Archive. */
    public Response search(String q) { return search(q, Map.of()); }
}
