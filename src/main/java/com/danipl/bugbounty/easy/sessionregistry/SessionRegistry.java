package com.danipl.bugbounty.easy.sessionregistry;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry managing authenticated user sessions and their metadata.
 *
 * <p>
 * Contract:
 * <ul>
 * <li>Sessions have a positive TTL and expire at or after
 * {@code expiresAt}.</li>
 * <li>Attribute keys and values must be non-null and non-blank.</li>
 * <li>Callers cannot mutate a session's stored attributes without going through
 * {@link #setAttribute(String, String, String)}.</li>
 * <li>{@link #purgeExpired()} removes every expired session and returns the
 * number removed.</li>
 * </ul>
 */
public final class SessionRegistry {

    private final Clock clock;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public SessionRegistry(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Creates a new active session for the given user and TTL.
     */
    public Session createSession(String userId, Duration ttl) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        if (ttl == null || ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("ttl must be positive");
        }

        Instant now = clock.instant();
        Instant expiresAt = now.plus(ttl);
        String sessionId = UUID.randomUUID().toString();
        Session session = new Session(sessionId, userId, now, expiresAt, new HashMap<>());
        sessions.put(sessionId, session);
        return snapshot(session);
    }

    /**
     * Returns the session if it exists and is still active.
     */
    public Optional<Session> getActiveSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return Optional.empty();
        }
        Session session = sessions.get(sessionId);
        if (session == null || isExpired(session, clock.instant())) {
            return Optional.empty();
        }
        return Optional.of(snapshot(session));
    }

    /**
     * Adds or updates a metadata attribute on an active session.
     *
     * @return {@code true} if the session was active and updated, {@code false}
     *         otherwise
     */
    public boolean setAttribute(String sessionId, String key, String value) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("sessionId must not be blank");
        }
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("value must not be blank");
        }
        Session session = sessions.get(sessionId);
        if (session == null) {
            return false;
        }
        synchronized (session) {
            if (isExpired(session, clock.instant())) {
                return false;
            }
            session.attributes().put(key, value);
            return true;
        }
    }

    /**
     * Returns the attributes stored for an active session.
     */
    public Map<String, String> getAttributes(String sessionId) {
        Optional<Session> active = getActiveSession(sessionId);
        if (active.isEmpty()) {
            return Map.of();
        }
        return Map.copyOf(active.get().attributes());
    }

    /**
     * Invalidates and removes a session by ID.
     *
     * @return {@code true} if a session was removed, {@code false} if it did not
     *         exist
     */
    public boolean invalidate(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return false;
        }
        return sessions.remove(sessionId) != null;
    }

    /**
     * Removes all expired sessions from the registry.
     *
     * @return the count of expired sessions removed
     */
    public int purgeExpired() {
        Instant now = clock.instant();
        int removed = 0;
        for (Session session : sessions.values()) {
            if (isExpired(session, now)) {
                if (sessions.remove(session.id()) != null) {
                    removed++;
                }
            }
        }
        return removed;
    }

    /**
     * Returns the number of currently active (non-expired) sessions.
     */
    public int activeCount() {
        Instant now = clock.instant();
        int count = 0;
        for (Session session : sessions.values()) {
            if (!isExpired(session, now)) {
                count++;
            }
        }
        return count;
    }

    private boolean isExpired(Session session, Instant now) {
        return now.compareTo(session.expiresAt) >= 0;
    }

    private Session snapshot(Session session) {
        synchronized (session) {
            return new Session(
                    session.id(),
                    session.userId(),
                    session.createdAt(),
                    session.expiresAt(),
                    Map.copyOf(session.attributes()));
        }
    }

    public record Session(
            String id,
            String userId,
            Instant createdAt,
            Instant expiresAt,
            Map<String, String> attributes) {
    }
}
