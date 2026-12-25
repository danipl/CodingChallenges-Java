# Bug Bounty: Session Registry

**Difficulty**: `easy` | **Scenario**: `PR Review` | **Time Box**: `~15 min`

## 1. Context

`SessionRegistry` is an in-memory session store used by an internal API gateway service. It creates short-lived user sessions, stores validated metadata attributes (such as `role` or `region`), checks session validity on each request, and runs a periodic cleanup job to drop expired entries.

Because downstream authorization checks rely on session lifetime and metadata integrity, subtle defects here can allow stale sessions or unauthorized attribute changes.

## 2. Ticket / PR Summary

> **PR #418 — Add session expiry cleanup and metadata helpers to `SessionRegistry`**
>
> Adds `setAttribute`, `getAttributes`, `purgeExpired`, and `activeCount` to support gateway request filtering and scheduled cleanup. All existing happy-path unit tests pass in local dev. Looking for a quick code review before merge.

## 3. Expected Invariants & Contract

- **Expiry boundary**: A session is considered expired at or after its `expiresAt` instant (`now >= expiresAt`). An expired session must not be returned by `getActiveSession`, must not be counted by `activeCount`, and must not accept updates via `setAttribute`.
- **Attribute validation & isolation**: Attribute keys and values must be non-null and non-blank. External callers reading session attributes must not be able to modify the registry's internal state without going through `setAttribute`.
- **Cleanup reliability**: `purgeExpired()` must remove every expired session, preserve all active sessions, and return the exact number of sessions removed.
- **Null/blank safety**: Lookup and invalidation methods handle `null` or blank session IDs gracefully without throwing.

## 4. Your Mission

1. **Triage** — Review `SessionRegistry.java` and list every defect you find with:
   - Severity (`CRITICAL` / `HIGH` / `MEDIUM` / `LOW`)
   - Location (method / lines)
   - Root cause (why it violates an invariant)
   - Proposed fix (minimal change, no unnecessary rewrites)
2. **Patch** — Fix the defects in `SessionRegistry.java` (do **not** alter test expectations to make failing behavior pass).
3. **Verify** — Confirm all regression and invariant tests pass.

## 5. How to Run Tests

```bash
./gradlew test --tests "com.danipl.bugbounty.easy.sessionregistry.*"
```

## 6. What Interviewers Evaluate

- **Bug recall & precision** — Real bugs caught vs. missed or false positives
- **Severity prioritization** — Distinguishing production-breaking flaws from style nits
- **Root-cause thinking** — Fixing the underlying invariant, not patching symptoms
- **Blast radius** — Minimal, readable edits that keep all regression tests green
- **Communication** — Clear explanation of failure scenarios and trade-offs

## 7. Self-Review Checklist (No Spoilers)

- [ ] Checked boundary values (exact expiry, empty, null, blank, multiple entries)
- [ ] Checked state mutation and defensive copying of exposed collections
- [ ] Checked collection iteration and removal safety
- [ ] All tests pass without modifying test assertions

---

*Want an answer key and graded review? Share your findings and patch with `/bug-bounty-coach`.*
