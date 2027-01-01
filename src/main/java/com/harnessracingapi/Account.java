package com.harnessracingapi;

import java.util.Map;

/** Your key's plan, calls and limits. Reached as {@code harness.account}. */
public final class Account {
    private final HarnessRacing client;

    Account(HarnessRacing client) { this.client = client; }

    /**
     * {@code GET /v1/usage}: your plan, the calls you made today and your limits. It does not count as a call. Plan:
     * Free.
     */
    public Response usage() {
        return client.get("/v1/usage", HarnessRacing.with(null));
    }
}
