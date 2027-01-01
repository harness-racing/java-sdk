package com.harnessracingapi;

import java.util.Map;

/** Speed figures, form guides, leaders and trends. Reached as {@code harness.stats}. */
public final class Stats {
    private final HarnessRacing client;

    Stats(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/stats/races/{id}/speed}: a speed figure for every runner of a race, beside its best and latest
     * figure before that day. Plan: Analyst.
     */
    public Response raceSpeed(String id) {
        return client.get("/v1/stats/races/{id}/speed", HarnessRacing.with(null, "id", id));
    }

    /**
     * {@code GET /v1/stats/speed}: speed figures of every runner between two days, at most 31, each beside the
     * horse's best and latest figure before that race. Plan: Analyst.
     *
     * @param options any of {@code country}, {@code racecourse}, {@code page}, {@code cursor}, {@code limit}
     */
    public Response speedFigures(String from, String to, Map<String, ?> options) {
        return client.get("/v1/stats/speed", HarnessRacing.with(options, "from", from, "to", to));
    }

    /**
     * {@code GET /v1/stats/speed}: speed figures of every runner between two days, at most 31, each beside the
     * horse's best and latest figure before that race. Plan: Analyst.
     */
    public Response speedFigures(String from, String to) { return speedFigures(from, to, Map.of()); }

    /**
     * {@code GET /v1/stats/races/{id}/form-guide}: every declared runner's form line, last figure, driver's strike
     * rate and draw share, as they stood before the race. Only earlier results count. Plan: Analyst.
     *
     * @param options any of {@code as_of}
     */
    public Response formGuide(String id, Map<String, ?> options) {
        return client.get("/v1/stats/races/{id}/form-guide", HarnessRacing.with(options, "id", id));
    }

    /**
     * {@code GET /v1/stats/races/{id}/form-guide}: every declared runner's form line, last figure, driver's strike
     * rate and draw share, as they stood before the race. Only earlier results count. Plan: Analyst.
     */
    public Response formGuide(String id) { return formGuide(id, Map.of()); }

    /**
     * {@code GET /v1/stats/pairs}: how a driver does for a trainer, or the best pairs in a country. Plan: Analyst.
     *
     * @param options any of {@code driver}, {@code trainer}, {@code country}, {@code limit}
     */
    public Response pairs(Map<String, ?> options) {
        return client.get("/v1/stats/pairs", HarnessRacing.with(options));
    }

    /** {@code GET /v1/stats/pairs}: how a driver does for a trainer, or the best pairs in a country. Plan: Analyst. */
    public Response pairs() { return pairs(Map.of()); }

    /**
     * {@code GET /v1/stats/hot-form}: the drivers, trainers or horses winning most over the last 14 days. Plan:
     * Analyst.
     *
     * @param options any of {@code type}, {@code country}, {@code limit}
     */
    public Response hotForm(Map<String, ?> options) {
        return client.get("/v1/stats/hot-form", HarnessRacing.with(options));
    }

    /**
     * {@code GET /v1/stats/hot-form}: the drivers, trainers or horses winning most over the last 14 days. Plan:
     * Analyst.
     */
    public Response hotForm() { return hotForm(Map.of()); }

    /**
     * {@code GET /v1/stats/leaders}: the season's leaders by wins or prize money. Plan: Analyst.
     *
     * @param options any of {@code by}, {@code country}, {@code season}, {@code limit}
     */
    public Response leaders(String type, Map<String, ?> options) {
        return client.get("/v1/stats/leaders", HarnessRacing.with(options, "type", type));
    }

    /** {@code GET /v1/stats/leaders}: the season's leaders by wins or prize money. Plan: Analyst. */
    public Response leaders(String type) { return leaders(type, Map.of()); }

    /**
     * {@code GET /v1/stats/breaks}: how often runners break into a gallop or are disqualified, by horse, driver or
     * racecourse. Plan: Analyst.
     *
     * @param options any of {@code id}, {@code country}, {@code limit}
     */
    public Response breaks(String by, Map<String, ?> options) {
        return client.get("/v1/stats/breaks", HarnessRacing.with(options, "by", by));
    }

    /**
     * {@code GET /v1/stats/breaks}: how often runners break into a gallop or are disqualified, by horse, driver or
     * racecourse. Plan: Analyst.
     */
    public Response breaks(String by) { return breaks(by, Map.of()); }

    /**
     * {@code GET /v1/stats/age-sex}: win rates and km times by age and sex. Plan: Analyst.
     *
     * @param options any of {@code country}, {@code season}
     */
    public Response ageSex(Map<String, ?> options) {
        return client.get("/v1/stats/age-sex", HarnessRacing.with(options));
    }

    /** {@code GET /v1/stats/age-sex}: win rates and km times by age and sex. Plan: Analyst. */
    public Response ageSex() { return ageSex(Map.of()); }

    /**
     * {@code GET /v1/stats/trends}: one measure year by year: the winning km time, the field size, favourites or
     * breaks. Plan: Analyst.
     *
     * @param options any of {@code country}, {@code from}
     */
    public Response trends(String measure, Map<String, ?> options) {
        return client.get("/v1/stats/trends", HarnessRacing.with(options, "measure", measure));
    }

    /**
     * {@code GET /v1/stats/trends}: one measure year by year: the winning km time, the field size, favourites or
     * breaks. Plan: Analyst.
     */
    public Response trends(String measure) { return trends(measure, Map.of()); }
}
