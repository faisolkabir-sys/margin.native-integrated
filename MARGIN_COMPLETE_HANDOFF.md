# Margin Android — complete development handoff
**Date:** 5 December 2026 (Bangladesh)
**Revision:** Responsive phone/portrait stabilization and note-reader/editor revision, Phases 23–25.
**Base:** margin-native-debug-screenshot-menu(1) (1).zip (identical to the other supplied archive); SHA-256 6db6c014e828fb5b75349c3a9581650234fa2651e60aee58157e801d07122764.
**Architecture:** Kotlin, conventional Android Views, MuPDF fitz 1.28.5, Android compile/target SDK 34, min SDK 22, Java/Kotlin target 17. Preserve ordinary PDF annotations and PDF notebooks. No Git push or publication authorized.

## Current governing design
- Preserve Margin's distinct warm-paper/teal design, with lightweight rounded floating windows (16 dp radius, 1 dp border, safe 12 dp screen clearance), compact headers, resizable annotation previews and floating/docked Notebook.
- Remove secondary floating PDF viewer, Notebook picture/text export and share-text menu actions only; preserve annotation images, attachments, selection copy/share and Notebook PDF export/share. Keep basic controls immediately reachable on phones and portrait tablets.
- New Note icons: 40 PDF points. Crop: non-destructive independent odd/even normalized templates, across the document; retain legacy crop reads. Main PDF touch may hide floating Notebook, configurable. Fullscreen hides top/bottom bars, page slider and marker gutter; preserve reading coordinates.
- Note reader: tap to show complete scrollable text (no eight-line limit), selectable text, attachments/replies/links, explicit Edit, More, Close. No auto-navigation. Editor: Aa, Attach, More, and fixed Done/Cancel; no functionality intentionally removed. Existing rich text remains compatible.
- Smooth lightweight UI: 100–250 ms, Fast and Off options; respect system animation disable; immediate finger tracking for pen/drag/resize. Avoid rerendering the PDF on every animation frame. Shared animation and layout policies rather than duplicated UI.
- Smart Callout: Classic, Margin, Popup, Multi-anchor modes. Retain existing PDF FreeText and appearance streams; do not enable new-callout creation until acceptance. Mask pen is editable ink, **not** secure redaction.

## Phases 1–22 inherited status (source only; not acceptance tested)
| Phase | Status |
|---|---|
| 1 | Contextual selection toolbar implemented; phone overflow improvements continued here. |
| 2 | Notebook direct typing/live caret integrated. |
| 3 | Source-linked excerpt cards implemented. |
| 4 | Gesture selection/capture implemented; device gesture tests pending. |
| 5 | Secondary floating PDF viewer superseded and removed. |
| 6 | Masking pen implemented as editable ink. |
| 7 | Selected-page/symmetric crop superseded by phase 20. |
| 8 | Callout legacy support and gated creation. |
| 9 | Magnifier positioning, extended in 14. |
| 10 | Right gutter annotation markers, extended in 17. |
| 11 | Progressive initial PDF rendering, configurable batch 30–100; performance unmeasured. |
| 12 | Notebook editor raised over pane and coordinate tracking. |
| 13 | Literal bullet/indent controls, no structured lists or hanging indentation. |
| 14 | API 29+ larger 260x112 dp lens; API 28 default lens. |
| 15 | Move/resize/floating/docked Notebook; preferences. |
| 16 | Shared compact image/link popup; extended by this revision to all sticky notes. |
| 17 | Typed margin markers, group counts, selection; native PDF links still excluded from annotation record pipeline. |
| 18 | SAF synchronised public notebook copies with private authoritative local PDFs; extended by this revision. |
| 19 | Note size 40 points default. |
| 20 | Manual normalized odd/even crop editor. |
| 21 | Hide main reading bars, vertical slider, lateral gutter; both panes' marker visibility now coordinated. |
| 22 | Smart Callout metadata, existing callout editing, same-page anchors, compact modes; creation remains gated. |

## Phone and portrait discrepancy audit and changes in this revision
| Discrepancy | Source correction |
|---|---|
| Weighted dock shrinks every button as customization grows | ReaderActivity reflowDock: calculate visible capacity from measured width; 52 dp minimum tile budget, More remains present, extra configured actions retain order in More; rotation triggers recalculation. |
| Tool-strip Close and panel Close could scroll away | Fixed Close outside scrolling control strips. |
| Four-column More sheet too narrow on small phones | Adapt 2–4 columns to available dialog width. |
| Editor and note card width calculated once | Recalculate against live root width/height; bound editor extra panel and note reading card, fixed Done/Cancel. |
| Docked notebook may leave tiny PDF or Notebook | Require ~620 dp total width; automatic floating fallback without changing default. Docked pane width constrained to reserve usable PDF space. |
| Floating window extends to screen edges | 12 dp safe inset; bound popup positions/dimensions on layout changes; phone-friendly window minima; drag/resizing preserved. |
| Floating Notebook rectangle; raised window could obscure live text | Rounded clipped panel and appropriate z-order for live editor; clip live text to notebook page bounds. |
| Note only eight visible lines | Sticky note tap opens the shared preview even without attachments; scrollable full styled text and replies, text selection, link/file chips. |
| Many editing buttons simultaneously visible | Main groups Aa, Attach, More; mutually exclusive groups; advanced styles remain accessible; Done and Cancel outside horizontal scroll. |
| Settings button pair could overflow | Weighted Save favourite and Reset controls. |
| Marker state inconsistent when hiding bars | Coordinate main and Notebook margin marker visibility. |
| Notebook identity relies on legacy filename/size | Prefer stable document URI key; ambiguous legacy book notebook offered for explicit selection, not auto-associated. Subject notebooks still shared. |
| New filename/folder differed from request | Fresh copies use Margin/Notebook/[Subject]/Original PDF Name.pdf, collision suffix only when required. Existing private recorded files retained. |
| Shared mirror overwritten directly | Stage complete copy, compare SHA-256 readback, then promote by provider rename. Prior managed copy remains recoverable until promotion. Unsupported providers fail safely, local file remains authoritative. |
| Folder copy success toast falsely reported all success | Count individual failures, report local preservation. |
| Stale Notebook title after rename | Re-read stable ID before reopening and updating displayed title. |
| Old Notebook PNG/text export branches remained | Removed request codes and unused Activity pathways; unrelated image/text helpers retained. |
| UI animations spread through reader | Added UiMotion.kt; Smooth/Fast/Off store preference and settings segment; opening popup, editor, Notebook, panel, existing bar transitions use cancellable short property animations. |

## Files modified
- app/src/main/java/com/margin/reader/ReaderActivity.kt
- app/src/main/java/com/margin/reader/Notebooks.kt
- app/src/main/java/com/margin/reader/SettingsActivity.kt
- app/src/main/java/com/margin/reader/Store.kt
- app/src/main/java/com/margin/reader/UiMotion.kt (new)
- This handoff (copied into root of final ZIP). Historic plans and reports remain provenance; this handoff supersedes conflicting historical requirements.

## Outstanding work and validation gates
This is a first source-integrated pass, not a tested release.
- Complete shared floating geometry/transition controller extraction; implement cancellation-safe close and dock/undock transitions, stable PDF viewport snapshot/anchor restoration, tab crossfade, panel and contextual-toolbar transition polish. No guarantee of 60 FPS or exact pixel preservation yet.
- Note editor advanced panel may need tighter height budgeting in landscape IME, proper font-scale layout, automatic collapse on resumed typing, accessible icon labels, and improvements to structured bullets. Existing font and formatting options retained as supported, not new underline/list semantics.
- Test live inline clip bounds while typing at edges, scrolling, pinch, keyboard opening/closing, rotating and resizing. Make sure text isn't visually clipped at the caret or touch-intercepting the main PDF.
- Ensure all selection, dock, popup and navigation actions remain reachable under large system text size, split-screen, 280–600 dp portrait windows and multiple selected tools; validate no stale callback or reflow during repeating interactions.
- Android built-in magnifier fallback, crop rendering, legacy callout read/save, callout lock protection, individually removable anchors, full border styling, optional cross-page anchor design, native link marker implementation remain open. Do not enable CALLOUT_UI_ENABLED.
- SAF stage/rename requires provider-specific device tests including local internal/SD and cloud providers, collisions, interrupted sync, old backups, permissions and version races. Unsupported rename must not truncate existing copies. Legacy unknown folder mirror retained rather than deleted. Verify sync executor lifecycle and multiple simultaneous saves on device.
- No existing user files modified by this source revision. Private working PDF remains authoritative; never destroy old notebooks during migration.
- No Git remote configured in this ZIP workspace. Build with the provided wrapper (debug variant): bash gradlew :app:assembleDebug. APK expected in app/build/outputs/apk/debug only if successful.
- Do not describe an APK as built or device-tested without actual evidence.

## Acceptance test matrix
1. Phone widths 280, 320, 360, 393 dp; portrait tablet 600, 620, 800 dp; landscape tablet 1280 dp. Default and maximally configured dock: More accessible, labels readable, no action lost.
2. Rotate with Note, Notebook, side panel, editor, keyboard, long selection; inspect safe insets, header and fixed action buttons. Compare PDF page/offset/zoom before and after.
3. Long note 50+ lines, multiple replies, images, attachments and links: read and scroll without edit, select/copy text, open pictures (pinch/pan), link only on tap. Edit, preserve formatting, Done and reopen saved text. Short note should remain compact.
4. Notebook floating/hide and reopen, move/resize in portrait and landscape; type live, rotate and test clipboard/caret/selection, commit on main PDF touch; dock only where width allows.
5. Rapid toggles, repeated UI commands and reduced-motion system setting; accepted rendering must remain responsive and not discard editor state.
6. Crop odd/even templates, full page reset, original PDF intact; select text, annotate, zoom and rotate on cropped pages.
7. Notebook same-name PDFs and migrated notebooks, subject folder, permission denied, provider rename unsupported, forced interrupted mirror sync, collision suffix and rename; local and shared PDFs compare and reopen.
8. All legacy Callout modes and read/save/export in a second reader, masking pen undo, annotate and reopen, memory trim and 30/60/100 render batches.
9. Fire HD 10 (2019) portrait and landscape, Android 28 and Android 29+ phones; benchmark first render and scrolling before/after.

## Verification at handoff preparation
- Source ZIP baseline integrity verified. All 82 Android XML files parsed; all 65 drawable refs resolve. 16 Kotlin files after adding UiMotion.
- Dock capacity simulated at widths 280,320,360,393,600,620,800,1280 dp. Actual Android view layout and touch interactions not yet tested.
- Kotlin compile and Android device checks are pending. Build attempt is next.
