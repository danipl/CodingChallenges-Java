# CodingChallenges-Java

> **Master Java for Senior Engineering Interviews** — from whiteboard algorithms and production-grade concurrency to agentic code reviews and bug bounties.

A curated collection of **coding challenges**, **interview preparation guides**, and **AI-powered coaching agents** designed to prepare you for senior/staff engineering interviews at top-tier tech companies (Amazon, Revolut, RevenueCat, GitHub, Netflix, Datadog, and more).

---

## Interview Tracks

### Track 1: Development — DSA & Algorithms

**Guide**: [`src/main/java/com/danipl/algo/PREPARATION.md`](src/main/java/com/danipl/algo/PREPARATION.md)

Classic data structures and algorithms — the kind tested in whiteboard screens and LeetCode-style rounds:

- **Java Collections Decision Tree** — when to use `List`, `Set`, `Map`, `Queue` and why
- **Time Complexity Reference** — Big-O for every Java collection operation
- **Interview Patterns** — two pointers, sliding window, BFS/DFS, dynamic programming, Union-Find, topological sort
- **Essential Java** — Generics, Streams, Records, Optional, `var`, `Math` precision

**AI Coach**: `/whiteboard-algo-coach` — generates exercises with cheat-sheets, skeleton code, and JUnit 5 tests across the "Big 8": Arrays/Strings, Linked Lists, Trees, Graphs, Heaps, Hashing, Recursion, Sorting. Tracks your progress with a dual-gate progression system.

### Track 2: Platform Engineering — Concurrency & Systems

**Guide**: [`src/main/java/com/danipl/platform/PREPARATION.md`](src/main/java/com/danipl/platform/PREPARATION.md)

Concurrency, resilience patterns, and distributed systems — the kind tested in platform/infrastructure engineering interviews:

- **Java Concurrency Fundamentals** — `ExecutorService`, `CompletableFuture`, `ReentrantLock`, `Atomic` types, `volatile`, virtual threads (Java 21)
- **Resilience Patterns** — Circuit Breaker, Rate Limiter, Retry with exponential backoff & jitter
- **Metrics & Observability** — sliding windows, P95 percentiles, streaming aggregation
- **System Design Concepts** — distributed locking, backpressure, idempotency, graceful shutdown
- **Data Structures for Platform** — `DelayQueue`, `BlockingQueue`, `ConcurrentHashMap`, `CopyOnWriteArrayList`

**AI Coach**: `/platform-challenge-coach` — generates production-quality challenges with interface + implementation skeleton + JUnit 5 test suites + live-coding GUIDELINES.md.

### Track 3: Agentic Code Review & Bug Bounty

Train for the newest hiring format of the agentic AI era: reviewing clean-looking production code (including subtle AI-generated defects), triaging bugs by severity, identifying root causes, and shipping minimal, safe fixes.

- **Three Difficulty Levels** — `easy` (15–20 min, 2–3 bugs), `medium` (25–35 min, 3–4 bugs), `hard` (40–50 min, 4–6 bugs + decoys)
- **Spoiler-Free Briefings** — PR review and production incident tickets (`GUIDELINES.md`) with zero hints or line numbers
- **Realistic Failure Modes** — concurrency races, precision/overflow errors, time/`Clock` bugs, fail-open security flaws, partial rollbacks, and interacting multi-class defects
- **Verification Suites** — JUnit 5 tests separating passing regression checks from failing invariant checks

**AI Coach**: `/bug-bounty-coach` — generates buggy Java classes, spoiler-free `GUIDELINES.md` briefings, and JUnit 5 test suites, then debriefs your bug recall, precision, severity triage, and fix quality.

### Track 4: Practical Engineering Skills

Short, focused 15–20 minute exercises for everyday engineering habits beyond algorithms and large concurrency patterns:

- **Three Challenge Modes** — Standard (implement skeleton), Unit Testing (write tests for a working class), and Debugging (fix a small bug in a finished class)
- **Categories in Repo** — `cli`, `exceptions`, `http`, `idioms`, `patterns`, `refactoring`, `testing` (skill also supports `cleancode`, `solid`, and `api`)
- **Modern Java Focus** — Records, Streams, Optional, clean exception hierarchies, and readable abstractions

**AI Coach**: `/practise-coach` — generates focused 4-file exercises (interface + impl + `GUIDELINES.md` + JUnit 5 tests) and provides optional Staff-level feedback.

---

## Challenge Structure

### Platform Engineering Challenges

```
src/main/java/com/danipl/platform/
├── resilience/
│   └── <challenge>/    CircuitBreaker, RateLimiter, Retry, ...
├── concurrency/
│   └── <challenge>/    ResourcePool, TaskScheduler, ...
├── datastructures/
│   └── <challenge>/    LoadBalancer, DependencyResolver, LruCache, ConfigMerger, ...
└── observability/
    └── <challenge>/    MetricsAggregator, ...
```

### Algorithm Challenges

```
src/main/java/com/danipl/algo/
├── arrays/
│   └── <difficulty>/   <ChallengeName>.java    (easy, medium, hard, very_hard)
├── strings/
│   └── <difficulty>/   <ChallengeName>.java
├── lists/
│   └── <difficulty>/   <ChallengeName>.java
├── trees/
│   └── <difficulty>/   <ChallengeName>.java
├── graphs/
│   └── <difficulty>/   <ChallengeName>.java
├── heaps/
│   └── <difficulty>/   <ChallengeName>.java
├── hashing/
│   └── <difficulty>/   <ChallengeName>.java
├── recursion/
│   └── <difficulty>/   <ChallengeName>.java
└── sorting/
    └── <difficulty>/   <ChallengeName>.java
```

### Bug Bounty Challenges

```
src/main/java/com/danipl/bugbounty/
├── easy/
│   └── <challenge>/    <ChallengeName>.java, GUIDELINES.md          (2–3 bugs, 15–20 min)
├── medium/
│   └── <challenge>/    <ChallengeName>.java, GUIDELINES.md          (3–4 bugs, 25–35 min)
└── hard/
    └── <challenge>/    <ChallengeName>.java, [supporting], GUIDELINES.md  (4–6 bugs + decoy, 40–50 min)
```

### Practical Engineering Challenges

```
src/main/java/com/danipl/practise/
├── cli/                BuildCache, BuildStatusReporter, GitWrapper
├── exceptions/         BankAccount
├── http/               CiInsights
├── idioms/             TextStats
├── patterns/           NotificationDispatcher
├── refactoring/        DeployTool, PromoEngine
└── testing/            SeatReservation
```

### What Each Challenge Provides

**Platform challenges** (`src/main/java/com/danipl/platform/<topic>/<challenge>/`):
- **Interface** — the contract with full Javadoc, nested types (Config, State, Exceptions), and a `static of()` factory
- **Implementation skeleton** — `*Impl.java` with proper locking structure; you fill in the logic
- **GUIDELINES.md** — live-coding interview prep: state diagrams, edge cases, chain of thinking, communication tips, common mistakes
- **JUnit 5 test suite** — `@Nested` groups covering basic behavior, edge cases, and thread safety

**Algorithm challenges** (`src/main/java/com/danipl/algo/<topic>/<difficulty>/`):
- **Challenge class** — problem description, Java cheat-sheet in Javadoc, and skeleton method
- **JUnit 5 test suite** — parameterized tests with edge cases

**Bug bounty challenges** (`src/main/java/com/danipl/bugbounty/<difficulty>/<challenge>/`):
- **Buggy Java class** — realistic, clean-looking Java 21 code with subtle planted defects (zero spoiler comments)
- **GUIDELINES.md** — spoiler-free PR review or incident briefing with expected invariants and time box
- **JUnit 5 test suite** — `@Nested` regression tests (initially passing) and invariant tests (initially failing until fixed)

**Practical challenges** (`src/main/java/com/danipl/practise/<category>/<challenge>/`):
- **Interface** — small contract with Javadoc, factory `static of()`, and nested types
- **Implementation class** — skeleton (standard), full implementation (unit testing), or buggy class (debugging)
- **GUIDELINES.md** — 10-section live-coding guide focused on one concept
- **JUnit 5 test suite** — concise `@Nested` tests (or minimal placeholder skeleton in unit testing mode)

Use `/platform-challenge-coach`, `/whiteboard-algo-coach`, `/bug-bounty-coach`, or `/practise-coach` to generate new challenges — they follow these conventions automatically.

---

## Reference Guides

Located at `src/main/java/com/danipl/`, these are deep-dive guides shared across the tracks:

| Guide | Covers |
|---|---|
| [`LIST_GUIDE.md`](src/main/java/com/danipl/LIST_GUIDE.md) | ArrayList, LinkedList, CopyOnWriteArrayList |
| [`SET_GUIDE.md`](src/main/java/com/danipl/SET_GUIDE.md) | HashSet, LinkedHashSet, TreeSet, EnumSet |
| [`MAP_GUIDE.md`](src/main/java/com/danipl/MAP_GUIDE.md) | HashMap, LinkedHashMap, TreeMap, ConcurrentHashMap |
| [`QUEUE_GUIDE.md`](src/main/java/com/danipl/QUEUE_GUIDE.md) | ArrayDeque, PriorityQueue, all BlockingQueue types, DelayQueue |
| [`HEAP_GUIDE.md`](src/main/java/com/danipl/HEAP_GUIDE.md) | PriorityBlockingQueue, Top-K patterns |
| [`GRAPH_GUIDE.md`](src/main/java/com/danipl/GRAPH_GUIDE.md) | BFS/DFS, Union-Find, topological sort |
| [`TREE_GUIDE.md`](src/main/java/com/danipl/TREE_GUIDE.md) | Trie, BST, tree traversal patterns |
| [`INTERVAL_GUIDE.md`](src/main/java/com/danipl/INTERVAL_GUIDE.md) | Merge intervals, sliding window boundaries |
| [`MONOTONIC_GUIDE.md`](src/main/java/com/danipl/MONOTONIC_GUIDE.md) | Monotonic stack/queue, sliding window max/min |
| [`SORT_SEARCH_GUIDE.md`](src/main/java/com/danipl/SORT_SEARCH_GUIDE.md) | Sorting algorithms, binary search patterns |
| [`TWO_POINTERS_GUIDE.md`](src/main/java/com/danipl/TWO_POINTERS_GUIDE.md) | Two pointers, fast/slow pointers |
| [`STRING_GUIDE.md`](src/main/java/com/danipl/STRING_GUIDE.md) | String manipulation, pattern matching |
| [`DP_PATTERNS_GUIDE.md`](src/main/java/com/danipl/DP_PATTERNS_GUIDE.md) | Dynamic programming patterns (memoization, tabulation) |
| [`BACKTRACKING_GUIDE.md`](src/main/java/com/danipl/BACKTRACKING_GUIDE.md) | Backtracking patterns (subsets, permutations, combinations) |
| [`BIT_MANIPULATION_GUIDE.md`](src/main/java/com/danipl/BIT_MANIPULATION_GUIDE.md) | Bit manipulation tricks and patterns |
| [`CP_IO_GUIDE.md`](src/main/java/com/danipl/CP_IO_GUIDE.md) | Competitive programming I/O patterns |

---

## AI-Powered Coaching Agents

This repository includes **five specialized agents** that turn it into an interactive interview preparation system:

| Agent | Trigger | What It Does |
|---|---|---|
| **`/whiteboard-algo-coach`** | "give me a problem", "interview practice" | Generates DSA exercises with cheat-sheets, skeleton code, and JUnit 5 tests. Tracks your progress across the "Big 8" topics with a dual-gate progression system. |
| **`/platform-challenge-coach`** | "platform challenge", "concurrency exercise" | Generates production-quality platform engineering challenges with interface + skeleton + tests + GUIDELINES.md. Covers resilience, concurrency, data structures, and observability. |
| **`/bug-bounty-coach`** | "bug bounty", "agentic code review", "find the bugs" | Generates spoiler-free buggy Java classes, PR/incident `GUIDELINES.md`, and JUnit 5 tests across three difficulties (`easy`, `medium`, `hard`). Evaluates bug recall, precision, severity triage, and fix quality. |
| **`/practise-coach`** | "practise challenge", "clean code exercise", "refactoring practice" | Generates short 15–20 min 4-file exercises for everyday engineering skills (standard, unit testing, and debugging modes) with optional Staff-level review. |
| **`/interview-evaluate`** | After you submit a solution | Evaluates your code as a Staff-level interviewer would: correctness, code quality, complexity, engineering practices, and communication. Produces a severity-graded report with pass/fail decision. |

**How to use**: Just ask in natural language. Examples:
- *"Give me a medium arrays problem"* → algo coach generates exercise
- *"Platform challenge: circuit breaker"* → platform coach generates challenge
- *"Give me a medium bug bounty challenge"* → bug bounty coach generates review/debug exercise
- *"Practise challenge: refactoring"* → practise coach generates micro-exercise
- *"Evaluate my solution"* → evaluator grades your code

---

## How to Use This Repository

### For Interview Preparation

1. **Read the preparation guide** for your target role (`algo/PREPARATION.md` or `platform/PREPARATION.md`)
2. **Study the reference guides** for patterns you want to master
3. **Ask an AI coach** for a challenge at your level
4. **Implement the solution** in the `*Impl.java` file
5. **Run the tests** to verify correctness
6. **Ask the evaluator** to grade your solution

### Running Tests

```bash
# Run all tests
./gradlew test

# Run a specific challenge's tests
./gradlew test --tests "com.danipl.platform.resilience.circuitbreaker.CircuitBreakerTest"

# Run all platform tests
./gradlew test --tests "com.danipl.platform.*"

# Run all bug bounty tests (or filter by difficulty: easy, medium, hard)
./gradlew test --tests "com.danipl.bugbounty.*"
./gradlew test --tests "com.danipl.bugbounty.medium.*"

# Run all practical engineering tests
./gradlew test --tests "com.danipl.practise.*"

# Clean and rebuild
./gradlew clean build
```

---

## Third-Party Library Policy

### For Coding Challenges

**No third-party libraries.** Use only the JDK standard libraries:

- `java.util.*` — Collections, concurrent utilities, Optional
- `java.util.concurrent.*` — ExecutorService, locks, atomic types, queues
- `java.util.concurrent.atomic.*` — AtomicInteger, AtomicLong, AtomicReference
- `java.math.*` — BigInteger, BigDecimal for precision
- `java.time.*` — Instant, Duration, Clock for testable time handling
- `java.io.*` / `java.nio.*` — I/O operations

### For Production / Real-World Use

Use established, battle-tested libraries but understand their internals:

- **Resilience**: Resilience4j (circuit breaker, rate limiter, retry)
- **Caching**: Caffeine (high-performance caching), Guava Cache
- **Metrics**: Micrometer, Prometheus
- **Concurrency**: Guava (ListeningExecutorService, RateLimiter)

The preparation guides explain both the native JDK approach and when to prefer third-party solutions.

---

## Key Java Concepts by Track

| Topic           | Development Track                     | Platform Track                               | Bug Bounty Track                             |
|-----------------|---------------------------------------|----------------------------------------------|----------------------------------------------|
| Data Structures | Collections, HashMap, PriorityQueue   | DelayQueue, BlockingQueue, ConcurrentHashMap | Mutability leaks, `equals`/`hashCode`, cache bugs |
| Concurrency     | Basic threading                       | Advanced: locks, atomics, CompletableFuture  | Check-then-act races, deadlocks, visibility  |
| Algorithms      | Recursion, DP, BFS/DFS, sorting       | Topological sort, graph algorithms           | Off-by-one bounds, overflow, rounding drift  |
| Patterns        | Two pointers, sliding window          | Circuit breaker, rate limiter, retry         | Retry storms, partial rollback, idempotency  |
| Time Handling   | Basic                                 | Clock abstraction for testability            | `Clock`/DST/window-boundary defects          |
| Thread Safety   | Not always required                   | Critical — every platform challenge          | Required on `medium` and `hard`              |
| Security        | Input bounds                          | Defensive validation                         | Fail-open errors, path/auth bypass, validation |
| Java Version    | Java 21 (Records, var, pattern matching) | Java 21 (Virtual threads, Structured concurrency) | Java 21 (Records, pattern matching, pure JDK) |

---

## Tech Stack

- **Java 21** — Records, `var`, pattern matching, virtual threads, structured concurrency
- **JUnit Jupiter 5.10.2** — `@Nested` groups, parameterized tests, display names
- **Gradle** — `./gradlew test`, `./gradlew clean build`
- **No external dependencies** in challenges — pure JDK
