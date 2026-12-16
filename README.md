# The Block

An Android app for the buyer side of a vehicle auction, built for the OPENLANE coding challenge. You can browse 200 vehicles, look at each one in detail, bid against a simulated rival, and track the cars you care about.

## Setup

**Requirements**

- Android Studio, latest stable release (the project uses AGP 9.4 and Gradle 9.6)
- JDK 17 or newer (Android Studio's bundled JDK works)
- An emulator or device on Android 7.0 (API 24) or newer

**Run**

1. Clone the repo and open the root folder in Android Studio.
2. Let Gradle sync. If it doesn't start on its own, click **Sync Project with Gradle Files** in the toolbar:

   <img src="docs/images/gradle-sync.png" alt="Sync Project with Gradle Files button" width="300" />

3. Pick a device and press **Run**, or from the command line:

   ```bash
   ./gradlew :app:installDebug
   ```

4. Sign in with any non-blank username and password.

No API keys or backend are needed. The vehicle data in `data/vehicles.json` is packaged into the app and served through a Ktor mock engine.

**Checks**

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew koverVerify         # coverage, 70% minimum
./gradlew detektMain          # static analysis
```

Auctions are seeded once, on first launch, relative to the current time. To get a fresh set of live and upcoming lots, clear the app's data.

## Features (MVP)

| Feature | What it does | Screenshot |
|---|---|---|
| Sign in | Branded login. Any non-blank username and password works, and the session persists until you sign out. | <img src="docs/images/login.png" alt="Sign in" width="100" /> |
| Find | Search, filter chips with sheets (price, year, mileage, make and model, body type and more), sort, a header that collapses on scroll, and a track toggle on each card. | <img src="docs/images/find.png" alt="Find" width="100" /> |
| Vehicle detail | Photos, specs, condition report, auction stats, a standing banner (Winning, Outbid, Won, Lost, Not sold), Place bid, Buy now and Track. | <img src="docs/images/detail.png" alt="Vehicle detail" width="100" /> |
| Bidding | Tiered increments, a hidden reserve, a simulated rival bidder, late-bid extensions, a seconds countdown under 5 minutes and urgency colors. | |
| Bid | Your bids in Active and Ended tabs, with status chips and sort. | <img src="docs/images/bid.png" alt="Bid" width="100" /> |
| Track | Tracked cars in Available and Sold tabs, with search and sort. | <img src="docs/images/track.png" alt="Track" width="100" /> |
| You | Stats, recent purchases, a System/Light/Dark theme setting and Sign out. | <img src="docs/images/you.png" alt="You" width="100" /> |
| App shell | Splash screen, app icon, transitions, dark mode, and adaptive navigation (bottom bar on phones, rail on large screens). | |

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.4 |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Architecture | MVVM with a DDD-style domain layer |
| DI | Hilt |
| Data | Ktor client (with `MockEngine`), kotlinx.serialization, Room, DataStore |
| Images | Coil 3 (with SVG support) |
| Async | Coroutines and Flow |
| Testing | JUnit 4, kotlinx-coroutines-test, Turbine, Robolectric |
| Quality | Detekt with ktlint and Compose rules, Kover |

## Project structure

```
app/src/main/java/com/openlane/theblock/
├── core/           Shared kernel: auction domain, IDs, Money, Clock, event bus, shared UI
├── app/
│   ├── login/      Mock sign-in and session
│   ├── find/       Inventory, search and filters
│   ├── detail/     Vehicle detail screen and bid sheet
│   ├── bids/       The buyer's bids (Bid tab)
│   ├── track/      Watchlist (Track tab)
│   ├── profile/    You tab and settings
│   ├── data/       Room database and routes
│   └── presentation/  App shell, navigation and auth state
└── ui/theme/       Colors, typography and theme
```

Each feature splits into `domain/`, `data/`, `di/` and `presentation/`, and only has the layers it needs.

## Architecture

- **MVVM.** Each ViewModel exposes several small `StateFlow`s and public `onXxx` functions. One-off events such as snackbars are nullable state that the screen clears.
- **Domain first.** Business rules live in pure Kotlin (`Auction`, `VehicleQuery`, `Watchlist`) and are unit tested without Android.
- **Bounded contexts.** Identity, Inventory, Auction and Watchlist share IDs only, never each other's models. Auction lives in `core/` because several features use it.
- **Offline first.** The vehicle feed is fetched through Ktor, cached in Room, and the UI reads from Room. Bids, auctions and the watchlist all persist locally.
- **Simulated live auctions.** An app-scoped handler advances auctions every 30 seconds and reacts to domain events, so a rival bidder can outbid you a few seconds after you bid.

More detail:

- [Architecture](docs/architecture.md): layers, data flow and the auction simulation
- [Domain model](docs/domain-model.md): contexts, aggregates and business rules
- [Decision log](docs/decisions.md): every product and technical choice, with alternatives
- [Test plan](docs/test-plan.md): test cases by area and layer
- [Code review](docs/code-review.md): latest review findings

## Future features

- **UI tests.** Compose UI tests for the main flows, such as placing a bid and the Sold state. The current tests cover the domain, data and ViewModel layers.
- **Notifications.** An in-app sheet from the header bell for outbid, starting, ending soon, won and lost events, plus Android system notifications. The bell is already in place, and the spec is kept in the domain model and test plan.
- **Biometric sign-in** through `BiometricPrompt`.
- **Skeleton loaders** while lists and detail load.
- **Outbid alerts** as an in-app message with a link back to the bid.
- **Vehicle comparison** side by side.
- **Shipping info** screen for won and purchased cars.
- **Backend** to coordinate auctions, store data in a database and expose API endpoints, replacing the on-device simulation.
