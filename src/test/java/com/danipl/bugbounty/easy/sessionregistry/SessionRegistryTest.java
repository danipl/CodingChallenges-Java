package com.danipl.bugbounty.easy.sessionregistry;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("SessionRegistry")
class SessionRegistryTest {

    private MutableClock clock;
    private SessionRegistry registry;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-01-15T10:00:00Z"));
        registry = new SessionRegistry(clock);
    }

    @Nested
    @DisplayName("Existing Behavior (Regression)")
    class ExistingBehavior {

        @Test
        @DisplayName("creates and retrieves an active session")
        void createsAndRetrievesActiveSession() {
            SessionRegistry.Session session = registry.createSession("user-42", Duration.ofMinutes(15));

            Optional<SessionRegistry.Session> found = registry.getActiveSession(session.id());
            assertTrue(found.isPresent());
            assertEquals("user-42", found.get().userId());
            assertEquals(Instant.parse("2026-01-15T10:15:00Z"), found.get().expiresAt());
        }

        @Test
        @DisplayName("sets and reads attributes on an active session")
        void setsAndReadsAttributes() {
            SessionRegistry.Session session = registry.createSession("user-42", Duration.ofMinutes(15));

            assertTrue(registry.setAttribute(session.id(), "region", "eu-west"));
            assertEquals("eu-west", registry.getAttributes(session.id()).get("region"));
        }

        @Test
        @DisplayName("invalidates an existing session")
        void invalidatesExistingSession() {
            SessionRegistry.Session session = registry.createSession("user-42", Duration.ofMinutes(15));

            assertTrue(registry.invalidate(session.id()));
            assertTrue(registry.getActiveSession(session.id()).isEmpty());
            assertFalse(registry.invalidate(session.id()));
        }

        @Test
        @DisplayName("counts active sessions before expiration")
        void countsActiveSessions() {
            registry.createSession("user-1", Duration.ofMinutes(10));
            registry.createSession("user-2", Duration.ofMinutes(20));

            assertEquals(2, registry.activeCount());
        }

        @Test
        @DisplayName("keeps all sessions when purge runs with nothing expired")
        void purgeWithNoExpiredSessionsKeepsAll() {
            registry.createSession("user-1", Duration.ofMinutes(10));
            registry.createSession("user-2", Duration.ofMinutes(20));

            assertEquals(0, registry.purgeExpired());
            assertEquals(2, registry.activeCount());
        }

        @Test
        @DisplayName("rejects blank attribute keys and values")
        void rejectsBlankAttributes() {
            SessionRegistry.Session session = registry.createSession("user-42", Duration.ofMinutes(15));

            assertThrows(IllegalArgumentException.class, () -> registry.setAttribute(session.id(), " ", "val"));
            assertThrows(IllegalArgumentException.class, () -> registry.setAttribute(session.id(), "role", ""));
        }
    }

    @Nested
    @DisplayName("Domain Invariants")
    class DomainInvariants {

        @Test
        @DisplayName("treats a session as expired at its exact expiry instant")
        void sessionAtExactExpiryInstantIsInactive() {
            SessionRegistry.Session session = registry.createSession("user-99", Duration.ofMinutes(10));

            clock.advanceBy(Duration.ofMinutes(10));

            assertTrue(registry.getActiveSession(session.id()).isEmpty());
            assertEquals(0, registry.activeCount());
            assertFalse(registry.setAttribute(session.id(), "role", "admin"));
        }

        @Test
        @DisplayName("prevents callers from mutating session attributes via getAttributes")
        void modifyingReturnedAttributesDoesNotAlterSession() {
            SessionRegistry.Session session = registry.createSession("user-77", Duration.ofMinutes(10));
            registry.setAttribute(session.id(), "role", "viewer");

            Map<String, String> attributes = registry.getAttributes(session.id());
            try {
                attributes.put("role", "admin");
                attributes.put("extra", "injected");
            } catch (UnsupportedOperationException expected) {
                // Unmodifiable view or copy is valid
            }

            Map<String, String> afterAttempt = registry.getAttributes(session.id());
            assertEquals("viewer", afterAttempt.get("role"));
            assertFalse(afterAttempt.containsKey("extra"));
        }

        @Test
        @DisplayName("removes every expired session and keeps active ones during purge")
        void purgeExpiredRemovesAllExpiredSessionsSafely() {
            SessionRegistry.Session first = registry.createSession("user-1", Duration.ofMinutes(5));
            SessionRegistry.Session second = registry.createSession("user-2", Duration.ofMinutes(10));
            SessionRegistry.Session third = registry.createSession("user-3", Duration.ofMinutes(30));

            clock.advanceBy(Duration.ofMinutes(15));

            assertEquals(2, registry.purgeExpired());
            assertTrue(registry.getActiveSession(first.id()).isEmpty());
            assertTrue(registry.getActiveSession(second.id()).isEmpty());
            assertTrue(registry.getActiveSession(third.id()).isPresent());
            assertEquals(1, registry.activeCount());
        }
    }

    private static final class MutableClock extends Clock {
        private Instant current;

        MutableClock(Instant initial) {
            this.current = initial;
        }

        void advanceBy(Duration duration) {
            current = current.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}
