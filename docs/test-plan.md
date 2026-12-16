# The Block: Test Plan

Produced with the `android-tdd` agent (`.claude/agents/android-tdd.md`). Planning only: no test code or Kotlin signatures yet. Targets the proposed structure in `docs/domain-model.md` and the MVVM presentation layer.

**Legend.** Type: H = happy, S = sad, E = edge. Layer: U = unit (JVM), I = integration (Room / MockEngine), UI = Compose. *Pending* = depends on an open question in `docs/domain-model.md` §9. `R#` = Auction rule number in §3.3.

## 1. Areas and layers

| Area | Domain | Data | ViewModel | UI |
|---|---|---|---|---|
| Vehicle parsing and mapping | ✓ value objects | ✓ DTO, mapper, MockEngine | | |
| Inventory cache | | ✓ Room, repository | | |
| Search and filter | ✓ `VehicleQuery` | ✓ DAO query | ✓ Find | ✓ Find |
| Vehicle detail | | | ✓ Detail | ✓ Detail |
| Auction and bidding | ✓ `Auction`, `RivalBidder`, use cases | ✓ repository | ✓ Detail, Bids | ✓ Bid sheet, Bids |
| Auction lifecycle | ✓ status, `CloseExpiredAuctions` | | | ✓ countdown |
| Watchlist (Track) | ✓ `Watchlist` | ✓ Room | ✓ Track | ✓ Track |
| Notifications (future) | — | — | — | — |
| Identity | ✓ `Credentials` | ✓ session | ✓ Login | ✓ Login |

## 2. Vehicle parsing and mapping

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| PARSE-01 | Bundled file parses | H | I | Given `data/vehicles.json` via MockEngine / when fetched / then 200 vehicles, no exceptions. |
| PARSE-02 | Full record maps | H | U | Given the A-0001 fixture / when mapped / then every domain field matches the JSON. |
| PARSE-03 | Int and float `condition_grade` | E | U | `4` and `3.5` both map to `ConditionGrade` as Double. |
| PARSE-04 | Nullable money fields | E | U | Null `reserve_price`, `buy_now_price`, `current_bid` map to null; `bid_count` 0. |
| PARSE-05 | Empty `damage_notes` | E | U | Maps to empty list; summary "has damage" is false. |
| PARSE-06 | Unknown enum value | E | U | `body_style: "van"` maps to `Other`, record is kept. |
| PARSE-07 | Unknown JSON keys | E | U | Extra fields are ignored (lenient parser). |
| PARSE-08 | Missing required field | S | U | Record without `id` or `vin` is skipped, the rest of the list still maps. |
| PARSE-09 | Malformed JSON | S | I | MockEngine returns broken body / then repository emits an error result, no crash. |
| PARSE-10 | HTTP error | S | I | MockEngine returns 500 / then error result; cached data (if any) is still served. |
| PARSE-11 | Empty array | E | I | `[]` / then empty inventory, no error. |
| PARSE-12 | `auction_start` without timezone | E | U | Parsed as local time, then normalized relative to fake `Clock` so lots spread across upcoming, live, ending soon, and ended. |
| VO-01 | `Vin` valid | H | U | 17 chars, no I/O/Q / accepted. |
| VO-02 | `Vin` invalid | S | U | 16 chars, or contains `I`, `O`, `Q` / rejected. |
| VO-03 | `ConditionGrade` bounds | E | U | 1.0 and 5.0 accepted; 0.9 and 5.1 rejected. |
| VO-04 | `Odometer` | S/E | U | 0 accepted; negative rejected. |
| VO-05 | `Money` | S/E | U | 0 accepted; negative rejected; addition and comparison correct. |

## 3. Inventory cache

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| CACHE-01 | Refresh stores vehicles | H | I | Empty DB / `RefreshInventory` / Room holds 200 rows. |
| CACHE-02 | Refresh is idempotent | E | I | Refresh twice / still 200 rows, no duplicates. |
| CACHE-03 | Offline after cache | S | I | Cache filled, MockEngine fails / search still returns cached vehicles. |
| CACHE-04 | Refresh keeps local state | E | I | Buyer bids, then refresh / buyer's bids and watchlist are untouched. |
| CACHE-05 | Get by id missing | S | I | Unknown `VehicleId` / returns not found, no crash. |

## 4. Search and filter

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| FIND-01 | Empty query returns all | H | U | Default `VehicleQuery` / all vehicles in default sort. |
| FIND-02 | Text matches each field | H | U | One case per field: year, make, model, trim, VIN, lot, dealership. |
| FIND-03 | Case and whitespace | E | U | `"  mAzDa "` matches Mazda. |
| FIND-04 | Multi-word text | E | U | `"2025 mazda"` matches only 2025 Mazdas. *Confirm*: AND across words. |
| FIND-05 | No matches | S | U | `"zzz"` / empty list. |
| FIND-06 | Single filters | H | U | Make, body style, fuel, title status, year range, max km, min grade, price range each narrow correctly. |
| FIND-07 | Combined filters | H | U | Text + make + price range / intersection only. |
| FIND-08 | Range bounds inclusive | E | U | Price min = a vehicle's price / vehicle included; same for year, km, grade. |
| FIND-09 | Inverted range | S | U | min > max / treated as empty result (or rejected by `VehicleQuery`). *Confirm*. |
| FIND-10 | Price uses current bid, else starting bid | E | U | Vehicle with null `current_bid` filtered by `starting_bid`. |
| FIND-11 | Sorting | H | U | Price asc/desc, year, km, ending soonest; ties broken by lot. |
| FIND-12 | Badges | H | U | `salvage`/`rebuilt` summary has warning flag; damage notes set "has damage". |
| FIND-13 | Sold lots hidden | H | U | `Ended(Sold)` and `Ended(SoldBuyNow)` lots are excluded from results. |
| FIND-14 | Unsold ended lots visible | E | U | `Ended(ReserveNotMet)` and `Ended(NoBids)` lots stay in results with an Ended status. |
| FIND-15 | Filter option counts | H/E | U | Options sorted alphabetically with counts; each group's counts apply the other active filters but not its own; zero-count options stay listed; ranges span all visible lots. |
| FIND-16 | Options exclude sold lots | H | U | Sold lots are not counted or listed as options. |

## 5. Auction and bidding (core)

Fake `Clock`. Increment is tiered on the current bid: $100 under $10,000, $250 under $30,000, $500 from $30,000.

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| BID-01 | First bid at starting bid | H | U | Live, no bids / bid = starting / accepted, `currentBid` = starting, buyer is high bidder, `BidPlaced` raised. (R2) |
| BID-02 | First bid below starting | S | U | bid = starting − 1 / rejected, state unchanged. (R2) |
| BID-03 | Next bid at minimum | H | U | Current 21,000, increment 250 / bid 21,250 accepted. (R2) |
| BID-04 | Next bid below minimum | S | U | bid 21,249 / rejected with `BelowMinimum(21,250)`. (R2) |
| BID-05 | `minimumNextBid` | H | U | No bids → starting bid; with bids → current + tiered increment. |
| BID-05a | Tier boundaries | E | U | Current 9,999 → 10,099; 10,000 → 10,250; 29,999 → 30,249; 30,000 → 30,500. |
| BID-06 | Not live | S | U | Upcoming and Ended / bid rejected. (R1) |
| BID-07 | Bid exactly at `endsAt` | E | U | now == endsAt / rejected (window is `[startsAt, endsAt)`). *Confirm*. |
| BID-08 | Already high bidder | S | U | Buyer leads / second bid rejected. (R3) |
| BID-09 | Seeded bids | E | U | JSON `current_bid` 21,000, `bid_count` 11 / auction starts with anonymous high bidder, buyer is not leading, count 11. |
| BID-10 | Bid history append-only | H | U | Three bids / history ordered by `placedAt`, earlier bids unchanged. (R8) |
| BID-11 | Zero bid | S | U | Bid of `Money(0)` / rejected as below minimum by `Auction`, state unchanged. Negative amounts are covered by VO-05. (R2) |
| BID-12 | Reserve hidden | H | U | Auction exposes `reserveMet` only, never the amount. (R7) |
| BID-13 | Reserve met transition | H/E | U | Bid crosses reserve / `reserveMet` true, `ReserveMet` raised once; later bids don't raise again. |
| BID-14 | No reserve | E | U | Null reserve / `reserveMet` true from first bid. |
| OUT-01 | Rival outbids buyer | H | U | Buyer leads, rival under ceiling / rival bids `minimumNextBid`, buyer no longer high bidder, `Outbid(buyer, vehicle, bidId)` raised. |
| OUT-02 | Rival at ceiling stops | S | U | Next bid > ceiling / rival does nothing, buyer stays high bidder. |
| OUT-03 | Rival exactly at ceiling | E | U | Next bid == ceiling / rival bids. *Confirm* inclusive. |
| OUT-04 | Rival only reacts to buyer | E | U | No buyer bid / rival never bids. |
| OUT-05 | Rival after end | S | U | Delay passes `endsAt` / rival does not bid. |
| OUT-06 | Rival delay | E | U | Test dispatcher: no bid before delay, bid after `advanceTimeBy`. |
| OUT-07 | Buyer re-bids after outbid | H | U | Outbid buyer bids new minimum / accepted, leads again, rival may respond again. |
| OUT-08 | Rival never uses buy now | E | U | Ceiling ≥ buy now / rival bids below buy now only. |
| OUT-09 | Random ceiling | E | U | Seeded `Random` / ceiling is deterministic per seed and within the configured range; different seeds can give different outcomes. |
| BUY-01 | Buy now | H | U | Live, current < buy now / ends `SoldBuyNow`, buyer wins, `BoughtNow` raised. (R4) |
| BUY-02 | No buy now price | S | U | Null `buy_now_price` / rejected. |
| BUY-03 | Current ≥ buy now | S | U | Rejected, option hidden. (R4) |
| BUY-04 | Bid ≥ buy now | S | U | Bid equal to or above buy now price / rejected, state unchanged; buyer must use buy now. (R5) |
| BUY-06 | Bid just below buy now | E | U | Bid = buy now − 1 and ≥ minimum / accepted. |
| BUY-05 | Buy now when ended | S | U | Rejected. |

## 6. Auction lifecycle

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| LIFE-01 | Status by time | H | U | now < start → Upcoming; start ≤ now < end → Live; now ≥ end → Ended. |
| LIFE-02 | Sold | H | U | Ended, reserve met / `Ended(Sold)`, high bidder wins. (R6) |
| LIFE-03 | Reserve not met | S | U | Ended, below reserve / `Ended(ReserveNotMet)`, no winner. (R6) |
| LIFE-04 | No bids | E | U | Ended, no bids / `Ended(NoBids)`. |
| LIFE-05 | Won / lost events | H | U | `CloseExpiredAuctions` raises `AuctionWon` for buyer as winner, `AuctionLost` when buyer bid but lost; nothing for auctions buyer never bid on. |
| LIFE-06 | Close is idempotent | E | U | Run twice / events raised once. |
| LIFE-07 | Ending soon | E | U | Crosses threshold / `AuctionEndingSoon` raised once per watched or bid-on auction. |
| LIFE-08 | Time remaining | E | U | Exact boundary and negative clamp to zero. |
| LIFE-09 | 1-day duration | H | U | `endsAt` = `startsAt` + 24h for every lot. |
| EXT-01 | Late bid extends | H | U | 4:30 left / accepted bid moves `endsAt` 1 minute later and sets `lastExtendedAt`. |
| EXT-02 | No extension at 5:00 | E | U | Exactly 5 minutes left / end time unchanged. |
| EXT-03 | No re-extension above 5:00 | E | U | Bid after an extension to 5:29 left / end time unchanged. |
| EXT-04 | Rejected bid | S | U | Bid below minimum with 1 minute left / no extension. |
| EXT-05 | Buy now | E | U | Buy now with 1 minute left / end time unchanged. |
| TICK-01..04 | Countdown ticker | H/E | U | Ticks on whole minutes, every second within 5 minutes of a deadline and 1s past it, and wakes when a deadline enters the window. |
| TICK-05 | Urgency tiers | H | U | Normal from 1h, Soon under 1h, Closing under 5:00, Final under 2:00. |
| LIFE-10 | Normalized spread | E | U | Fake `Clock` / normalized dataset contains at least one Upcoming, Live with lots of time, Ending soon, and Ended lot. |
| LIFE-11 | Auction starting | H | U | Watched lot crosses `startsAt` / `AuctionStarting` raised once; not raised for unwatched lots. |

## 7. Watchlist (Track)

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| WATCH-01 | Add | H | U | Empty / toggle A / watched = {A}, count 1. |
| WATCH-02 | Remove | H | U | {A} / toggle A / empty, count 0. |
| WATCH-03 | No duplicates | E | U | Add A twice through the repository / count 1. |
| WATCH-04 | Count reflects changes | H | U | Turbine on `ObserveWatchlist`: 0 → 1 → 2 → 1 as items toggle. |
| WATCH-05 | `IsWatched` | H | U | True for A, false for B. |
| WATCH-06 | Persistence | H | I | Toggle A, recreate repository on same Room DB / A still watched. |
| WATCH-07 | Per buyer | E | I | Buyer 1 watches A / buyer 2's watchlist empty. |
| WATCH-08 | Unknown vehicle id | S | U | Toggle id not in inventory / rejected or ignored. *Confirm*. |
| WATCH-09 | Auto-add on bid | H | U | Buyer bids on unwatched A / A is watched, count +1. |
| WATCH-11 | Bid on already watched | E | U | Buyer bids on watched A / still watched once, count unchanged. |
| WATCH-10 | Ended lot stays watched | E | U | Auction ends / still in watchlist with ended status. *Confirm*. |
| WATCH-12 | Added time | H | U | Adding A records the time; adding it again keeps the first time. |
| WATCH-13 | Unwatch | H | U | `UnwatchVehicle` removes only that vehicle; unwatching an unwatched vehicle changes nothing. |
| TRACK-01 | Observe tracked vehicles | H | U | `ObserveTrackedVehicles` lists watched vehicles with their summary and added time. |
| TRACK-02 | Untrack | H | U | Untracking removes the vehicle from the list. |

## 8. Notifications (future, not in the MVP)

The notification code and its tests were removed (decision 66). These cases, VM-TOP/VM-NOTE and UI-TOP/UI-NOTE stay as the spec for when notifications come back.

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| NOTE-01 | Outbid creates notification | H | U | `Outbid` event / one `Outbid` notification with target `Bid(vehicleId, bidId)`. |
| NOTE-02 | Each event type maps | H | U | One case per type: Won, Lost, ReserveMet, EndingSoon, BidConfirmed. |
| NOTE-03 | Unread count | H | U | Two new / count 2; mark one read / 1; mark all / 0. |
| NOTE-04 | Read is one-way | E | U | Mark read twice / still read, `readAt` unchanged. |
| NOTE-05 | Other buyer's event | S | U | Event for another `BuyerId` (e.g. rival) / nothing stored. |
| NOTE-06 | Duplicate event | E | U | Same event delivered twice / one notification. |
| NOTE-07 | Ordering | H | I | Newest first. |
| NOTE-08 | Deep-link target | H | U | Bid target always carries `VehicleId`. |
| NOTE-09 | Tracked auction starting | H | U | `AuctionStarting` for a watched lot / one notification with target `Vehicle(vehicleId)`. |

## 9. Identity

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| AUTH-01 | Any credentials | H | U | Any non-blank username and password / signed in with id `buyer-1` and the trimmed username as display name. |
| AUTH-02 | Different password | E | U | Any other password / still signed in (demo accepts anything). |
| AUTH-03 | Blank fields | S | U | Blank username or password rejected by `Credentials`. |
| AUTH-04 | Rival username | E | U | Username "rival" / signed in with id `buyer-1`, never the rival `BuyerId`. |
| AUTH-05 | Sign out | H | U | Session cleared; watchlist and bids not shown. |

## 10. ViewModels (MVVM)

Test each public function's effect on the small StateFlows with fakes and `runTest`. One-off events: set, then null after the clear function.

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| VM-FIND-01 | Initial load | H | U | `loading` true → false, `vehicles` populated. |
| VM-FIND-02 | `onQueryChange` | H | U | `query` updates, `vehicles` filtered. |
| VM-FIND-03 | Rapid typing | E | U | Several changes / only latest query result emitted (debounce if used). |
| VM-FIND-04 | Filter change | H | U | `filters` updates, `vehicles` filtered. |
| VM-FIND-05 | Clear filters | H | U | Back to defaults, all vehicles. |
| VM-FIND-06 | Load error | H | U | Refresh fails with nothing cached: `catalogStatus` is Failed until `onRetry` succeeds. With cars cached it stays Ready, so offline cars still show. |
| VM-FIND-07 | Open vehicle | H | UI | Tapping a card calls `onVehicleClick` with its id (navigation is a callback, not a ViewModel event). |
| VM-BID-01 | Place valid bid | H | U | Auction flow updates; confirmation snackbar event set, then cleared. |
| VM-BID-02 | Place invalid bid | S | U | Error event with minimum amount; auction unchanged. |
| VM-BID-03 | Outbid while on screen | H | U | Rival bids / `standing` turns from Winning to Outbid. |
| VM-BID-04 | Bid input validation | E | UI | Empty, non-numeric, below minimum or at Buy now disable submit (validated in the bid sheet). |
| VM-BID-05 | Buy now | H | U | `onBuyNow` / `standing` is Won, purchased message set. |
| VM-BIDS-01 | Active tab | H | U | Live lots the buyer bid on, ending soonest first, with Winning/Outbid standing; other buyers' lots excluded. |
| VM-BIDS-02 | Ended tab | H | U | Closed lots, most recently ended first; buy now lot is Purchased. |
| VM-BIDS-03 | Stats | H | U | Active/ended counts and winning, outbid, won (incl. purchased), lost. |
| VM-BIDS-04 | Sort | H | U | Highest bid and most recent bid reorder the list. |
| VM-BIDS-05 | Outbid on Bids | H | U | Rival bid / item turns from Winning to Outbid; the buyer's bid is unchanged. |
| VM-BIDS-06 | Status chips | H | U | Winning/Outbid and Won/Lost chips filter the tab; switching tabs resets to All. |
| BIDS-01 | Observe my bids | H | U | `ObserveMyBids` lists only lots the buyer bid on, with highest bid and latest bid time; skips lots without a vehicle; updates on new bids. |
| VM-TRACK-01 | Watched count | H | U | Toggle on Detail / Track VM count and list update. |
| VM-TRACK-02 | Available tab | H | U | Live and upcoming lots, most recently added first. |
| VM-TRACK-03 | Sold tab | H | U | Ended lots; counts for both tabs. |
| VM-TRACK-04 | Sort and search | H | U | Sort options reorder and the query narrows the list with Find's matching. |
| VM-TRACK-05 | Untrack | H | U | `onUntrack` removes the vehicle from the list and counts. |
| VM-TRACK-06 | Added message | H | U | Adding a car from Find or Detail sets a one-time message ("Vehicle added to track list" snackbar with the Track icon); removing doesn't. |
| VM-TOP-01 | Badge count | H | U | Unread count mirrors repository. |
| VM-NOTE-01 | Sheet open/close | H | U | Open sets sheet-visible true; close sets false. |
| VM-NOTE-02 | Tap notification | H | U | Marks it read and sets navigation event to its vehicle; null after clear. |
| VM-PROFILE-01 | Buyer shown | H | U | `buyer` mirrors the session. |
| VM-PROFILE-02 | Sign out | H | U | `onSignOut` clears the session (app returns to login from auth state). |
| VM-PROFILE-03 | Purchases | H | U | Won lots only, newest first, flagged when bought now. |
| VM-PROFILE-04 | Stats | H | U | Cars bought, distinct cars bid on (active and ended, buy now alone excluded) and total spent. |
| VM-PROFILE-05 | Theme | H | U | `onThemeSelect` saves the theme and `themeMode` updates. |
| VM-LOGIN-01 | Sign in | H/S | U | Submit enabled only when both fields are filled; success saves the session (app navigates from auth state); failure sets the error value. |

## 11. Compose UI

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| UI-FIND-01 | List renders | H | UI | Vehicles shown with title, price, grade, location. |
| UI-FIND-02 | Typing filters | H | UI | Type in search / `onQueryChange` called, list updates. |
| UI-FIND-03 | Empty and error states | S | UI | Empty result shows message; error shows retry. |
| UI-FIND-04 | Warning badges | H | UI | Salvage/rebuilt and damage badges visible. |
| UI-DET-01 | Detail fields | H | UI | Specs, condition report, damage notes, dealership, lot. |
| UI-DET-02 | Reserve text | H | UI | Shows "Reserve met / not met", never an amount. |
| UI-DET-03 | Buy now visibility | E | UI | Hidden when null or current ≥ buy now. |
| UI-BID-01 | Bid flow | H | UI | Enter minimum, submit / "You're the high bidder" and confirmation snackbar. |
| UI-BID-02 | Invalid bid | S | UI | Below minimum / inline error, submit disabled. |
| UI-BID-03 | Outbid | H | UI | Rival bids / outbid banner, new minimum shown. |
| UI-BID-04 | Ended lot | E | UI | Bid controls hidden, result shown. |
| UI-TRACK-01 | Watch toggle | H | UI | Tap watch on detail / Track tab shows vehicle and count. |
| UI-TRACK-02 | Empty Track | E | UI | Empty-state message. |
| UI-TOP-01 | Bell badge | H | UI | Shows unread count; hidden at 0. |
| UI-NOTE-01 | Bottom sheet opens | H | UI | Tap bell / sheet shows over the app with a gap at the top, newest first. |
| UI-NOTE-02 | Close with X | H | UI | Tap X / sheet dismissed. |
| UI-NOTE-03 | Tap item | H | UI | Tap an outbid or starting notification / navigates to that vehicle's detail. |
| UI-NOTE-04 | Empty sheet | E | UI | No notifications / empty-state message. |
| UI-LOGIN-01 | Login | H/S | UI | Valid → Find; invalid → error text. |
| UI-NAV-01 | Bottom nav | H | UI | Find, Bids, Track, Profile reachable; selected tab highlighted. |

## 11a. Data, app wiring and use cases

| ID | Case | Type | Layer | Given / When / Then |
|---|---|---|---|---|
| SEED-01 | Started lot seed | H | U | Feed lot already started / one `SeedBidders` bid at `current_bid`, `bidCount` from JSON. |
| SEED-02 | Upcoming lot seed | E | U | Feed lot not started / seeded bids and count dropped. |
| SEED-03 | No current bid | E | U | Null `current_bid` / no bids, no high bidder. |
| SEED-04 | Missing auction fields | S | U | No `id`, `lot` or `starting_bid` / record skipped. |
| SEED-05 | Re-seed keeps state | E | I | Buyer bids, seeder runs again / schedule and bids unchanged. |
| SEED-06 | One auction per record | H | I | Valid and invalid records / only valid ones stored. |
| REPO-AUC-01 | Entity round trip | H | U | Auction with reserve, milestones, extension / unchanged after entity mapping. |
| REPO-AUC-02 | Bid order | E | U | Bids restored by `placedAt`, then amount. |
| REPO-AUC-03 | Unknown auction | S | I | `get` is null; `update` is `Rejected(NotFound)`. |
| REPO-AUC-04 | Update saves only accepted | H/S | I | Accepted change persisted; rejected change leaves the row untouched. |
| REPO-AUC-05 | Concurrent bids | E | I | Two updates at once / applied one after the other. |
| REPO-AUC-06 | Observe | H | I | Saved change emits a new value. |
| REPO-AUC-07 | Bid-on query | H | I | `observeBidOnBy` lists only auctions the buyer bid on. |
| STORE-01 | Session saved | H | U | No buyer at first; saved buyer read back. |
| STORE-02 | Session cleared | H | U | `setCurrent(null)` emits null. |
| STORE-03 | Theme setting | H | U | Defaults to System; saved mode emitted. |
| UC-01 | PlaceBid accepted | H | U | Saved, events published with the clock's time. |
| UC-02 | PlaceBid rejected | S | U | Nothing published. |
| UC-03 | PlaceBid unknown vehicle | S | U | `Rejected(NotFound)`. |
| UC-04 | BuyNow | H | U | Saved as bought, `AuctionWon` published. |
| UC-05 | BuyNow after end | S | U | `Rejected(NotLive)`, nothing published. |
| CAT-01 | Catalog status, empty cache | S | U | Follows the refresh: Loading, then Failed. |
| CAT-02 | Catalog status, cached | E | U | Cached vehicles count as Ready even after a failed refresh. |
| CAT-03 | RefreshVehicles | H | U | Returns the repository result. |
| APP-01 | Auth state, signed out | H | U | No buyer / `NotAuthenticated`. |
| APP-02 | Auth state changes | H | U | Sign in / `Authenticated`; sign out / `NotAuthenticated`. |
| APP-03 | Theme mode | H | U | Follows the saved setting. |
| APP-04 | Startup refresh | H | U | `AppEventHandlers.start` refreshes the catalog. |
| APP-05 | Bid reactions | H | U | Buyer bid / vehicle watched; rival bids after its delay. |
| APP-06 | Auction ticker | H | U | Every 30 s `AdvanceAuctions` runs (ending soon, then won). |

## 12. Fixtures and fakes

- JSON fixtures: `vehicle_full.json` (A-0001), `vehicle_nulls.json`, `vehicle_unknown_enum.json`, `vehicle_missing_id.json`, `vehicles_malformed.json`, `vehicles_empty.json`.
- Fakes: `FakeClock`, `FakeVehicleRepository`, `FakeAuctionRepository`, `FakeWatchlistRepository`, `FakeSessionRepository`, `FakeRivalBidder` (fixed ceiling and delay), seeded `Random`.
- Builders: `aVehicle()`, `anAuction()` with sensible defaults to keep tests short.

## 13. Suggested red/green order

1. Value objects (VO-*), then `Auction` rules (BID-*, BUY-*, LIFE-01..04).
2. Rival and outbid (OUT-*), then Watchlist (WATCH-01..05).
3. Parsing and mapping (PARSE-*), then cache (CACHE-*), then search (FIND-*).
4. Close flow (LIFE-05..07). Notifications (NOTE-*) are future work.
5. ViewModels (VM-*), then Compose UI (UI-*).

## 14. Open questions and pending cases

- Confirm: multi-word search is AND (FIND-04); inverted ranges (FIND-09); bid at exactly `endsAt` rejected (BID-07); rival ceiling inclusive (OUT-03); unknown id on watch toggle (WATCH-08); ended lots stay watched (WATCH-10).

## Proposed changes (needs approval)

- Test dependencies: kotlinx-coroutines-test, Turbine, Robolectric, Room testing, Ktor client MockEngine. Not added to Gradle yet.
- Shared test fixtures (`app/src/test/resources/fixtures/`) and fakes (`app/src/test/.../fakes/`).
