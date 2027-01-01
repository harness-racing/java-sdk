package com.harnessracingapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class HarnessRacingTest {
    /** Answers what it is told to, and keeps what it was asked. No network and no key. */
    static final class Fake implements Transport {
        final Deque<Object> answers = new ArrayDeque<>();
        final List<String> asked = new ArrayList<>();
        final List<Map<String, String>> headers = new ArrayList<>();
        String body;

        Fake say(int status, String text, String... h) {
            Map<String, String> m = new java.util.HashMap<>();
            for (int i = 0; i < h.length; i += 2) m.put(h[i], h[i + 1]);
            answers.add(new Result(status, m, text.getBytes(StandardCharsets.UTF_8)));
            return this;
        }

        @Override public Result send(String method, String url, Map<String, String> h, byte[] b) throws IOException {
            asked.add(method + " " + url.replace(HarnessRacing.BASE_URL, ""));
            headers.add(h);
            body = b == null ? null : new String(b, StandardCharsets.UTF_8);
            Object a = answers.isEmpty() ? new Result(200, null, "{\"data\":[],\"meta\":{}}".getBytes(StandardCharsets.UTF_8)) : answers.poll();
            if (a instanceof IOException) throw (IOException) a;
            return (Result) a;
        }
    }

    final Fake fake = new Fake();
    final HarnessRacing client = HarnessRacing.builder().key("test-key").longestWait(Duration.ofSeconds(2)).transport(fake).build();

    void asks(String wanted, Supplier<Response> call) {
        fake.asked.clear();
        call.get();
        assertEquals(wanted, fake.asked.get(0));
    }

    @Test void everyMethodAsksForItsOwnAddress() {
        asks("GET /v1/results/yesterday", () -> client.results.yesterday());
        asks("GET /v1/results/yesterday?country=7", () -> client.results.yesterday(Map.of("country", 7)));
        asks("GET /v1/results", () -> client.results.list());
        asks("GET /v1/results?date=7", () -> client.results.list(Map.of("date", 7)));
        asks("GET /v1/results/latest", () -> client.results.latest());
        asks("GET /v1/results/latest?since=7", () -> client.results.latest(Map.of("since", 7)));
        asks("GET /v1/results/race%2Fx", () -> client.results.get("race/x"));
        asks("GET /v1/racecards", () -> client.racecards.list());
        asks("GET /v1/racecards?date=7", () -> client.racecards.list(Map.of("date", 7)));
        asks("GET /v1/days", () -> client.racecards.day());
        asks("GET /v1/days?date=7", () -> client.racecards.day(Map.of("date", 7)));
        asks("GET /v1/races/id%2Fx", () -> client.racecards.race("id/x"));
        asks("GET /v1/races/id%2Fx/runners", () -> client.racecards.runners("id/x"));
        asks("GET /v1/meetings", () -> client.racecards.meetings());
        asks("GET /v1/meetings?date=7", () -> client.racecards.meetings(Map.of("date", 7)));
        asks("GET /v1/meetings/id%2Fx", () -> client.racecards.meeting("id/x"));
        asks("GET /v1/entries", () -> client.racecards.entries());
        asks("GET /v1/entries?horse=7", () -> client.racecards.entries(Map.of("horse", 7)));
        asks("GET /v1/changes", () -> client.racecards.changes());
        asks("GET /v1/changes?since=7", () -> client.racecards.changes(Map.of("since", 7)));
        asks("GET /v1/archive/results?from=from%2Fx&to=to%2Fx", () -> client.archive.results("from/x", "to/x"));
        asks("GET /v1/archive/results?from=from%2Fx&to=to%2Fx&country=7", () -> client.archive.results("from/x", "to/x", Map.of("country", 7)));
        asks("GET /v1/archive/meetings?from=from%2Fx&to=to%2Fx", () -> client.archive.meetings("from/x", "to/x"));
        asks("GET /v1/archive/meetings?from=from%2Fx&to=to%2Fx&country=7", () -> client.archive.meetings("from/x", "to/x", Map.of("country", 7)));
        asks("GET /v1/archive/changes", () -> client.archive.changes());
        asks("GET /v1/archive/changes?updated_since=7", () -> client.archive.changes(Map.of("updated_since", 7)));
        asks("GET /v1/search?q=q%2Fx", () -> client.archive.search("q/x"));
        asks("GET /v1/search?q=q%2Fx&type=7", () -> client.archive.search("q/x", Map.of("type", 7)));
        asks("GET /v1/horses", () -> client.horses.list());
        asks("GET /v1/horses?country=7", () -> client.horses.list(Map.of("country", 7)));
        asks("GET /v1/horses/id%2Fx", () -> client.horses.get("id/x"));
        asks("GET /v1/horses/id%2Fx/starts", () -> client.horses.starts("id/x"));
        asks("GET /v1/horses/id%2Fx/starts?from=7", () -> client.horses.starts("id/x", Map.of("from", 7)));
        asks("GET /v1/horses/id%2Fx/earnings", () -> client.horses.earnings("id/x"));
        asks("GET /v1/stats/horses/id%2Fx/form", () -> client.horses.form("id/x"));
        asks("GET /v1/stats/horses/id%2Fx/form?starts=7", () -> client.horses.form("id/x", Map.of("starts", 7)));
        asks("GET /v1/stats/horses/id%2Fx/km-curve", () -> client.horses.kmCurve("id/x"));
        asks("GET /v1/stats/horses/id%2Fx/distances", () -> client.horses.distances("id/x"));
        asks("GET /v1/stats/horses/id%2Fx/racecourses", () -> client.horses.racecourses("id/x"));
        asks("GET /v1/stats/horses/id%2Fx/rest", () -> client.horses.rest("id/x"));
        asks("GET /v1/stats/head-to-head?a=a%2Fx&b=b%2Fx", () -> client.horses.headToHead("a/x", "b/x"));
        asks("GET /v1/ratings/horses", () -> client.horses.ratings());
        asks("GET /v1/ratings/horses?country=7", () -> client.horses.ratings(Map.of("country", 7)));
        asks("GET /v1/drivers", () -> client.drivers.list());
        asks("GET /v1/drivers?country=7", () -> client.drivers.list(Map.of("country", 7)));
        asks("GET /v1/drivers/id%2Fx", () -> client.drivers.get("id/x"));
        asks("GET /v1/drivers/id%2Fx/starts?from=from%2Fx&to=to%2Fx", () -> client.drivers.starts("id/x", "from/x", "to/x"));
        asks("GET /v1/drivers/id%2Fx/starts?from=from%2Fx&to=to%2Fx&page=7", () -> client.drivers.starts("id/x", "from/x", "to/x", Map.of("page", 7)));
        asks("GET /v1/stats/drivers/id%2Fx", () -> client.drivers.stats("id/x"));
        asks("GET /v1/stats/drivers/id%2Fx?season=7", () -> client.drivers.stats("id/x", Map.of("season", 7)));
        asks("GET /v1/stats/drivers/id%2Fx/racecourses", () -> client.drivers.racecourses("id/x"));
        asks("GET /v1/stats/drivers/id%2Fx/racecourses?season=7", () -> client.drivers.racecourses("id/x", Map.of("season", 7)));
        asks("GET /v1/stats/drivers/id%2Fx/distances", () -> client.drivers.distances("id/x"));
        asks("GET /v1/stats/drivers/id%2Fx/distances?season=7", () -> client.drivers.distances("id/x", Map.of("season", 7)));
        asks("GET /v1/trainers", () -> client.trainers.list());
        asks("GET /v1/trainers?country=7", () -> client.trainers.list(Map.of("country", 7)));
        asks("GET /v1/trainers/id%2Fx", () -> client.trainers.get("id/x"));
        asks("GET /v1/trainers/id%2Fx/starts?from=from%2Fx&to=to%2Fx", () -> client.trainers.starts("id/x", "from/x", "to/x"));
        asks("GET /v1/trainers/id%2Fx/starts?from=from%2Fx&to=to%2Fx&page=7", () -> client.trainers.starts("id/x", "from/x", "to/x", Map.of("page", 7)));
        asks("GET /v1/stats/trainers/id%2Fx", () -> client.trainers.stats("id/x"));
        asks("GET /v1/stats/trainers/id%2Fx?season=7", () -> client.trainers.stats("id/x", Map.of("season", 7)));
        asks("GET /v1/stats/trainers/id%2Fx/racecourses", () -> client.trainers.racecourses("id/x"));
        asks("GET /v1/stats/trainers/id%2Fx/racecourses?season=7", () -> client.trainers.racecourses("id/x", Map.of("season", 7)));
        asks("GET /v1/stats/trainers/id%2Fx/rest", () -> client.trainers.rest("id/x"));
        asks("GET /v1/stats/trainers/id%2Fx/rest?season=7", () -> client.trainers.rest("id/x", Map.of("season", 7)));
        asks("GET /v1/racecourses", () -> client.racecourses.list());
        asks("GET /v1/racecourses?country=7", () -> client.racecourses.list(Map.of("country", 7)));
        asks("GET /v1/racecourses/id%2Fx", () -> client.racecourses.get("id/x"));
        asks("GET /v1/stats/draw-bias?racecourse=racecourse%2Fx", () -> client.racecourses.drawBias("racecourse/x"));
        asks("GET /v1/stats/draw-bias?racecourse=racecourse%2Fx&distance=7", () -> client.racecourses.drawBias("racecourse/x", Map.of("distance", 7)));
        asks("GET /v1/stats/start-method?racecourse=racecourse%2Fx", () -> client.racecourses.startMethod("racecourse/x"));
        asks("GET /v1/stats/start-method?racecourse=racecourse%2Fx&distance=7", () -> client.racecourses.startMethod("racecourse/x", Map.of("distance", 7)));
        asks("GET /v1/stats/racecourses/id%2Fx/par", () -> client.racecourses.parTimes("id/x"));
        asks("GET /v1/stats/racecourses/id%2Fx/records", () -> client.racecourses.trackRecords("id/x"));
        asks("GET /v1/stats/races/id%2Fx/speed", () -> client.stats.raceSpeed("id/x"));
        asks("GET /v1/stats/speed?from=from%2Fx&to=to%2Fx", () -> client.stats.speedFigures("from/x", "to/x"));
        asks("GET /v1/stats/speed?from=from%2Fx&to=to%2Fx&country=7", () -> client.stats.speedFigures("from/x", "to/x", Map.of("country", 7)));
        asks("GET /v1/stats/races/id%2Fx/form-guide", () -> client.stats.formGuide("id/x"));
        asks("GET /v1/stats/races/id%2Fx/form-guide?as_of=7", () -> client.stats.formGuide("id/x", Map.of("as_of", 7)));
        asks("GET /v1/stats/pairs", () -> client.stats.pairs());
        asks("GET /v1/stats/pairs?driver=7", () -> client.stats.pairs(Map.of("driver", 7)));
        asks("GET /v1/stats/hot-form", () -> client.stats.hotForm());
        asks("GET /v1/stats/hot-form?type=7", () -> client.stats.hotForm(Map.of("type", 7)));
        asks("GET /v1/stats/leaders?type=type%2Fx", () -> client.stats.leaders("type/x"));
        asks("GET /v1/stats/leaders?type=type%2Fx&by=7", () -> client.stats.leaders("type/x", Map.of("by", 7)));
        asks("GET /v1/stats/breaks?by=by%2Fx", () -> client.stats.breaks("by/x"));
        asks("GET /v1/stats/breaks?by=by%2Fx&id=7", () -> client.stats.breaks("by/x", Map.of("id", 7)));
        asks("GET /v1/stats/age-sex", () -> client.stats.ageSex());
        asks("GET /v1/stats/age-sex?country=7", () -> client.stats.ageSex(Map.of("country", 7)));
        asks("GET /v1/stats/trends?measure=measure%2Fx", () -> client.stats.trends("measure/x"));
        asks("GET /v1/stats/trends?measure=measure%2Fx&country=7", () -> client.stats.trends("measure/x", Map.of("country", 7)));
        asks("GET /v1/games", () -> client.games.list());
        asks("GET /v1/games?date=7", () -> client.games.list(Map.of("date", 7)));
        asks("GET /v1/games/id%2Fx", () -> client.games.get("id/x"));
        asks("GET /v1/games/id%2Fx/form", () -> client.games.form("id/x"));
        asks("GET /v1/games/id%2Fx/shares", () -> client.games.shares("id/x"));
        asks("GET /v1/games/id%2Fx/shares?before=7", () -> client.games.shares("id/x", Map.of("before", 7)));
        asks("GET /v1/odds/race%2Fx", () -> client.odds.get("race/x"));
        asks("GET /v1/odds/race%2Fx/history", () -> client.odds.history("race/x"));
        asks("GET /v1/odds/movers", () -> client.odds.movers());
        asks("GET /v1/odds/movers?country=7", () -> client.odds.movers(Map.of("country", 7)));
        asks("GET /v1/stats/favourites", () -> client.odds.favourites());
        asks("GET /v1/stats/favourites?country=7", () -> client.odds.favourites(Map.of("country", 7)));
        asks("GET /v1/stats/odds-bands", () -> client.odds.bands());
        asks("GET /v1/stats/odds-bands?country=7", () -> client.odds.bands(Map.of("country", 7)));
        asks("GET /v1/countries", () -> client.reference.countries());
        asks("GET /v1/countries/code%2Fx", () -> client.reference.country("code/x"));
        asks("GET /v1/coverage", () -> client.reference.coverage());
        asks("GET /v1/coverage?country=7", () -> client.reference.coverage(Map.of("country", 7)));
        asks("GET /v1/status", () -> client.reference.status());
        asks("GET /v1/usage", () -> client.account.usage());
    }

    @Test void oneCountryOrSeveral() {
        asks("GET /v1/results/yesterday?country=SE%2CNO", () -> client.results.yesterday(Map.of("country", List.of("SE", "NO"))));
        asks("GET /v1/archive/meetings?from=2026-01-02&to=2026-01-31", () -> client.archive.meetings("2026-01-02", "2026-01-31"));
    }

    @Test void theKeyGoesInAHeader() {
        client.get("/v1/anything");
        assertEquals("test-key", fake.headers.get(0).get("X-API-Key"));
        assertFalse(fake.asked.get(0).contains("test-key"));
        assertFalse(client.toString().contains("test-key"));
    }

    @Test void theKeyIsNeededAndNeverSentInTheOpen() {
        assertThrows(IllegalArgumentException.class, () -> new HarnessRacing("  "));
        assertThrows(IllegalArgumentException.class, () -> HarnessRacing.builder().key("k").baseUrl("http://example.com").build());
        assertThrows(IllegalArgumentException.class, () -> HarnessRacing.builder().key("k").baseUrl("http://localhost.example.com").build());
    }

    @Test void aMissingIdIsSaidBeforeAnythingIsSent() {
        assertThrows(IllegalArgumentException.class, () -> client.get("/v1/x/{id}"));
        assertThrows(IllegalArgumentException.class, () -> client.get("/v1/x/{id}", Map.of("id", " ")));
        assertTrue(fake.asked.isEmpty());
    }

    @Test void fieldsAreReadByName() {
        fake.say(200, "{\"data\":{\"name\":\"Zo\\u00eb \\\"Z\\\"\",\"age\":31,\"avg\":98.5,\"live\":true,\"gone\":null,\"in\":{\"list\":[{\"a\":1},{\"a\":2}]}},\"meta\":{\"request_id\":\"r1\"}}", "x-ratelimit-remaining", "59");
        Response r = client.get("/v1/x");
        Row d = r.data();
        assertEquals("Zoë \"Z\"", d.text("name"));
        assertEquals(Long.valueOf(31), d.whole("age"));
        assertEquals(Double.valueOf(98.5), d.decimal("avg"));
        assertEquals(Long.valueOf(2), d.whole("in.list.1.a"));
        assertEquals(Long.valueOf(2), Long.valueOf(d.rows("in.list").size()));
        assertTrue(d.flag("live") && !d.has("gone") && d.has("age"));
        assertTrue(d.text("nowhere.at.all") == null && d.whole("name") == null && d.decimal("gone") == null && d.text("in.list.9.a") == null);
        assertTrue(d.row("nowhere").isEmpty() && d.rows("name").isEmpty() && r.rows().isEmpty());
        assertEquals("r1", r.requestId());
        assertEquals(Long.valueOf(59), r.rateLimit().remaining());
        assertTrue(r.rateLimit().quotaRemaining() == null);
        assertEquals(d.toString(), Row.of(Json.parse(d.toString())).toString());
    }

    @Test void listsPageThemselves() {
        fake.say(200, "{\"data\":[{\"n\":1},{\"n\":2}],\"meta\":{\"next_cursor\":\"c/2\"}}").say(200, "{\"data\":[{\"n\":3}],\"meta\":{\"next_cursor\":null}}");
        StringBuilder got = new StringBuilder();
        for (Row r : client.get("/v1/x", Map.of("limit", 2, "page", 1)).items()) got.append(r.whole("n"));
        assertEquals("123", got.toString());
        assertEquals("GET /v1/x?limit=2&cursor=c%2F2", fake.asked.get(1));
    }

    @Test void noPageIsFetchedBeyondWhatIsWanted() {
        fake.say(200, "{\"data\":[{\"n\":1},{\"n\":2}],\"meta\":{\"next_cursor\":\"c\"}}");
        int n = 0;
        for (Row r : client.get("/v1/x").items(2)) n++;
        assertEquals(2, n);
        assertEquals(1, fake.asked.size());
    }

    @Test void aCursorThatStandsStillEndsTheWalk() {
        for (int i = 0; i < 5; i++) fake.say(200, "{\"data\":[],\"meta\":{\"next_cursor\":\"same\"}}");
        int pages = 0;
        for (Response r : client.get("/v1/x").pages()) pages++;
        assertEquals(1, pages);
        assertEquals(2, fake.asked.size());
    }

    @Test void anAnswerCanSayThatItIsTheLast() {
        fake.say(200, "{\"data\":[{\"n\":1}],\"meta\":{\"next_cursor\":\"keep\",\"has_more\":false}}");
        Response r = client.get("/v1/x");
        assertTrue(!r.hasMore() && r.nextPage() == null);
        assertEquals("keep", r.nextCursor());
    }

    @Test void everyProblemHasItsOwnKind() {
        fake.say(401, "{\"error\":{\"code\":\"unknown_key\",\"message\":\"No.\"}}").say(402, "{\"error\":{\"code\":\"upgrade_required\",\"message\":\"Bigger plan.\",\"plan_needed\":\"pro\",\"request_id\":\"r9\"}}")
            .say(404, "{}").say(400, "<html>").say(302, "").say(200, "not json");
        assertThrows(HarnessRacingException.Authentication.class, () -> client.get("/v1/x"));
        HarnessRacingException.UpgradeRequired e = assertThrows(HarnessRacingException.UpgradeRequired.class, () -> client.get("/v1/x"));
        assertEquals("pro r9 Bigger plan. (request r9)", e.planNeeded() + " " + e.requestId() + " " + e.getMessage());
        assertEquals("http_404", assertThrows(HarnessRacingException.NotFound.class, () -> client.get("/v1/x")).code());
        assertThrows(HarnessRacingException.Validation.class, () -> client.get("/v1/x"));
        assertEquals(302, assertThrows(HarnessRacingException.class, () -> client.get("/v1/x")).status());
        assertEquals("bad_answer", assertThrows(HarnessRacingException.class, () -> client.get("/v1/x")).code());
        assertEquals(6, fake.asked.size());
    }

    @Test void whatIsTriedAgain() {
        fake.say(429, "{\"error\":{\"code\":\"rate_limited\",\"message\":\"Wait.\"}}", "retry-after", "0").say(503, "{}", "retry-after", "0").say(200, "{\"data\":{\"ok\":true}}");
        assertTrue(client.get("/v1/x").data().flag("ok"));
        fake.answers.add(new IOException("gone"));
        assertTrue(client.get("/v1/x").rows().isEmpty());
        assertEquals(5, fake.asked.size());
    }

    @Test void whatIsNotTriedAgain() {
        fake.say(429, "{\"error\":{\"code\":\"quota_exceeded\",\"message\":\"Used up.\"}}", "retry-after", "0").say(429, "{\"error\":{\"code\":\"rate_limited\",\"message\":\"Wait.\"}}", "retry-after", "41").say(500, "{}", "retry-after", "0");
        assertThrows(HarnessRacingException.QuotaExceeded.class, () -> client.get("/v1/x"));
        assertEquals(Long.valueOf(41), assertThrows(HarnessRacingException.RateLimited.class, () -> client.get("/v1/x")).retryAfter());
        assertThrows(HarnessRacingException.Server.class, () -> client.request("POST", "/v1/x", Map.of(), Map.of("a", Arrays.asList("b", null)), "cursor"));
        assertEquals(3, fake.asked.size());
        assertEquals("{\"a\":[\"b\",null]}", fake.body);
    }

    @Test void aTextCutShortIsAnErrorOfOurs() {
        for (String s : new String[] {"", "{", "[1,", "\"a", "\"a\\", "\"\\u00", "{\"a\"", "nul", "1 2"}) assertThrows(IllegalArgumentException.class, () -> Json.parse(s));
        assertEquals("[1,-2.5,\"\\t\",{}]", Json.write(Json.parse(" [ 1 , -2.5 , \"\\t\" , { } ] ")));
    }
}
