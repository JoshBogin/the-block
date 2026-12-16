# Code review: app/src

Reviewer: `android-code-reviewer` agent. Date: 2026-12-16. Baseline: compose-ui skill and `docs/decisions.md`. No source, test or build files were changed.

## Status (after fixes, 2026-12-16)
- Fixed: B-01, B-02, M-01 to M-03, M-05 to M-09, M-10 (formatters only), P-04, P-05 (crash handler only), P-06, m-01, m-05, m-07, m-14, m-16, m-19, m-25 (Sold pill), N-03, N-05, N-15. See decisions 73 to 83.
- No change needed: M-04 (reset behavior already matches decision 80). Q-01 answered: clearing app data is fine.
- Still open: the rest of the Minor and Nit findings, and moving `VehicleCard` and `WatchButton` out of Find (decision 76).
- `./gradlew detekt`: 0 issues. `./gradlew testDebugUnitTest`: 221 tests, 0 failures.

## Summary
- **Unit tests don't compile.** `BidsViewModelTest.kt:47` is missing the required `bidAgo` argument, so no unit test runs (B-01).
- **Detekt fails.** `./gradlew detekt` reports 214 issues (146 main, 68 test) because the baseline path doesn't exist (B-02). `./gradlew detektMain` uses the variant baselines and still fails with 36 new issues.
- The domain is clean: it is pure Kotlin, the bid and buy now rules are correct, and the auction writes run under a `Mutex`. Reading the code found no compile errors in `main`.
- Top behavior risks: navigation has no double-tap guard (blank screen on a double back tap), the bid button can open a sheet with no valid amount, and "Clear filters" doesn't clear the search text.
- Convention drift: every ViewModel injects `SessionRepository` or `SettingsRepository` directly, features import Find's presentation code, and reusable components have no previews.

## Checks run
| Command | Result |
|---|---|
| `./gradlew detekt` | **Failed**, 214 issues. Top rules: ArgumentListWrapping 69, MagicNumber 34, ImportOrdering 21, StatementWrapping 20, FinalNewline 18, MaximumLineLength 11 |
| `./gradlew detektMain` (type resolution, variant baselines) | **Failed**, 36 issues (listed under B-02) |
| `./gradlew testDebugUnitTest` | **Failed**, `compileDebugUnitTestKotlin`: `BidsViewModelTest.kt:47:9 No value passed for parameter 'bidAgo'`. 0 tests ran |

## Blocker
| ID | File:line | Issue | Why it matters | Suggested fix |
|---|---|---|---|---|
| B-01 | app/src/test/java/com/openlane/theblock/app/bids/presentation/BidsViewModelTest.kt:47 | `live(VehicleId("not-mine"), endsIn = …, OtherBuyer to 9_000)` omits `bidAgo`, which has no default (line 145). | The whole unit test source set fails to compile, so no test runs. | Give it a default: `bidAgo: Duration = Duration.ofMinutes(1),` or pass `bidAgo = Duration.ofMinutes(5)` on line 47. |
| B-02 | app/build.gradle.kts:59 | `baseline = file("detekt-baseline.xml")` points at a file that doesn't exist. The plain `detekt` task (source-set analysis, no type resolution) uses it, so it runs with **no baseline** and reports all 214 issues. The variant tasks (`detektDebug`, `detektRelease`, `detektMain`) derive `detekt-baseline-debug.xml` and `-release.xml` from that name, which is why those files exist. Those baselines are also stale: they still list `NotificationDataModule`, which decision 66 removed. | `./gradlew detekt` can never pass as configured, and `detektMain` fails on 36 issues not in the baseline. | Pick one: (a) run `./gradlew detektMain detektTest` in CI and regenerate with `./gradlew detektBaselineMain detektBaselineTest`; or (b) keep `detekt` and generate `app/detekt-baseline.xml` with `./gradlew detektBaseline`. Better still, fix the 36 new issues (mostly formatting) rather than baselining them. |

**The 36 `detektMain` issues:** BidsScreen.kt:125 (wrapping, line length); DatabaseModule.kt:26 (blank line); AuctionStats.kt:3 (imports), :46 (complexity 15); StandingBanner.kt:3 (imports); FindScreen.kt:219 (mixed `&&`/`||`); FindViewModel.kt:80 (blank lines); VehicleFormatting.kt:21 (`ImplicitDefaultLocale`, magic numbers); FilterControls.kt:417 (`UnnecessaryLaunchedEffect`); App.kt:97, 98, 101 and ProfileScreen.kt:275 and CollapseOnScroll.kt:72 (`PropertyName`); ProfileDataModule.kt:26 (`AbstractClassCanBeInterface`); ProfileScreen.kt:3 (imports); ProfileViewModel.kt:48 and TrackViewModel.kt:73 (blank lines); TrackScreen.kt:28, 31 (unused imports); TrackViewModel.kt:47 (`BackingPropertyNaming`); Auction.kt:48 and Theme.kt:112, 128 (trailing commas); AppSnackbar.kt:22 (new CompositionLocal); SegmentedTabs.kt:18 (file name); TimeUrgency.kt:3 (imports), :30 (`@ReadOnlyComposable`).

## Major
| ID | File:line | Issue | Why it matters | Suggested fix |
|---|---|---|---|---|
| M-01 | app/src/main/java/com/openlane/theblock/app/presentation/App.kt:212 | `onBack = { navController.popBackStack() }` has no guard. `dropUnlessResumed` appears nowhere in the app. | A double tap on back, or a tap during the 300ms slide, pops Detail and then the start destination, which leaves a blank screen. | `DetailScreen(onBack = dropUnlessResumed { navController.popBackStack() })` |
| M-02 | App.kt:189, 193, 199, 205; BidsScreen.kt:207; TrackScreen.kt:100, 102; ProfileScreen.kt:90-91 | Navigating taps (`onVehicleClick`, `onFindCars`, `onSeeAllBids`) have no `dropUnlessResumed`. | A double tap pushes Detail twice. This breaks the skill rule. | Wrap the call at each tap site: `onClick = dropUnlessResumed { onVehicleClick(item.id) }` |
| M-03 | app/src/main/java/com/openlane/theblock/app/detail/presentation/DetailScreen.kt:303-313 | "Place bid" and "Raise bid" show even when `minimumNextBid >= buyNow`. | The sheet opens with every amount invalid and Submit disabled. | `val canBid = auction.buyNow?.let { auction.minimumNextBid < it } ?: true` and hide or disable the button when `!canBid` |
| M-04 | app/src/main/java/com/openlane/theblock/app/find/presentation/FindScreen.kt:134 | "No cars match" → "Clear filters" calls `onResetFilters()`, which keeps the search text. | If the text alone causes the empty result, the button does nothing. | `onResetFilters = { searchState.clearText(); viewModel.onResetFilters() }` |
| M-05 | app/src/main/java/com/openlane/theblock/app/find/presentation/FindViewModel.kt:91 | Deselecting a make keeps its picked models. | The filter badge and the Make & model chip stay active while the summary says "Any make". Reselecting the make quietly restores its models. | `_query.update { q -> val makes = q.makes.toggle(make); q.copy(makes = makes, models = q.models.filterTo(mutableSetOf()) { it.make in makes }) }` |
| M-06 | app/src/main/java/com/openlane/theblock/app/login/presentation/LoginViewModel.kt:49-54 | `signIn(...)` has no try/finally. | A DataStore `IOException` crashes the app; if it's ever caught upstream, the spinner never stops. | `try { … } catch (e: IOException) { _invalidCredentials.value = true } finally { _isSigningIn.value = false }` |
| M-07 | app/src/main/java/com/openlane/theblock/app/track/presentation/TrackViewModel.kt:90-92 | `onUntrack` calls `ToggleWatch`. | Two quick taps remove the car and then add it back. | Use a non-toggling remove (an `UnwatchVehicle` use case, see P-02). |
| M-08 | app/src/main/java/com/openlane/theblock/app/track/data/RoomWatchlistRepository.kt:21-25 with ToggleWatch.kt:16 and WatchOnBid.kt:12 | *Likely:* each write reads the whole list and then replaces all rows. `WatchOnBid` (app scope) and `ToggleWatch` (UI) can interleave. | A lost update drops a newly added car or brings back a removed one. | Per-row writes: `@Insert(onConflict = IGNORE)` to add and `DELETE … WHERE buyerId = :b AND vehicleId = :id` to remove (P-02). |
| M-09 | Find, Detail, Bids, Track, Profile and App ViewModels (for example FindViewModel.kt:50, AppViewModel.kt:16-19) | The ViewModels inject `SessionRepository` and `SettingsRepository`, not use cases. No decision logs this. | Breaks the skill rule. | Add `ObserveCurrentBuyer`, `ObserveThemeMode` and `SetThemeMode` (P-01), or log a decision that accepts it. |
| M-10 | Detail: DetailScreen.kt:66-68, StandingBanner.kt:34, AuctionStats.kt:27, PhotoHeader.kt:45, BidSheet.kt:39, BuyNowDialog.kt:15. Bids: BidCard.kt:36. Track: TrackScreen.kt. Profile: ProfileScreen.kt | These features import `find.presentation` (`format`, `compact`, `formatKm`, `WatchButton`, `VehicleCard`, `PreviewVehicles`). Profile also imports `bids.presentation`. | A feature reaches into another feature's presentation package. The skill says shared UI moves to `core/presentation`. | Move the shared pieces to `core/presentation` (P-03), as decisions 37 and 49 did. |

## Minor (34)
| ID | File:line | Issue | Suggested fix |
|---|---|---|---|
| m-01 | AppEventHandlers.kt:31-43 | `@ApplicationScope` has no exception handler. A throw in the 30s tick crashes the app, and the tick never restarts. | Add a `CoroutineExceptionHandler` in `CoreModule` and use `runCatching` around the loop body (rethrow `CancellationException`). |
| m-02 | AuctionSeeder.kt:11-17 | Seeds are relative to the first launch and are never reseeded. After a few days every lot has ended. | Reseed when nothing is live or upcoming, or document "clear data" (Q-01). |
| m-03 | MainActivity.kt:19, AppViewModel.kt:21 | The splash ignores `themeMode`, so there may be a flash of the wrong theme. | Start `themeMode` as `null`, and keep the splash while it's null. |
| m-04 | res/values/themes.xml:4 | The window theme has no night variant, so a white flash is likely in dark mode. | Add `values-night/themes.xml` with a dark `windowBackground`. |
| m-05 | Color.kt:38 | `PillAmber` with white text is about 4.2:1, below 4.5:1. | `Color(0xFF9A5B00)` |
| m-06 | TopBar.kt:40-41, 88 | `unreadCount` and `onNotificationsClick` are leftovers; TalkBack reads "0 unread". | Drop them and use the plain description. |
| m-07 | FindScreen.kt:118-123 | The watch-added snackbar effect is cancelled if you navigate away, so it shows again on return. | `LaunchedEffect(watchAdded) { if (watchAdded) { viewModel.onWatchAddedShown(); snackbarHostState.showSnackbar(…) } }` |
| m-08 | FindViewModel.kt:59-65 | `flatMapLatest` re-queries Room twice per keystroke. | P-04 |
| m-09 | RoomVehicleRepository.kt:34-35 | The vehicle upsert and the auction seed aren't in one transaction. | `database.withTransaction { … }` |
| m-10 | FindScreen.kt:282 | Sort only looks disabled (`alpha`), and stays tappable. | Pass `enabled` to `SortMenu`. |
| m-11 | DetailViewModel.kt:91-107, BuyNowDialog.kt:32 | *Likely:* a double tap runs Buy now twice, and the second rejection replaces "Purchased". | Add a busy guard in the ViewModel. |
| m-12 | StandingBanner.kt:127 | A live region on the per-second countdown makes TalkBack announce it every second. | Set `liveRegion` only for standing changes. |
| m-13 | DetailViewModel.kt:63-80 | *Likely:* the banner renders "Winning" with an empty amount while `buyerId` is null. | Expose `myBid` from one combined flow. |
| m-14 | ProfileViewModel.kt:65 | `stats` and `purchases` each run their own `ObserveMyBids` pipeline. | `shareIn` the bids flow. |
| m-15 | ProfileViewModel.kt:76-82 | Theme and sign-out writes have no catch. | `runCatching` |
| m-16 | LoginDataModule.kt:26, ProfileDataModule.kt:33 | No DataStore `corruptionHandler`; the session store has no qualifier. | `ReplaceFileCorruptionHandler { emptyPreferences() }` and `@SessionStore` |
| m-17 | LoginScreen.kt:121 | `isSystemInDarkTheme()` ignores the in-app theme (same bug class as decision 63). | Add an `ExtendedColors.loginHero` token. |
| m-18 | LoginScreen.kt:249-251, 308-313 | The loading button is disabled gray and has no TalkBack label. | `enabled = canSubmit \|\| loading`, plus a loading `contentDescription`. |
| m-19 | LoginViewModel.kt:23 | The Activity-scoped ViewModel keeps the password after sign-in. | Clear it on success. |
| m-20 | App.kt:77-82 | *Likely:* the `SideEffect` overrides the white status bar icons on Login. | Skip it while not authenticated. |
| m-21 | ProfileScreen.kt:277, BidCard.kt:189 | Formatters fix the zone and locale when the class loads, and they disagree with AuctionStats' `Locale.US`. | Use one shared formatter and apply the zone when formatting. |
| m-22 | VehicleCard.kt:246, PhotoHeader.kt:94, 127, BidsScreen.kt:224 | Touch targets are below 48dp (44dp, 24dp dots, 30dp chips). | `.size(48.dp)` or `minimumInteractiveComponentSize()` |
| m-23 | BidsScreen.kt:176, 233 | Status chips use `Role.Tab`, and the row doesn't scroll. | `Role.RadioButton`, `selectableGroup()`, `horizontalScroll` |
| m-24 | VehicleCard.kt:153, DetailScreen.kt:242, BidsScreen.kt:239, ResultCountPill.kt:29-34 | Font sizes and shapes are hard-coded. | Add tokens to `ui/theme/Type.kt`. |
| m-25 | VehicleCard.kt:228, PhotoHeader.kt:105, LoginScreen.kt:122, 157 | `Color.White` is hard-coded. | `onTertiary`, `onError`, or an `ExtendedColors` token. |
| m-26 | BidSheet.kt:90, DetailScreen.kt:249, BidsScreen.kt:179, FilterControls.kt:285 | User-facing text is built in code (`"$city, $province"`, `"$label $count"`). | Use `stringResource` with format args. |
| m-27 | FilterSheet.kt:46, AllFiltersDialog.kt:42, BidSheet.kt:50, BuyNowDialog.kt:19 | These composables have no `modifier` parameter. | Add `modifier: Modifier = Modifier` and apply it to the root. |
| m-28 | `core/presentation/*`, `detail/components/*`, FilterControls, FilterSheet, TireTrackIcon.kt:57 | Reusable components have no `@PreviewLightDark` preview. | Add previews in `TheBlockAppTheme`. |
| m-29 | LoginScreen.kt:327-350 | `tireTracks` isn't `@Composable`, so detekt's MagicNumber exemption doesn't apply. | Use named constants. |
| m-30 | test/.../fakes/FakeVehicleRepository.kt:13, 19 | The fake starts `Ready` and never goes through `Loading`. | Match the real repository. |
| m-31 | WatchOnBidTest.kt:50-58 | WATCH-10 can't fail: `AdvanceAuctions` never touches watchlists. | Assert through `ObserveTrackedVehicles`. |
| m-32 | Tests: Find, Core | No tests for `VehicleMappers`, `AuctionMappers`, `FilterGroup`, `RoomAuctionRepository`, `AuctionDao.save` or `AuctionSeeder`. | Add JVM mapper tests and Room in-memory tests. |
| m-33 | DetailViewModelTest, BidsViewModelTest | Rejection paths (`AlreadyHighBidder`, `AtOrAboveBuyNow`, `NotLive`) and a reserve-not-met Lost case aren't tested. | Add the cases. |
| m-34 | test-plan gaps | No Room, DataStore, MockEngine or Compose UI tests: WATCH-06, CACHE-01..05, PARSE-01..04 and 06..12, all UI-* cases, VM-FIND-03, LIFE-10. | Plan with `android-tdd`, then write with `android-test-writer`. |

## Nit (18)
| ID | File:line | Issue |
|---|---|---|
| N-01 | PlaceholderScreen.kt, strings `coming_soon` and `sort_by`, template colors in colors.xml | Unused. |
| N-02 | AppSnackbar.kt:22 | The default `SnackbarHostState()` fails silently; use `error("No SnackbarHostState provided")`. |
| N-03 | SortMenu.kt:54 | `first {}` can throw; use `firstOrNull`. |
| N-04 | DomainEventBus.kt:17 | The buffer comment is misleading. |
| N-05 | Clock.kt:9 | `Clock {Instant.now() }` is missing a space. |
| N-06 | AndroidManifest.xml:8 | `allowBackup` restores the session and DB on a new device (Q-03). |
| N-07 | VehicleQuery.kt:79 | Upcoming lots sort by `endsAt`, not `startsAt`. |
| N-08 | VehicleValues.kt:5-6 | VIN validation accepts lowercase. |
| N-09 | VehicleCard.kt:137 | Redundant `mergeDescendants` inside a clickable `Surface`. |
| N-10 | TireTrackIcon.kt:26 | Allocates a `Path` per draw; use `drawWithCache`. |
| N-11 | BidSheet.kt:143 | Dismisses without the hide animation. |
| N-12 | BidSheet.kt:102-107 | Step buttons can go past buy now. |
| N-13 | SignIn.kt:13-17 | `InvalidCredentials` is never returned (Q-04). |
| N-14 | ProfileScreen.kt:233, 280-310 | No `onClickLabel`, and `BuyerCard` isn't merged for TalkBack. |
| N-15 | RoomWatchlistRepository.kt:17 | Add `distinctUntilChanged()`. |
| N-16 | DataStoreSettingsRepository.kt:8 | The data layer imports a qualifier from `di`. |
| N-17 | TrackScreen.kt:312 | No previews for the empty and loading states. |
| N-18 | ProfileScreen.kt:247 and others | `"$year $make $model"` is repeated; add `Vehicle.title()`. |

## Deviations from the decision log or compose-ui skill
- `dropUnlessResumed` isn't used anywhere (M-01, M-02).
- ViewModels inject repositories, which isn't logged (M-09).
- Cross-feature presentation imports, which decisions 1, 37 and 49 don't cover (M-10).
- `FilterActions` is `@Stable` (FilterActions.kt:12) with no measured need.
- `watchAdded` is a `StateFlow<Boolean>` rather than the nullable one-off pattern.
- Purchase and winner rules live in `ProfileViewModel.kt:53-62, 86-89` instead of a use case.
- Missing previews, and hard-coded colors and sizes (m-24, m-25, m-28).

## Proposed changes (needs approval)
- **P-01:** Add `ObserveCurrentBuyer` (login domain), `ObserveThemeMode` and `SetThemeMode` (profile domain), and inject them in every ViewModel.
- **P-02:** Make watchlist writes per row (`add` and `remove` in the repository and DAO), and add `UnwatchVehicle` for Track.
- **P-03:** Move `format`, `compact`, `formatKm`, `WatchButton`, `VehicleCard` and `PreviewVehicles` to `core/presentation`.
- **P-04:** Subscribe to the catalog once (`ObserveVisibleVehicles`) and apply `VehicleQuery` in the ViewModel.
- **P-05:** Add a `CoroutineExceptionHandler` to `@ApplicationScope`, and a reseed policy in `AuctionSeeder`.
- **P-06:** Add an `ObservePurchases` use case for the You page rules.

## Open questions
- **Q-01:** Should the seeded auctions refresh when nothing is live, or is "clear app data" acceptable for reviewers?
- **Q-02:** Should "Clear filters" also clear the search text and sort? Should deselecting a make drop its models?
- **Q-03:** Should `allowBackup` stay on?
- **Q-04:** `SignIn` accepts anything. Should the login error path stay, and what should trigger it?
- **Q-05:** When the minimum bid reaches buy now, should the bid button hide or say "Buy now only"?
- **Q-06:** Every username maps to `buyer-1`, so the next user sees the previous user's bids. Is that intended for the demo?
