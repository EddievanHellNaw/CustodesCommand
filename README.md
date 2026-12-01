# Custodes Command

Custodes Command is an offline Android app for building Adeptus Custodes rosters, looking up datasheets and rules, and tracking a battle. This guide uses the app's source to teach how to choose algorithms and data structures.

## Where the code lives

- [Feature screens and ViewModels](app/src/main/java/com/example/custodescommand/feature) render Compose UI and expose state with `StateFlow`. The roster editor ViewModel derives Army Check results from roster and warlord state and delegates the rules to [RosterPreflight](app/src/main/java/com/example/custodescommand/core/domain/model/RosterPreflight.kt).
- [CustodesApp](app/src/main/java/com/example/custodescommand/ui/CustodesApp.kt) wires Navigation 3 destinations, and [AppContainer](app/src/main/java/com/example/custodescommand/core/AppContainer.kt) wires repositories and initializes the offline catalog.
- [Domain code](app/src/main/java/com/example/custodescommand/core/domain) holds points calculations, rules, and Game Mode assembly. [Room](app/src/main/java/com/example/custodescommand/core/data/local) stores rosters and imported catalog data. [Bundled JSON](app/src/main/assets/rules) supplies versioned reference data.

## 1. Search a rules reference

**In the app.** [CoreRuleRepository.search](app/src/main/java/com/example/custodescommand/core/rules/CoreRuleRepository.kt) normalizes the query, filters by category, and looks for a substring across searchable fields. `any` stops at the first matching field of each rule, while `filter` visits the entire rule list to return every matching rule. This is a linear scan in the number of rules, plus the work of normalizing and searching the text. Try searching for a phrase from an expanded rule description rather than its title. [DatasheetScreens](app/src/main/java/com/example/custodescommand/feature/datasheets/DatasheetScreens.kt) uses the same scan pattern for case-insensitive substrings in unit names and categories.

**Exercise.** Build a list of normalized unit names sorted by the same comparator used for lookup. Use binary search to find an exact name or a lower-bound search to find the first result for a prefix. On a random-access list, finding the lower bound uses O(log n) key comparisons and collecting k matching entries costs O(k) additional visits. A query such as `guard` can match text in the middle of a name, so the existing substring search still needs its scan or a different index.

## 2. Sort Game Mode data and preserve roster order

**In the app.** [GameModeAssembler](app/src/main/java/com/example/custodescommand/core/domain/model/GameModeAssembler.kt) uses Kotlin's `sortedBy` and `sortedWith`. For equipped wargear, it compares model index first and item name second. For stratagems, it compares detachment name first and rule name second. These are stable library sorts. Equal keys keep their input order. Budget O(n log n) comparisons for general comparison sorting.

**Exercise.** Sort a fixture with equipment keys `(2, Spear), (1, Shield), (1, Blade)`. The expected order is `(1, Blade), (1, Shield), (2, Spear)`. Then trace [RosterRepository](app/src/main/java/com/example/custodescommand/core/data/repository/RosterRepository.kt) and [PointsCalculator](app/src/main/java/com/example/custodescommand/core/domain/service/PointsCalculator.kt). The repository loads units in saved position order. The calculator walks that order and counts occurrences by datasheet ID, so reordering units before pricing can change which points tier each squad receives.

## 3. Compare a binary search tree with a database index

**In the app.** [ReferenceDao](app/src/main/java/com/example/custodescommand/core/data/local/dao/ReferenceDao.kt) queries points tiers by unit ID and orders them by model count and occurrence. [ReferenceEntities](app/src/main/java/com/example/custodescommand/core/data/local/entity/ReferenceEntities.kt) declares a unit-ID index for the table. SQLite implements database indexes with B-trees, which can have multiple children per node. The Kotlin app has no custom binary search tree. The existing [PointsCalculator](app/src/main/java/com/example/custodescommand/core/domain/service/PointsCalculator.kt) scans the loaded tiers for each squad and checks that exactly one interval matches.

**Exercise.** Group tiers by `(unitId, modelCount)` and build a balanced binary search tree for each group, keyed by `fromOccurrence`. Find the greatest start at or below the requested occurrence, then check the upper bound. For k tiers in a group a balanced tree uses O(log k) comparisons per lookup. Validate overlapping ranges up front to preserve the current ambiguity check. Test gaps, inclusive endpoints, and the open-ended final range. Compare the tree with a sorted list and a binary search. The same lookup fits either structure, and a sorted list is simpler for a small catalog that is loaded as a snapshot.

## 4. Use a priority heap for a shortlist

**In the app.** [GameModeStratagemsV31](app/src/main/java/com/example/custodescommand/feature/gamemode/GameModeStratagemsV31.kt) selects a phase and calls [GameStratagemGrouping.forRoster](app/src/main/java/com/example/custodescommand/core/domain/model/UniversalStratagems11.kt) to build the visible groups. The current screen displays the full filtered groups with sorted entries. It has no priority queue.

**Exercise.** Build a separate practice function to return the three cheapest stratagems from the visible candidates. Use a Java `PriorityQueue` with the ranking reversed so the worst retained candidate is at the root. Define the ranking by CP cost, then name, then a stable fixture ID so ties are reproducible. Insert each candidate and remove the root whenever the size exceeds three. Sort the retained entries by the original ranking before displaying them because heap iteration does not return sorted order. For n candidates and a limit k, this takes O(n log k) time and O(k) extra space for k ≥ 2. Compare the result against sorting all candidates and taking the first k. Include tests for ties, fewer than k candidates, and an empty phase.

For a hand trace, use a limit of two and feed in `(3, Shield), (1, Advance), (2, Counter), (1, Brace)`. Inserting Counter evicts Shield. Inserting Brace evicts Counter. The final sorted shortlist is Advance, then Brace.

## Run the project

Open the project in Android Studio with an Android SDK configured. From PowerShell, use the Gradle wrapper to build and run the local tests. The connected tests require an emulator or device.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```
