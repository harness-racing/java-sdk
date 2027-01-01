package com.harnessracingapi;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;

/** One answer. {@link #data()} is the record it holds, {@link #rows()} its list, and {@link #items()} walks every page of it. */
public final class Response {
    private final Object data;
    private final Row meta;
    private final Map<String, String> headers;
    private final Function<String, Response> following;

    Response(Object data, Row meta, Map<String, String> headers, Function<String, Response> following) {
        this.data = data;
        this.meta = meta;
        this.headers = headers;
        this.following = following;
    }

    /** The record this answer holds. Empty when the answer is a list. */
    public Row data() { return Row.of(data); }

    /** The rows on this page: the list itself, or the runners that stand beside a race's other details. */
    public List<Row> rows() {
        if (data instanceof List) return Row.list(data);
        for (String name : List.of("runners")) if (!data().rows(name).isEmpty()) return data().rows(name);
        return List.of();
    }

    /** Paging, and what the key's plan reaches. */
    public Row meta() { return meta; }

    /** The id of this request to quote to support, or null. */
    public String requestId() { return headers.getOrDefault("x-request-id", meta.text("request_id")); }

    /** What is left of the key's limits. */
    public RateLimit rateLimit() { return new RateLimit(headers); }

    /** Where the next page starts, or null on the last one. */
    public String nextCursor() {
        String c = meta.get("next_cursor") instanceof String ? meta.text("next_cursor") : null;
        return c == null || c.isEmpty() ? null : c;
    }

    /** Whether another page is waiting. */
    public boolean hasMore() { return following != null && nextCursor() != null && !Boolean.FALSE.equals(meta.get("has_more")); }

    /** The next page, or null on the last one. */
    public Response nextPage() { return hasMore() ? following.apply(nextCursor()) : null; }

    /** Every page, this one first. Each further page is one call. */
    public Iterable<Response> pages() {
        return () -> new Iterator<>() {
            private Response at = null;
            private Response ready = Response.this;

            @Override public boolean hasNext() {
                if (ready == null && at != null) {
                    ready = at.nextPage();
                    // The same cursor again with nothing on the page: the end, whatever it says.
                    if (ready != null && ready.rows().isEmpty() && at.nextCursor().equals(ready.nextCursor())) ready = null;
                    if (ready == null) at = null;
                }
                return ready != null;
            }

            @Override public Response next() {
                if (!hasNext()) throw new NoSuchElementException();
                at = ready;
                ready = null;
                return at;
            }
        };
    }

    /** Every row of every page, fetched as you go, so memory stays small however long the list. */
    public Iterable<Row> items() { return items(Long.MAX_VALUE); }

    /** The same, stopping after so many rows. No page is fetched beyond them. */
    public Iterable<Row> items(long most) {
        return () -> new Iterator<>() {
            private final Iterator<Response> pages = pages().iterator();
            private Iterator<Row> page = List.<Row>of().iterator();
            private long given = 0;

            @Override public boolean hasNext() {
                if (given >= most) return false;
                while (!page.hasNext() && pages.hasNext()) page = pages.next().rows().iterator();
                return page.hasNext();
            }

            @Override public Row next() {
                if (!hasNext()) throw new NoSuchElementException();
                given++;
                return page.next();
            }
        };
    }

    /** The whole answer as JSON. */
    @Override public String toString() { return "{\"data\":" + Json.write(data) + ",\"meta\":" + meta + "}"; }
}
