# Custodes Command - Agent Instructions

> Project: offline-first Warhammer 40,000 Adeptus Custodes management app for Android.
> Ruleset: 11th edition. Working language for code and UI: English.
> Documentation baseline: 2026-11-26, based on the newest project materials available to this agent.
>
> **Status qualification:** Lesson 33 is the latest documented development patch, **not a verified compiled release**. The full Android Studio checkout was not provided with these source materials. Inspect the actual repository before changing code and never assume a patch has already been integrated.

## 1. Mission

Maintain and extend **Custodes Command** without breaking its existing roster builder, datasheet reference, detachment management, offline rule reference, game mode, miniature photos, or points calculations.

Prioritize accurate 11th-edition rules and point values, fast tabletop reference, offline access, reliable saved data, and small merge-safe code changes. This is an existing app; **do not rewrite it or start a new project** unless explicitly requested.

## 2. Current technical baseline

The latest documented architecture uses:

- **Android / Kotlin** with **Jetpack Compose** for UI.
- **Navigation 3** for in-app navigation.
- **MVVM**, ViewModels, and **StateFlow** for presentation state.
- **Room** for persistent roster and related application data (latest known schema baseline: **v8**; verify the actual checkout before changing it).
- **Versioned local JSON assets** for rules and reference material. The rules/reference UI must work offline.
- Android resource drawables and user-owned miniature photos for visual presentation.
- Gradle builds driven from the repository's existing wrapper.

Reuse current packages, repository classes, composables, dependency injection/container patterns, entities, and tests. Do not introduce a second navigation stack, persistence layer, global state system, or network dependency for data that is already stored offline.

## 3. What counts as the latest version

### Latest documented work

**Lesson 33 - Detailed Offline Core Rules** is the newest identified work package. It expands the **81 existing 11th-edition Core Rules entries** into independently useful, concise descriptions with:

- `WHEN`: relevant phase or trigger.
- `EFFECT`: what the rule does.
- `IMPORTANT`: restrictions, exceptions, and practical considerations.
- `EXAMPLE`: optional concrete use case.

Its integration targets are:

| File / component | Current intended responsibility |
| --- | --- |
| `app/src/main/assets/rules/core_rules_11ed_quickref_v1.json` | Current 81-entry offline Core Rules asset; **retain filename** when replacing contents. |
| `core/rules/CoreRuleRepository.kt` | Data model, JSON parsing, and search, including optional detailed fields with safe defaults. |
| `feature/reference/RuleQuickPopup.kt` | Shared, scrollable detail popup for rules and weapon abilities. |
| `feature/reference/CoreRulesScreen.kt` | Searchable reference list covering the detailed rule fields. |
| `DetailedCoreRulesV33Test.kt` | Android instrumentation regression test for the detailed rules integration. |

These package-relative paths are from the Lesson 33 patch instructions. Resolve them under the **actual** `app/src/main/java/...` package tree, not a guessed alternate source root.

Lesson 33 should **not** require changes to `CustodesApp.kt`, ViewModels, Navigation 3, Game Mode, Room, or the points system. Do not change these as a side effect of integrating the detailed rules.

**Lesson 32 - Game Mode / mission reference** is the immediately preceding documented behavior: manually accessible game-mode header, offline mission/objective reminders, and the existing 81-item searchable Core Rules reference. Preserve its completed behavior when applying Lesson 33. The newer detailed rules are a refinement, not a replacement for navigation or mission tracking.

### Supersession policy

1. Open the real repository and examine its current branch, code, tests, asset version metadata, and latest commits **first**.
2. Prefer the newest **integrated, working** implementation over an older lesson, sample, patch ZIP, snippet, or README.
3. When working from patch materials, apply only the newest non-superseded changes needed for the task. **Merge** them with current code; never replace a more complete current file with an older example.
4. Earlier lessons (including Lesson 7/8 integration samples and the Lesson 13 navigation example) are **historical context**, not authoritative drop-in source code.
5. Avoid silently reverting fixes delivered after the last available example.
6. If integration status is uncertain, state that uncertainty clearly. Never report a build, test, migration, or patch integration as successful without actually running/verifying it.

## 4. Source-of-truth policy for game data

Use **only the latest edition and source version applicable to the user request**. Do not merge old 10th-edition material, 2025-26 mission assumptions, older points tables, or outdated historical lesson data into an 11th-edition feature.

### Attached authoritative working inputs

| Working source | Use | Notes |
| --- | --- | --- |
| `11th edn - Custodes.pdf` | 11th-edition Adeptus Custodes rules, detachments, datasheets, keywords, abilities and wargear. | **30 photographed pages**; read the visible pages directly when exact wording matters. A guessed text extraction is not authoritative. |
| `Current-MFM-points-for-custodes.txt` | Current user-provided Adeptus Custodes points data. | Header identifies **v1.6**. Contains unit-size pricing, selection-order tiers, enhancements, and Legends entries. |
| `mission_sources.md` (latest identified mission source ledger) | 11th-edition Chapter Approved **2026-27** mission tracker provenance and scoring requirements. | Ledger last documented Oct 23, 2026; validate newly proposed rule changes against official updates. |
| Official 11th-edition Core Rules / Warhammer Community downloads | Rule verification, errata and event updates. | Consult when verification is requested or needed for a rule change; record document/date/version. |

The named attachments may be available only as project reference materials, not as physical files in the checked-out repository. **Check paths before attempting to read them from disk.** Do not hardcode an absolute path into the application.

A rules change must record its provenance (source filename/URL, edition, version/date, and where applicable scanned source page). Distinguish source wording from your own short tabletop paraphrase. If exact text is unreadable or two sources conflict, flag it instead of fabricating a definitive rule.

### Current 11th-edition boundaries

- Treat the provided **MFM v1.6** as the working points snapshot until the user provides or approves a newer source. Do not silently replace it with older published numbers.
- Apply enhancement prices and per-detachment eligibility from the same rules/version context, not from historical sample lists.
- Preserve distinctions between regular units, **Legends**, and any source-specific restrictions; do not accidentally treat them as interchangeable.
- Do not import the Chapter Approved **2025-26** mission package into the 2026-27 mission feature.
- The mission tracker stores **names, player selections, scores, and notes**; it does **not** embed/reproduce full copyrighted mission-card text. Keep external references for checking exact card conditions.

## 5. Points and army construction: correctness is non-negotiable

**Points are not a single fixed number per datasheet.** The supplied v1.6 file includes:

- Legal **model-count choices** with their own listed costs.
- Pricing tiers based on how many units of the **same datasheet** have already been selected (first, first-to-second, third-plus, fourth-plus, etc.).
- Leaders, detachments, enhancements, and special wargear/upgrade costs.
- Some separate profiles/variants with different points (e.g., distinct Venatari or Aquilon weapons).

Implement selection-order pricing as **derived roster state**, not a permanently stored flat `unit.points` copied from a selection menu. When the user adds/removes a unit, changes its size, duplicates it, or reloads a roster, recompute all relevant tier prices and totals from the active versioned points table. Keep the deterministic ordering consistent with existing roster semantics; if selection order is not persisted, inspect how the current app defines it before changing calculations.

Concrete **v1.6 regression examples** from the provided source:

| Datasheet | Earlier selections | Later selections |
| --- | --- | --- |
| Allarus Custodians, **2 models** | 1st/2nd: **180 pts** | 3rd+: **210 pts** |
| Allarus Custodians, **3 models** | 1st/2nd: **270 pts** | 3rd+: **300 pts** |
| Custodian Wardens, **2 models** | 1st: **200 pts** | 2nd+: **230 pts** |
| Custodian Wardens, **3 models** | 1st: **295 pts** | 2nd+: **325 pts** |
| Shield-Captain, **1 model** | 1st: **180 pts** | 2nd+: **200 pts** |

These are test fixtures for v1.6, **not hardcoded permanent rules**. Future point changes should normally update versioned source data and associated tests rather than scattering numeric edits throughout UI code.

Validation should use the current rules for legal quantities, permitted attachments, unit variants, leaders, enhancement conditions and roster limits. Do not infer eligibility from names alone.

## 6. Existing features to preserve

### Rosters and datasheets

- Roster creation/editing, list and detail views, point-limit/progress display, selected unit profiles, and saved rosters.
- Detailed datasheets with weapons, weapon-ability chips, abilities, source-page navigation, and existing miniature-photo override behavior.
- Separate detachment browsing/detail and roster-associated detachment management; do not assume every detachment is a Shield Host.
- Saved data across app restarts and upgrades. Never wipe or reset Room just to make an updated rules asset appear.

### Rules UX

- The Core Rules view supports practical search across titles and expanded `WHEN`/`EFFECT`/`IMPORTANT`/`EXAMPLE` text.
- Opening a rule should show **specific tabletop instructions**, not vague thematic summaries.
- Weapon ability chips such as `[ASSAULT]` and `[BLAST 2]` remain tappable in **Datasheets and Game Mode**, using the existing shared rule-popup behavior.
- The popup must vertically scroll on small displays and keep its Close action accessible.
- Preserve stable rule IDs, existing pop-up call signatures, and backward-compatible parsing for entries without all optional fields.

### Game Mode and missions

- Keep Game Mode independent from requiring a network connection at the table.
- Preserve the manual game-mode header and mission/objective quick reminders.
- Preserve tracked player choices, points, and notes; don't turn the tracker into a full reproduced card deck.
- The last documented 2026-27 mission scoring logic uses up to **45 primary VP**, **45 secondary VP**, and **10 Battle Ready VP**, with 15 VP per battle round caps for primary and secondary; recorded October Event Companion guidance distinguishes end-of-battle scoring from per-round caps. Review exact update/version before changing these calculations.
- The documented CP / tactical-secondary timing is sourced from `mission_sources.md`. Do not rewrite timing based on old-edition assumptions.

### Artwork / photography

- Maintain the existing global `CustodesAppBackdrop`, not a roster-specific replacement for every page.
- `cc_hero.webp` is the fallback hero artwork when a Shield Host is absent, unknown or ambiguous.
- Shield Host-specific art is resolved using the already-observed Shield Host ID via `shieldHostHeroDrawableId(...)`; **do not add a new persisted field solely for artwork**.
- Roster list art and the army-points hero use the **same resolver**; separate rosters can display different host art.
- The six known artwork resource names are `cc_hero_shadowkeepers`, `cc_hero_solar_watch`, `cc_hero_aquilan_shield`, `cc_hero_dread_host`, `cc_hero_emissaries_imperatus`, `cc_hero_emperors_chosen`.
- Preserve a user's photographed-miniature images ahead of generic unit artwork; don't modify photo storage or photo-to-unit lookup incidentally.
- Respect existing Android drawable names and avoid duplicate resources differing only by `.webp`/`.png`.

## 7. Code-change practices

1. **Inspect before editing:** locate the actual classes/composables and record the files you will touch. Verify versioned assets and schema version before coding.
2. **Make one cohesive change:** minimize diff size and preserve callbacks, signatures, public models and navigation routes unless the feature specifically requires an intentional change.
3. **Keep layers separate:** reference parsing in repositories, persistence in Room/data layer, view state in ViewModels/StateFlow, and presentation in Compose.
4. **Prefer data changes to branching code:** model rule text, unit sizes, price tiers and enhancement costs explicitly in versioned data rather than hardcoding UI conditionals.
5. **Maintain compatibility:** optional JSON fields must have defaults, old saved rosters must reopen, and a mere rules asset update must not trigger Room migrations or re-import resets.
6. **Preserve offline behavior:** do not add runtime calls to Wahapedia or other third-party websites as required prerequisites for rendering stored datasheets or rules.
7. **Treat source assets as fallible:** photographed PDF pages can be blurred/cropped; audit uncertain or missing source values and surface their status in data maintenance rather than inventing profiles.
8. **Keep UI practical:** short, scannable rule explanations; visible costs; consistent selected-unit totals; accessible interaction targets and scrollable sheets/dialogs.
9. **Avoid unrelated changes:** no unrequested refactors, package renames, navigation rewrites, Room schema bumps, or updates to art unrelated to the task.
10. **Respect licensing:** use concise independent rules summaries and source links; don't wholesale republish official card text or whole paid-book pages within the app.

## 8. Testing and verification

Use the checked-out repository's actual Gradle wrapper. Known Windows commands:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Run the applicable checks, and **report which ran and which could not run** (an instrumentation test requires a connected emulator/device). Do not confuse successful file generation with successful integration or compilation.

Minimum acceptance checks after relevant changes:

- **Rules:** Battle-shock popup has detailed sections; Benefit of Cover reflects the **11th-edition BS penalty**; search finds new detailed text.
- **Ability chips:** `[ASSAULT]` / `[BLAST 2]` still open the shared explanation in Datasheets; Game Mode equipped-weapon chips also work.
- **Small screens:** popups scroll, Close button remains usable.
- **Points:** add first/second/third Allarus units, vary sizes, remove a selected unit, and confirm tier repricing and totals; test a datasheet using a different tier cutoff (e.g., Wardens).
- **Persistence:** save/reopen a roster; retain units, miniature photos, points and associated detachment; do not wipe Room.
- **Navigation:** roster -> datasheet -> reference/source pages -> back; detachment screens and Game Mode still navigate correctly.
- **Visual regression:** host art remains per-roster, non-host rosters use fallback, photos keep precedence, points hero remains legible.
- **Missions:** scoring caps and existing mission selections remain valid under the active documented 2026-27 format.

Add/adjust automated tests whenever rules, parsing or points calculations change. If the app cannot compile from the files available to the agent, provide exact integration paths and a truthful *not compiled here* status.

## 9. Expected delivery for every coding task

Return a compact, merge-safe handoff:

1. **What changed** and why it is relevant to the latest integrated state.
2. **Files added/modified**, with repository-relative paths.
3. **Data/version provenance** for any rules or points changes.
4. **Build/test results**, including skipped checks and known limitations.
5. **Integration instructions** for any patch not directly made in the live working repository.

When producing whole-file replacements, base them on **the latest actual original file**, not on a stale snippet. When exact originals are unavailable, provide targeted edits and identify which files must first be inspected.

## 10. Explicit out-of-scope assumptions

Do **not** assume that a historical lesson ZIP is the current runnable project, that Lesson 33 already passed compilation, that an older MFM points set is current, that all datasheets share a flat price per model, that source PDFs have reliable selectable text, or that a previous 10th-edition or Chapter Approved 2025-26 mechanic still applies.

**First action for a new agent:** inspect the checked-out project, confirm which Lesson 33 pieces are integrated, identify the active rules/points asset versions, and then make the smallest safe change for the user's request.
