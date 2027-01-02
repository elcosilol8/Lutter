package dev.rotalex.lutter.model.multitarget

/**
 * Targets a multi-target document can be generated for.
 */
public enum class MtTarget {
    COMPOSE_MP,
    FLUTTER,
    REACT_NATIVE,
    REACT_WEB,
    HTML_CSS,
    SWIFTUI,
    ANDROID_XML,
    ;

    /**
     * Stable lowercase identifier used in files, diagnostics and CLI flags.
     */
    public val slug: String get() = name.lowercase().replace('_', '-')

    /**
     * Human readable label for editor and report surfaces.
     */
    public val label: String
        get() =
            when (this) {
                COMPOSE_MP -> "Compose Multiplatform"
                FLUTTER -> "Flutter"
                REACT_NATIVE -> "React Native"
                REACT_WEB -> "React Web"
                HTML_CSS -> "HTML and CSS"
                SWIFTUI -> "SwiftUI"
                ANDROID_XML -> "Android XML"
            }

    /**
     * Primary source file extension produced by backends for this target.
     */
    public val primaryExtension: String
        get() =
            when (this) {
                COMPOSE_MP -> "kt"
                FLUTTER -> "dart"
                REACT_NATIVE -> "tsx"
                REACT_WEB -> "tsx"
                HTML_CSS -> "html"
                SWIFTUI -> "swift"
                ANDROID_XML -> "xml"
            }

    /**
     * Whether the target renders on a native mobile runtime.
     */
    public val isNativeMobile: Boolean
        get() = this == FLUTTER || this == REACT_NATIVE || this == SWIFTUI || this == ANDROID_XML

    /**
     * Whether the target renders in a browser document.
     */
    public val isWeb: Boolean get() = this == REACT_WEB || this == HTML_CSS

    public companion object {
        /**
         * Parses a slug or enum name, returning null for unknown input.
         */
        public fun parse(raw: String): MtTarget? {
            val normalized =
                raw
                    .trim()
                    .uppercase()
                    .replace('-', '_')
                    .replace(' ', '_')
            return entries.firstOrNull { it.name == normalized }
        }

        /**
         * Parses a slug or enum name, throwing with the accepted values listed.
         */
        public fun require(raw: String): MtTarget =
            parse(raw) ?: throw IllegalArgumentException(
                "Unknown target '" + raw + "'. Expected one of: " + entries.joinToString { it.slug },
            )
    }
}

/**
 * Stable identifier for documents, screens, nodes, components and resources.
 */
public data class MtId(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "MtId must not be blank" }
    }

    /**
     * Trimmed identifier text.
     */
    val normalized: String get() = value.trim()

    override fun toString(): String = value

    public companion object {
        /**
         * Builds an id from free text by slugifying it deterministically.
         */
        public fun slug(
            raw: String,
            fallback: String = "node",
        ): MtId {
            val builder = StringBuilder()
            var lastDash = false
            for (ch in raw.lowercase()) {
                when {
                    ch.isLetterOrDigit() -> {
                        builder.append(ch)
                        lastDash = false
                    }

                    !lastDash && builder.isNotEmpty() -> {
                        builder.append('-')
                        lastDash = true
                    }
                }
            }
            val cleaned = builder.toString().trim('-')
            return MtId(if (cleaned.isEmpty()) fallback else cleaned)
        }

        /**
         * True when the raw text is a well formed identifier.
         */
        public fun isValid(raw: String): Boolean {
            if (raw.isEmpty() || raw.length > 128) return false
            if (!raw.first().isLetter() && raw.first() != '_') return false
            return raw.all { it.isLetterOrDigit() || it == '-' || it == '_' || it == '.' }
        }
    }
}

/**
 * Neutral property value carried by the intermediate representation.
 */
public sealed interface MtValue {
    /**
     * Plain text value.
     */
    public data class Text(
        val value: String,
    ) : MtValue

    /**
     * Numeric value, always stored as a double.
     */
    public data class Number(
        val value: Double,
    ) : MtValue

    /**
     * Boolean value.
     */
    public data class Bool(
        val value: Boolean,
    ) : MtValue

    /**
     * ARGB color packed into a long, alpha in the highest byte.
     */
    public data class Color(
        val argb: Long,
    ) : MtValue

    /**
     * Reference to a named theme token.
     */
    public data class TokenRef(
        val name: String,
    ) : MtValue

    /**
     * Reference to runtime state by dotted path.
     */
    public data class Binding(
        val path: String,
    ) : MtValue

    /**
     * Ordered list of values.
     */
    public data class ListValue(
        val items: List<MtValue>,
    ) : MtValue

    /**
     * String keyed map of values.
     */
    public data class MapValue(
        val entries: Map<String, MtValue>,
    ) : MtValue

    /**
     * Explicit absence of a value.
     */
    public data object Null : MtValue
}

/**
 * One named property assignment on a node.
 */
public data class MtProp(
    val name: String,
    val value: MtValue,
)

/**
 * One node in a screen or component tree.
 */
public data class MtNode(
    val id: MtId,
    val kind: String,
    val props: List<MtProp> = emptyList(),
    val children: List<MtNode> = emptyList(),
    val slot: String? = null,
) {
    /**
     * Returns the value of the named property, or null when absent.
     */
    public fun prop(name: String): MtValue? = props.firstOrNull { it.name == name }?.value

    /**
     * Returns the named property as text, or the default when absent or not text.
     */
    public fun textProp(
        name: String,
        default: String = "",
    ): String = (prop(name) as? MtValue.Text)?.value ?: default

    /**
     * Returns the named property as a number, or the default.
     */
    public fun numberProp(
        name: String,
        default: Double = 0.0,
    ): Double = (prop(name) as? MtValue.Number)?.value ?: default

    /**
     * Returns the named property as a boolean, or the default.
     */
    public fun boolProp(
        name: String,
        default: Boolean = false,
    ): Boolean = (prop(name) as? MtValue.Bool)?.value ?: default

    /**
     * True when a property with this name is present, even if null valued.
     */
    public fun hasProp(name: String): Boolean = props.any { it.name == name }

    /**
     * Copy with the named property set, replacing any previous assignment.
     */
    public fun withProp(
        name: String,
        value: MtValue,
    ): MtNode = copy(props = props.filterNot { it.name == name } + MtProp(name, value))

    /**
     * Copy with several properties set in order.
     */
    public fun withProps(vararg assignments: Pair<String, MtValue>): MtNode =
        assignments.fold(this) { node, (name, value) -> node.withProp(name, value) }

    /**
     * Copy with the named property removed.
     */
    public fun withoutProp(name: String): MtNode = copy(props = props.filterNot { it.name == name })

    /**
     * Copy with one child appended.
     */
    public fun withChild(child: MtNode): MtNode = copy(children = children + child)

    /**
     * Copy with the children replaced.
     */
    public fun withChildren(newChildren: List<MtNode>): MtNode = copy(children = newChildren)

    /**
     * Direct children assigned to the named slot.
     */
    public fun childrenInSlot(slotName: String?): List<MtNode> = children.filter { it.slot == slotName }

    /**
     * Distinct slot names used by direct children, in first use order.
     */
    public fun childSlots(): List<String> = children.mapNotNull { it.slot }.distinct()
}

/**
 * One screen of a document, addressed by an optional route.
 */
public data class MtScreen(
    val id: MtId,
    val name: String,
    val root: MtNode,
    val route: String = "",
)

/**
 * Named set of design tokens; values may reference other tokens.
 */
public data class MtTheme(
    val name: String,
    val tokens: Map<String, MtValue> = emptyMap(),
    val dark: Boolean = false,
) {
    /**
     * Returns the raw token value, unresolved.
     */
    public fun token(name: String): MtValue? = tokens[name]

    /**
     * Copy with one token set.
     */
    public fun withToken(
        name: String,
        value: MtValue,
    ): MtTheme = copy(tokens = tokens + (name to value))

    /**
     * Copy with one token removed.
     */
    public fun withoutToken(name: String): MtTheme = copy(tokens = tokens - name)
}

/**
 * A reusable component definition with typed parameters.
 */
public data class MtComponent(
    val id: MtId,
    val name: String,
    val root: MtNode,
    val params: List<MtParam> = emptyList(),
) {
    /**
     * Parameter with the given name, if declared.
     */
    public fun param(name: String): MtParam? = params.firstOrNull { it.name == name }

    /**
     * Parameters that must be supplied by every instance.
     */
    public fun requiredParams(): List<MtParam> = params.filter { it.required }
}

/**
 * One declared component parameter.
 */
public data class MtParam(
    val name: String,
    val type: String,
    val default: MtValue? = null,
    val required: Boolean = false,
)

/**
 * External resource referenced by nodes, such as an image or a string.
 */
public data class MtResource(
    val id: MtId,
    val kind: String,
    val name: String,
    val value: String,
)

/**
 * Whole multi-target document: screens, theme, components and resources.
 */
public data class MtDocument(
    val id: MtId,
    val name: String,
    val schemaVersion: Int = 1,
    val screens: List<MtScreen> = emptyList(),
    val theme: MtTheme = MtTheme("default"),
    val components: List<MtComponent> = emptyList(),
    val resources: List<MtResource> = emptyList(),
) {
    /**
     * Screen with the given id, if present.
     */
    public fun screen(id: MtId): MtScreen? = screens.firstOrNull { it.id == id }

    /**
     * Screen with the given route, if present.
     */
    public fun screenByRoute(route: String): MtScreen? = screens.firstOrNull { it.route == route }

    /**
     * Component with the given id, if present.
     */
    public fun component(id: MtId): MtComponent? = components.firstOrNull { it.id == id }

    /**
     * Component with the given name, if present.
     */
    public fun componentByName(name: String): MtComponent? = components.firstOrNull { it.name == name }

    /**
     * Resource with the given name, if present.
     */
    public fun resourceByName(name: String): MtResource? = resources.firstOrNull { it.name == name }

    /**
     * True when the document has no screens, components or resources.
     */
    public fun isEmpty(): Boolean = screens.isEmpty() && components.isEmpty() && resources.isEmpty()
}

/**
 * One validation or generation finding.
 */
public data class MtDiagnostic(
    val code: String,
    val severity: String,
    val message: String,
    val nodeId: MtId? = null,
) {
    /**
     * True for error severity findings.
     */
    val isError: Boolean get() = severity == SEVERITY_ERROR

    /**
     * True for warning severity findings.
     */
    val isWarning: Boolean get() = severity == SEVERITY_WARNING

    public companion object {
        public const val SEVERITY_ERROR: String = "error"
        public const val SEVERITY_WARNING: String = "warning"
        public const val SEVERITY_INFO: String = "info"

        /**
         * Builds an error diagnostic.
         */
        public fun error(
            code: String,
            message: String,
            nodeId: MtId? = null,
        ): MtDiagnostic = MtDiagnostic(code, SEVERITY_ERROR, message, nodeId)

        /**
         * Builds a warning diagnostic.
         */
        public fun warning(
            code: String,
            message: String,
            nodeId: MtId? = null,
        ): MtDiagnostic = MtDiagnostic(code, SEVERITY_WARNING, message, nodeId)

        /**
         * Builds an info diagnostic.
         */
        public fun info(
            code: String,
            message: String,
            nodeId: MtId? = null,
        ): MtDiagnostic = MtDiagnostic(code, SEVERITY_INFO, message, nodeId)
    }
}

/**
 * One file emitted by a backend.
 */
public data class MtGeneratedFile(
    val path: String,
    val content: String,
) {
    /**
     * File name without directories.
     */
    val fileName: String get() = path.substringAfterLast('/')

    /**
     * Extension without the dot, empty when none.
     */
    val extension: String get() = fileName.substringAfterLast('.', "")

    /**
     * Number of lines in the content.
     */
    val lineCount: Int get() = if (content.isEmpty()) 0 else content.count { it == '\n' } + 1
}

/**
 * Result of generating one document for one target.
 */
public data class MtGenerationResult(
    val target: MtTarget,
    val files: List<MtGeneratedFile>,
    val diagnostics: List<MtDiagnostic> = emptyList(),
    val losses: List<String> = emptyList(),
) {
    /**
     * True when generation produced files without error diagnostics.
     */
    val succeeded: Boolean get() = files.isNotEmpty() && diagnostics.none { it.isError }

    /**
     * Total generated lines across all files.
     */
    val totalLines: Int get() = files.sumOf { it.lineCount }

    /**
     * File at the given path, if generated.
     */
    public fun file(path: String): MtGeneratedFile? = files.firstOrNull { it.path == path }
}

/**
 * Code generation backend for one target.
 */
public interface MtBackend {
    public val target: MtTarget

    /**
     * Generates source files for the document.
     */
    public fun generate(document: MtDocument): MtGenerationResult
}

/**
 * Canonical node kind names understood by every lane.
 */
public object MtNodeKinds {
    public const val COLUMN: String = "Column"
    public const val ROW: String = "Row"
    public const val BOX: String = "Box"
    public const val TEXT: String = "Text"
    public const val BUTTON: String = "Button"
    public const val IMAGE: String = "Image"
    public const val ICON: String = "Icon"
    public const val TEXT_FIELD: String = "TextField"
    public const val SWITCH: String = "Switch"
    public const val CHECKBOX: String = "Checkbox"
    public const val SLIDER: String = "Slider"
    public const val CARD: String = "Card"
    public const val LIST: String = "List"
    public const val LIST_ITEM: String = "ListItem"
    public const val TOP_BAR: String = "TopBar"
    public const val BOTTOM_BAR: String = "BottomBar"
    public const val TABS: String = "Tabs"
    public const val CHIP: String = "Chip"
    public const val FAB: String = "Fab"
    public const val DIALOG: String = "Dialog"
    public const val SPACER: String = "Spacer"
    public const val DIVIDER: String = "Divider"
    public const val PROGRESS: String = "Progress"
    public const val AVATAR: String = "Avatar"
    public const val BADGE: String = "Badge"
    public const val SCAFFOLD: String = "Scaffold"
    public const val SCROLL: String = "Scroll"
    public const val GRID: String = "Grid"
    public const val COMPONENT_INSTANCE: String = "ComponentInstance"
    public const val CONDITIONAL: String = "Conditional"
    public const val REPEAT: String = "Repeat"

    /**
     * Every canonical kind, in catalog order.
     */
    public val all: List<String> =
        listOf(
            COLUMN,
            ROW,
            BOX,
            TEXT,
            BUTTON,
            IMAGE,
            ICON,
            TEXT_FIELD,
            SWITCH,
            CHECKBOX,
            SLIDER,
            CARD,
            LIST,
            LIST_ITEM,
            TOP_BAR,
            BOTTOM_BAR,
            TABS,
            CHIP,
            FAB,
            DIALOG,
            SPACER,
            DIVIDER,
            PROGRESS,
            AVATAR,
            BADGE,
            SCAFFOLD,
            SCROLL,
            GRID,
            COMPONENT_INSTANCE,
            CONDITIONAL,
            REPEAT,
        )

    /**
     * True when the kind is canonical, case sensitive.
     */
    public fun isKnown(kind: String): Boolean = kind in all

    /**
     * Canonical spelling for a case-insensitive match, or null.
     */
    public fun canonical(kind: String): String? = all.firstOrNull { it.equals(kind.trim(), ignoreCase = true) }
}

/**
 * Canonical common property names understood by every lane.
 */
public object MtProps {
    public const val TEXT: String = "text"
    public const val LABEL: String = "label"
    public const val PLACEHOLDER: String = "placeholder"
    public const val COLOR: String = "color"
    public const val BACKGROUND: String = "background"
    public const val FONT_SIZE: String = "fontSize"
    public const val FONT_WEIGHT: String = "fontWeight"
    public const val PADDING: String = "padding"
    public const val MARGIN: String = "margin"
    public const val GAP: String = "gap"
    public const val WIDTH: String = "width"
    public const val HEIGHT: String = "height"
    public const val FILL_MAX_WIDTH: String = "fillMaxWidth"
    public const val FILL_MAX_HEIGHT: String = "fillMaxHeight"
    public const val ALIGNMENT: String = "alignment"
    public const val ARRANGEMENT: String = "arrangement"
    public const val CORNER_RADIUS: String = "cornerRadius"
    public const val ELEVATION: String = "elevation"
    public const val ENABLED: String = "enabled"
    public const val VISIBLE: String = "visible"
    public const val CONTENT_DESCRIPTION: String = "contentDescription"
    public const val ON_CLICK: String = "onClick"
    public const val ROUTE: String = "route"
    public const val SRC: String = "src"
    public const val ICON: String = "icon"
    public const val CHECKED: String = "checked"
    public const val VALUE: String = "value"
    public const val MIN: String = "min"
    public const val MAX: String = "max"

    /**
     * Every canonical common property, in catalog order.
     */
    public val all: List<String> =
        listOf(
            TEXT,
            LABEL,
            PLACEHOLDER,
            COLOR,
            BACKGROUND,
            FONT_SIZE,
            FONT_WEIGHT,
            PADDING,
            MARGIN,
            GAP,
            WIDTH,
            HEIGHT,
            FILL_MAX_WIDTH,
            FILL_MAX_HEIGHT,
            ALIGNMENT,
            ARRANGEMENT,
            CORNER_RADIUS,
            ELEVATION,
            ENABLED,
            VISIBLE,
            CONTENT_DESCRIPTION,
            ON_CLICK,
            ROUTE,
            SRC,
            ICON,
            CHECKED,
            VALUE,
            MIN,
            MAX,
        )

    /**
     * True when the property is a canonical common property.
     */
    public fun isCommon(name: String): Boolean = name in all
}
