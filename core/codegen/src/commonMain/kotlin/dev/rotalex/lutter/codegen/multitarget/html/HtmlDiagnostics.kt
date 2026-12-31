package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Declared fidelity losses for the HTML and CSS target. Every loss the
 * backend can report is a named constant here so tests, the manifest and
 * the generation result all speak about the same catalogue.
 */
public object HtmlLosses {
    public const val ELEVATION_APPROXIMATED: String =
        "Elevation is approximated with layered box-shadow; ambient and spot shadow colour are not reproduced."
    public const val ACTION_NAME_ONLY: String =
        "Click actions are emitted as data-action names dispatched to a host handler; no business logic is generated."
    public const val BINDING_STATIC: String =
        "Data bindings render their initial or empty value and expose data-bind attributes; live updates " +
            "need host code."
    public const val ICON_GLYPH: String =
        "Icons render as inline SVG from the bundled symbol set; unknown names fall back to a placeholder glyph."
    public const val CONDITIONAL_CLIENT: String =
        "Conditional visibility is evaluated by the generated script against a host-provided state object."
    public const val REPEAT_CLIENT: String =
        "Repeat without literal items renders one template row cloned by the generated script."
    public const val COMPONENT_INLINED: String =
        "Components are expanded inline at each instance; no custom element or shadow DOM boundary is created."
    public const val DIALOG_FALLBACK: String =
        "Dialogs use the native dialog element; browsers without showModal support need a polyfill."
    public const val TABS_ROUTING: String =
        "Tabs switch panels in place; deep-linking a tab needs host routing code."
    public const val SLIDER_STYLING: String =
        "Slider track and thumb styling varies across browser engines despite the generated appearance rules."
    public const val SWITCH_STYLING: String =
        "Switch is a styled checkbox; platform switch haptics and animation curves are not reproduced."
    public const val IMAGE_LOADING: String =
        "Images use native lazy loading; placeholder blur and progressive decoding are not generated."
    public const val FONT_METRICS: String =
        "Font metrics follow the browser text stack; line breaking can differ from the source platform."
    public const val GESTURES: String =
        "Swipe, drag and long-press gestures have no HTML equivalent and are dropped."
    public const val SAFE_AREA: String =
        "Safe-area insets use CSS env values; notch behaviour depends on the browser chrome."
    public const val SCROLL_PHYSICS: String =
        "Scroll fling physics and overscroll effects follow the browser, not the source platform."
    public const val BADGE_POSITION: String =
        "Badges position relative to their parent box; anchored badge placement is approximated."
    public const val PROGRESS_ANIMATION: String =
        "Indeterminate progress uses a CSS keyframe sweep; timing curves differ from native indicators."
    public const val NAVIGATION_STACK: String =
        "Screen navigation is plain page links; no back stack, transition or shared element animation is generated."
    public const val THEME_DYNAMIC_COLOR: String =
        "Dynamic colour from wallpaper or system accent is not available; theme tokens are static custom properties."
    public const val STATE_PERSISTENCE: String =
        "Control state is not persisted across page loads; form values reset on navigation."
    public const val PRINT_LAYOUT: String =
        "Print styles hide navigation and floating actions; paged layout of grids is approximate."

    /** Every loss in the catalogue, for documentation and manifest output. */
    public val catalogue: List<String> =
        listOf(
            ELEVATION_APPROXIMATED,
            ACTION_NAME_ONLY,
            BINDING_STATIC,
            ICON_GLYPH,
            CONDITIONAL_CLIENT,
            REPEAT_CLIENT,
            COMPONENT_INLINED,
            DIALOG_FALLBACK,
            TABS_ROUTING,
            SLIDER_STYLING,
            SWITCH_STYLING,
            IMAGE_LOADING,
            FONT_METRICS,
            GESTURES,
            SAFE_AREA,
            SCROLL_PHYSICS,
            BADGE_POSITION,
            PROGRESS_ANIMATION,
            NAVIGATION_STACK,
            THEME_DYNAMIC_COLOR,
            STATE_PERSISTENCE,
            PRINT_LAYOUT,
        )

    /** Losses that always apply to a generated site. */
    public val always: List<String> = listOf(FONT_METRICS, NAVIGATION_STACK, THEME_DYNAMIC_COLOR)
}

/**
 * Pre-render validation for the HTML backend. Defects are reported as
 * diagnostics with stable codes; rendering still proceeds with safe
 * fallbacks so one bad node never blocks the whole site.
 */
public object HtmlDiagnostics {
    /** Every node kind the HTML backend renders natively. */
    public val knownKinds: Set<String> =
        setOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Fab",
            "Dialog",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Scaffold",
            "Scroll",
            "Grid",
            "ComponentInstance",
            "Conditional",
            "Repeat",
        )

    /** Validates a whole document and returns diagnostics in document order. */
    public fun validate(
        document: MtDocument,
        ctx: HtmlRenderContext,
    ): List<MtDiagnostic> {
        val out = mutableListOf<MtDiagnostic>()
        if (document.screens.isEmpty()) {
            out += MtDiagnostic("html.no-screens", "error", "Document has no screens to render as pages.")
        }
        val seenRoutes = mutableSetOf<String>()
        val seenFiles = mutableSetOf<String>()
        for (screen in document.screens) {
            val route = HtmlRenderContext.normaliseRoute(screen.route)
            if (route.isNotEmpty() && !seenRoutes.add(route)) {
                out +=
                    MtDiagnostic(
                        "html.duplicate-route",
                        "error",
                        "Route '$route' is declared by more than one screen.",
                        screen.id,
                    )
            }
            val file = ctx.fileNameFor(screen)
            if (!seenFiles.add(file)) {
                out +=
                    MtDiagnostic(
                        "html.duplicate-file",
                        "error",
                        "Screens generate the same file '$file'; rename a screen or route.",
                        screen.id,
                    )
            }
            if (screen.name.isBlank()) {
                out +=
                    MtDiagnostic(
                        "html.blank-screen-name",
                        "warning",
                        "Screen name is blank; page title will be generic.",
                        screen.id,
                    )
            }
            validateNode(screen.root, ctx, out, depth = 0)
        }
        val componentNames = mutableSetOf<String>()
        for (component in document.components) {
            if (!componentNames.add(component.name)) {
                out +=
                    MtDiagnostic(
                        "html.duplicate-component",
                        "error",
                        "Component '${component.name}' is declared more than once.",
                        component.id,
                    )
            }
            validateNode(component.root, ctx, out, depth = 0)
        }
        for (token in HtmlTheme.undefinedTokens(document)) {
            out +=
                MtDiagnostic(
                    "html.undefined-token",
                    "warning",
                    "Theme token '$token' is referenced but not defined; the CSS variable will be unresolved.",
                )
        }
        for (resource in document.resources) {
            if (resource.kind == "image" && HtmlEscaping.safeUrl(resource.value) == null) {
                out +=
                    MtDiagnostic(
                        "html.unsafe-resource-url",
                        "error",
                        "Image resource '${resource.name}' has an unsafe URL and will be dropped.",
                        resource.id,
                    )
            }
        }
        return out
    }

    /** Validates one node subtree, appending diagnostics. */
    public fun validateNode(
        node: MtNode,
        ctx: HtmlRenderContext,
        out: MutableList<MtDiagnostic>,
        depth: Int,
    ) {
        if (depth > ctx.options.maxDepth) {
            out +=
                MtDiagnostic(
                    "html.max-depth",
                    "error",
                    "Node tree exceeds the maximum render depth of ${ctx.options.maxDepth}.",
                    node.id,
                )
            return
        }
        if (node.kind !in knownKinds) {
            out +=
                MtDiagnostic(
                    "html.unknown-kind",
                    "warning",
                    "Unknown node kind '${node.kind}' renders as a generic div.",
                    node.id,
                )
        }
        validateCommonProps(node, out)
        when (node.kind) {
            "Image" -> validateImage(node, out)
            "Icon" -> validateIcon(node, out)
            "Button", "Chip", "Fab" -> validateActionable(node, out)
            "TextField" -> validateTextField(node, out)
            "Switch", "Checkbox" -> validateToggle(node, out)
            "Slider" -> validateSlider(node, out)
            "Tabs" -> validateTabs(node, out)
            "Dialog" -> validateDialog(node, out)
            "List", "Grid" -> validateCollection(node, out)
            "ComponentInstance" -> validateComponentInstance(node, ctx, out)
            "Conditional" -> validateConditional(node, out)
            "Repeat" -> validateRepeat(node, out)
            "Text" -> validateText(node, out)
            "Avatar" -> validateAvatar(node, out)
            "Progress" -> validateProgress(node, out)
            "Scaffold" -> validateScaffold(node, out)
        }
        val childIds = mutableSetOf<String>()
        for (child in node.children) {
            if (!childIds.add(child.id.value)) {
                out +=
                    MtDiagnostic(
                        "html.duplicate-node-id",
                        "warning",
                        "Sibling nodes share id '${child.id.value}'; generated ids will be suffixed.",
                        child.id,
                    )
            }
            validateNode(child, ctx, out, depth + 1)
        }
    }

    private fun validateCommonProps(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        for (prop in node.props) {
            val value = prop.value
            if (value is MtValue.Binding && !HtmlValues.isValidBindingPath(value.path)) {
                out +=
                    MtDiagnostic(
                        "html.invalid-binding",
                        "error",
                        "Binding path '${value.path}' on prop '${prop.name}' is not a dotted identifier chain.",
                        node.id,
                    )
            }
            if (prop.name in setOf("color", "background", "borderColor") &&
                HtmlValues.colorCss(value) == null &&
                value !is MtValue.Null
            ) {
                out +=
                    MtDiagnostic(
                        "html.invalid-color",
                        "warning",
                        "Prop '${prop.name}' does not hold a recognisable colour and will be ignored.",
                        node.id,
                    )
            }
            if (prop.name in setOf("width", "height", "padding", "margin", "gap", "cornerRadius")) {
                val numeric = (value as? MtValue.Number)?.value
                if (numeric != null && numeric < 0.0) {
                    out +=
                        MtDiagnostic(
                            "html.negative-size",
                            "warning",
                            "Prop '${prop.name}' is negative; browsers will clamp the generated length.",
                            node.id,
                        )
                }
            }
        }
        if (node.kind in HtmlA11y.interactiveKinds &&
            HtmlA11y.labelFor(node) == null &&
            node.children.none { it.kind == "Text" }
        ) {
            out +=
                MtDiagnostic(
                    "html.missing-accessible-name",
                    "warning",
                    "${node.kind} has no label, text or contentDescription for assistive technology.",
                    node.id,
                )
        }
        if (node.kind in HtmlA11y.interactiveKinds && !HtmlA11y.meetsTouchTarget(node)) {
            out +=
                MtDiagnostic(
                    "html.small-touch-target",
                    "warning",
                    "${node.kind} explicit size is below the 44px minimum touch target.",
                    node.id,
                )
        }
        val route = HtmlValues.string(node, "route")
        if (route.isNotEmpty() && HtmlEscaping.safeUrl(route) == null && !route.startsWith("/")) {
            out +=
                MtDiagnostic(
                    "html.unsafe-route",
                    "error",
                    "Route '$route' is not a safe link target and will render as a fragment.",
                    node.id,
                )
        }
    }

    private fun validateImage(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val src = HtmlValues.firstString(node, "src", "url", "image")
        if (src.isEmpty() && HtmlValues.binding(node, "src") == null) {
            out +=
                MtDiagnostic(
                    "html.image-missing-src",
                    "error",
                    "Image has no src; a placeholder box will render.",
                    node.id,
                )
        } else if (src.isNotEmpty() && HtmlEscaping.safeUrl(src) == null) {
            out +=
                MtDiagnostic(
                    "html.image-unsafe-src",
                    "error",
                    "Image src uses a disallowed scheme and will be dropped.",
                    node.id,
                )
        }
        if (!HtmlValues.has(node, "alt") &&
            HtmlValues.string(node, "contentDescription").isEmpty() &&
            !HtmlValues.bool(node, "decorative")
        ) {
            out +=
                MtDiagnostic(
                    "html.image-missing-alt",
                    "warning",
                    "Image has no alt text; screen readers will announce the file name or nothing.",
                    node.id,
                )
        }
    }

    private fun validateIcon(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val icon = HtmlValues.firstString(node, "icon", "name", "src")
        if (icon.isEmpty()) {
            out +=
                MtDiagnostic(
                    "html.icon-missing-name",
                    "error",
                    "Icon has no icon name; a placeholder glyph will render.",
                    node.id,
                )
        } else if (!HtmlIcons.has(icon)) {
            out +=
                MtDiagnostic(
                    "html.icon-unknown",
                    "warning",
                    "Icon '$icon' is not in the bundled symbol set; a placeholder glyph will render.",
                    node.id,
                )
        }
    }

    private fun validateActionable(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val hasAction =
            HtmlValues.string(node, "onClick").isNotEmpty() ||
                HtmlValues.string(node, "route").isNotEmpty()
        if (!hasAction && HtmlValues.bool(node, "enabled", true)) {
            out +=
                MtDiagnostic(
                    "html.action-missing",
                    "warning",
                    "${node.kind} has neither onClick nor route; it will render as an inert control.",
                    node.id,
                )
        }
        if (node.kind == "Fab" && HtmlValues.firstString(node, "icon", "text", "label").isEmpty()) {
            out +=
                MtDiagnostic(
                    "html.fab-empty",
                    "warning",
                    "Fab has no icon or label; a plus glyph will render.",
                    node.id,
                )
        }
    }

    private fun validateTextField(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (HtmlValues.firstString(node, "label", "placeholder", "contentDescription").isEmpty()) {
            out +=
                MtDiagnostic(
                    "html.textfield-unlabelled",
                    "warning",
                    "TextField has no label or placeholder; the generated input will be unlabelled.",
                    node.id,
                )
        }
        val inputType = HtmlValues.string(node, "inputType")
        if (inputType.isNotEmpty() && inputType.lowercase() !in HtmlFormRenderer.knownInputTypes) {
            out +=
                MtDiagnostic(
                    "html.textfield-input-type",
                    "warning",
                    "Input type '$inputType' is unknown and will fall back to text.",
                    node.id,
                )
        }
        val minLength = HtmlValues.number(node, "minLength")
        val maxLength = HtmlValues.number(node, "maxLength")
        if (minLength != null && maxLength != null && minLength > maxLength) {
            out +=
                MtDiagnostic(
                    "html.textfield-length-range",
                    "error",
                    "TextField minLength exceeds maxLength; browsers will reject every value.",
                    node.id,
                )
        }
    }

    private fun validateToggle(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (HtmlValues.firstString(node, "label", "text", "contentDescription").isEmpty()) {
            out +=
                MtDiagnostic(
                    "html.toggle-unlabelled",
                    "warning",
                    "${node.kind} has no label; the generated control will be unlabelled.",
                    node.id,
                )
        }
    }

    private fun validateSlider(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val min = HtmlValues.number(node, "min") ?: 0.0
        val max = HtmlValues.number(node, "max") ?: 100.0
        val value = HtmlValues.number(node, "value")
        if (min >= max) {
            out +=
                MtDiagnostic(
                    "html.slider-range",
                    "error",
                    "Slider min must be below max; the range will be repaired during generation.",
                    node.id,
                )
        }
        if (value != null && (value < min || value > max)) {
            out +=
                MtDiagnostic(
                    "html.slider-value-out-of-range",
                    "warning",
                    "Slider value lies outside its range and will be clamped.",
                    node.id,
                )
        }
        val step = HtmlValues.number(node, "step")
        if (step != null && step <= 0.0) {
            out +=
                MtDiagnostic(
                    "html.slider-step",
                    "warning",
                    "Slider step must be positive and will be ignored.",
                    node.id,
                )
        }
    }

    private fun validateTabs(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (node.children.isEmpty()) {
            out += MtDiagnostic("html.tabs-empty", "error", "Tabs has no tab children.", node.id)
        }
        val labels = node.children.map { HtmlValues.firstString(it, "label", "text") }
        if (labels.any { it.isEmpty() }) {
            out += MtDiagnostic("html.tab-unlabelled", "warning", "A tab child has no label or text.", node.id)
        }
        if (labels.filter { it.isNotEmpty() }.distinct().size != labels.count { it.isNotEmpty() }) {
            out += MtDiagnostic("html.tab-duplicate-label", "warning", "Tab labels are not unique.", node.id)
        }
        val selected = HtmlValues.number(node, "selectedIndex")?.toInt()
        if (selected != null && node.children.isNotEmpty() && selected !in node.children.indices) {
            out +=
                MtDiagnostic(
                    "html.tab-selected-out-of-range",
                    "warning",
                    "Tabs selectedIndex is outside the tab range and will be clamped.",
                    node.id,
                )
        }
    }

    private fun validateDialog(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (HtmlValues.firstString(node, "label", "title", "text", "contentDescription").isEmpty()) {
            out +=
                MtDiagnostic(
                    "html.dialog-unlabelled",
                    "warning",
                    "Dialog has no title or label for assistive technology.",
                    node.id,
                )
        }
        if (node.children.isEmpty() && HtmlValues.string(node, "text").isEmpty()) {
            out += MtDiagnostic("html.dialog-empty", "warning", "Dialog has no content.", node.id)
        }
    }

    private fun validateCollection(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (node.children.isEmpty() && HtmlValues.binding(node, "items") == null) {
            out +=
                MtDiagnostic(
                    "html.collection-empty",
                    "warning",
                    "${node.kind} has no children and no items binding; an empty state will render.",
                    node.id,
                )
        }
        if (node.kind == "Grid") {
            val columns = HtmlValues.number(node, "columns")?.toInt()
            if (columns != null && columns <= 0) {
                out += MtDiagnostic("html.grid-columns", "error", "Grid columns must be positive.", node.id)
            }
        }
    }

    private fun validateComponentInstance(
        node: MtNode,
        ctx: HtmlRenderContext,
        out: MutableList<MtDiagnostic>,
    ) {
        val component = ctx.componentFor(node)
        if (component == null) {
            out +=
                MtDiagnostic(
                    "html.component-unknown",
                    "error",
                    "ComponentInstance references an unknown component and will render a placeholder.",
                    node.id,
                )
            return
        }
        for (param in component.params) {
            if (param.required && param.default == null && node.prop(param.name) == null) {
                out +=
                    MtDiagnostic(
                        "html.component-missing-param",
                        "error",
                        "Component '${component.name}' requires param '${param.name}'.",
                        node.id,
                    )
            }
        }
    }

    private fun validateConditional(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val hasCondition =
            HtmlValues.binding(node, "condition") != null ||
                HtmlValues.has(node, "visible") ||
                HtmlValues.string(node, "condition").isNotEmpty()
        if (!hasCondition) {
            out +=
                MtDiagnostic(
                    "html.conditional-no-condition",
                    "warning",
                    "Conditional has no condition binding; children will always render.",
                    node.id,
                )
        }
        if (node.children.isEmpty()) {
            out += MtDiagnostic("html.conditional-empty", "warning", "Conditional has no children.", node.id)
        }
    }

    private fun validateRepeat(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val hasItems =
            HtmlValues.binding(node, "items") != null ||
                node.prop("items") is MtValue.ListValue
        if (!hasItems) {
            out +=
                MtDiagnostic(
                    "html.repeat-no-items",
                    "warning",
                    "Repeat has no items binding or literal list; children render once.",
                    node.id,
                )
        }
        if (node.children.isEmpty()) {
            out += MtDiagnostic("html.repeat-empty", "error", "Repeat has no template children.", node.id)
        }
    }

    private fun validateText(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (HtmlValues.string(node, "text").isEmpty() &&
            HtmlValues.binding(node, "text") == null &&
            node.children.isEmpty()
        ) {
            out += MtDiagnostic("html.text-empty", "warning", "Text node carries no text or binding.", node.id)
        }
    }

    private fun validateAvatar(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (HtmlValues.firstString(node, "src", "label", "text", "name").isEmpty()) {
            out +=
                MtDiagnostic(
                    "html.avatar-empty",
                    "warning",
                    "Avatar has no image or initials source; a generic person glyph will render.",
                    node.id,
                )
        }
    }

    private fun validateProgress(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val min = HtmlValues.number(node, "min") ?: 0.0
        val max = HtmlValues.number(node, "max") ?: 1.0
        if (min >= max) {
            out += MtDiagnostic("html.progress-range", "error", "Progress min must be below max.", node.id)
        }
    }

    private fun validateScaffold(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val slots = node.children.mapNotNull { it.slot }
        val duplicated = slots.groupBy { it }.filterValues { it.size > 1 }.keys
        for (slot in duplicated) {
            out +=
                MtDiagnostic(
                    "html.scaffold-duplicate-slot",
                    "warning",
                    "Scaffold slot '$slot' is filled more than once.",
                    node.id,
                )
        }
    }

    /** Losses implied by the features a document actually uses. */
    public fun lossesFor(document: MtDocument): List<String> {
        val losses = LinkedHashSet(HtmlLosses.always)

        fun visit(node: MtNode) {
            when (node.kind) {
                "Icon", "Fab" -> losses += HtmlLosses.ICON_GLYPH
                "Conditional" -> losses += HtmlLosses.CONDITIONAL_CLIENT
                "Repeat" -> losses += HtmlLosses.REPEAT_CLIENT
                "ComponentInstance" -> losses += HtmlLosses.COMPONENT_INLINED
                "Dialog" -> losses += HtmlLosses.DIALOG_FALLBACK
                "Tabs" -> losses += HtmlLosses.TABS_ROUTING
                "Slider" -> losses += HtmlLosses.SLIDER_STYLING
                "Switch" -> losses += HtmlLosses.SWITCH_STYLING
                "Image", "Avatar" -> losses += HtmlLosses.IMAGE_LOADING
                "Scroll", "List", "Grid" -> losses += HtmlLosses.SCROLL_PHYSICS
                "Badge" -> losses += HtmlLosses.BADGE_POSITION
                "Progress" -> losses += HtmlLosses.PROGRESS_ANIMATION
                "Scaffold", "BottomBar", "TopBar" -> losses += HtmlLosses.SAFE_AREA
            }
            if (HtmlValues.string(node, "onClick").isNotEmpty()) losses += HtmlLosses.ACTION_NAME_ONLY
            if (HtmlLayout.collectBindings(node).isNotEmpty()) losses += HtmlLosses.BINDING_STATIC
            if ((HtmlValues.number(node, "elevation") ?: 0.0) > 0.0) losses += HtmlLosses.ELEVATION_APPROXIMATED
            if (HtmlValues.has(node, "onSwipe") ||
                HtmlValues.has(node, "onDrag") ||
                HtmlValues.has(node, "onLongPress")
            ) {
                losses += HtmlLosses.GESTURES
            }
            node.children.forEach(::visit)
        }
        document.screens.forEach { visit(it.root) }
        document.components.forEach { visit(it.root) }
        losses += HtmlLosses.STATE_PERSISTENCE
        losses += HtmlLosses.PRINT_LAYOUT
        return losses.toList()
    }
}
