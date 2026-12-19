# Coverage and status

Reference code is not equivalent to full acceptance criteria. See the chapter-specific remaining work.

| Assignment | Reference scope | Q&A |
|---|---|---:|
| [API Integration and UI State Management](../app/src/main/java/handbook/android/assignments/apiintegration/README.md) | Product API adapter, ProductsViewModel, explicit loading/data/error states, retry and refresh | 10 |
| [Search with Debounce](../app/src/main/java/handbook/android/assignments/debouncedsearch/README.md) | Saved query and cancellable debounced search with lifecycle-aware collection | 10 |
| [Pagination and Infinite Scrolling](../app/src/main/java/handbook/android/assignments/infinitepagination/README.md) | Paging 3 feed with injected demo source, load states, retry, refresh, bounded page retention and snapshot tests; real HTTP adapter pending | 10 |
| [Offline-First Application](../app/src/main/java/handbook/android/assignments/offlinecatalog/README.md) | Room-backed product cache and remote refresh with cached data retained on failure | 10 |
| [Custom Image Loader](../app/src/main/java/handbook/android/assignments/imageloader/README.md) | Compose URL loading with HTTP, byte LRU, disk adapter and sampled Bitmap decoding; disk budget and Bitmap LRU pending | 10 |
| [Concurrent Ticket Booking](../app/src/main/java/handbook/android/assignments/ticketbooking/README.md) | Concurrent booking ViewModel and atomic, idempotent BookingService; JVM stress scenario covered | 10 |
| [Chat Application](../app/src/main/java/handbook/android/assignments/chat/README.md) | Compose chat with fake transport and memory store; Room, WebSocket, paging and durable queue pending | 10 |
| [Download Manager](../app/src/main/java/handbook/android/assignments/downloadmanager/README.md) | Compose simulated transfer scheduler; HTTP file adapter, durable workers and byte-range resume pending | 10 |
| [Shopping Cart and Wishlist](../app/src/main/java/handbook/android/assignments/shoppingcart/README.md) | Compose cart/wishlist/coupon; in-memory persistence; Room and server sync pending | 10 |
| [Notes Application](../app/src/main/java/handbook/android/assignments/notes/README.md) | Compose notes CRUD/search/sort/undo; in-memory store, Room and process restoration pending | 10 |
| [Event Logger and Analytics SDK](../app/src/main/java/handbook/android/assignments/analyticssdk/README.md) | Compose SDK demo with fake acknowledgements and memory queue; Room and WorkManager pending | 10 |
| [Multi-Screen Application and Navigation](../app/src/main/java/handbook/android/assignments/shoppingnavigation/README.md) | Compose nested shopping graph, ID arguments and shared cart; deep links and durable restoration pending | 10 |
| [Timer and Stopwatch](../app/src/main/java/handbook/android/assignments/stopwatch/README.md) | Monotonic stopwatch with pause, reset, laps and periodic display updates | 10 |
| [Music Player](../app/src/main/java/handbook/android/assignments/musicplayer/README.md) | Compose document picker and MediaController plus MediaSessionService; device verification and durable URI grants pending | 10 |
| [Location Tracking](../app/src/main/java/handbook/android/assignments/locationtracking/README.md) | Compose simulated coordinates/history; real permission, fused provider and service pending | 10 |
| [File Upload Manager](../app/src/main/java/handbook/android/assignments/uploadmanager/README.md) | Compose document picker and simulated scheduler; actual multipart streaming, URI grants and persistence pending | 10 |
| [Custom Canvas and Drawing Component](../app/src/main/java/handbook/android/assignments/drawingcanvas/README.md) | Canvas gestures, stroke history, undo/redo and clear | 10 |
| [Multi-Source API Aggregator](../app/src/main/java/handbook/android/assignments/apiaggregator/README.md) | Independent mock sources, partial results, per-section failures and refresh | 10 |
| [Notification System](../app/src/main/java/handbook/android/assignments/notifications/README.md) | Compose in-app reminder scheduler; OS alarms/notifications, persistence and reboot recovery pending | 10 |
| [Real-Time Dashboard](../app/src/main/java/handbook/android/assignments/realtimedashboard/README.md) | Compose dashboard with mock Flow streams and pause/resume; WebSocket reconnection and load testing pending | 10 |
