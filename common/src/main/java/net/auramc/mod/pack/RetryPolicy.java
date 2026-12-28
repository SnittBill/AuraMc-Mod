package net.auramc.mod.pack;

final class RetryPolicy {

    private static final int MAX_FAILURES = 5;
    private static final long DELAY_STEP_MS = 20_000;

    private int failures;
    private long retryAt;

    synchronized void reset() {
        failures = 0;
        retryAt = 0;
    }

    synchronized void recordFailure() {
        failures++;
        retryAt = System.currentTimeMillis() + DELAY_STEP_MS * failures;
    }

    synchronized boolean isAttemptAllowed() {
        return failures < MAX_FAILURES && System.currentTimeMillis() >= retryAt;
    }

    synchronized boolean hasFailures() {
        return failures > 0;
    }
}
