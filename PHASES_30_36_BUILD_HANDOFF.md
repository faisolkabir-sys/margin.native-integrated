# Margin 1.0.1 — Phases 30–36 stability candidate
Date: 6 December 2026. Base: supplied margin-native-debug-screenshot-menu(1) (1).zip.
Application ID and fixed signing configuration retained; version code increased 11 → 12.
This is an updated source archive, NOT a compiled or device-validated APK.

## Changes
- Phase 30: restore measured top/bottom/slider geometry on configuration changes; cancel stale animations, retain intentional fullscreen state, preserve panes/editor, adjust popup and undo position.
- Phase 31: drain accepted annotation mutations including callback-chained attachment changes; coalesce completion waiters until the save is stable; use regular ordering instead of high-priority save/quit conflict. Process-wide private notebook file ownership; await actual engine closure before page changes/rename. Activity destruction uses engine-owned shutdown coordination. Normal notebook exit goes through a final save. Atomic, validated same-directory full-save replacement for private notebooks; incremental saves remain for performance and undo history.
- Phase 32: save and create immutable verified PDF snapshots before the export picker or share chooser. Pending picker path saved through Activity state. Unique share file, SHA-256 readback for SAF export and shared mirror. Public copies use one process-wide serialized queue; failed mirror writes do not change the authoritative private notebook.
- Phase 33: preserve custom object text, commit notebook drafts before hide/switch/background/normal exit, except while external attachment picker is open; save status indicates pending/failure; retain explicit Cancel.
- Phase 34: enable existing four-mode smart callout scaffold in this test candidate. Manual anchor + second tap or drag for placement; no Art.places or automatic free-space cycling. No page-boundary snap or relocation; retain width during text expansion, manual Fit Text, lock, independent extra-anchor removal, compact Read/Edit/Style/Lock/More toolbar. Existing leader rendering, metadata and saved annotation appearances retained. Scrollable rounded preview with Edit action. Off-page material may be clipped by a PDF viewer.
- Phase 35: remove reserved gutter in all layouts, draw annotation-specific icons inside the displayed page right edge, group overlaps, keep marker positions tied to page-relative positions; no PDF scaling or relayout when toggling overlay. Margin Callouts avoid duplicate compact flag.
- Phase 36: source checks and ZIP packaging. Kotlin compilation and on-device testing blocked (Gradle 8.7 distribution is not locally installed; network is unreachable). Callout enabled for acceptance testing, not a validated release.

## Validation results
- 7/7 source-invariant tests passed: validation/check_stability_source.py.
- Lexical delimiter checks on five changed Kotlin files passed; drawable reference checks passed.
- Attempted ./gradlew :app:assembleDebug --offline twice. Both stopped at wrapper download with java.net.SocketException: Network is unreachable.
- No Kotlin compiler/Android SDK locally available. No APK was generated. No repository push or publication.
- These source-only tests do not demonstrate runtime behaviour or prove data loss is resolved.

## Required device acceptance
1. Rotate portrait/landscape in reading, annotation, fullscreen, with keyboard, floating/docked notebook, horizontal/vertical slider. Verify no disappearing dock, no reading-position jump and toolbar restoration.
2. Enter short/long notebook text, ink, images, links, edit existing objects, immediately hide, close, switch, return to Library, background, recreate. Verify reopened content. Explicit cancellation must not save.
3. Export immediately after edit and during active autosave; open result in another PDF reader; compare visible content and annotations. Verify share files and external storage mirror; revoke SAF access and confirm clear local-vs-mirror error.
4. Rename and add/delete notebook pages; reopen same ID and ensure PDF content is preserved. Simulate write failure; verify prior PDF/recovery candidate survives. A forced OS kill before pending writes finish can still lose unsaved work.
5. Create classic, margin, popup and multi-anchor callouts; place manually near each edge, move/resize/lock, add/remove anchors, change style, read long content, save/reopen/export. Check code flag and release only after actual acceptance. Standard PDF APIs expose a primary connector; additional connectors use Margin metadata/appearance and are not guaranteed externally editable.
6. Verify marker size, grouping and hit detection in scroll/single/spread/cropped modes with pinch zoom and fullscreen. No artificial sidebar for markers, including on phones. Very narrow/no-blank-margin PDFs necessarily overlay the page.
7. Compile in configured Android environment with Gradle 8.7, SDK 34 and MuPDF dependencies; install update over the original (same application ID/signing). Retain a backup of real user notebooks during testing.

## Build command
./gradlew --no-daemon :app:assembleDebug
Existing GitHub workflow is retained unchanged. Pushing to its configured main/master branch can trigger publication; no push was performed.
