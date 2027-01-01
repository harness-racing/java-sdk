package com.harnessracingapi;

/** Everything that can go wrong with a call. Catch one of the kinds below, or this for all of them. */
public class HarnessRacingException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final int status;
    private final String code;
    private final String requestId;

    HarnessRacingException(String message, int status, String code, String requestId, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.code = code;
        this.requestId = requestId;
    }

    /** The HTTP status, or 0 when no answer came. */
    public int status() { return status; }
    /** The API's own word for what went wrong. It does not change, so it is safe to test for. */
    public String code() { return code; }
    /** The id of the request, to quote to support, or null. */
    public String requestId() { return requestId; }

    /** 401: no key, or one the API does not know. Free keys: https://harnessracingapi.com/signup */
    public static final class Authentication extends HarnessRacingException {
        private static final long serialVersionUID = 1L;
        Authentication(String m, int s, String c, String id) { super(m, s, c, id, null); }
    }

    /** The endpoint, or the date asked for, is on a bigger plan than the key's. The call is not counted. */
    public static final class UpgradeRequired extends HarnessRacingException {
        private static final long serialVersionUID = 1L;
        private final String planNeeded;
        UpgradeRequired(String m, int s, String c, String id, String planNeeded) { super(m, s, c, id, null); this.planNeeded = planNeeded; }
        /** The plan or plans that open it, as the API names them, or null. */
        public String planNeeded() { return planNeeded; }
    }

    /** 404: nothing has that id. */
    public static final class NotFound extends HarnessRacingException {
        private static final long serialVersionUID = 1L;
        NotFound(String m, int s, String c, String id) { super(m, s, c, id, null); }
    }

    /** 400 or 422: something asked for is missing, malformed or not known. The message names it. */
    public static final class Validation extends HarnessRacingException {
        private static final long serialVersionUID = 1L;
        Validation(String m, int s, String c, String id) { super(m, s, c, id, null); }
    }

    /** 429: too many calls this minute. Waited out and tried again first, then thrown. */
    public static class RateLimited extends HarnessRacingException {
        private static final long serialVersionUID = 1L;
        private final Long retryAfter;
        RateLimited(String m, int s, String c, String id, Long retryAfter) { super(m, s, c, id, null); this.retryAfter = retryAfter; }
        /** Seconds until a call is answered again, or null. */
        public Long retryAfter() { return retryAfter; }
    }

    /** 429: the day's calls are spent. They start again at midnight UTC. Never tried again. */
    public static final class QuotaExceeded extends RateLimited {
        private static final long serialVersionUID = 1L;
        QuotaExceeded(String m, int s, String c, String id, Long retryAfter) { super(m, s, c, id, retryAfter); }
    }

    /** 5xx: something went wrong on the API's side, or a figure is still being built. Tried again first, then thrown. */
    public static final class Server extends HarnessRacingException {
        private static final long serialVersionUID = 1L;
        Server(String m, int s, String c, String id) { super(m, s, c, id, null); }
    }

    /** No answer came back: the network, or the time was up. Tried again first, then thrown. */
    public static final class NoAnswer extends HarnessRacingException {
        private static final long serialVersionUID = 1L;
        NoAnswer(String m, Throwable cause) { super(m, 0, "no_answer", null, cause); }
    }
}
