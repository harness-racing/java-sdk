package com.harnessracingapi;

import java.util.Map;

/** The Swedish pool games, such as V75 and V86. Reached as {@code harness.games}. */
public final class Games {
    private final HarnessRacing client;

    Games(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/games}: pool games such as V75, V85 and V86, past ones and those to come: each leg's race and
     * winning numbers. Payouts are on the Analyst plan. Plan: Free.
     *
     * @param options any of {@code date}, {@code from}, {@code to}, {@code status}, {@code type}, {@code country},
     * {@code page}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/games", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/games}: pool games such as V75, V85 and V86, past ones and those to come: each leg's race and
     * winning numbers. Payouts are on the Analyst plan. Plan: Free.
     */
    public Response list() { return list(Map.of()); }

    /** {@code GET /v1/games/{id}}: one pool game with its legs and winning numbers. Plan: Free. */
    public Response get(String id) {
        return client.get("/v1/games/{id}", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/games/{id}/form}: every leg of a pool game with its runners in one call: each horse's form and
     * days off, and its driver's and trainer's records. Plan: Live.
     */
    public Response form(String id) {
        return client.get("/v1/games/{id}/form", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/games/{id}/shares}: every runner's share of a pool game at up to nine set times before the first
     * leg, and at the end. Plan: Analyst.
     *
     * @param options any of {@code before}
     */
    public Response shares(String id, Map<String, ?> options) {
        return client.get("/v1/games/{id}/shares", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/games/{id}/shares}: every runner's share of a pool game at up to nine set times before the first
     * leg, and at the end. Plan: Analyst.
     */
    public Response shares(String id) { return shares(id, Map.of()); }
}
