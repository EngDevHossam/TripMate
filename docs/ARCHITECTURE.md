# Design decisions

- **Shared logic, native rendering**: no Compose Multiplatform UI or WebView. Kotlin is compiled as an Android library and a static iOS framework. Both frontends render the same domain objects; navigation remains native.
- **UDF**: explicit actions validate inputs, persist aggregate changes and reload immutable StateFlow snapshots. Errors are shown in a snackbar/alert. Store owns a supervisor scope and cancels it on close; the Swift observer cancels its collection on teardown.
- **Money**: signed integer minor-unit arithmetic instead of floating-point accounting. Supported currencies have two fractional digits. Date/time input uses ISO dates and 24-hour times.
- **Persistence**: SQLDelight schema, per-trip aggregate JSON, preferences table. Editing a trip with existing expenses cannot silently change its currency; shortening dates cannot orphan activities.
- **Weather**: Ktor with platform engines. No API key. A failed refresh retains previous cached observations. Results for a deleted trip or changed destination are discarded.
- **Tests**: common rules and store tests with fake repositories; MockEngine networking test; JVM SQLite test; native Android and iOS smoke UI tests.
- **Tradeoffs**: local-only data, no accounts, no cloud, synchronous small SQLite operations, no production telemetry, no pagination or external booking. User input is English; currency selection does not convert prior expenses.
