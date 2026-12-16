# The Block: Domain Model

Built with the `ddd-architect` agent (`.claude/agents/ddd-architect.md`) and kept in sync with the code in `core/` and `app/<feature>/`.

## 1. Ubiquitous language

| Term | Meaning |
|---|---|
| Vehicle | A used car listed for auction, identified by `id` and VIN. |
| Lot | The auction slot for one vehicle (e.g. `A-0001`). One vehicle, one lot. |
| Starting bid | The lowest first bid allowed. |
| Current bid | Highest accepted bid so far. Null when nobody has bid. |
| Reserve | Hidden minimum the seller will accept. A lot can close "reserve not met". |
| Buy now | Optional fixed price that ends the auction immediately. |
| Bid increment | Minimum step above the current bid. |
| Outbid | You were the high bidder and someone bid higher. |
| Condition grade | 1.0 to 5.0 score from inspection. |
| Title status | `clean`, `rebuilt`, or `salvage`. |
| Selling dealership | The dealer that listed the vehicle. |
| Buyer | The signed-in user (mock login). |
| Rival bidder | The single simulated buyer who bids against you. |
| Seed bidders | Anonymous bidders behind the `current_bid` already in the JSON. |
| Watchlist | Vehicles the buyer is tracking. |
| Milestone | A one-time auction moment: started, ending soon, closed. |

## 2. Bounded contexts

| Context | Owns | Package |
|---|---|---|
| **Identity** | Mock login, current buyer | `app/login` |
| **Inventory** | Vehicle specs, condition, photos, dealership, search and filters | `app/find` |
| **Auction** | Lot state, bids, reserve, buy now, timing, rival bidder. Used by the vehicle detail screen (bidding) and the Bids screen (overview). | `core/domain/auction` |
| **Watchlist** | Tracked vehicles | `app/track` |
| **Notifications** (future) | Stored messages linked to a vehicle or bid, shown from the TopBar bell. Removed from the MVP; the bell stays as a placeholder. | — |

**Context map** (contexts share IDs only, never each other's models):

```
Identity  ──BuyerId──▶   Auction, Watchlist, Notifications
Inventory ──VehicleId──▶ Auction, Watchlist, Notifications
Auction   ──domain events──▶ Watchlist (auto-watch), Notifications
```

Inventory is read-only reference data. Auction is the core domain.

## 3. Contexts in detail

### 3.1 Identity (`app/login/domain`)
- **Entity:** `Buyer` (id, displayName).
- **Value objects:** `BuyerId` (shared kernel), `Credentials` (non-blank username and password).
- **Repository:** `SessionRepository` (`currentBuyer` flow, `current()`, `setCurrent()`), stored in DataStore.
- **Use cases:** `SignIn`, `SignOut`.
- **Rules:**
  - Any non-blank username and password signs in. The trimmed username becomes the display name.
  - Every sign-in uses the same `MockAccount.buyerId` (`buyer-1`), so typing "rival" or "seed" can't collide with the simulated bidders.

### 3.2 Inventory (`app/find/domain`)
- **Aggregate root:** `Vehicle` (read-only).
- **Value objects:** `Vin` (17 chars, letters and digits, no I/O/Q), `ModelYear`, `Odometer` (km, ≥ 0), `ConditionGrade` (1.0..5.0), `Location`, `Dealership`, `PhotoUrl`, `DamageNote`. `lot` is a plain `String`.
- **Enums:** `BodyStyle`, `FuelType`, `Transmission`, `Drivetrain`, `TitleStatus`, each with `Other` for unknown values.
- **Read model:** `VehicleSummary` (vehicle, price, bidCount, status, startsAt, endsAt, title, hasBids, hasDamage, hasTitleWarning). Price is the current bid, else the starting bid.
- **Query:** `VehicleQuery` (text; sets of makes, models (`MakeModel`), body styles, fuel types, title statuses, drivetrains and transmissions; year range, km range, min grade, price range, sort).
- **Repository:** `VehicleRepository` (`observeAll`, `get`, `refresh`, `status`). `status` is a `CatalogStatus` (Loading, Ready, Failed) for the latest refresh; `ObserveCatalogStatus` reports Ready whenever cars are cached.
- **Use cases:** `SearchVehicles` combines vehicles and auctions into summaries. `ObserveFilterOptions` lists each filter's values with counts (`FilterOptions`). `ObserveVehicleDetail` pairs one vehicle with its auction (`VehicleDetail`) for the detail screen.
- **Rules:**
  - Text search splits on spaces and every word must appear in year, make, model, trim, VIN, lot, or dealership (case-insensitive).
  - Filter bounds are inclusive. An inverted range returns nothing.
  - Each set filter matches a vehicle with any of the selected values; an empty set means no filter.
  - Filter option counts apply every other active filter but not the group's own selection, are sorted alphabetically, and keep zero-count options. Slider ranges span all visible lots.
  - Picked models narrow only their own make. A selected make with no picked models matches all its models, and models whose make isn't selected are ignored.
  - Sold lots (`Sold`, `SoldBuyNow`) are hidden. Unsold ended lots (`ReserveNotMet`, `NoBids`) stay visible as "Ended", since they may be relisted.
  - "Ending soonest" lists live lots first, then upcoming, then ended. All sorts break ties by lot.
  - `salvage` and `rebuilt` titles show a warning; damage notes set "has damage".

### 3.3 Auction (`core/domain/auction`)
- **Aggregate root:** `Auction`, one per vehicle. Holds `lot`, `schedule`, `startingBid`, `reserve` (internal), `buyNow`, `bids`, `seedBidCount`, `boughtNow`, `milestones`. Immutable: every action returns an `AuctionOutcome`.
- **Entity:** `Bid` (BidId, bidder, amount, placedAt).
- **Value objects:** `Money` (whole CAD dollars, ≥ 0), `AuctionSchedule` (startsAt, endsAt = start + 1 day, lastExtendedAt), `BidIncrement`.
- **Status:** `statusAt(now)` gives `Upcoming`, `Live` (window `[startsAt, endsAt)`), or `Ended(Sold | SoldBuyNow | ReserveNotMet | NoBids)`.
- **Derived:** `currentBid`, `highBidder`, `bidCount` (seed count + new bids), `minimumNextBid`, `reserveMet`, `winnerAt(now)`.
- **Outcome:** `Accepted(auction, events)` or `Rejected(reason)`, where the reason is `NotFound`, `NotLive`, `AlreadyHighBidder`, `BuyNowUnavailable`, `BelowMinimum(minimum)`, or `AtOrAboveBuyNow(buyNow)`.
- **Events:** `BidPlaced`, `Outbid`, `ReserveMet`, `AuctionStarting`, `AuctionEndingSoon`, `AuctionWon`, `AuctionLost`.
- **Repository:** `AuctionRepository` (`observe`, `observeAll`, `observeBidOnBy`, `get`, `getAll`, `update(vehicleId, change)`). `update` is serialized with a mutex so the buyer and the rival can't overwrite each other.
- **Domain service:** `RivalBidder` / `RandomRivalBidder`.
- **Use cases:** `PlaceBid`, `BuyNow`, `AdvanceAuctions` (milestones), `RivalResponder` (reacts to `BidPlaced`).
- **Rules:**
  1. Bids are accepted only while `Live`.
  2. First bid ≥ starting bid. Later bids ≥ current bid + increment: $100 under $10,000, $250 under $30,000, $500 from $30,000.
  3. The high bidder can't bid again.
  4. A bid at or above the buy now price is rejected; use buy now instead.
  5. Buy now works only while `Live` and the current bid is below the buy now price. It records a bid at the buy now price and closes the auction.
  6. At `endsAt`, the high bidder wins if the reserve is met (or there is none); otherwise `ReserveNotMet`, or `NoBids` with no bids.
  7. An accepted bid with under 5 minutes left adds 1 minute to `endsAt` and sets `lastExtendedAt`. A bid with 5 minutes or more left never extends, and buy now never extends.
  7. The reserve amount is never exposed, only `reserveMet`.
  8. Bid history is append-only.
  9. Each milestone fires once: `Started`, `EndingSoon` (1 hour or less left), `Closed`. A lot that started and ended while the app was closed only reports its result.
  10. Outbid, won, and lost events go to real buyers only, never the rival or seed bidders.
- **Rival bidder:**
  - Reacts only when a real buyer takes the lead.
  - Picks a random ceiling the first time it engages: 5–40% above the current bid (or the starting bid). Kept in memory per auction.
  - After a random 3–10 second delay, bids the minimum next bid if that is ≤ ceiling, below buy now, and before the end.
  - Never uses buy now.
- **Bids screen read model:** `app/bids/domain/ObserveMyBids` combines `observeBidOnBy(buyer)` with the vehicles into `MyBidSummary` (vehicle, auction, the buyer's highest bid, their latest bid time). Standing (`BuyerStanding`) and the tab counts (`BidStats`) are presentation helpers.

### 3.4 Watchlist (`app/track/domain`)
- **Aggregate root:** `Watchlist` per buyer (`VehicleId` to the time it was added).
- **Repository:** `WatchlistRepository` (`observe`, `get`, `save`).
- **Use cases:** `ToggleWatch`, `ObserveWatchlist`, `IsWatched`, `WatchOnBid`, `ObserveTrackedVehicles` (Track's read model: `TrackedVehicle(summary, addedAt)`).
- **Rules:** no duplicates; toggling an unknown vehicle does nothing; bidding adds the vehicle (never removes it); ended lots stay watched.

### 3.4a Settings (`app/profile/domain`)
- `SettingsRepository` (`themeMode`, `setThemeMode`) with `ThemeMode` System, Light or Dark. Kept in its own DataStore, so it survives sign-out.

### 3.5 Notifications (future, removed from the MVP in decision 66)
- **Aggregate root:** `Notification` (id, buyer, type, title, body, createdAt, readAt, target).
- **Target:** `Vehicle(vehicleId)` or `Bid(vehicleId, bidId)`. Both carry the vehicle for deep links.
- **Types:** `AuctionStarting`, `Outbid`, `AuctionEndingSoon`, `AuctionWon`, `AuctionLost`.
- **Repository:** `NotificationRepository` (`observe`, `observeUnreadCount`, `get`, `save`, `markRead`, `markAllRead`).
- **Use cases:** `CreateNotificationFromEvent`, `ObserveUnreadCount`, `MarkNotificationRead`, `MarkAllRead`.
- **Rules:**
  - Created only from auction events. Outbid, won, and lost go to the buyer named in the event. Starting needs a watched lot. Ending soon needs a watched or bid-on lot.
  - The ID is built from the event, so a repeated event creates one notification.
  - Marking read keeps the first `readAt`.
  - The body uses the lot number, since `core` can't depend on vehicle names in `app/find`.
- **UI:** a bottom sheet over the whole app with a small gap at the top and an X to close, opened from the TopBar bell. Tapping a notification opens the vehicle detail.

## 4. Runtime flows

`AppEventHandlers` (started from `TheBlockApplication`) runs on an app-wide coroutine scope:

- **Launch:** `VehicleRepository.refresh()` loads the feed, upserts vehicles, and seeds any missing auctions. Then `AdvanceAuctions` runs every 30 seconds.
- **Events:** one collector on the `DomainEventBus`:
  1. `BidPlaced` → `WatchOnBid`, then `RivalResponder` in its own coroutine.
- **Place bid → outbid:** `PlaceBid` → `BidPlaced` → rival waits, then bids through `PlaceBid` → `Outbid` → the UI updates from Room flows.

## 5. JSON → domain mapping

| JSON | Domain | Notes |
|---|---|---|
| `id` | `VehicleId` | Also the auction key. |
| `vin`, `year`, `make`, `model`, `trim` | `Vehicle` | Records missing required fields or failing validation are skipped. |
| `body_style`, `fuel_type`, `transmission`, `drivetrain`, `title_status` | enums | Unknown values map to `Other`. |
| `odometer_km` | `Odometer` | |
| `condition_grade` | `ConditionGrade` | Int and float both parse as Double. |
| `condition_report`, `damage_notes` | text, `List<DamageNote>` | Notes may be empty. |
| `city`, `province` | `Location` | |
| `selling_dealership` | `Dealership` | |
| `images` | `List<PhotoUrl>` | |
| `lot` | `String` | Stored on both `Vehicle` and `Auction`. |
| `auction_start` | not used | Start times come from `seedStart` at first launch (see §8). |
| `starting_bid`, `reserve_price`, `buy_now_price` | `Money`, `Money?`, `Money?` | Reserve null for 60, buy now null for 161. |
| `current_bid`, `bid_count` | seed bid, `seedBidCount` | Seed bid has id `seed-<vehicleId>` from `SeedBidders`. Dropped for upcoming lots. |

## 6. Layering

- `domain/`: pure Kotlin models, repository interfaces, use cases, events.
- `data/`: Ktor DTOs, Room entities and DAOs, DataStore, mappers, repository implementations.
- `di/`: Hilt modules.
- `presentation/`: ViewModels expose several small StateFlows built from domain types; one-off events are nullable state the screen clears.

## 7. Structure decisions (approved)

1. Each feature gets a `domain` package only if it has domain logic.
2. Feature packages: `app/login`, `app/find`, `app/bids`, `app/track`. Auction and Notifications live in `core/domain` because several features share them.
3. `core/domain` holds the shared kernel: `VehicleId`, `BuyerId`, `Money`, `Clock`, `DomainEventBus`.
4. Hilt modules live in `<feature>/di` (`core/di`, `app/data/di`, `app/find/di`, `app/track/di`, `app/login/di`).
5. The Room database (`TheBlockDatabase`) lives in `app/data` because it lists entities from every feature. The JSON feed (`VehicleDto`, `VehicleFeedApi`) lives in `core/data/remote`.
6. `data/vehicles.json` is the only copy. Gradle packages `data/` as assets, and a Ktor `MockEngine` serves it.
7. Architecture is MVVM.

## 8. Assumptions

- Auctions last 1 day. "Ending soon" is 1 hour or less.
- Seeded start times (`seedStart`, by feed order, deterministic): 10% ended 1–24h ago, 45% live (15% ending within the hour, 10% just started, 20% mid-auction), 45% upcoming (15% starting within 30 minutes, 30% within 2 days). On the 200-lot feed that's 20 ended, 90 live, 90 upcoming. Auctions seed once, so clear app data to reseed.
- Currency is CAD, whole dollars.
- Bids, auctions, watchlist, and notifications persist in Room; the session persists in DataStore. The database rebuilds on a schema change (prototype).

## 9. Known gaps

- `Auction.reserve` is `internal` so the Room mapper can read it. Rule 7 relies on ViewModels using `reserveMet`; a separate domain module would enforce it.
- The rival's ceiling is in memory, so it re-rolls if the app restarts mid-auction.
- All usernames share one buyer's bids and watchlist.
