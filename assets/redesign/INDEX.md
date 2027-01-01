# Editor UI redesign assets (lane H redo)

Rendered with Fast Compose CLI 0.3.0 (interpreter, not type-checked) from
`apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/redesign/preview/RedesignPreviews.kt`
(render-only source, excluded from the app source set), density 1.
Desktop previews are 1600x900dp (1600x900px). Mobile previews are
720x1280 render-dp (720x1280px), representing a 360x640dp phone at 2x
design scale.

This redo replaces the rejected first redesign. Jessica rejected it for
wrong colours versus the current dev UI, a desktop that was "nada que
ver" and a mobile that was on the right track but incomplete. The redo
starts from the real UI investigated below, keeps the mobile direction
and completes its chrome, and rebuilds desktop as a real multi-pane
editor. Design guidance: Hallmark (the adapted design skill installed
locally; no skill literally named "impeccable" exists under
`~/workspace/custom-skills/`, and no upstream scripts were executed):
tokens only, no gradients, no card-in-card, sentence-case labels, one
idea per screen. Binding criterion on every screen: one labelled
primary action, secondary and destructive actions in the trailing
overflow, one left alignment per pane, rows/tiles/tabs as affordances
instead of buttons, same structure at desktop compact density and
mobile touch density.

## Base real investigada

Source: Lutter clone, `origin/dev` at `d3f5a1f4`
("feat(editor): real pages, multi-configuration preview and run mode
(#544)"). Paths below are relative to the repository root; the theme is
`apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/ui/theme/LutterTheme.kt`.

### Real palette (indigo and slate, not graphite and amber)

`LutterTheme` (LutterTheme.kt:43) is the editor's one theme; its KDoc
states the intent: near-neutral surfaces, one saturated primary for
what is actionable, teal tertiary for "the document is valid", Material
red for refusal. Light scheme `LightColors` (LutterTheme.kt:84-113),
dark scheme `DarkColors` (LutterTheme.kt:115-144):

| Role | Light | Dark | Source |
|---|---|---|---|
| primary | #3F51B5 | #BAC3FF | LutterTheme.kt:85,116 |
| onPrimary | #FFFFFF | #08218A | LutterTheme.kt:86,117 |
| primaryContainer | #DEE0FF | #2A3A9E | LutterTheme.kt:87,118 |
| onPrimaryContainer | #00105C | #DEE0FF | LutterTheme.kt:88,119 |
| secondary | #5B5D72 | #C4C5DD | LutterTheme.kt:89,120 |
| secondaryContainer | #E0E0F9 | #434559 | LutterTheme.kt:91,122 |
| tertiary | #00696E | #80D4DA | LutterTheme.kt:93,124 |
| tertiaryContainer | #9CF1F8 | #004F53 | LutterTheme.kt:95,126 |
| error | #BA1A1A | #FFB4AB | LutterTheme.kt:97,128 |
| errorContainer | #FFDAD6 | #93000A | LutterTheme.kt:99,130 |
| background / surface | #FBF8FF | #131318 | LutterTheme.kt:101-104,132-135 |
| onSurface | #1B1B21 | #E4E1E9 | LutterTheme.kt:104,135 |
| surfaceVariant | #E3E1EC | #46464F | LutterTheme.kt:105,136 |
| onSurfaceVariant | #46464F | #C7C5D0 | LutterTheme.kt:106,137 |
| outline | #777680 | #918F9A | LutterTheme.kt:107,138 |
| outlineVariant | #C7C5D0 | #46464F | LutterTheme.kt:108,139 |
| inverseSurface | #303038 | #E4E1E9 | LutterTheme.kt:110,141 |

No `Color(0x...)` literal exists outside the theme file in
`apps/editor` or `core/ui` commonMain (grep-verified): panes ask for
Material roles, never their own colours. There is no warning role; the
Warning icon is tinted `error` (TreePane.kt:584-586). The redesign
token table (`redesign/DesignTokens.kt`) now carries exactly these
values under its token names (accent = primary, surfacePanel = surface,
surfaceCanvas = surfaceVariant, surfaceSelected = primaryContainer,
success = tertiary, danger = error); `redesign/RealBase.kt` cites each
role and a test asserts token values still equal the theme. Derived
tiers between real roles (hover, sunken, raised panel, disabled text,
accent hover/pressed, scroll thumb) are declared in `RealBase.kt`.

### Real tokens, type and shapes

- Spacing `LutterSpacing` (LutterTheme.kt:69-75): 4/8/12/16/24dp.
- Shapes `LutterShapes` (LutterTheme.kt:170-176): 4/8/12/16/24dp.
- Typography `LutterTypography` (LutterTheme.kt:155-162): Material
  baseline scale, titles SemiBold, labelSmall tracking; no custom font
  family, platform UI font. Redesign type tokens follow that scale.

### Real shell and surfaces

- `EditorShell` (EditorShell.kt:189) owns one frame: under 600dp a
  bottom `NavigationBar` with palette and inspector as bottom sheets
  (EditorShell.kt:163-168, sheets at 651-840); at or above it a
  `NavigationRail` (PrimaryRail, EditorShell.kt:939) with panes side by
  side. Window classes Compact/Medium/Expanded at 600/840dp
  (EditorWindowClass.kt).
- Expanded is three panes (ExpandedEditor, EditorShell.kt:1304-1415):
  palette over tree in a column capped at 240dp, canvas, inspector
  capped at 300dp (EditorShell.kt:377-378), separated by dividers.
  Medium keeps canvas plus inspector, palette as sheet
  (EditorShell.kt:1485). Document tabs exist (DocumentTabBar,
  EditorShell.kt:888).
- Top bar (EditorTopBar, EditorShell.kt:1009-1130): title plus
  save-line subtitle, icon actions Undo, Redo, Code, Actions (Edit),
  State (DataObject), Diagnostics (Warning), Find (FindInPage),
  Commands (Search), Save, and trailing MoreVert overflow. Routes are
  Editor and Code, Settings pushed (EditorRoutes.kt).
- Canvas (CanvasPane, EditorPanes.kt:163-260): `surfaceVariant`
  backdrop with 12dp padding (EditorPanes.kt:209), device frame,
  selection outline, guides and gap labels (EditorPanes.kt:1375-1600).
- Palette (PalettePane.kt:330-430): surface pane, outlined search field
  radius 10 with Search icon (PalettePane.kt:354-368), grouped rows,
  favourites and recents, category icons Edit/Dashboard/Check
  (PalettePane.kt:776-778).
- Tree (TreePane.kt:440-660): 16dp indent per depth (TreePane.kt:441),
  ExpandMore/ChevronRight, Warning in error, Lock/LockOpen,
  Visibility/VisibilityOff, Edit and Delete row icons
  (TreePane.kt:514-645).
- Inspector (InspectorPane, EditorPanes.kt:1693-1850; TypedInspector.kt):
  surface, 12dp padding, titleMedium name plus labelSmall type line
  (EditorPanes.kt:1717-1723), typed fields, MoreVert row actions
  (TypedInspector.kt:247).
- Preview bar (PreviewBar.kt:83-98,227-276): PlayArrow/Stop run,
  ScreenRotation, DarkMode/LightMode, device size fields.
- Shared primitives in `core/ui`: SectionHeader (titleSmall plus one
  trailing action), OverflowMenuButton (trailing MoreVert, 48dp touch
  target on compact), SwitchRow (label, consequence, switch),
  ExpandableRow, DropdownField, SheetOrDialog, DragHandle, UnsavedMark.

### Real iconography

Icons are Material Icons Extended, `Icons.Filled` plus
`Icons.AutoMirrored.Filled` for Undo, Redo and ArrowBack
(EditorShell.kt:982-1112, TreePane.kt:514-645, PalettePane.kt:360-778,
TypedInspector.kt:247-1893). material-icons-extended is already a
project dependency and stays; nothing here proposes removing it.

### What the redesign improves on that base

- Same indigo/slate light scheme everywhere; dark shown beside light on
  theme-tokens with the real dark roles. Selection is primaryContainer,
  valid state is tertiary, canvas backdrop is surfaceVariant.
- Desktop is the real expanded shell at desktop density: rail with
  Editor/Code plus Layers/Palette/Pages/Theme/History, top bar with
  document tabs, command search, icon actions, one labelled primary and
  trailing overflow, left pane, canvas with device frame and selection
  tag, right inspector, status bar with validity, page, device, zoom.
- Mobile keeps the compact direction: top bar with save line, canvas on
  surfaceVariant, bottom-sheet inspector with drag handle, bottom
  navigation (Editor/Palette/Layers/Code), one wide primary per screen,
  trailing overflow. List screens get search, chips and touch rows.
- Palette gains category chips and a tile grid above recents and
  favourites; inspector gains aligned label/value columns and section
  headers; tree keeps indent and row icons with overflow for the rest.

## Icons in Fast Compose: verified, with a declared limit

Probe render of 80 `Icons.Filled` names (Fast Compose 0.3.0): 56 are
bundled and render as real Material glyphs; 24 are not bundled and
Fast Compose reports `Icon '<name>' is not bundled in the preview;
showing a placeholder`. Not bundled includes Undo, Redo, DataObject,
FindInPage, ScreenRotation, PhoneAndroid, TabletAndroid, AccountTree,
ViewColumn, ViewQuilt, CropSquare, TouchApp, RestartAlt, CheckBox,
ToggleOn, Web, Devices, IosShare and others. The previews therefore
use only bundled real names (MoreVert, Layers, Widgets, Code, Palette,
History, Visibility, Lock, Search, Add, Check, Close, Delete, Edit,
Dashboard, PlayArrow, Save, Settings, Warning, ChevronRight,
ExpandMore, ContentCopy, Download, FileDownload, DarkMode, LightMode,
Home, Star, Favorite, Share, Menu, TextFields, Image, Description,
FolderOpen, CheckCircle, Info, DragHandle, MoreHoriz, OpenInNew, Tune,
GridView, Smartphone, Computer, ViewAgenda, ArrowDropDown, ArrowBack).
Undo/Redo/DataObject/FindInPage/ScreenRotation stay in app code, where
material-icons-extended provides them; previews omit those glyphs
instead of drawing fake ones. `redesign/IconSpec.kt` records the exact
name per icon and marks app-only entries.

## Asset map

| Asset | Screen | Form factor | Dimensions | Primary action | Overflow | Alignment |
|---|---|---|---|---|---|---|
| desktop/canvas-inspector-desktop.png | Canvas + inspector | desktop | 1600x900 | Export, top bar | top bar trailing MoreVert | inspector label/value columns |
| mobile/canvas-inspector-mobile.png | Canvas + inspector | mobile | 720x1280 | Apply to selection, sheet | top bar trailing MoreVert | same columns, touch rows |
| desktop/layer-tree-desktop.png | Layer tree | desktop | 1600x900 | Add layer, top bar | top bar trailing MoreVert | one 18dp indent step per depth |
| mobile/layer-tree-mobile.png | Layer tree | mobile | 720x1280 | Add layer, bottom | top bar trailing MoreVert | same indent, touch rows |
| desktop/component-palette-desktop.png | Component palette | desktop | 1600x900 | Insert component, top bar | top bar trailing MoreVert | tile grid, left aligned |
| mobile/component-palette-mobile.png | Component palette | mobile | 720x1280 | Insert component, bottom | top bar trailing MoreVert | same grid, touch tiles |
| desktop/pages-desktop.png | Pages | desktop | 1600x900 | New page, top bar | top bar trailing MoreVert | page rows, route as subtitle |
| mobile/pages-mobile.png | Pages | mobile | 720x1280 | New page, bottom | top bar trailing MoreVert | same rows, touch density |
| desktop/code-view-desktop.png | Code view | desktop | 1600x900 | Copy code, top bar | top bar trailing MoreVert | mono code, gutter column |
| mobile/code-view-mobile.png | Code view | mobile | 720x1280 | Copy code, bottom | top bar trailing MoreVert | same code pane, stacked |
| desktop/theme-tokens-desktop.png | Theme / tokens | desktop | 1600x900 | Apply theme, top bar | top bar trailing MoreVert | swatch, name, value columns |
| mobile/theme-tokens-mobile.png | Theme / tokens | mobile | 720x1280 | Apply theme, bottom | top bar trailing MoreVert | same columns, touch rows |
| desktop/export-targets-desktop.png | Export / targets | desktop | 1600x900 | Export project, top bar | top bar trailing MoreVert | target rows, readiness rows |
| mobile/export-targets-mobile.png | Export / targets | mobile | 720x1280 | Export project, bottom | top bar trailing MoreVert | same rows, touch density |
| desktop/history-desktop.png | History | desktop | 1600x900 | Restore version, top bar | top bar trailing MoreVert | day groups, time as subtitle |
| mobile/history-mobile.png | History | mobile | 720x1280 | Restore version, bottom | top bar trailing MoreVert | same groups, touch rows |

Source preview per asset: the `@Preview` functions in
`RedesignPreviews.kt`, named `<Screen>Desktop` / `<Screen>Mobile`
(CanvasInspector, LayerTree, ComponentPalette, Pages, CodeView,
ThemeTokens, ExportTargets, History). The manifest contract lives in
`redesign/PreviewManifest.kt` and is checked by the redesign tests.

## In-course lane declarations

- Pages and Code view touch in-course lanes 15/16 (pages/code): design
  only. Nothing in those surfaces, their state or navigation was
  modified; `PagesSpec.kt` and `CodeViewSpec.kt` are visual models.
- Theme / tokens touches in-course lanes 4/5 (theme/resources): design
  only. Token storage, import and resource generation were not
  modified; the screen shows the real LutterTheme roles as the base.

## Limits

- Fast Compose interprets Compose code without type-checking; the
  preview file may not compile as app code and is declared render-only.
- Fast Compose bundles a subset of Material Icons Extended (above);
  previews use only bundled names, app code keeps the full set.
- Mobile previews are 720x1280 render-dp for a 360x640dp phone at 2x
  design scale, so both form factors render in one density-1 pass.
- The compilable redesign logic is the `redesign/` package excluding
  `preview/`; it has no Compose dependency.
- Assets are images and do not count toward line totals.
