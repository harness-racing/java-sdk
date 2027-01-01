package com.harnessracingapi;

import java.util.Map;

/** Win prices, and how often they were right. Reached as {@code harness.odds}. */
public final class Odds {
    private final HarnessRacing client;

    Odds(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/odds/{race}}: the win price of every runner: the latest before the start, and the final one once
     * run. Plan: Live.
     */
    public Response get(String race) {
        return client.get("/v1/odds/{race}", HarnessRacing.with(null, "race", race));
    }

    /** {@code GET /v1/odds/{race}/history}: every win price read for a race, runner by runner. Plan: Live. */
    public Response history(String race) {
        return client.get("/v1/odds/{race}/history", HarnessRacing.with(null, "race", race));
    }

    /**
     * {@code GET /v1/odds/movers}: runners whose win price moved most in the last hour, in races off in the next 3
     * hours. Plan: Live.
     *
     * @param options any of {@code country}, {@code limit}
     */
    public Response movers(Map<String, ?> options) {
        return client.get("/v1/odds/movers", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/odds/movers}: runners whose win price moved most in the last hour, in races off in the next 3
     * hours. Plan: Live.
     */
    public Response movers() { return movers(Map.of()); }

    /**
     * {@code GET /v1/stats/favourites}: how often the favourite wins, by country, racecourse or season. Plan:
     * Analyst.
     *
     * @param options any of {@code country}, {@code racecourse}, {@code season}
     */
    public Response favourites(Map<String, ?> options) {
        return client.get("/v1/stats/favourites", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/stats/favourites}: how often the favourite wins, by country, racecourse or season. Plan:
     * Analyst.
     */
    public Response favourites() { return favourites(Map.of()); }

    /**
     * {@code GET /v1/stats/odds-bands}: runners grouped by final price: how often each group wins, beside what the
     * price said. Plan: Analyst.
     *
     * @param options any of {@code country}, {@code season}
     */
    public Response bands(Map<String, ?> options) {
        return client.get("/v1/stats/odds-bands", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/stats/odds-bands}: runners grouped by final price: how often each group wins, beside what the
     * price said. Plan: Analyst.
     */
    public Response bands() { return bands(Map.of()); }
}
