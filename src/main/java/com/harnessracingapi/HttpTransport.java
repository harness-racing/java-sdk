package com.harnessracingapi;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** Java's own HTTP client. It never follows a redirect, so the key goes nowhere but the API. Wrap it in a sender of your own to log or slow down the calls. */
public final class HttpTransport implements Transport {
    private final HttpClient http;
    private final Duration timeout;

    public HttpTransport(Duration timeout) {
        this.timeout = timeout;
        this.http = HttpClient.newBuilder().connectTimeout(timeout).followRedirects(HttpClient.Redirect.NEVER).build();
    }

    @Override
    public Result send(String method, String url, Map<String, String> headers, byte[] body) throws IOException, InterruptedException {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url)).timeout(timeout).header("Accept-Encoding", "gzip")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(body));
        headers.forEach(b::header);
        HttpResponse<byte[]> r = http.send(b.build(), HttpResponse.BodyHandlers.ofByteArray());
        Map<String, String> found = new HashMap<>();
        r.headers().map().forEach((k, v) -> { if (!v.isEmpty()) found.put(k.toLowerCase(Locale.ROOT), v.get(0)); });
        byte[] raw = r.body();
        if ("gzip".equalsIgnoreCase(found.get("content-encoding")) && raw.length > 0) {
            try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(raw))) { raw = in.readAllBytes(); }
        }
        return new Result(r.statusCode(), found, raw);
    }
}
