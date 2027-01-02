package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Declared fidelity losses for the SwiftUI target. Every loss the backend
 * can report is a named constant so tests, the manifest and the generation
 * result share one catalogue.
 */
public object SwiftLosses {
    public const val ACTION_STUB: String =
        "Click actions generate empty model methods named after the action; business logic is not generated."
    public const val BINDING_MODEL: String =
        "Data bindings become observable model properties with generated defaults; persistence and " +
            "networking are not generated."
    public const val ICON_SYMBOL: String =
        "Icons map to SF Symbols; unknown names fall back to a question mark symbol."
    public const val ELEVATION_SHADOW: String =
        "Elevation is approximated with a single shadow radius and offset; material shadow layers are not reproduced."
    public const val CONDITIONAL_ANIMATION: String =
        "Conditional views appear and disappear without generated transition animation."
    public const val REPEAT_IDENTITY: String =
        "Repeat identity uses the item value itself; duplicate items need a host-provided identifier."
    public const val COMPONENT_PARAMS: String =
        "Component parameters become stored properties; two-way bindings through components need host wiring."
    public const val DIALOG_SHEET: String =
        "Dialogs present as sheets; alert-style dialogs with destructive actions need host code."
    public const val TABS_BADGE: String =
        "Tab badges use the SwiftUI badge modifier; custom badge placement is not reproduced."
    public const val SLIDER_TICKS: String =
        "Slider tick marks are not drawn; step snapping is preserved through the step argument."
    public const val CHECKBOX_STYLE: String =
        "Checkbox renders as a toggle button with a checkmark square; there is no native iOS checkbox control."
    public const val IMAGE_ASYNC: String =
        "Remote images load with AsyncImage; caching, retry and placeholder blur are not generated."
    public const val FONT_DYNAMIC_TYPE: String =
        "Text styles map to Dynamic Type; fixed font sizes do not scale with accessibility settings."
    public const val GESTURES: String =
        "Swipe, drag and long-press gestures have no generated equivalent and are dropped."
    public const val NAVIGATION_TRANSITION: String =
        "Navigation uses NavigationStack pushes; custom transitions and shared elements are not generated."
    public const val THEME_DYNAMIC_COLOR: String =
        "Theme colours are static palette values for light and dark; wallpaper dynamic colour is not available."
    public const val SAFE_AREA: String =
        "Safe-area handling follows SwiftUI defaults; custom inset behaviour needs host code."
    public const val SCROLL_INDICATORS: String =
        "Scroll indicators and bounce behaviour follow SwiftUI defaults."
    public const val BADGE_ANCHOR: String =
        "Badges overlay their parent corner; anchored badge placement is approximated."
    public const val PROGRESS_STYLE: String =
        "Progress uses native ProgressView styles; custom track colours are limited by the platform."
    public const val GRID_LAZY: String =
        "Grids use LazyVGrid; item sizing follows adaptive columns rather than exact source measurements."
    public const val STATE_RESTORATION: String =
        "Model state is not restored across launches; scene storage is not generated."
    public const val KEYBOARD_AVOIDANCE: String =
        "Keyboard avoidance follows SwiftUI defaults; custom focus chains need host code."

    /** Every loss in the catalogue. */
    public val catalogue: List<String> =
        listOf(
            ACTION_STUB,
            BINDING_MODEL,
            ICON_SYMBOL,
            ELEVATION_SHADOW,
            CONDITIONAL_ANIMATION,
            REPEAT_IDENTITY,
            COMPONENT_PARAMS,
            DIALOG_SHEET,
            TABS_BADGE,
            SLIDER_TICKS,
            CHECKBOX_STYLE,
            IMAGE_ASYNC,
            FONT_DYNAMIC_TYPE,
            GESTURES,
            NAVIGATION_TRANSITION,
            THEME_DYNAMIC_COLOR,
            SAFE_AREA,
            SCROLL_INDICATORS,
            BADGE_ANCHOR,
            PROGRESS_STYLE,
            GRID_LAZY,
            STATE_RESTORATION,
            KEYBOARD_AVOIDANCE,
        )

    /** Losses that always apply. */
    public val always: List<String> = listOf(THEME_DYNAMIC_COLOR, STATE_RESTORATION, FONT_DYNAMIC_TYPE)
}

/**
 * Pre-render validation for the SwiftUI backend, mirroring the HTML
 * checks with Swift-specific rules for symbols, routes and type names.
 */
public object SwiftDiagnostics {
    /** Every node kind the SwiftUI backend renders natively. */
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

    /** Validates a whole document. */
    public fun validate(
        document: MtDocument,
        ctx: SwiftRenderContext,
    ): List<MtDiagnostic> {
        val out = mutableListOf<MtDiagnostic>()
        if (document.screens.isEmpty()) {
            out += MtDiagnostic("swiftui.no-screens", "error", "Document has no screens to render as views.")
        }
        val seenViewNames = mutableSetOf<String>()
        val seenRoutes = mutableSetOf<String>()
        for (screen in document.screens) {
            val viewName = SwiftNames.screenViewName(screen.name)
            if (!seenViewNames.add(viewName)) {
                out +=
                    MtDiagnostic(
                        "swiftui.duplicate-view-name",
                        "error",
                        "Screens generate the same view struct '$viewName'.",
                        screen.id,
                    )
            }
            val route = screen.route.trim('/')
            if (route.isNotEmpty() && !seenRoutes.add(route)) {
                out +=
                    MtDiagnostic(
                        "swiftui.duplicate-route",
                        "error",
                        "Route '$route' is declared by more than one screen.",
                        screen.id,
                    )
            }
            if (screen.name.isBlank()) {
                out +=
                    MtDiagnostic(
                        "swiftui.blank-screen-name",
                        "warning",
                        "Screen name is blank; the generated view name will be generic.",
                        screen.id,
                    )
            }
            validateNode(screen.root, ctx, out, depth = 0)
        }
        val componentNames = mutableSetOf<String>()
        for (component in document.components) {
            val name = SwiftNames.componentName(component.name)
            if (!componentNames.add(name)) {
                out +=
                    MtDiagnostic(
                        "swiftui.duplicate-component",
                        "error",
                        "Component '$name' is declared more than once.",
                        component.id,
                    )
            }
            if (name in seenViewNames) {
                out +=
                    MtDiagnostic(
                        "swiftui.component-view-collision",
                        "error",
                        "Component '$name' collides with a screen view name.",
                        component.id,
                    )
            }
            validateNode(component.root, ctx, out, depth = 0)
        }
        return out
    }

    /** Validates one node subtree. */
    public fun validateNode(
        node: MtNode,
        ctx: SwiftRenderContext,
        out: MutableList<MtDiagnostic>,
        depth: Int,
    ) {
        if (depth > ctx.options.maxDepth) {
            out +=
                MtDiagnostic(
                    "swiftui.max-depth",
                    "error",
                    "Node tree exceeds the maximum render depth of ${ctx.options.maxDepth}.",
                    node.id,
                )
            return
        }
        if (node.kind !in knownKinds) {
            out +=
                MtDiagnostic(
                    "swiftui.unknown-kind",
                    "warning",
                    "Unknown node kind '${node.kind}' renders as an empty view with a label.",
                    node.id,
                )
        }
        validateCommonProps(node, out)
        when (node.kind) {
            "Image" -> validateImage(node, out)
            "Icon" -> validateIcon(node, out)
            "Button", "Chip", "Fab" -> validateActionable(node, out)
            "TextField" -> validateTextField(node, out)
            "Slider" -> validateSlider(node, out)
            "Tabs" -> validateTabs(node, out)
            "Dialog" -> validateDialog(node, out)
            "List", "Grid" -> validateCollection(node, out)
            "ComponentInstance" -> validateComponentInstance(node, ctx, out)
            "Conditional" -> validateConditional(node, out)
            "Repeat" -> validateRepeat(node, out)
            "Text" -> validateText(node, out)
            "Progress" -> validateProgress(node, out)
            "Scaffold" -> validateScaffold(node, out)
        }
        val childIds = mutableSetOf<String>()
        for (child in node.children) {
            if (!childIds.add(child.id.value)) {
                out +=
                    MtDiagnostic(
                        "swiftui.duplicate-node-id",
                        "warning",
                        "Sibling nodes share id '${child.id.value}'; state fields will be suffixed.",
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
            if (value is MtValue.Binding && !SwiftValues.isValidBindingPath(value.path)) {
                out +=
                    MtDiagnostic(
                        "swiftui.invalid-binding",
                        "error",
                        "Binding path '${value.path}' on prop '${prop.name}' is not a dotted identifier chain.",
                        node.id,
                    )
            }
            if (prop.name in setOf("color", "background", "borderColor") &&
                SwiftValues.colorExpr(value) == null &&
                value !is MtValue.Null &&
                value !is MtValue.Binding
            ) {
                out +=
                    MtDiagnostic(
                        "swiftui.invalid-color",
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
                            "swiftui.negative-size",
                            "warning",
                            "Prop '${prop.name}' is negative; SwiftUI frames will clamp the value.",
                            node.id,
                        )
                }
            }
        }
        if (node.kind in SwiftA11y.interactiveKinds &&
            SwiftA11y.labelFor(node) == null &&
            node.children.none { it.kind == "Text" }
        ) {
            out +=
                MtDiagnostic(
                    "swiftui.missing-accessible-name",
                    "warning",
                    "${node.kind} has no label, text or contentDescription for VoiceOver.",
                    node.id,
                )
        }
        if (SwiftValues.has(node, "onSwipe") ||
            SwiftValues.has(node, "onDrag") ||
            SwiftValues.has(node, "onLongPress")
        ) {
            out +=
                MtDiagnostic(
                    "swiftui.gesture-dropped",
                    "warning",
                    "Gesture handlers on ${node.kind} are not generated for SwiftUI.",
                    node.id,
                )
        }
    }

    private fun validateImage(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val src = SwiftValues.firstString(node, "src", "url", "image")
        if (src.isEmpty() && SwiftValues.binding(node, "src") == null) {
            out +=
                MtDiagnostic(
                    "swiftui.image-missing-src",
                    "error",
                    "Image has no src; a placeholder symbol will render.",
                    node.id,
                )
        }
        if (SwiftValues.firstString(node, "alt", "contentDescription", "label").isEmpty() &&
            !SwiftValues.bool(node, "decorative")
        ) {
            out +=
                MtDiagnostic(
                    "swiftui.image-missing-label",
                    "warning",
                    "Image has no accessibility label; VoiceOver will skip or guess it.",
                    node.id,
                )
        }
    }

    private fun validateIcon(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val icon = SwiftValues.firstString(node, "icon", "name", "src")
        if (icon.isEmpty()) {
            out +=
                MtDiagnostic(
                    "swiftui.icon-missing-name",
                    "error",
                    "Icon has no icon name; a placeholder symbol will render.",
                    node.id,
                )
        } else if (!SwiftSymbols.has(icon)) {
            out +=
                MtDiagnostic(
                    "swiftui.icon-unknown",
                    "warning",
                    "Icon '$icon' has no SF Symbol mapping; a placeholder will render.",
                    node.id,
                )
        }
    }

    private fun validateActionable(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val hasAction =
            SwiftValues.string(node, "onClick").isNotEmpty() ||
                SwiftValues.string(node, "route").isNotEmpty()
        if (!hasAction && SwiftValues.bool(node, "enabled", true)) {
            out +=
                MtDiagnostic(
                    "swiftui.action-missing",
                    "warning",
                    "${node.kind} has neither onClick nor route; it will render as an inert control.",
                    node.id,
                )
        }
    }

    private fun validateTextField(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (SwiftValues.firstString(node, "label", "placeholder", "contentDescription").isEmpty()) {
            out +=
                MtDiagnostic(
                    "swiftui.textfield-unlabelled",
                    "warning",
                    "TextField has no label or placeholder for VoiceOver.",
                    node.id,
                )
        }
    }

    private fun validateSlider(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val min = SwiftValues.number(node, "min") ?: 0.0
        val max = SwiftValues.number(node, "max") ?: 100.0
        val value = SwiftValues.number(node, "value")
        if (min >= max) {
            out +=
                MtDiagnostic(
                    "swiftui.slider-range",
                    "error",
                    "Slider min must be below max; the range will be repaired during generation.",
                    node.id,
                )
        }
        if (value != null && (value < min || value > max)) {
            out +=
                MtDiagnostic(
                    "swiftui.slider-value-out-of-range",
                    "warning",
                    "Slider value lies outside its range and will be clamped.",
                    node.id,
                )
        }
        val step = SwiftValues.number(node, "step")
        if (step != null && step <= 0.0) {
            out +=
                MtDiagnostic(
                    "swiftui.slider-step",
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
            out += MtDiagnostic("swiftui.tabs-empty", "error", "Tabs has no tab children.", node.id)
        }
        if (node.children.size > 5) {
            out +=
                MtDiagnostic(
                    "swiftui.tabs-overflow",
                    "warning",
                    "More than five tabs overflow into the More tab on iPhone.",
                    node.id,
                )
        }
        val labels = node.children.map { SwiftValues.firstString(it, "label", "text") }
        if (labels.any { it.isEmpty() }) {
            out += MtDiagnostic("swiftui.tab-unlabelled", "warning", "A tab child has no label or text.", node.id)
        }
    }

    private fun validateDialog(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (SwiftValues.firstString(node, "label", "title", "text").isEmpty()) {
            out +=
                MtDiagnostic(
                    "swiftui.dialog-unlabelled",
                    "warning",
                    "Dialog has no title for the sheet heading.",
                    node.id,
                )
        }
    }

    private fun validateCollection(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (node.children.isEmpty() && SwiftValues.binding(node, "items") == null) {
            out +=
                MtDiagnostic(
                    "swiftui.collection-empty",
                    "warning",
                    "${node.kind} has no children and no items binding; an empty state will render.",
                    node.id,
                )
        }
        if (node.kind == "Grid") {
            val columns = SwiftValues.number(node, "columns")?.toInt()
            if (columns != null && columns <= 0) {
                out += MtDiagnostic("swiftui.grid-columns", "error", "Grid columns must be positive.", node.id)
            }
        }
    }

    private fun validateComponentInstance(
        node: MtNode,
        ctx: SwiftRenderContext,
        out: MutableList<MtDiagnostic>,
    ) {
        val component = ctx.componentFor(node)
        if (component == null) {
            out +=
                MtDiagnostic(
                    "swiftui.component-unknown",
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
                        "swiftui.component-missing-param",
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
            SwiftValues.binding(node, "condition") != null ||
                SwiftValues.has(node, "visible") ||
                SwiftValues.string(node, "condition").isNotEmpty()
        if (!hasCondition) {
            out +=
                MtDiagnostic(
                    "swiftui.conditional-no-condition",
                    "warning",
                    "Conditional has no condition binding; children will always render.",
                    node.id,
                )
        }
    }

    private fun validateRepeat(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val hasItems =
            SwiftValues.binding(node, "items") != null ||
                node.prop("items") is MtValue.ListValue
        if (!hasItems) {
            out +=
                MtDiagnostic(
                    "swiftui.repeat-no-items",
                    "warning",
                    "Repeat has no items binding or literal list; children render once.",
                    node.id,
                )
        }
        if (node.children.isEmpty()) {
            out += MtDiagnostic("swiftui.repeat-empty", "error", "Repeat has no template children.", node.id)
        }
    }

    private fun validateText(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        if (SwiftValues.string(node, "text").isEmpty() &&
            SwiftValues.binding(node, "text") == null &&
            node.children.isEmpty()
        ) {
            out += MtDiagnostic("swiftui.text-empty", "warning", "Text node carries no text or binding.", node.id)
        }
    }

    private fun validateProgress(
        node: MtNode,
        out: MutableList<MtDiagnostic>,
    ) {
        val min = SwiftValues.number(node, "min") ?: 0.0
        val max = SwiftValues.number(node, "max") ?: 1.0
        if (min >= max) {
            out += MtDiagnostic("swiftui.progress-range", "error", "Progress min must be below max.", node.id)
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
                    "swiftui.scaffold-duplicate-slot",
                    "warning",
                    "Scaffold slot '$slot' is filled more than once.",
                    node.id,
                )
        }
    }

    /** Losses implied by the features a document actually uses. */
    public fun lossesFor(document: MtDocument): List<String> {
        val losses = LinkedHashSet(SwiftLosses.always)

        fun visit(node: MtNode) {
            when (node.kind) {
                "Icon", "Fab" -> losses += SwiftLosses.ICON_SYMBOL
                "Conditional" -> losses += SwiftLosses.CONDITIONAL_ANIMATION
                "Repeat" -> losses += SwiftLosses.REPEAT_IDENTITY
                "ComponentInstance" -> losses += SwiftLosses.COMPONENT_PARAMS
                "Dialog" -> losses += SwiftLosses.DIALOG_SHEET
                "Tabs" -> losses += SwiftLosses.TABS_BADGE
                "Slider" -> losses += SwiftLosses.SLIDER_TICKS
                "Checkbox" -> losses += SwiftLosses.CHECKBOX_STYLE
                "Image", "Avatar" -> losses += SwiftLosses.IMAGE_ASYNC
                "Scroll", "List" -> losses += SwiftLosses.SCROLL_INDICATORS
                "Grid" -> losses += SwiftLosses.GRID_LAZY
                "Badge" -> losses += SwiftLosses.BADGE_ANCHOR
                "Progress" -> losses += SwiftLosses.PROGRESS_STYLE
                "Scaffold", "TopBar", "BottomBar" -> losses += SwiftLosses.SAFE_AREA
                "TextField" -> losses += SwiftLosses.KEYBOARD_AVOIDANCE
            }
            if (SwiftValues.string(node, "onClick").isNotEmpty()) losses += SwiftLosses.ACTION_STUB
            if ((SwiftValues.number(node, "elevation") ?: 0.0) > 0.0) losses += SwiftLosses.ELEVATION_SHADOW
            if (SwiftValues.has(node, "onSwipe") || SwiftValues.has(node, "onDrag")) {
                losses += SwiftLosses.GESTURES
            }
            node.children.forEach(::visit)
        }
        document.screens.forEach { visit(it.root) }
        document.components.forEach { visit(it.root) }
        losses += SwiftLosses.BINDING_MODEL
        losses += SwiftLosses.NAVIGATION_TRANSITION
        return losses.toList()
    }
}
