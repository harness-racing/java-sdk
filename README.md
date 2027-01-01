# Harness Racing API: Java client

The official Java client for the [Harness Racing API](https://harnessracingapi.com): trotting and pacing results, racecards, horses, drivers and trainers, speed figures, ratings and racecourse statistics from more than 20 countries.

[Website](https://harnessracingapi.com) · [Documentation](https://harnessracingapi.com/documentation) · [Get a free key](https://harnessracingapi.com/signup) · [Plans](https://harnessracingapi.com/pricing) · [Support](https://harnessracingapi.com/support)

```java
HarnessRacing harness = new HarnessRacing("your-key");

for (Row race : harness.results.yesterday(Map.of("country", List.of("SE", "FR"))).items()) {
    for (Row r : race.rows("runners")) {
        if (!"1".equals(r.text("place"))) continue;
        System.out.println(race.text("racecourse.name") + " " + race.whole("number") + ": " + r.text("horse.name") + " " + r.text("km_time"));
    }
}
```

That runs on the free key.

## Contents

- [What the data covers](#what-the-data-covers)
- [Install](#install)
- [Quick start](#quick-start)
- [What the free key opens](#what-the-free-key-opens)
- [Recipes](#recipes): [every runner of yesterday](#every-runner-of-yesterday) · [a horse's career](#a-horses-career) · [draw bias](#draw-bias) · [ratings and speed figures](#ratings-and-speed-figures) · [km times over the years](#km-times-over-the-years) · [today's racecards](#todays-racecards) · [drivers and trainers](#drivers-and-trainers) · [a longer period](#a-longer-period)
- [Every method](#every-method)
- [Paging](#paging)
- [Errors](#errors)
- [Limits and retries](#limits-and-retries)
- [Settings](#settings)
- [Questions](#questions)

## What the data covers

| | |
|---|---|
| **Results** | More than a million races since 2015, and older ones back to the 1980s in some countries. Each runner has its place, and mostly its km time |
| **Racecards** | Declared runners, drivers, trainers and starting positions, with scratchings and driver changes as they come in |
| **Horses, drivers, trainers** | One id each in every country they race in, with their record and every start |
| **Speed and form** | Speed figures against the usual winning time, ratings built each night, form guides as they stood before the race |
| **Racecourses** | Draw bias, start method, par times, track records and how often horses break |
| **Conditions** | The going, and the weather at the start, where they are held |
| **Pool games and prices** | V75, V85, V86 and the other Swedish pool games, and win prices |

France, Sweden, Norway, Finland, Italy, the United States, Canada, Australia and New Zealand are among the countries. How far back each one goes, and what its results carry, differs. `harness.reference.countries()` and `harness.reference.coverage()` list it, both on the free key.

## Install

Java 11 or newer. Nothing else is installed: it uses Java's own HTTP client.

With Maven, through [JitPack](https://jitpack.io/#harness-racing/java-sdk):

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.harness-racing</groupId>
    <artifactId>java-sdk</artifactId>
    <version>v1.0.0</version>
</dependency>
```

With Gradle:

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies { implementation 'com.github.harness-racing:java-sdk:v1.0.0' }
```

## Quick start

1. Get a [free key](https://harnessracingapi.com/signup). No card is needed.
2. Set it as `HARNESS_RACING_API_KEY`, or pass it to `new HarnessRacing("your-key")`.
3. Ask for something:

```java
import com.harnessracingapi.HarnessRacing;
import com.harnessracingapi.Row;

public class Yesterday {
    public static void main(String[] args) {
        HarnessRacing harness = new HarnessRacing();
        for (Row race : harness.results.yesterday().items(20)) {
            System.out.println(race.text("country") + " " + race.text("racecourse.name") + " " + race.whole("number") + ": " + race.text("gait") + ", " + race.whole("distance_m") + " metres");
        }
    }
}
```

One client is enough for a whole program, and threads can share it. An answer holds the data, and also tells you about the call. A dot in a name goes inside, and a number picks from a list: `text("runners.0.horse.name")`. A field that is missing comes back as null, and never stops the program:

```java
Response answer = harness.racecourses.get("hr_tk_rgvaf8vv");
Row course = answer.data();
System.out.println(course.text("name"));               // Vincennes
System.out.println(course.whole("races"));             // races held there
System.out.println(answer.meta());                     // paging, and notes on the answer
System.out.println(answer.rateLimit().quotaRemaining());      // calls left today
```

There are more ready-to-run programs in [`examples/`](examples).

## What the free key opens

10 of the 68 endpoints here, marked **Free** in [the table below](#every-method), at 10 calls a minute and 100 a day. It reads yesterday: every race in every country, with every runner.

A call your plan does not reach throws `HarnessRacingException.UpgradeRequired`, and `planNeeded()` names the plan that opens it.

## Recipes

### Every runner of yesterday

```java
for (Row race : harness.results.yesterday(Map.of("country", "SE")).items()) {
    for (Row r : race.rows("runners")) {
        System.out.println(race.text("racecourse.name") + " " + race.whole("number") + ": " + (r.has("place") ? r.text("place") : r.text("status")) + " " + r.text("horse.name") + " " + r.text("km_time"));
    }
}
```

### A horse's career

```java
for (Row h : harness.archive.search("so mystifying", Map.of("type", "horse")).rows()) {
    System.out.println(h.text("id") + " " + h.text("name") + " " + h.text("country"));
}

for (Row s : harness.horses.starts("hr_hs_94ah7z3h").items()) {
    System.out.println(s.text("race.date") + " " + s.text("race.racecourse.name") + ", " + s.whole("race.distance_m") + " metres: " + (s.has("place") ? s.text("place") : "-") + " " + s.text("km_time"));
}

// How it does over each distance
for (Row d : harness.horses.distances("hr_hs_94ah7z3h").rows()) {
    System.out.println(d.text("band") + ": " + d.whole("starts") + " starts, " + d.text("win_rate") + "% won");
}
```

### Draw bias

```java
// Vincennes, over 2,100 metres from an autostart
for (Row d : harness.racecourses.drawBias("hr_tk_rgvaf8vv", Map.of("distance", 2100, "start", "autostart")).rows()) {
    System.out.println(d.whole("post") + ": " + d.whole("wins") + " of " + d.whole("starts") + ", " + d.text("win_share") + "%");
}
```

### Ratings and speed figures

```java
for (Row r : harness.horses.ratings(Map.of("country", "SE", "limit", 10)).rows()) {
    System.out.println(r.whole("rank") + " " + r.text("horse.name") + " " + r.text("rating"));
}

// Every runner of one race, beside what was known of it before
for (Row r : harness.stats.raceSpeed("hr_rc_3v98srd8").rows()) {
    System.out.println(r.text("horse.name") + " " + r.text("figure") + ", best before " + r.text("best_before"));
}
for (Row r : harness.stats.formGuide("hr_rc_3v98srd8").rows()) {
    System.out.println(r.text("horse.name") + " " + r.text("form") + " " + r.text("last_figure"));
}
```

### Km times over the years

```java
for (Row y : harness.stats.trends("km_time", Map.of("country", "SE", "from", 2005)).rows()) {
    System.out.println(y.whole("year") + ": " + y.text("value") + " seconds in " + y.whole("races") + " races");      // the average winning km time
}
```

### Today's racecards

```java
for (Row race : harness.racecards.list(Map.of("date", "today", "country", "FR")).items()) {
    System.out.println(race.text("off_local") + " " + race.text("racecourse.name") + " " + race.whole("number") + ", " + race.whole("distance_m") + " metres");
}

// When do these horses run next?
for (Row e : harness.racecards.entries(Map.of("horse", List.of("hr_hs_94ah7z3h", "hr_hs_grcaqtgg"))).rows()) {
    System.out.println(e.text("horse.name") + " on " + e.text("race.date"));
}
```

### Drivers and trainers

```java
for (Row d : harness.stats.leaders("driver", Map.of("by", "wins", "country", "FR", "season", 2026, "limit", 10)).rows()) {
    System.out.println(d.whole("rank") + " " + d.text("name.name") + ": " + d.whole("wins") + " of " + d.whole("runs"));
}

// One driver by distance, and one trainer by days of rest
for (Row d : harness.drivers.distances("hr_dr_edf8pqmw").rows()) System.out.println(d.text("band") + ": " + d.text("win_rate") + "%");
for (Row r : harness.trainers.rest("hr_tr_9p8y38xe").rows()) System.out.println(r.text("band") + ": " + r.text("win_rate") + "%");
```

### A longer period

```java
// At most 31 days a call, so a longer one goes month by month
for (var month = java.time.YearMonth.of(2026, 9); !month.isAfter(java.time.YearMonth.of(2026, 11)); month = month.plusMonths(1)) {
    long races = 0;
    for (Row m : harness.archive.meetings(month.atDay(1).toString(), month.atEndOfMonth().toString(), Map.of("country", "NO")).items()) {
        if (m.has("races")) races += m.whole("races");
    }
    System.out.println(month + ": " + races + " races in Norway");
}
```

## Every method

Each endpoint links to its own page in the documentation, with every parameter. The Complete plan opens everything marked **Live** or **Archive**, and the Analyst plan opens everything.

### Results

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `results.yesterday()` | [`GET /v1/results/yesterday`](https://harnessracingapi.com/documentation/results-yesterday) | Every race from yesterday, at each racecourse's own day, with every runner | Free |
| `results.list()` | [`GET /v1/results`](https://harnessracingapi.com/documentation/results) | Every finished race of a day, with every runner's place, km time and prize money | Live |
| `results.latest()` | [`GET /v1/results/latest`](https://harnessracingapi.com/documentation/results-latest) | Results that came in since a time you give, newest first | Live |
| `results.get(race)` | [`GET /v1/results/{race}`](https://harnessracingapi.com/documentation/result) | One finished race with every runner, its times and prize money | Live |

### Racecards

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `racecards.list()` | [`GET /v1/racecards`](https://harnessracingapi.com/documentation/racecards) | Races to come, with every declared runner, driver, trainer and starting position | Live |
| `racecards.day()` | [`GET /v1/days`](https://harnessracingapi.com/documentation/day) | Every meeting of a day with its full card | Live |
| `racecards.race(id)` | [`GET /v1/races/{id}`](https://harnessracingapi.com/documentation/race) | One race before or after the start, with every runner, the going and the weather | Live |
| `racecards.runners(id)` | [`GET /v1/races/{id}/runners`](https://harnessracingapi.com/documentation/race-runners) | Only the runners of one race | Live |
| `racecards.meetings()` | [`GET /v1/meetings`](https://harnessracingapi.com/documentation/meetings) | Race meetings by day and country, with their number of races and first start | Live |
| `racecards.meeting(id)` | [`GET /v1/meetings/{id}`](https://harnessracingapi.com/documentation/meeting) | One meeting with every race on its card | Live |
| `racecards.entries()` | [`GET /v1/entries`](https://harnessracingapi.com/documentation/entries) | When the horses, drivers or trainers you follow run next, soonest first | Live |
| `racecards.changes()` | [`GET /v1/changes`](https://harnessracingapi.com/documentation/changes) | Races that changed since a time: new cards, scratchings, driver changes, start times and results | Live |

### Archive

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `archive.results(from, to)` | [`GET /v1/archive/results`](https://harnessracingapi.com/documentation/archive-results) | Every result between two days, by country, racecourse, gait, distance, start or going | Archive |
| `archive.meetings(from, to)` | [`GET /v1/archive/meetings`](https://harnessracingapi.com/documentation/archive-meetings) | Every meeting between two days, with its number of races | Archive |
| `archive.changes()` | [`GET /v1/archive/changes`](https://harnessracingapi.com/documentation/archive-changes) | Races of any year that were added, filled in, corrected or removed since a time, oldest first | Archive |
| `archive.search(q)` | [`GET /v1/search`](https://harnessracingapi.com/documentation/search) | Horses, drivers, trainers and racecourses by name | Archive |

### Horses

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `horses.list()` | [`GET /v1/horses`](https://harnessracingapi.com/documentation/horses) | Horses by country, sex or year of birth | Archive |
| `horses.get(id)` | [`GET /v1/horses/{id}`](https://harnessracingapi.com/documentation/horse) | A horse's profile, with its record and best km time | Archive |
| `horses.starts(id)` | [`GET /v1/horses/{id}/starts`](https://harnessracingapi.com/documentation/horse-starts) | Every start of a horse's career, newest first, with its place, driver and km time | Archive |
| `horses.earnings(id)` | [`GET /v1/horses/{id}/earnings`](https://harnessracingapi.com/documentation/horse-earnings) | A horse's prize money year by year, with starts and wins | Archive |
| `horses.form(id)` | [`GET /v1/stats/horses/{id}/form`](https://harnessracingapi.com/documentation/stats-horse-form) | A horse's form line, rolling km time and consistency over its last starts | Analyst |
| `horses.kmCurve(id)` | [`GET /v1/stats/horses/{id}/km-curve`](https://harnessracingapi.com/documentation/stats-horse-curve) | A horse's km time start by start over its career, with the fitted trend | Analyst |
| `horses.distances(id)` | [`GET /v1/stats/horses/{id}/distances`](https://harnessracingapi.com/documentation/stats-horse-distances) | A horse's win rate, place rate and km time for each distance band | Analyst |
| `horses.racecourses(id)` | [`GET /v1/stats/horses/{id}/racecourses`](https://harnessracingapi.com/documentation/stats-horse-courses) | A horse's win rate, place rate and km time at each racecourse | Analyst |
| `horses.rest(id)` | [`GET /v1/stats/horses/{id}/rest`](https://harnessracingapi.com/documentation/stats-horse-rest) | How a horse runs by the days since its last start | Analyst |
| `horses.headToHead(a, b)` | [`GET /v1/stats/head-to-head`](https://harnessracingapi.com/documentation/stats-h2h) | Every race two horses met in, and who finished in front | Analyst |
| `horses.ratings()` | [`GET /v1/ratings/horses`](https://harnessracingapi.com/documentation/ratings-horses) | One comparable rating for every horse still racing, highest first | Analyst |

### Drivers

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `drivers.list()` | [`GET /v1/drivers`](https://harnessracingapi.com/documentation/drivers) | Drivers by country, with their starts and wins | Archive |
| `drivers.get(id)` | [`GET /v1/drivers/{id}`](https://harnessracingapi.com/documentation/driver) | A driver's profile and record | Archive |
| `drivers.starts(id, from, to)` | [`GET /v1/drivers/{id}/starts`](https://harnessracingapi.com/documentation/driver-starts) | Every runner a driver drove between two days, newest first | Archive |
| `drivers.stats(id)` | [`GET /v1/stats/drivers/{id}`](https://harnessracingapi.com/documentation/stats-driver) | A driver's strike rate and place rate, for the season and the last 14 and 30 days | Analyst |
| `drivers.racecourses(id)` | [`GET /v1/stats/drivers/{id}/racecourses`](https://harnessracingapi.com/documentation/stats-driver-courses) | A driver's strike rate at each racecourse | Analyst |
| `drivers.distances(id)` | [`GET /v1/stats/drivers/{id}/distances`](https://harnessracingapi.com/documentation/stats-driver-distances) | A driver's strike rate, place rate and average km time for each distance band | Analyst |

### Trainers

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `trainers.list()` | [`GET /v1/trainers`](https://harnessracingapi.com/documentation/trainers) | Trainers by country, with their runners and wins | Archive |
| `trainers.get(id)` | [`GET /v1/trainers/{id}`](https://harnessracingapi.com/documentation/trainer) | A trainer's profile and record | Archive |
| `trainers.starts(id, from, to)` | [`GET /v1/trainers/{id}/starts`](https://harnessracingapi.com/documentation/trainer-starts) | Every runner a trainer sent out between two days, newest first | Archive |
| `trainers.stats(id)` | [`GET /v1/stats/trainers/{id}`](https://harnessracingapi.com/documentation/stats-trainer) | A trainer's strike rate and place rate, for the season and the last 14 and 30 days | Analyst |
| `trainers.racecourses(id)` | [`GET /v1/stats/trainers/{id}/racecourses`](https://harnessracingapi.com/documentation/stats-trainer-courses) | How a trainer's runners do at each racecourse | Analyst |
| `trainers.rest(id)` | [`GET /v1/stats/trainers/{id}/rest`](https://harnessracingapi.com/documentation/stats-trainer-rest) | How a trainer's horses run after a break, by the days since their last start | Analyst |

### Racecourses

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `racecourses.list()` | [`GET /v1/racecourses`](https://harnessracingapi.com/documentation/racecourses) | Every racecourse with results, by country | Free |
| `racecourses.get(id)` | [`GET /v1/racecourses/{id}`](https://harnessracingapi.com/documentation/racecourse) | One racecourse: its lap, surface, direction and home straight where published, and how many races are held | Free |
| `racecourses.drawBias(racecourse)` | [`GET /v1/stats/draw-bias`](https://harnessracingapi.com/documentation/stats-draw) | The share of wins from each starting position at a racecourse, for a distance and a start method | Analyst |
| `racecourses.startMethod(racecourse)` | [`GET /v1/stats/start-method`](https://harnessracingapi.com/documentation/stats-start) | Autostart against standing start at a racecourse: wins, breaks and km times | Analyst |
| `racecourses.parTimes(id)` | [`GET /v1/stats/racecourses/{id}/par`](https://harnessracingapi.com/documentation/stats-par) | The par winning km time at a racecourse, by distance and month | Analyst |
| `racecourses.trackRecords(id)` | [`GET /v1/stats/racecourses/{id}/records`](https://harnessracingapi.com/documentation/stats-records) | The fastest winning km time at each distance and start, with the horse that set it | Analyst |

### Statistics

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `stats.raceSpeed(id)` | [`GET /v1/stats/races/{id}/speed`](https://harnessracingapi.com/documentation/stats-speed) | A speed figure for every runner of a race, beside its best and latest figure before that day | Analyst |
| `stats.speedFigures(from, to)` | [`GET /v1/stats/speed`](https://harnessracingapi.com/documentation/stats-speed-days) | Speed figures of every runner between two days, at most 31, each beside the horse's best and latest figure before that race | Analyst |
| `stats.formGuide(id)` | [`GET /v1/stats/races/{id}/form-guide`](https://harnessracingapi.com/documentation/stats-form-guide) | Every declared runner's form line, last figure, driver's strike rate and draw share, as they stood before the race | Analyst |
| `stats.pairs()` | [`GET /v1/stats/pairs`](https://harnessracingapi.com/documentation/stats-pairs) | How a driver does for a trainer, or the best pairs in a country | Analyst |
| `stats.hotForm()` | [`GET /v1/stats/hot-form`](https://harnessracingapi.com/documentation/stats-hot) | The drivers, trainers or horses winning most over the last 14 days | Analyst |
| `stats.leaders(type)` | [`GET /v1/stats/leaders`](https://harnessracingapi.com/documentation/stats-leaders) | The season's leaders by wins or prize money | Analyst |
| `stats.breaks(by)` | [`GET /v1/stats/breaks`](https://harnessracingapi.com/documentation/stats-breaks) | How often runners break into a gallop or are disqualified, by horse, driver or racecourse | Analyst |
| `stats.ageSex()` | [`GET /v1/stats/age-sex`](https://harnessracingapi.com/documentation/stats-age-sex) | Win rates and km times by age and sex | Analyst |
| `stats.trends(measure)` | [`GET /v1/stats/trends`](https://harnessracingapi.com/documentation/stats-trends) | One measure year by year: the winning km time, the field size, favourites or breaks | Analyst |

### Games

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `games.list()` | [`GET /v1/games`](https://harnessracingapi.com/documentation/games) | Pool games such as V75, V85 and V86, past ones and those to come: each leg's race and winning numbers | Free |
| `games.get(id)` | [`GET /v1/games/{id}`](https://harnessracingapi.com/documentation/game) | One pool game with its legs and winning numbers | Free |
| `games.form(id)` | [`GET /v1/games/{id}/form`](https://harnessracingapi.com/documentation/game-form) | Every leg of a pool game with its runners in one call: each horse's form and days off, and its driver's and trainer's records | Live |
| `games.shares(id)` | [`GET /v1/games/{id}/shares`](https://harnessracingapi.com/documentation/game-shares) | Every runner's share of a pool game at up to nine set times before the first leg, and at the end | Analyst |

### Odds

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `odds.get(race)` | [`GET /v1/odds/{race}`](https://harnessracingapi.com/documentation/odds) | The win price of every runner: the latest before the start, and the final one once run | Live |
| `odds.history(race)` | [`GET /v1/odds/{race}/history`](https://harnessracingapi.com/documentation/odds-history) | Every win price read for a race, runner by runner | Live |
| `odds.movers()` | [`GET /v1/odds/movers`](https://harnessracingapi.com/documentation/odds-movers) | Runners whose win price moved most in the last hour, in races off in the next 3 hours | Live |
| `odds.favourites()` | [`GET /v1/stats/favourites`](https://harnessracingapi.com/documentation/stats-favourites) | How often the favourite wins, by country, racecourse or season | Analyst |
| `odds.bands()` | [`GET /v1/stats/odds-bands`](https://harnessracingapi.com/documentation/stats-odds-bands) | Runners grouped by final price: how often each group wins, beside what the price said | Analyst |

### Countries and coverage

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `reference.countries()` | [`GET /v1/countries`](https://harnessracingapi.com/documentation/countries) | Every country held, with its first day of results and what they carry | Free |
| `reference.country(code)` | [`GET /v1/countries/{code}`](https://harnessracingapi.com/documentation/country) | One country in full, with its racecourses and how fresh its results are | Free |
| `reference.coverage()` | [`GET /v1/coverage`](https://harnessracingapi.com/documentation/coverage) | What is held against what was raced, by country and season since 2015 | Free |
| `reference.status()` | [`GET /v1/status`](https://harnessracingapi.com/documentation/status) | Whether results are arriving, and when each country's last came in | Free |

### Your key

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `account.usage()` | [`GET /v1/usage`](https://harnessracingapi.com/documentation/usage) | Your plan, the calls you made today and your limits | Free |

## Paging

Lists come a page at a time, up to 50 rows each. `items()` walks all of them, fetching as it goes, and `rows()` gives only the page in hand:

```java
Response starts = harness.horses.starts("hr_hs_94ah7z3h");
for (Row start : starts.items()) { ... }              // every start
for (Row start : starts.items(100)) { ... }           // the last 100
for (Response page : starts.pages()) { ... }        // page by page
```

Each page is one call.

## Errors

Every problem is a `HarnessRacingException`, which is unchecked. It carries `status()`, `code()` and `requestId()`, and each kind is a class of its own inside it:

| Exception | When |
|---|---|
| `HarnessRacingException.Authentication` | No key, or one the API does not know |
| `HarnessRacingException.UpgradeRequired` | The endpoint or the day is on a bigger plan, which `planNeeded()` names |
| `HarnessRacingException.NotFound` | No such race, horse, driver, trainer or racecourse |
| `HarnessRacingException.Validation` | A parameter is missing, malformed or unknown; the message names it |
| `HarnessRacingException.RateLimited` | Too many calls this minute, and the retries ran out |
| `HarnessRacingException.QuotaExceeded` | The day's calls are spent. They start again at midnight UTC |
| `HarnessRacingException.Server` | Something went wrong on the API's side, or a figure is still being built |
| `HarnessRacingException.NoAnswer` | No answer came back |

```java
try {
    Row race = harness.racecards.race("hr_rc_3v98srd8").data();
    System.out.println(race.text("racecourse.name"));
} catch (HarnessRacingException.NotFound e) {
    System.out.println("No such race");
} catch (HarnessRacingException.UpgradeRequired e) {
    System.out.println(e.getMessage() + " Plan needed: " + e.planNeeded());
}
```

## Limits and retries

- Over the minute's limit, the client waits as long as the API asks, then tries again.
- Server errors and lost connections are tried twice more, with a growing wait.
- A spent quota, a bad request or a missing plan is thrown at once.
- `rateLimit()` on any answer holds the limits it reported, and `harness.account.usage()` reads them in full without counting as a call.

The limits for each plan are on the [plans page](https://harnessracingapi.com/pricing).

## Settings

```java
HarnessRacing harness = HarnessRacing.builder()
        .key("your-key")                         // or HARNESS_RACING_API_KEY
        .timeout(Duration.ofSeconds(30))         // for one call
        .retries(2)
        .longestWait(Duration.ofSeconds(60))     // a longer wait is thrown instead
        .build();
```

`transport(...)` takes a sender of your own, for a proxy, another HTTP library, or tests with no network. One client can be shared between threads.

Any path can also be asked for directly: `harness.get("/v1/horses/{id}/earnings", Map.of("id", "hr_hs_94ah7z3h"))`.

## Questions

**Is there a free harness racing API?** Yes. A [free key](https://harnessracingapi.com/signup) reads yesterday's results in every country, with every runner.

**Does it cover trotting and pacing?** Both, and monté. The field `gait` says which.

**What is a km time?** The time a horse took for each kilometre, such as `1:14.2`. It makes races over different distances easier to compare.

**Are the statistics safe for testing an idea on old races?** Form guides and the figures `best_before` and `last_figure` count only what came before the race. Most other statistics run up to last night. The documentation of each says which.

**Is there a version for another language?** Yes: [Python](https://github.com/harness-racing/python-sdk) and [PHP](https://github.com/harness-racing/php-sdk).

**Does it work with Kotlin and Android?** With Kotlin on a server, yes. It uses Java's own HTTP client, which Android does not have, so an app there needs a `transport` of its own.

**Can an AI assistant use it?** Yes. The API has its own [MCP server](https://harnessracingapi.com/documentation/mcp) for Claude and other assistants.

**Something is wrong or missing.** For the data or your account, use the [support page](https://harnessracingapi.com/support). For this client, open an [issue](https://github.com/harness-racing/java-sdk/issues).

## Licence

The code is MIT licensed, see [LICENSE](LICENSE). The data is under the [API's terms](https://harnessracingapi.com/terms).
