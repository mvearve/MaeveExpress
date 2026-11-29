package eve.Maeve.security;

/**
 * Per-key in-memory fixed-window rate limiter.
 *
 * <p>It is not persistent or distributed. Callers should reset keys when the
 * associated player/session/request lifecycle ends.</p>
 *
 * @since 0.2.0
 */
public interface RateLimiter {
    /**
     * Attempts to consume one action for a key.
     *
     * @param key non-blank identity key
     * @return true when the action is within the configured limit
     * @throws IllegalArgumentException when key is null or blank
     */
    boolean tryAcquire(String key);

    /** Clears a key's counter if present. */
    void reset(String key);

    /** Clears all tracked counters. */
    void clear();
}
