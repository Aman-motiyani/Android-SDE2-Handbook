# Shared code

Only code reused across assignments lives here. Assignment repositories and adapters live in their own named folders.

- `domain/`: Product, ProductSource, list state and safe error helpers, used by API, search, pagination and offline demos.
- `transfers/`: concurrency/progress engine used by the separate download and upload repositories.
- `shopping/`: cart calculations/state engine used by the separate cart and navigation repositories.
- Compose helper files: common screen, product-row and transfer rendering used by multiple screens.

Each feature owns its own repository instance, data adapters, ViewModel and guide. Shared engines do not share mutable state between assignments.
