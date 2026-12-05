# Margin native — Phases 23–29 consolidated implementation handoff

Date: 5 December 2026. Version code 12; same package, version name and fixed existing debug signing configuration.
Base: supplied margin-native-debug-screenshot-menu(1) (1).zip, unchanged original. Source revision only, not an installable APK. This report supersedes the status in MARGIN_COMPLETE_HANDOFF.md and the proposal checklist.

## Integrated changes
| Area | Source implementation |
|---|---|
| Notes | Shared rounded read-mode popup for sticky notes even without attachments, bounded independent scrolling for long text, selectable styled text, replies and attachment/link chips, edit, overflow and close; drag and resize. Existing picture navigation and zoom retained. Invalidation tracks content/style and replies. |
| Editor | Compact Aa / Attach / More groups, one expanded group at a time, separate formatting rows and font options; fixed Done and Cancel below scrollable content; live editor width and keyboard-aware height. Selection-aware bullet operations, continuation, indentation, hanging wrap. Existing note categories, icons, links, file/image sources and save/cancel paths retained. |
| Responsive layout | Measured 52dp dock capacity with excess commands in More, responsive More columns, reachable fixed strip/panel close, bounded windows and floating fallback below 620dp. Existing configured action order and docking preference retained. Both PDF panes account for fullscreen margin markers. |
| Window and motion | FloatingWindow shares 16dp rounded styling and clamped geometry; UiMotion provides property transitions, Smooth/Fast/Off plus system animation-off handling. Note preview/editor, floating Notebook, contextual bar, navigation panel, PDF tab and dock changes use short transitions. Toolbar transitions use translation. Floating Notebook and explicit popup close fade out; actual drag/resize remains direct. |
| Reading continuity | Relayout snapshots PDF coordinates and restores reading point, retains existing rendered bitmaps during resize while new sharp render requests run; cancels obsolete jobs and patches. Notebook live text follows page geometry and stays clipped within its pane. |
| Notebook data | URI-based book associations, explicit legacy chooser instead of silently binding identical-name books. Filename.pdf naming with collision suffixes, optional subject folder. Shared storage hierarchy Margin/Notebook/[Subject]/Filename.pdf. Staged shared-storage copy verified with SHA-256, backup and restore path for prior managed copy. Local PDF remains authoritative, legacy files are not discarded. Removed unused notebook text/picture export routes and implementations; PDF export/share retained. |
| PDF links | Native PDF link markers grouped alongside annotation markers, explicit tap follows native link listener, no synthetic editable annotations. |
| Callouts | Existing classic/margin/popup mechanisms retained; anchor placement captures original object before changing tools, individual extra-anchor deletion, lock guards for geometry operations, independent border color/width metadata with legacy defaults. New callout creation remains gated until validated. |

## Source files changed
ReaderActivity.kt, PageScrollView.kt, Notebooks.kt, Art.kt, Viewer.kt, Store.kt, SettingsActivity.kt; new shared FloatingWindow.kt, UiMotion.kt, BulletLayout.kt. app/build.gradle increments versionCode to 12. tests/source_checks.py, SOURCE_CHECKS.log and BUILD_ATTEMPT.log included. No deliberate change to underlying PDF-engine API, application ID, original uploaded archive, or GitHub publication workflow.

## Verification and build outcome
- Source check script passed: 82 XML resources parsed; 65 drawable references resolved; 18 Kotlin source files inventoried.
- Simulated available-width dock capacity at 280, 320, 360, 393, 600, 620, 800 and 1280dp; 120 floating-window bounds cases passed. These are mathematical source-level checks, not UI instrumentation.
- Attempted ./gradlew :app:assembleDebug and retried --offline :app:assembleDebug. Wrapper could not download Gradle 8.7: java.net.SocketException: Network is unreachable. No local Android SDK or Gradle/Kotlin installation was detected. Final attempt exit status 1, before Kotlin compilation. No APK was generated and no release published.
- Compile on an Android SDK 34 / JDK 17 environment with Gradle and MuPDF dependencies accessible, then install signed debug APK on test devices. Existing GitHub workflow includes automatic prerelease publication; use a local build or non-publishing CI for validation first.
- Expected debug output: app/build/outputs/apk/debug/app-debug.apk (not present in this archive).

## Acceptance gates and remaining risks
1. Actual Kotlin compilation and runtime testing are mandatory; source changes are NOT yet release-ready.
2. On 280/320/360/393dp phones and 600/620/800dp portrait tablets, rotate, use split screen, and show keyboard. Scroll long notes, select/copy text, open every attachment action, edit and cancel, verify footer and controls remain reachable. On Fire HD 10, test portrait and landscape.
3. Rapidly toggle fullscreen, Notebook, dock/float, panel, tabs, and note preview. Check no jumps, stale bitmap, leaked windows or flicker; check reading anchor at fit and zoom levels. Motion is property-based; no continuous animated viewport width or guaranteed smoothness has been validated.
4. Test bullets mixed with styled runs, empty bullet exit, selection across lines, font change and saving/reopening; exact hanging indentation at mixed font sizes requires device verification.
5. Create identically named books from different URIs, migrate a legacy notebook by explicit selection, test duplicate names and optional subject folders. Test scoped-storage provider with no rename support, interruption after backup, failed permission and disk full. Private PDF remains authoritative. Provider compatibility is not established.
6. Test source linking, PDF links inside/outside document, notes and files, independent crop templates, magnifier, masking (not secure redaction), ink/annotation undo and save/reopen. Preserve original documents and test with copies.
7. Test existing callouts for lock, anchor addition/deletion, margin/popup render, custom border appearance, save/reopen and external PDF viewers. Creation switch CALLOUT_UI_ENABLED remains false intentionally; enable only after acceptance. External editability is not guaranteed.
8. Verify animation timings, cancellation, accessibility and all existing settings across devices. Do not treat source checks as evidence of device performance or full regression coverage.

## Build locally
From extracted archive root, with SDK/Java/Gradle requirements satisfied:
    chmod +x gradlew
    ./gradlew --no-daemon :app:assembleDebug
    python3 tests/source_checks.py

Keep baseline source and local test PDFs backed up. The archive is a single integrated source candidate, not a claim that all validation or release gates are passed.
