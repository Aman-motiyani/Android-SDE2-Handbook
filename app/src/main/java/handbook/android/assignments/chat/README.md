# Chat Application

## What this assignment is

A message conversation with outgoing messages, delivery state, incoming messages, and retry after failure.

## What we solved

Messages have stable client IDs so retry and acknowledgement do not create duplicate logical messages. ChatRepository updates delivery state and reconciles incoming server acknowledgements. The current transport and message store are simulated/in memory.

## Start here and follow the flow

Start at [ChatScreen.kt](ui/ChatScreen.kt). Follow its callbacks into [ChatViewModel.kt](viewmodel/ChatViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** ChatScreen send/retry/receive → ChatViewModel → ChatRepository → DemoMessages + fake transport → message flow → screen.

| File | Responsibility |
| --- | --- |
| [ChatRepository.kt](data/ChatRepository.kt) | Feature repository, transport or persistence adapter |
| [DemoMessages.kt](data/DemoMessages.kt) | Feature repository, transport or persistence adapter |
| [ChatModels.kt](domain/ChatModels.kt) | Feature models, contracts and business rules |
| [ChatScreen.kt](ui/ChatScreen.kt) | Compose screen and UI callbacks |
| [ChatViewModel.kt](viewmodel/ChatViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Send a normal message, then send a message beginning with ! to trigger the simulated failure. Inspect its delivery state, retry it, and simulate an incoming message.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 8.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ChatRepository.kt](data/ChatRepository.kt)

**Compose demo:** [ChatScreen.kt](ui/ChatScreen.kt). See the coverage report for remaining integrations.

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
