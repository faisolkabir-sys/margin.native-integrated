# Margin 1.0.2 — Phases 37–44 annotation redesign

**Status:** integrated source candidate, 2026-12-06. Not a compiled or device-certified release.
**Baseline:** Margin-1.0.1-Phases-30-36-source.zip.
**Application:** com.margin.reader. Version code 13, version name 1.0.2. Existing debug signing configuration retained.

## What changed

| Phase / area | Implemented source changes |
|---|---|
| 37 — Retire callouts | Removed creation and note-conversion entry points, hid callout preferences/default menu options, disabled callout-specific view modes and direct editing. Existing PDF appearance and shared object schema remain readable rather than rewriting documents; legacy rendering/metadata code is still present. |
| 38 — Annotation palette | Independent rounded overlay; top, bottom, left or right position; active tool indication; small-screen overflow; pen, freehand marker, text marker, eraser, shapes, masking, undo and redo. Favorite pen style stores width, opacity and color; migrated older style records with defaults. Tap an active favorite for properties; long-press removes it. |
| 39 — Context actions | Compact text-selection actions, explicit highlight color menu and width-aware overflow. Selection does not force the reading controls open. Contextual annotation menus retain existing actions and scrolling when necessary. |
| 40 — Input | Automatic, stylus-only and both-input modes; active pen pointer ownership during an annotation stroke; hardware eraser contact; stylus-only L capture in Gesture mode (start on blank page area, vertical then horizontal); optional three-finger vertical swipe toggles notebook in reading mode. Both new gestures are off by default. |
| 41 — Reading/editing notes | Scrollable, selectable annotation preview with explicit Edit, source links, attachments, replies and image viewing. Notes and text boxes use read-first selection; typewriter direct typing retained. Grouped Aa / Attach / More editor, keyboard-aware text height, persistent Done and Cancel controls. |
| 42 — Floating surfaces | Shared rounded palette/window styling, notebook floats on narrow windows and supports docking on wide windows, existing notebook links and drag/drop retained. |
| 43 — Motion | Opening/reveal and reading-bar transitions respect Smooth/Fast/Off plus system animation disable. Some close actions remain immediate. |
| 44 — Integration | Version update; existing native MuPDF pipeline, PDF saves, notebook snapshot/export and source-link pathways retained. Updated source regression suite and device checklist. |

## How to try

1. Open a PDF, choose Pen from the bottom dock, and tap the active tool for its properties.
2. Select width and opacity, then save a favorite. Tap a different favorite to switch; long-press one to remove it.
3. Settings → Annotation input: choose Auto, Stylus only, or Both; palette position and motion are in the same section.
4. In Gesture mode, use a pen to select text by underlining; the contextual menu provides markup, copying and other actions. If enabled, start an L stroke in a blank area and draw the vertical leg, then horizontal leg to open the existing crop workflow.
5. In ordinary reading mode, if enabled, swipe three fingers vertically to toggle the notebook. Use the normal notebook button otherwise.
6. Tap a note or text box to read it. Tap Edit for authoring; Aa, Attach and More expose the respective control groups.

## Validation actually performed

- 12/12 Python source-invariant checks passed, including previous save barrier, verified snapshot export, atomic full save/close, rotation geometry, no reserved PDF gutter, and resource references.
- Parsed 82 XML resources/manifest files with Python's XML parser.
- No Android compilation, emulator, stylus latency measurement, device screenshot review or APK installation performed. The environment has Java but no installed Gradle/Kotlin/Android SDK. The baseline wrapper attempt also could not reach the Gradle distribution host.
- Source checks are assertions about source structure; they are not a runtime or compiler verification.
- No GMS dependency was added (the source retains the existing MuPDF Android dependency). Android-compatible HarmonyOS must be tested on the actual MatePad and OS version; this is not a HarmonyOS NEXT native application. Proprietary M-Pencil double-tap and pressure/tilt APIs were not integrated.

## Build and acceptance gate

Use your normal build environment, with Gradle 8.7, Android SDK 34 and Java 17, including the existing MuPDF repository configuration. Run:

```bash
python3 validation/check_stability_source.py
./gradlew :app:assembleDebug
```

Do not treat this as a release until these device checks pass:

| Priority | Acceptance check |
|---|---|
| P0 | Compile, install as an update to 1.0.1 without clearing data. Open existing PDFs/notebooks. |
| P0 | Write ink and create text markup, rotate immediately, close/switch tabs, reopen: verify no annotation loss; run undo/redo and notebook export. |
| P0 | On a backed-up copy of a PDF containing legacy callouts, verify the old appearances remain intact and authoring controls do not appear. |
| P0 | On a Huawei MatePad Android-compatible OS and an ordinary Android tablet, verify finger scroll/pinch and pen strokes, touching palm before/during a stroke, pointer-up/cancel, hardware eraser, auto mode and finger-only fallback. |
| P1 | Check palette anchors and overflow on portrait/landscape, narrow phone, split-screen, reduced window sizes, and font scaling. Verify visible controls remain reachable. |
| P1 | Check notes with long text, inline links, multiple pictures/attachments/replies; close/reopen, edit and cancel; verify keyboard and preview bounds after rotation. |
| P1 | Verify L capture and three-finger swipe both enabled/disabled, including failure to trigger during normal scrolling/zooming or handwriting. |
| P1 | Open/dock/float notebook, send excerpt/screenshot to notebook and navigate source links in both directions; verify focus, return to source, reopen and persistence. |
| P2 | Check normal/fast/off animation and system animator scale zero, dark mode, 60/120 Hz displays and extended reading sessions without GMS. |

## Main source files

- ReaderActivity.kt — palette, context, note preview/editor and notebook presentation
- PageScrollView.kt — pointer ownership, input routing and new optional gestures
- Store.kt / SettingsActivity.kt — persisted configuration and presets
- AnnotationToolbar.kt / InputController.kt / FloatingWindow.kt / UiMotion.kt — reusable helpers
- PdfEngine.kt — removes obsolete callout conversions; reuses same annotation persistence
- validation/ — source regression scripts and logs

## Scope boundaries

This candidate is deliberately not a separate new PDF engine, new document format, native HarmonyOS NEXT port, proprietary M-Pencil SDK integration, or complete rewrite of all Android UI. Legacy callout fields/appearance handling are retained solely to preserve existing file content; full physical deletion of all callout code is not represented as completed. Application behavior and animation performance remain subject to the acceptance gate above.
