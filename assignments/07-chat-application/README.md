# 07. Chat Application

## Follow this assignment

1. Start at [ChatScreen.kt](android/ChatScreen.kt), the Compose entry point.
2. Follow callbacks and state in [ChatViewModel.kt](android/ChatViewModel.kt).
3. Read [A07Chat.kt](core/A07Chat.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** ChatScreen send/retry/receive → ChatViewModel → ChatRepository → DemoMessages + fake transport → message flow → screen.

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 8.

**Implementation status:** Compose chat with fake transport and memory store; Room, WebSocket, paging and durable queue pending.

**Reference Kotlin:** [A07Chat.kt](core/A07Chat.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Display, send, receive, retry messages, delivery states, old-message pagination, Room persistence, latest at bottom, reconnection.

## Architecture and data flow

Compose -> ChatViewModel -> ChatRepository -> MessageStore (Room contract) + WebSocket transport. clientId generated locally, serverId returned on ack. Room is intended UI source.

## Implementation explanation

send() inserts optimistic SENDING before transport. Mutex protects sending IDs and local status updates, not network IO. A duplicate in-flight request is skipped. Success sets SENT with serverId, failure sets FAILED; incoming echo marks SENT so later local failure cannot downgrade it. messages sorted by timestamp then clientId.

## Edge cases and testing plan

Send before server ack, receive echo then error, same ID twice, out-of-order messages, disconnect during send, duplicate incoming. Persist pending message before send and recover SENDING on restart. Test fake store with controllable ack.

## SDE-2 extensions and remaining work

Durable outbox, server sequence ordering and cursor pagination, reconnection with jitter and heartbeat, offline delivery via WorkManager when appropriate. Cancellation leaves SENDING for recovery; add reconciliation. Incoming duplicate server events require server/client ID uniqueness and upsert policy. Missing: actual DAO, socket, UI, older history and reconnection loop.

## Interview questions and answers

### 1. What is optimistic UI?

Insert a local pending message immediately rather than waiting for server; update delivery state after acknowledgement.

### 2. Why distinguish client ID and server ID?

Client ID enables retries and echo reconciliation before a server ID exists; server ID identifies the authoritative stored message.

### 3. What if server ack is lost?

Retry with same client ID; server must deduplicate and return existing acknowledgement.

### 4. Can you order messages by device time alone?

Not reliably across devices due to clock skew. Use server sequence/time plus deterministic tie-breaker.

### 5. How to paginate older messages?

Request before oldest server cursor; insert/upsert in DB and preserve scroll anchor rather than jumping to bottom.

### 6. How to reconnect safely?

Use bounded exponential backoff with jitter, connection generation, heartbeat and resume cursor for missed events.

### 7. How should WebSocket lifecycle be owned?

An explicit session/application scope if background continuity needed, or screen scope if not; close listener and socket on cancellation.

### 8. What is a durable outbox?

Pending sends stored locally before network transmission and drained later; acknowledgement transitions them atomically.

### 9. How to avoid duplicate messages?

Unique client/server IDs, idempotent send contract, upsert incoming echoes and reconcile message identity.

### 10. Why separate transport state from message state?

Connection disconnected does not imply every message failed; each message has independent delivery status and retry semantics.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
