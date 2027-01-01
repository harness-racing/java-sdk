package com.harnessracingapi;

import java.util.Map;

/** Races to come, and what changed on them. Reached as {@code harness.racecards}. */
public final class Racecards {
    private final HarnessRacing client;

    Racecards(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/racecards}: races to come, with every declared runner, driver, trainer and starting position.
     * Plan: Live.
     *
     * @param options any of {@code date}, {@code country}, {@code racecourse}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/racecards", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/racecards}: races to come, with every declared runner, driver, trainer and starting position.
     * Plan: Live.
     */
    public Response list() { return list(Map.of()); }

    /**
     * {@code GET /v1/days}: every meeting of a day with its full card. Each runner comes with its form line and the
     * days since its last start, so one call does the work of many. Plan: Live.
     *
     * @param options any of {@code date}, {@code country}, {@code racecourse}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response day(Map<String, ?> options) {
        return client.get("/v1/days", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/days}: every meeting of a day with its full card. Each runner comes with its form line and the
     * days since its last start, so one call does the work of many. Plan: Live.
     */
    public Response day() { return day(Map.of()); }

    /**
     * {@code GET /v1/races/{id}}: one race before or after the start, with every runner, the going and the weather.
     * Plan: Live.
     */
    public Response race(String id) {
        return client.get("/v1/races/{id}", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/races/{id}/runners}: only the runners of one race. In saddle cloth order before the start, in
     * finishing order after it. Plan: Live.
     */
    public Response runners(String id) {
        return client.get("/v1/races/{id}/runners", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/meetings}: race meetings by day and country, with their number of races and first start. Plan:
     * Live.
     *
     * @param options any of {@code date}, {@code country}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response meetings(Map<String, ?> options) {
        return client.get("/v1/meetings", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/meetings}: race meetings by day and country, with their number of races and first start. Plan:
     * Live.
     */
    public Response meetings() { return meetings(Map.of()); }

    /** {@code GET /v1/meetings/{id}}: one meeting with every race on its card. Plan: Live. */
    public Response meeting(String id) {
        return client.get("/v1/meetings/{id}", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/entries}: when the horses, drivers or trainers you follow run next, soonest first. Name at least
     * one of them. `meta(x)$no_entry` lists those on no card yet. Plan: Live.
     *
     * @param options any of {@code horse}, {@code driver}, {@code trainer}, {@code from}, {@code to}, {@code country}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response entries(Map<String, ?> options) {
        return client.get("/v1/entries", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/entries}: when the horses, drivers or trainers you follow run next, soonest first. Name at least
     * one of them. `meta(x)$no_entry` lists those on no card yet. Plan: Live.
     */
    public Response entries() { return entries(Map.of()); }

    /**
     * {@code GET /v1/changes}: races that changed since a time: new cards, scratchings, driver changes, start times
     * and results. With one race id, its card as it stood before the start, with every change to it. Plan: Live.
     *
     * @param options any of {@code since}, {@code race}, {@code country}, {@code racecourse}, {@code kind}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response changes(Map<String, ?> options) {
        return client.get("/v1/changes", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/changes}: races that changed since a time: new cards, scratchings, driver changes, start times
     * and results. With one race id, its card as it stood before the start, with every change to it. Plan: Live.
     */
    public Response changes() { return changes(Map.of()); }
}
