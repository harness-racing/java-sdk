package com.harnessracingapi;

import java.io.IOException;
import java.util.Map;

/** Sends one request. Give the builder one of your own for another HTTP library, a proxy, or tests with no network. */
@FunctionalInterface
public interface Transport {
    /** The answer: its status, headers with names in lower case, and body. */
    final class Result {
        final int status;
        final Map<String, String> headers;
        final byte[] body;

        public Result(int status, Map<String, String> headers, byte[] body) {
            this.status = status;
            this.headers = headers == null ? Map.of() : headers;
            this.body = body == null ? new byte[0] : body;
        }
    }

    Result send(String method, String url, Map<String, String> headers, byte[] body) throws IOException, InterruptedException;
}
