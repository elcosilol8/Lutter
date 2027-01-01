package dev.rotalex.lutter.builtins.multitarget

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Category grouping used to browse the multi-target component catalog.
 */
public enum class CatalogCategory {
    LAYOUT,
    CONTENT,
    INPUT,
    ACTION,
    NAVIGATION,
    FEEDBACK,
    MEDIA,
    STRUCTURE,
    LOGIC,
}

/**
 * Value type expected by a catalog property definition.
 */
public enum class PropType {
    TEXT,
    NUMBER,
    BOOLEAN,
    COLOR,
    TOKEN,
    BINDING,
    ACTION,
    ENUM,
    DIMENSION,
    LIST,
    MAP,
}

/**
 * How faithfully a target can express a catalog kind.
 */
public enum class SupportLevel(
    public val score: Int,
) {
    FULL(100),
    PARTIAL(70),
    EMULATED(45),
    UNSUPPORTED(0),
}

/**
 * Whether a catalog kind accepts children and how they are organised.
 */
public enum class ChildPolicy {
    NONE,
    SINGLE,
    MULTIPLE,
    SLOTS,
}

/**
 * Definition of one property of a catalog kind.
 */
public data class CatalogPropDef(
    val name: String,
    val type: PropType,
    val required: Boolean = false,
    val defaultValue: MtValue? = null,
    val allowedValues: List<String> = emptyList(),
    val minValue: Double? = null,
    val maxValue: Double? = null,
    val description: String = "",
) {
    /**
     * Whether [value] matches the declared type and constraints.
     */
    public fun accepts(value: MtValue): Boolean {
        if (value is MtValue.Binding || value is MtValue.TokenRef) return true
        val typeName = type
        val typeOk =
            when (typeName) {
                PropType.TEXT, PropType.ACTION, PropType.ENUM -> value is MtValue.Text
                PropType.NUMBER, PropType.DIMENSION -> value is MtValue.Number
                PropType.BOOLEAN -> value is MtValue.Bool
                PropType.COLOR, PropType.TOKEN -> value is MtValue.Color || value is MtValue.Text
                PropType.BINDING -> value is MtValue.Binding
                PropType.LIST -> value is MtValue.ListValue
                PropType.MAP -> value is MtValue.MapValue
            }
        if (!typeOk) return false
        if (value is MtValue.Number) {
            if (minValue != null && value.value < minValue) return false
            if (maxValue != null && value.value > maxValue) return false
        }
        if (value is MtValue.Text && allowedValues.isNotEmpty() && value.value !in allowedValues) return false
        return true
    }

    /**
     * Human readable expectation used in diagnostics.
     */
    public fun expectation(): String {
        val base = type.name.lowercase()
        val range =
            when {
                minValue != null && maxValue != null -> " between $minValue and $maxValue"
                minValue != null -> " at least $minValue"
                maxValue != null -> " at most $maxValue"
                else -> ""
            }
        val allowed = if (allowedValues.isEmpty()) "" else " one of " + allowedValues.joinToString(", ")
        return base + range + allowed
    }
}

/**
 * Support of one catalog kind on one generation target.
 */
public data class TargetSupport(
    val target: MtTarget,
    val level: SupportLevel,
    val nativeName: String,
    val loss: String = "",
    val workaround: String = "",
) {
    /**
     * Whether generation can proceed, possibly with a declared loss.
     */
    val generatable: Boolean get() = level != SupportLevel.UNSUPPORTED

    /**
     * Whether generation is lossless on this target.
     */
    val lossless: Boolean get() = level == SupportLevel.FULL
}

/**
 * One component kind in the multi-target catalog.
 */
public data class CatalogEntry(
    val kind: String,
    val displayName: String,
    val category: CatalogCategory,
    val description: String,
    val keywords: List<String> = emptyList(),
    val childPolicy: ChildPolicy = ChildPolicy.NONE,
    val fallbackKind: String = kind,
    val props: List<CatalogPropDef> = emptyList(),
    val supports: List<TargetSupport> = emptyList(),
) {
    /**
     * Property definition by [name], or null when undeclared.
     */
    public fun prop(name: String): CatalogPropDef? = props.firstOrNull { it.name == name }

    /**
     * Required property definitions.
     */
    public fun requiredProps(): List<CatalogPropDef> = props.filter { it.required }

    /**
     * Support record for [target], or null when the catalog has no row.
     */
    public fun support(target: MtTarget): TargetSupport? = supports.firstOrNull { it.target == target }

    /**
     * Support level for [target]; missing rows count as unsupported.
     */
    public fun level(target: MtTarget): SupportLevel = support(target)?.level ?: SupportLevel.UNSUPPORTED

    /**
     * Whether this kind is a container that accepts children.
     */
    val isContainer: Boolean get() = childPolicy != ChildPolicy.NONE

    /**
     * Targets where this kind generates without loss.
     */
    public fun losslessTargets(): List<MtTarget> = supports.filter { it.lossless }.map { it.target }

    /**
     * Targets where this kind cannot be generated at all.
     */
    public fun blockedTargets(): List<MtTarget> = MtTarget.values().filter { level(it) == SupportLevel.UNSUPPORTED }

    /**
     * Mean support score across every target, from 0 to 100.
     */
    public fun portabilityScore(): Int =
        if (supports.isEmpty()) 0 else supports.sumOf { it.level.score } / MtTarget.values().size
}

/**
 * Ranked catalog search hit.
 */
public data class CatalogSearchResult(
    val entry: CatalogEntry,
    val score: Int,
    val reasons: List<String>,
)

/**
 * Coverage of the whole catalog on one target.
 */
public data class CatalogCoverage(
    val target: MtTarget,
    val full: Int,
    val partial: Int,
    val emulated: Int,
    val unsupported: Int,
    val total: Int,
) {
    /**
     * Percentage of kinds that generate at all on this target.
     */
    public fun generatablePercent(): Int = if (total == 0) 100 else (total - unsupported) * 100 / total

    /**
     * Percentage of kinds that generate losslessly on this target.
     */
    public fun losslessPercent(): Int = if (total == 0) 100 else full * 100 / total

    /**
     * Weighted coverage score from 0 to 100.
     */
    public fun weightedScore(): Int =
        if (total == 0) {
            100
        } else {
            (full * 100 + partial * 70 + emulated * 45) / total
        }
}

/**
 * One planned substitution for a node that a target cannot express directly.
 */
public data class EmulationStep(
    val nodeId: MtId,
    val kind: String,
    val target: MtTarget,
    val level: SupportLevel,
    val nativeName: String,
    val loss: String,
    val fallbackKind: String,
)

/**
 * Comparison of two targets over a concrete document.
 */
public data class TargetComparison(
    val first: MtTarget,
    val second: MtTarget,
    val firstScore: Int,
    val secondScore: Int,
    val firstLosses: List<String>,
    val secondLosses: List<String>,
) {
    /**
     * Target with the higher score, or null on a tie.
     */
    public fun winner(): MtTarget? =
        when {
            firstScore > secondScore -> first
            secondScore > firstScore -> second
            else -> null
        }
}

/**
 * The multi-target component catalog: definitions per kind with typed props,
 * per-target support and losses, plus search, validation and node factory.
 */
public object MtCatalog {
    /**
     * Every catalog entry, in declaration order.
     */
    public val entries: List<CatalogEntry> =
        listOf(
            CatalogEntry(
                kind = "Column",
                displayName = "Column",
                category = CatalogCategory.LAYOUT,
                description = "Vertical stack of children",
                keywords = listOf("stack", "vertical", "flex", "column", "vstack"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "gap",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "gap of Column",
                        ),
                        CatalogPropDef(
                            name = "alignment",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("start"),
                            description = "alignment of Column",
                        ),
                        CatalogPropDef(
                            name = "arrangement",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("start"),
                            description = "arrangement of Column",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Column",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Column",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Column",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Column",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Column",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Column",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Column",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Column",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Column",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Column",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "View",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div flex-col",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "div",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "VStack",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "LinearLayout vertical",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Row",
                displayName = "Row",
                category = CatalogCategory.LAYOUT,
                description = "Horizontal stack of children",
                keywords = listOf("stack", "horizontal", "flex", "row", "hstack"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "gap",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "gap of Row",
                        ),
                        CatalogPropDef(
                            name = "alignment",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("center"),
                            description = "alignment of Row",
                        ),
                        CatalogPropDef(
                            name = "arrangement",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("start"),
                            description = "arrangement of Row",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Row",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Row",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Row",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Row",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Row",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Row",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Row",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Row",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Row",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Row",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "View",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div flex-row",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "div",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "HStack",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "LinearLayout horizontal",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Box",
                displayName = "Box",
                category = CatalogCategory.LAYOUT,
                description = "Overlapping container with alignment",
                keywords = listOf("overlay", "stack", "frame", "container"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Column",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "alignment",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("topStart"),
                            description = "alignment of Box",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Box",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Box",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Box",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Box",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Box",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Box",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Box",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Box",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Box",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Stack",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "View",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div relative",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "div",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "ZStack",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "FrameLayout",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Text",
                displayName = "Text",
                category = CatalogCategory.CONTENT,
                description = "Static or bound text run",
                keywords = listOf("label", "title", "paragraph", "caption"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Text",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "text",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "text of Text",
                        ),
                        CatalogPropDef(
                            name = "fontSize",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(16.0),
                            description = "fontSize of Text",
                        ),
                        CatalogPropDef(
                            name = "fontWeight",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("normal"),
                            description = "fontWeight of Text",
                        ),
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of Text",
                        ),
                        CatalogPropDef(
                            name = "maxLines",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "maxLines of Text",
                        ),
                        CatalogPropDef(
                            name = "alignment",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("start"),
                            description = "alignment of Text",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Text",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Text",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Text",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Text",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Text",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Text",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Text",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Text",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Text",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Text",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "Text",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "span",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "p",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "Text",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "TextView",
                            loss = "font weight needs font family resource",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Button",
                displayName = "Button",
                category = CatalogCategory.ACTION,
                description = "Tappable action button",
                keywords = listOf("cta", "tap", "press", "submit"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Chip",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text("Button"),
                            description = "label of Button",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of Button",
                        ),
                        CatalogPropDef(
                            name = "enabled",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "enabled of Button",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of Button",
                        ),
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of Button",
                        ),
                        CatalogPropDef(
                            name = "cornerRadius",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(8.0),
                            description = "cornerRadius of Button",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Button",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Button",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Button",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Button",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Button",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Button",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Button",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Button",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Button",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "ElevatedButton",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "Pressable",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "button",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "button",
                            loss = "no pressed state without script",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "Button",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "Button",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Image",
                displayName = "Image",
                category = CatalogCategory.MEDIA,
                description = "Raster or vector image",
                keywords = listOf("picture", "photo", "img", "thumbnail"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "src",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "src of Image",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Image",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Image",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Image",
                        ),
                        CatalogPropDef(
                            name = "cornerRadius",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "cornerRadius of Image",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Image",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Image",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Image",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Image",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Image",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "AsyncImage",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Image.network",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "Image",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "img",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "img",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "AsyncImage",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "ImageView",
                            loss = "remote loading needs a loader library",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Icon",
                displayName = "Icon",
                category = CatalogCategory.MEDIA,
                description = "Named glyph from an icon set",
                keywords = listOf("glyph", "symbol", "pictogram"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Text",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "icon",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text("star"),
                            description = "icon of Icon",
                        ),
                        CatalogPropDef(
                            name = "size",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(24.0),
                            description = "size of Icon",
                        ),
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of Icon",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Icon",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Icon",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Icon",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Icon",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Icon",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Icon",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Icon",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Icon",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Icon",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Icon",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "Text glyph",
                            loss = "icon font or svg package required",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "svg",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "svg",
                            loss = "inline svg sprite required",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "Image systemName",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "ImageView",
                            loss = "vector drawable per icon",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "TextField",
                displayName = "TextField",
                category = CatalogCategory.INPUT,
                description = "Single or multi line text entry",
                keywords = listOf("input", "edit", "form", "field"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Text",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of TextField",
                        ),
                        CatalogPropDef(
                            name = "placeholder",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "placeholder of TextField",
                        ),
                        CatalogPropDef(
                            name = "value",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "value of TextField",
                        ),
                        CatalogPropDef(
                            name = "enabled",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "enabled of TextField",
                        ),
                        CatalogPropDef(
                            name = "keyboardType",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("text"),
                            description = "keyboardType of TextField",
                        ),
                        CatalogPropDef(
                            name = "obscureText",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "obscureText of TextField",
                        ),
                        CatalogPropDef(
                            name = "maxLines",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(1.0),
                            description = "maxLines of TextField",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of TextField",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of TextField",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of TextField",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of TextField",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of TextField",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of TextField",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of TextField",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of TextField",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "OutlinedTextField",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "TextField",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "TextInput",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "input",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.PARTIAL,
                            nativeName = "input",
                            loss = "label association and validation are manual",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "TextField",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "EditText",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Switch",
                displayName = "Switch",
                category = CatalogCategory.INPUT,
                description = "Boolean toggle switch",
                keywords = listOf("toggle", "on", "off"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Checkbox",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "checked",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "checked of Switch",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Switch",
                        ),
                        CatalogPropDef(
                            name = "enabled",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "enabled of Switch",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of Switch",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Switch",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Switch",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Switch",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Switch",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Switch",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Switch",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Switch",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Switch",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Switch",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Switch",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "Switch",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "input checkbox",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "input checkbox",
                            loss = "styled checkbox emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "Toggle",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "Switch",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Checkbox",
                displayName = "Checkbox",
                category = CatalogCategory.INPUT,
                description = "Boolean checkbox with label",
                keywords = listOf("check", "tick", "select"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Switch",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "checked",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "checked of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "enabled",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "enabled of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Checkbox",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Checkbox",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Checkbox",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Checkbox",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "Pressable check",
                            loss = "custom pressable emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "input checkbox",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "input checkbox",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.EMULATED,
                            nativeName = "Toggle checkbox style",
                            loss = "toggle style emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "CheckBox",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Slider",
                displayName = "Slider",
                category = CatalogCategory.INPUT,
                description = "Continuous value slider",
                keywords = listOf("range", "scrub", "seek"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Progress",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "value",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "value of Slider",
                        ),
                        CatalogPropDef(
                            name = "min",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "min of Slider",
                        ),
                        CatalogPropDef(
                            name = "max",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(100.0),
                            description = "max of Slider",
                        ),
                        CatalogPropDef(
                            name = "enabled",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "enabled of Slider",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Slider",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Slider",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Slider",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Slider",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Slider",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Slider",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Slider",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Slider",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Slider",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Slider",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Slider",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "custom slider",
                            loss = "community slider or custom gesture view",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "input range",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "input range",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "Slider",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "SeekBar",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Card",
                displayName = "Card",
                category = CatalogCategory.STRUCTURE,
                description = "Elevated surface grouping content",
                keywords = listOf("surface", "panel", "tile"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "elevation",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(2.0),
                            description = "elevation of Card",
                        ),
                        CatalogPropDef(
                            name = "cornerRadius",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(12.0),
                            description = "cornerRadius of Card",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of Card",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of Card",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Card",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Card",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Card",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Card",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Card",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Card",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Card",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Card",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Card",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Card",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "View",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div card",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.PARTIAL,
                            nativeName = "section",
                            loss = "elevation becomes box shadow approximation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.EMULATED,
                            nativeName = "RoundedRectangle group",
                            loss = "background shape emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "CardView",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "List",
                displayName = "List",
                category = CatalogCategory.STRUCTURE,
                description = "Scrollable vertical collection",
                keywords = listOf("scroll", "feed", "rows"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Column",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "gap",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "gap of List",
                        ),
                        CatalogPropDef(
                            name = "arrangement",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("start"),
                            description = "arrangement of List",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of List",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of List",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of List",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of List",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of List",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of List",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of List",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of List",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "LazyColumn",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "ListView",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "FlatList",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "ul",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.PARTIAL,
                            nativeName = "ul",
                            loss = "no virtualization",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "List",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "RecyclerView",
                            loss = "adapter and view holder boilerplate",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "ListItem",
                displayName = "ListItem",
                category = CatalogCategory.STRUCTURE,
                description = "Row with leading, headline and trailing slots",
                keywords = listOf("row", "cell", "entry"),
                childPolicy = ChildPolicy.SLOTS,
                fallbackKind = "Row",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "label of ListItem",
                        ),
                        CatalogPropDef(
                            name = "subtitle",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "subtitle of ListItem",
                        ),
                        CatalogPropDef(
                            name = "icon",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "icon of ListItem",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of ListItem",
                        ),
                        CatalogPropDef(
                            name = "enabled",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "enabled of ListItem",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of ListItem",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of ListItem",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of ListItem",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of ListItem",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of ListItem",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of ListItem",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of ListItem",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of ListItem",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "ListItem",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "ListTile",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "Pressable row",
                            loss = "composed row emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "li",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "li",
                            loss = "composed row emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.EMULATED,
                            nativeName = "HStack row",
                            loss = "composed row emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.EMULATED,
                            nativeName = "LinearLayout row",
                            loss = "composed row emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "TopBar",
                displayName = "TopBar",
                category = CatalogCategory.NAVIGATION,
                description = "Top app bar with title and actions",
                keywords = listOf("header", "toolbar", "appbar"),
                childPolicy = ChildPolicy.SLOTS,
                fallbackKind = "Row",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "label of TopBar",
                        ),
                        CatalogPropDef(
                            name = "icon",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "icon of TopBar",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of TopBar",
                        ),
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of TopBar",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of TopBar",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of TopBar",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of TopBar",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of TopBar",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of TopBar",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of TopBar",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of TopBar",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of TopBar",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "TopAppBar",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Scaffold appBar",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "View header",
                            loss = "custom header view",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "header",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "header",
                            loss = "sticky header emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "navigationTitle toolbar",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "Toolbar",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "BottomBar",
                displayName = "BottomBar",
                category = CatalogCategory.NAVIGATION,
                description = "Bottom navigation bar",
                keywords = listOf("tabbar", "footer", "navigation"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Row",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "selectedIndex",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "selectedIndex of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of BottomBar",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of BottomBar",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "NavigationBar",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "BottomNavigationBar",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "View tabbar",
                            loss = "custom tab bar or navigation library",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "nav",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "nav",
                            loss = "fixed footer emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "TabView tabItem",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "BottomNavigationView",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Tabs",
                displayName = "Tabs",
                category = CatalogCategory.NAVIGATION,
                description = "Tab strip switching panels",
                keywords = listOf("segmented", "pages", "sections"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Row",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "selectedIndex",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "selectedIndex of Tabs",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Tabs",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Tabs",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Tabs",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Tabs",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Tabs",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Tabs",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Tabs",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Tabs",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Tabs",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "TabRow",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "TabBar",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "Pressable tabs",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div tabs",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "div tabs",
                            loss = "radio input or script emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.PARTIAL,
                            nativeName = "Picker segmented",
                            loss = "segmented picker has limited styling",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "TabLayout",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Chip",
                displayName = "Chip",
                category = CatalogCategory.ACTION,
                description = "Compact selectable token",
                keywords = listOf("tag", "filter", "pill"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Button",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "label of Chip",
                        ),
                        CatalogPropDef(
                            name = "checked",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "checked of Chip",
                        ),
                        CatalogPropDef(
                            name = "icon",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "icon of Chip",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of Chip",
                        ),
                        CatalogPropDef(
                            name = "enabled",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "enabled of Chip",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Chip",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Chip",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Chip",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Chip",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Chip",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Chip",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Chip",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Chip",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "FilterChip",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Chip",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "Pressable pill",
                            loss = "pressable pill emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "button chip",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "button chip",
                            loss = "styled button emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.EMULATED,
                            nativeName = "Button capsule",
                            loss = "capsule button emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "Chip",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Fab",
                displayName = "Fab",
                category = CatalogCategory.ACTION,
                description = "Floating action button",
                keywords = listOf("floating", "plus", "create"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Button",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "icon",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text("add"),
                            description = "icon of Fab",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Fab",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of Fab",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of Fab",
                        ),
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of Fab",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Fab",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Fab",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Fab",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Fab",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Fab",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Fab",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Fab",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Fab",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "FloatingActionButton",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "FloatingActionButton",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "Pressable fab",
                            loss = "absolute pressable emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.EMULATED,
                            nativeName = "button fab",
                            loss = "fixed button emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "button fab",
                            loss = "fixed button emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.EMULATED,
                            nativeName = "Button overlay",
                            loss = "overlay button emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "FloatingActionButton",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Dialog",
                displayName = "Dialog",
                category = CatalogCategory.FEEDBACK,
                description = "Modal dialog surface",
                keywords = listOf("modal", "alert", "popup", "sheet"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Card",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "label of Dialog",
                        ),
                        CatalogPropDef(
                            name = "text",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "text of Dialog",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Dialog",
                        ),
                        CatalogPropDef(
                            name = "onClick",
                            type = PropType.ACTION,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "onClick of Dialog",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Dialog",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Dialog",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Dialog",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Dialog",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Dialog",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Dialog",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Dialog",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "AlertDialog",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "AlertDialog",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "Modal",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "dialog",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.PARTIAL,
                            nativeName = "dialog",
                            loss = "dialog element needs script to open",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "alert",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "AlertDialog",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Spacer",
                displayName = "Spacer",
                category = CatalogCategory.LAYOUT,
                description = "Flexible or fixed empty space",
                keywords = listOf("gap", "space", "filler"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Spacer",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Spacer",
                        ),
                        CatalogPropDef(
                            name = "weight",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "weight of Spacer",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Spacer",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Spacer",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Spacer",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Spacer",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Spacer",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Spacer",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Spacer",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Spacer",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "View",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div spacer",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "div",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "Spacer",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "Space",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Divider",
                displayName = "Divider",
                category = CatalogCategory.CONTENT,
                description = "Thin separator line",
                keywords = listOf("line", "rule", "separator", "hr"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of Divider",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(1.0),
                            description = "height of Divider",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Divider",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Divider",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Divider",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Divider",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Divider",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Divider",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Divider",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "HorizontalDivider",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Divider",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "View line",
                            loss = "styled view emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "hr",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "hr",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "Divider",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.EMULATED,
                            nativeName = "View line",
                            loss = "styled view emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Progress",
                displayName = "Progress",
                category = CatalogCategory.FEEDBACK,
                description = "Determinate or indeterminate progress",
                keywords = listOf("loading", "spinner", "bar"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Slider",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "value",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "value of Progress",
                        ),
                        CatalogPropDef(
                            name = "min",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "min of Progress",
                        ),
                        CatalogPropDef(
                            name = "max",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(1.0),
                            description = "max of Progress",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Progress",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Progress",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Progress",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Progress",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Progress",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Progress",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Progress",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Progress",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Progress",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "LinearProgressIndicator",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "LinearProgressIndicator",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.PARTIAL,
                            nativeName = "ActivityIndicator",
                            loss = "bar form needs custom view",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "progress",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "progress",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "ProgressView",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "ProgressBar",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Avatar",
                displayName = "Avatar",
                category = CatalogCategory.MEDIA,
                description = "Circular person or entity image",
                keywords = listOf("profile", "picture", "face"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Image",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "src",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "src of Avatar",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Avatar",
                        ),
                        CatalogPropDef(
                            name = "size",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(40.0),
                            description = "size of Avatar",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of Avatar",
                        ),
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of Avatar",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Avatar",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Avatar",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Avatar",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Avatar",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Avatar",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Avatar",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Avatar",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Avatar",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "AsyncImage circle",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "CircleAvatar",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "Image round",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.EMULATED,
                            nativeName = "img avatar",
                            loss = "border radius emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "img avatar",
                            loss = "border radius emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "AsyncImage circle",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.EMULATED,
                            nativeName = "ImageView circle",
                            loss = "circle crop needs drawable or library",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Badge",
                displayName = "Badge",
                category = CatalogCategory.FEEDBACK,
                description = "Small count or status badge",
                keywords = listOf("count", "dot", "notification"),
                childPolicy = ChildPolicy.NONE,
                fallbackKind = "Chip",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "label of Badge",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of Badge",
                        ),
                        CatalogPropDef(
                            name = "color",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "color of Badge",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Badge",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Badge",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Badge",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Badge",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Badge",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Badge",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Badge",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Badge",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Badge",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Badge",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "View badge",
                            loss = "positioned view emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "span badge",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "span badge",
                            loss = "styled span emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.EMULATED,
                            nativeName = "Text capsule",
                            loss = "capsule text emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.EMULATED,
                            nativeName = "TextView badge",
                            loss = "background drawable emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Scaffold",
                displayName = "Scaffold",
                category = CatalogCategory.STRUCTURE,
                description = "Screen scaffold with bar and body slots",
                keywords = listOf("page", "screen", "layout", "shell"),
                childPolicy = ChildPolicy.SLOTS,
                fallbackKind = "Column",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "background",
                            type = PropType.COLOR,
                            required = false,
                            defaultValue = MtValue.TokenRef("primary"),
                            description = "background of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Scaffold",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Scaffold",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "Scaffold",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "Scaffold",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.EMULATED,
                            nativeName = "View screen",
                            loss = "composed screen emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.EMULATED,
                            nativeName = "div page",
                            loss = "composed page emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "div page",
                            loss = "composed page emulation",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.PARTIAL,
                            nativeName = "NavigationStack",
                            loss = "navigation stack semantics differ",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "CoordinatorLayout",
                            loss = "coordinator behavior differs",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Scroll",
                displayName = "Scroll",
                category = CatalogCategory.LAYOUT,
                description = "Scrollable single child region",
                keywords = listOf("scrollview", "overflow"),
                childPolicy = ChildPolicy.SINGLE,
                fallbackKind = "Column",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "alignment",
                            type = PropType.ENUM,
                            required = false,
                            defaultValue = MtValue.Text("vertical"),
                            description = "alignment of Scroll",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Scroll",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Scroll",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Scroll",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Scroll",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Scroll",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Scroll",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Scroll",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Scroll",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "verticalScroll Column",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "SingleChildScrollView",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "ScrollView",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div overflow",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "div overflow",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "ScrollView",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.FULL,
                            nativeName = "ScrollView",
                            loss = "",
                            workaround = "",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Grid",
                displayName = "Grid",
                category = CatalogCategory.LAYOUT,
                description = "Two dimensional grid of cells",
                keywords = listOf("columns", "tiles", "masonry"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Column",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "columns",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(2.0),
                            description = "columns of Grid",
                        ),
                        CatalogPropDef(
                            name = "gap",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(8.0),
                            description = "gap of Grid",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of Grid",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of Grid",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of Grid",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of Grid",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of Grid",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of Grid",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Grid",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of Grid",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "LazyVerticalGrid",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "GridView",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "FlatList numColumns",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "div grid",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.FULL,
                            nativeName = "div grid",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "LazyVGrid",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "RecyclerView grid",
                            loss = "grid layout manager boilerplate",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "ComponentInstance",
                displayName = "ComponentInstance",
                category = CatalogCategory.STRUCTURE,
                description = "Instance of a user component",
                keywords = listOf("reuse", "instance", "embed"),
                childPolicy = ChildPolicy.SLOTS,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "component",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "component of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "padding",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "padding of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "margin",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "margin of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "width",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "width of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "height",
                            type = PropType.NUMBER,
                            required = false,
                            defaultValue = MtValue.Number(0.0),
                            description = "height of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "fillMaxWidth",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxWidth of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "fillMaxHeight",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(false),
                            description = "fillMaxHeight of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of ComponentInstance",
                        ),
                        CatalogPropDef(
                            name = "contentDescription",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "contentDescription of ComponentInstance",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "component call",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "widget call",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "component element",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "component element",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.EMULATED,
                            nativeName = "template include",
                            loss = "expanded inline at generation time",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "view call",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "include layout",
                            loss = "include cannot pass typed params",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Conditional",
                displayName = "Conditional",
                category = CatalogCategory.LOGIC,
                description = "Children shown when a binding holds",
                keywords = listOf("if", "when", "visibility", "branch"),
                childPolicy = ChildPolicy.MULTIPLE,
                fallbackKind = "Box",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "value",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "value of Conditional",
                        ),
                        CatalogPropDef(
                            name = "visible",
                            type = PropType.BOOLEAN,
                            required = false,
                            defaultValue = MtValue.Bool(true),
                            description = "visible of Conditional",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "if block",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "if collection",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "conditional render",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "conditional render",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.UNSUPPORTED,
                            nativeName = "template conditional",
                            loss = "no runtime condition without script",
                            workaround = "Use Box as fallback",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "if block",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "visibility toggle",
                            loss = "visibility toggled in code",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
            CatalogEntry(
                kind = "Repeat",
                displayName = "Repeat",
                category = CatalogCategory.LOGIC,
                description = "Child template repeated over a binding",
                keywords = listOf("loop", "foreach", "items"),
                childPolicy = ChildPolicy.SINGLE,
                fallbackKind = "List",
                props =
                    listOf(
                        CatalogPropDef(
                            name = "value",
                            type = PropType.TEXT,
                            required = true,
                            defaultValue = MtValue.Text(""),
                            description = "value of Repeat",
                        ),
                        CatalogPropDef(
                            name = "label",
                            type = PropType.TEXT,
                            required = false,
                            defaultValue = MtValue.Text(""),
                            description = "label of Repeat",
                        ),
                    ),
                supports =
                    listOf(
                        TargetSupport(
                            target = MtTarget.COMPOSE_MP,
                            level = SupportLevel.FULL,
                            nativeName = "forEach",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.FLUTTER,
                            level = SupportLevel.FULL,
                            nativeName = "map children",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_NATIVE,
                            level = SupportLevel.FULL,
                            nativeName = "map render",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.REACT_WEB,
                            level = SupportLevel.FULL,
                            nativeName = "map render",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.HTML_CSS,
                            level = SupportLevel.UNSUPPORTED,
                            nativeName = "template repeat",
                            loss = "no runtime repetition without script",
                            workaround = "Use List as fallback",
                        ),
                        TargetSupport(
                            target = MtTarget.SWIFTUI,
                            level = SupportLevel.FULL,
                            nativeName = "ForEach",
                            loss = "",
                            workaround = "",
                        ),
                        TargetSupport(
                            target = MtTarget.ANDROID_XML,
                            level = SupportLevel.PARTIAL,
                            nativeName = "adapter rows",
                            loss = "adapter generation required",
                            workaround = "Generated emulation keeps layout and action wiring",
                        ),
                    ),
            ),
        )

    private val byKindMap: Map<String, CatalogEntry> = entries.associateBy { it.kind }

    /**
     * Entry for [kind], or null when the kind is not catalogued.
     */
    public fun byKind(kind: String): CatalogEntry? = byKindMap[kind]

    /**
     * Whether [kind] exists in the catalog.
     */
    public fun contains(kind: String): Boolean = kind in byKindMap

    /**
     * All catalogued kind names, sorted.
     */
    public fun kinds(): List<String> = entries.map { it.kind }.sorted()

    /**
     * Entries in one [category], sorted by kind.
     */
    public fun byCategory(category: CatalogCategory): List<CatalogEntry> =
        entries.filter { it.category == category }.sortedBy { it.kind }

    /**
     * Entry count per category, including empty categories.
     */
    public fun categoryCounts(): Map<CatalogCategory, Int> =
        CatalogCategory.values().associateWith { category -> entries.count { it.category == category } }

    /**
     * Entries generatable on [target] at [minimum] level or better.
     */
    public fun forTarget(
        target: MtTarget,
        minimum: SupportLevel = SupportLevel.EMULATED,
    ): List<CatalogEntry> = entries.filter { it.level(target).score >= minimum.score }.sortedBy { it.kind }

    /**
     * Entries that are lossless on every target in [targets].
     */
    public fun losslessOnAll(targets: List<MtTarget>): List<CatalogEntry> =
        entries.filter { entry -> targets.all { entry.level(it) == SupportLevel.FULL } }

    /**
     * Entries sorted by portability, most portable first.
     */
    public fun mostPortable(limit: Int = entries.size): List<CatalogEntry> =
        entries
            .sortedWith(compareByDescending<CatalogEntry> { it.portabilityScore() }.thenBy { it.kind })
            .take(limit.coerceAtLeast(0))

    /**
     * Entries sorted by portability, least portable first.
     */
    public fun leastPortable(limit: Int = entries.size): List<CatalogEntry> =
        entries
            .sortedWith(compareBy<CatalogEntry> { it.portabilityScore() }.thenBy { it.kind })
            .take(limit.coerceAtLeast(0))

    /**
     * Coverage report of the catalog on [target].
     */
    public fun coverage(target: MtTarget): CatalogCoverage {
        var full = 0
        var partial = 0
        var emulated = 0
        var unsupported = 0
        for (entry in entries) {
            when (entry.level(target)) {
                SupportLevel.FULL -> full++
                SupportLevel.PARTIAL -> partial++
                SupportLevel.EMULATED -> emulated++
                SupportLevel.UNSUPPORTED -> unsupported++
            }
        }
        return CatalogCoverage(target, full, partial, emulated, unsupported, entries.size)
    }

    /**
     * Coverage reports for every target, best weighted score first.
     */
    public fun coverageRanking(): List<CatalogCoverage> =
        MtTarget.values().map { coverage(it) }.sortedByDescending { it.weightedScore() }

    /**
     * Support matrix as kind to target to level.
     */
    public fun supportMatrix(): Map<String, Map<MtTarget, SupportLevel>> =
        entries.associate { entry ->
            entry.kind to MtTarget.values().associateWith { entry.level(it) }
        }

    /**
     * Declared loss text for [kind] on [target], empty when lossless or unknown.
     */
    public fun lossFor(
        kind: String,
        target: MtTarget,
    ): String = byKind(kind)?.support(target)?.loss ?: ""

    /**
     * Native construct name for [kind] on [target], empty when unknown.
     */
    public fun nativeName(
        kind: String,
        target: MtTarget,
    ): String = byKind(kind)?.support(target)?.nativeName ?: ""

    /**
     * Fallback kind suggested when [kind] is unsupported on [target].
     */
    public fun fallbackFor(
        kind: String,
        target: MtTarget,
    ): String? {
        val entry = byKind(kind) ?: return null
        if (entry.level(target) != SupportLevel.UNSUPPORTED) return null
        val fallback = byKind(entry.fallbackKind) ?: return null
        return if (fallback.level(target) == SupportLevel.UNSUPPORTED) null else fallback.kind
    }

    /**
     * Ranked search over kind, display name, description, keywords and category.
     * Every query token must match something; exact kind matches rank first.
     */
    public fun search(
        query: String,
        target: MtTarget? = null,
        limit: Int = 20,
    ): List<CatalogSearchResult> {
        val tokens = query.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) {
            return entries
                .sortedBy { it.kind }
                .take(limit.coerceAtLeast(0))
                .map { CatalogSearchResult(it, 0, listOf("catalog")) }
        }
        val results = mutableListOf<CatalogSearchResult>()
        for (entry in entries) {
            if (target != null && entry.level(target) == SupportLevel.UNSUPPORTED) continue
            var score = 0
            val reasons = mutableListOf<String>()
            var matchedAll = true
            for (token in tokens) {
                var tokenScore = 0
                when {
                    entry.kind.lowercase() == token -> {
                        tokenScore = 100
                        reasons += "exact kind"
                    }

                    entry.kind.lowercase().startsWith(token) -> {
                        tokenScore = 60
                        reasons += "kind prefix"
                    }

                    entry.kind.lowercase().contains(token) -> {
                        tokenScore = 40
                        reasons += "kind"
                    }

                    entry.keywords.any { it == token } -> {
                        tokenScore = 35
                        reasons += "keyword"
                    }

                    entry.keywords.any { it.startsWith(token) } -> {
                        tokenScore = 25
                        reasons += "keyword prefix"
                    }

                    entry.category.name.lowercase() == token -> {
                        tokenScore = 20
                        reasons += "category"
                    }

                    entry.description.lowercase().contains(token) -> {
                        tokenScore = 10
                        reasons += "description"
                    }

                    entry.props.any { it.name.lowercase() == token } -> {
                        tokenScore = 15
                        reasons += "prop"
                    }
                }
                if (tokenScore == 0) {
                    matchedAll = false
                    break
                }
                score += tokenScore
            }
            if (matchedAll) {
                if (target != null) score += entry.level(target).score / 10
                results += CatalogSearchResult(entry, score, reasons.distinct())
            }
        }
        return results
            .sortedWith(
                compareByDescending<CatalogSearchResult> { it.score }.thenBy { it.entry.kind },
            ).take(limit.coerceAtLeast(0))
    }

    /**
     * Entries whose keywords or description mention [term].
     */
    public fun relatedTo(term: String): List<CatalogEntry> {
        val needle = term.lowercase()
        return entries.filter { entry ->
            entry.keywords.any { needle in it } || needle in entry.description.lowercase()
        }
    }

    /**
     * Default props for [kind] as node props, skipping null defaults.
     */
    public fun defaultProps(kind: String): List<MtProp> {
        val entry = byKind(kind) ?: return emptyList()
        return entry.props.mapNotNull { def ->
            def.defaultValue?.let { MtProp(def.name, it) }
        }
    }

    /**
     * Create a node of [kind] with catalog defaults merged under [overrides].
     * Unknown kinds still produce a node with only the overrides.
     */
    public fun createNode(
        kind: String,
        id: MtId,
        overrides: List<MtProp> = emptyList(),
    ): MtNode {
        val merged = LinkedHashMap<String, MtValue>()
        for (prop in defaultProps(kind)) merged[prop.name] = prop.value
        for (prop in overrides) merged[prop.name] = prop.value
        return MtNode(id = id, kind = kind, props = merged.map { MtProp(it.key, it.value) })
    }

    /**
     * Create a container node of [kind] wrapping [children] with defaults.
     */
    public fun createContainer(
        kind: String,
        id: MtId,
        children: List<MtNode>,
        overrides: List<MtProp> = emptyList(),
    ): MtNode = createNode(kind, id, overrides).copy(children = children)

    /**
     * Validate one node against the catalog and, when given, a [target].
     */
    public fun validateNode(
        node: MtNode,
        target: MtTarget? = null,
    ): List<MtDiagnostic> {
        val diagnostics = mutableListOf<MtDiagnostic>()
        val entry = byKind(node.kind)
        if (entry == null) {
            diagnostics +=
                MtDiagnostic(
                    code = "catalog.unknownKind",
                    severity = "error",
                    message = "Unknown component kind " + node.kind,
                    nodeId = node.id,
                )
            return diagnostics
        }
        val seen = mutableSetOf<String>()
        for (prop in node.props) {
            if (!seen.add(prop.name)) {
                diagnostics +=
                    MtDiagnostic(
                        code = "catalog.duplicateProp",
                        severity = "error",
                        message = "Duplicate prop " + prop.name + " on " + node.kind,
                        nodeId = node.id,
                    )
            }
            val def = entry.prop(prop.name)
            if (def == null) {
                diagnostics +=
                    MtDiagnostic(
                        code = "catalog.unknownProp",
                        severity = "warning",
                        message = "Prop " + prop.name + " is not declared for " + node.kind,
                        nodeId = node.id,
                    )
            } else if (!def.accepts(prop.value)) {
                diagnostics +=
                    MtDiagnostic(
                        code = "catalog.propType",
                        severity = "error",
                        message = "Prop " + prop.name + " of " + node.kind + " expects " + def.expectation(),
                        nodeId = node.id,
                    )
            }
        }
        for (def in entry.requiredProps()) {
            if (node.prop(def.name) == null) {
                diagnostics +=
                    MtDiagnostic(
                        code = "catalog.missingProp",
                        severity = "error",
                        message = node.kind + " requires prop " + def.name,
                        nodeId = node.id,
                    )
            }
        }
        when (entry.childPolicy) {
            ChildPolicy.NONE -> {
                if (node.children.isNotEmpty()) {
                    diagnostics +=
                        MtDiagnostic(
                            code = "catalog.unexpectedChildren",
                            severity = "error",
                            message = node.kind + " does not accept children",
                            nodeId = node.id,
                        )
                }
            }

            ChildPolicy.SINGLE -> {
                if (node.children.size > 1) {
                    diagnostics +=
                        MtDiagnostic(
                            code = "catalog.tooManyChildren",
                            severity = "error",
                            message = node.kind + " accepts a single child",
                            nodeId = node.id,
                        )
                }
            }

            ChildPolicy.MULTIPLE, ChildPolicy.SLOTS -> {
            }
        }
        if (target != null) {
            val support = entry.support(target)
            when (support?.level) {
                SupportLevel.UNSUPPORTED -> {
                    diagnostics +=
                        MtDiagnostic(
                            code = "catalog.unsupported",
                            severity = "error",
                            message =
                                node.kind + " is unsupported on " + target.name +
                                    "; fallback " + entry.fallbackKind,
                            nodeId = node.id,
                        )
                }

                SupportLevel.PARTIAL, SupportLevel.EMULATED -> {
                    diagnostics +=
                        MtDiagnostic(
                            code = "catalog.loss",
                            severity = "warning",
                            message = node.kind + " on " + target.name + ": " + support.loss,
                            nodeId = node.id,
                        )
                }

                else -> {
                }
            }
        }
        for (child in node.children) diagnostics += validateNode(child, target)
        return diagnostics
    }

    /**
     * Validate every screen root of [document] against the catalog.
     */
    public fun validateDocument(
        document: MtDocument,
        target: MtTarget? = null,
    ): List<MtDiagnostic> {
        val diagnostics = mutableListOf<MtDiagnostic>()
        for (screen in document.screens) diagnostics += validateNode(screen.root, target)
        for (component in document.components) diagnostics += validateNode(component.root, target)
        return diagnostics
    }

    /**
     * Every node in [root] flattened depth-first, root first.
     */
    public fun flatten(root: MtNode): List<MtNode> {
        val out = mutableListOf<MtNode>()

        fun walk(node: MtNode) {
            out += node
            for (child in node.children) walk(child)
        }
        walk(root)
        return out
    }

    /**
     * Kind histogram of a document across screens and components.
     */
    public fun kindHistogram(document: MtDocument): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        val roots = document.screens.map { it.root } + document.components.map { it.root }
        for (root in roots) {
            for (node in flatten(root)) {
                counts[node.kind] = (counts[node.kind] ?: 0) + 1
            }
        }
        return counts
    }

    /**
     * Document portability score for [target], weighted by node count.
     */
    public fun documentScore(
        document: MtDocument,
        target: MtTarget,
    ): Int {
        val histogram = kindHistogram(document)
        val total = histogram.values.sum()
        if (total == 0) return 100
        var weighted = 0
        for ((kind, count) in histogram) {
            val level = byKind(kind)?.level(target) ?: SupportLevel.UNSUPPORTED
            weighted += level.score * count
        }
        return weighted / total
    }

    /**
     * Losses a document would incur on [target], one line per affected kind.
     */
    public fun documentLosses(
        document: MtDocument,
        target: MtTarget,
    ): List<String> {
        val histogram = kindHistogram(document)
        val losses = mutableListOf<String>()
        for ((kind, count) in histogram.entries.sortedBy { it.key }) {
            val entry = byKind(kind)
            if (entry == null) {
                losses += kind + " x" + count + ": unknown kind"
                continue
            }
            val support = entry.support(target)
            if (support != null && support.level != SupportLevel.FULL) {
                losses += kind + " x" + count + " [" + support.level.name.lowercase() + "]: " +
                    support.loss.ifEmpty { support.nativeName }
            }
        }
        return losses
    }

    /**
     * Best target for [document] by weighted support score.
     */
    public fun bestTargetFor(document: MtDocument): MtTarget =
        MtTarget.values().maxByOrNull { documentScore(document, it) } ?: MtTarget.COMPOSE_MP

    /**
     * Targets ranked for [document], best first.
     */
    public fun rankTargetsFor(document: MtDocument): List<Pair<MtTarget, Int>> =
        MtTarget
            .values()
            .map { it to documentScore(document, it) }
            .sortedByDescending { it.second }

    /**
     * Compare two targets over [document].
     */
    public fun compareTargets(
        document: MtDocument,
        first: MtTarget,
        second: MtTarget,
    ): TargetComparison =
        TargetComparison(
            first = first,
            second = second,
            firstScore = documentScore(document, first),
            secondScore = documentScore(document, second),
            firstLosses = documentLosses(document, first),
            secondLosses = documentLosses(document, second),
        )

    /**
     * Substitution plan for every node of [root] that [target] cannot do losslessly.
     */
    public fun emulationPlan(
        root: MtNode,
        target: MtTarget,
    ): List<EmulationStep> {
        val steps = mutableListOf<EmulationStep>()
        for (node in flatten(root)) {
            val entry = byKind(node.kind) ?: continue
            val support = entry.support(target) ?: continue
            if (support.level == SupportLevel.FULL) continue
            steps +=
                EmulationStep(
                    nodeId = node.id,
                    kind = node.kind,
                    target = target,
                    level = support.level,
                    nativeName = support.nativeName,
                    loss = support.loss,
                    fallbackKind = entry.fallbackKind,
                )
        }
        return steps
    }

    /**
     * Nodes of [root] that block generation on [target].
     */
    public fun blockingNodes(
        root: MtNode,
        target: MtTarget,
    ): List<MtNode> =
        flatten(root).filter { node ->
            val entry = byKind(node.kind)
            entry == null || entry.level(target) == SupportLevel.UNSUPPORTED
        }

    /**
     * Self-audit of catalog completeness; empty means the catalog is coherent.
     */
    public fun audit(): List<String> {
        val issues = mutableListOf<String>()
        val seenKinds = mutableSetOf<String>()
        for (entry in entries) {
            if (!seenKinds.add(entry.kind)) issues += "duplicate kind " + entry.kind
            if (entry.description.isBlank()) issues += entry.kind + " has no description"
            if (entry.keywords.isEmpty()) issues += entry.kind + " has no keywords"
            if (entry.fallbackKind !in byKindMap) {
                issues += entry.kind + " fallback " + entry.fallbackKind + " is not catalogued"
            }
            val propNames = entry.props.map { it.name }
            if (propNames.size != propNames.distinct().size) issues += entry.kind + " has duplicate props"
            for (def in entry.props) {
                if (def.required && def.defaultValue == null) {
                    issues += entry.kind + "." + def.name + " is required without a default"
                }
                if (def.defaultValue != null && !def.accepts(def.defaultValue)) {
                    issues += entry.kind + "." + def.name + " default does not match its type"
                }
            }
            for (target in MtTarget.values()) {
                val support = entry.support(target)
                if (support == null) {
                    issues += entry.kind + " has no support row for " + target.name
                } else {
                    if (support.nativeName.isBlank()) {
                        issues += entry.kind + " has no native name for " + target.name
                    }
                    if (support.level != SupportLevel.FULL && support.loss.isBlank()) {
                        issues += entry.kind + " on " + target.name + " declares no loss"
                    }
                    if (support.level == SupportLevel.FULL && support.loss.isNotBlank()) {
                        issues += entry.kind + " on " + target.name + " is full but declares a loss"
                    }
                }
            }
        }
        return issues
    }

    /**
     * Markdown support matrix, one row per kind.
     */
    public fun markdownMatrix(): String {
        val builder = StringBuilder()
        builder.append("| Kind | Category |")
        for (target in MtTarget.values()) builder.append(" ").append(target.name).append(" |")
        builder.append("\n|---|---|")
        repeat(MtTarget.values().size) { builder.append("---|") }
        builder.append("\n")
        for (entry in entries.sortedBy { it.kind }) {
            builder
                .append("| ")
                .append(entry.kind)
                .append(" | ")
                .append(entry.category.name.lowercase())
                .append(" |")
            for (target in MtTarget.values()) {
                builder.append(" ").append(entry.level(target).name.lowercase()).append(" |")
            }
            builder.append("\n")
        }
        return builder.toString()
    }

    /**
     * Plain text catalog summary grouped by category.
     */
    public fun summary(): String {
        val builder = StringBuilder()
        for (category in CatalogCategory.values()) {
            val group = byCategory(category)
            if (group.isEmpty()) continue
            builder
                .append(category.name.lowercase())
                .append(" (")
                .append(group.size)
                .append("): ")
            builder.append(group.joinToString(", ") { it.kind })
            builder.append("\n")
        }
        return builder.toString().trimEnd()
    }
}

/**
 * Inspector editor widget kind for a catalog property.
 */
public enum class PropEditorKind {
    TEXT_FIELD,
    NUMBER_FIELD,
    SLIDER,
    TOGGLE,
    COLOR_PICKER,
    TOKEN_PICKER,
    ACTION_PICKER,
    DROPDOWN,
    BINDING_PICKER,
    LIST_EDITOR,
    MAP_EDITOR,
}

/**
 * One inspector row derived from a catalog property definition.
 */
public data class PropEditorRow(
    val propName: String,
    val label: String,
    val editor: PropEditorKind,
    val section: String,
    val required: Boolean,
    val currentValue: MtValue?,
    val isDefault: Boolean,
    val problem: String?,
)

/**
 * Builds inspector editor models from catalog definitions.
 */
public object CatalogInspector {
    /**
     * Editor widget for a property definition.
     */
    public fun editorFor(def: CatalogPropDef): PropEditorKind {
        val typeName = def.type
        return when (typeName) {
            PropType.TEXT -> {
                PropEditorKind.TEXT_FIELD
            }

            PropType.NUMBER, PropType.DIMENSION -> {
                if (def.minValue != null && def.maxValue != null) {
                    PropEditorKind.SLIDER
                } else {
                    PropEditorKind.NUMBER_FIELD
                }
            }

            PropType.BOOLEAN -> {
                PropEditorKind.TOGGLE
            }

            PropType.COLOR -> {
                PropEditorKind.COLOR_PICKER
            }

            PropType.TOKEN -> {
                PropEditorKind.TOKEN_PICKER
            }

            PropType.ACTION -> {
                PropEditorKind.ACTION_PICKER
            }

            PropType.ENUM -> {
                PropEditorKind.DROPDOWN
            }

            PropType.BINDING -> {
                PropEditorKind.BINDING_PICKER
            }

            PropType.LIST -> {
                PropEditorKind.LIST_EDITOR
            }

            PropType.MAP -> {
                PropEditorKind.MAP_EDITOR
            }
        }
    }

    /**
     * Inspector section for a property name.
     */
    public fun sectionFor(propName: String): String =
        when (propName) {
            "text", "label", "placeholder", "subtitle", "src", "icon",
            "contentDescription", "component", "value",
            -> "Content"

            "color", "background", "fontSize", "fontWeight", "cornerRadius",
            "elevation", "alignment",
            -> "Appearance"

            "padding", "margin", "gap", "width", "height", "fillMaxWidth",
            "fillMaxHeight", "arrangement", "weight", "size", "columns",
            -> "Layout"

            "onClick", "route", "enabled", "checked", "visible", "selectedIndex",
            "min", "max", "keyboardType", "obscureText", "maxLines",
            -> "Behavior"

            else -> "General"
        }

    /**
     * Human label for a camelCase property name.
     */
    public fun labelFor(propName: String): String {
        val builder = StringBuilder()
        for ((index, ch) in propName.withIndex()) {
            when {
                index == 0 -> builder.append(ch.uppercase())
                ch.isUpperCase() -> builder.append(' ').append(ch.lowercase())
                else -> builder.append(ch)
            }
        }
        return builder.toString()
    }

    /**
     * Inspector rows for [node], grouped in section order.
     */
    public fun rowsFor(node: MtNode): List<PropEditorRow> {
        val entry = MtCatalog.byKind(node.kind) ?: return emptyList()
        val sectionOrder = listOf("Content", "Appearance", "Layout", "Behavior", "General")
        return entry.props
            .map { def ->
                val current = node.prop(def.name)
                PropEditorRow(
                    propName = def.name,
                    label = labelFor(def.name),
                    editor = editorFor(def),
                    section = sectionFor(def.name),
                    required = def.required,
                    currentValue = current,
                    isDefault = current == null || current == def.defaultValue,
                    problem =
                        when {
                            def.required && current == null -> {
                                "required"
                            }

                            current != null && !def.accepts(current) -> {
                                "expects " + def.expectation()
                            }

                            else -> {
                                null
                            }
                        },
                )
            }.sortedWith(
                compareBy<PropEditorRow> { sectionOrder.indexOf(it.section) }
                    .thenBy { it.label },
            )
    }

    /**
     * Rows grouped by section, preserving row order.
     */
    public fun groupedRows(node: MtNode): Map<String, List<PropEditorRow>> = rowsFor(node).groupBy { it.section }

    /**
     * Format a value for display in the inspector.
     */
    public fun formatValue(value: MtValue?): String =
        when (value) {
            null -> {
                ""
            }

            is MtValue.Text -> {
                value.value
            }

            is MtValue.Number -> {
                formatNumber(value.value)
            }

            is MtValue.Bool -> {
                if (value.value) "true" else "false"
            }

            is MtValue.Color -> {
                "#" +
                    value.argb
                        .toString(16)
                        .uppercase()
                        .padStart(8, '0')
            }

            is MtValue.TokenRef -> {
                "token:" + value.name
            }

            is MtValue.Binding -> {
                "{" + value.path + "}"
            }

            is MtValue.ListValue -> {
                "[" + value.items.size + " items]"
            }

            is MtValue.MapValue -> {
                "{" + value.entries.size + " entries}"
            }

            MtValue.Null -> {
                "null"
            }
        }

    /**
     * Parse inspector text back into a value for [def]; null when invalid.
     */
    public fun parseValue(
        def: CatalogPropDef,
        text: String,
    ): MtValue? {
        val trimmed = text.trim()
        val typeName = def.type
        return when (typeName) {
            PropType.TEXT, PropType.ACTION, PropType.ENUM -> {
                MtValue.Text(trimmed)
            }

            PropType.NUMBER, PropType.DIMENSION -> {
                trimmed.toDoubleOrNull()?.let { MtValue.Number(it) }
            }

            PropType.BOOLEAN -> {
                when (trimmed.lowercase()) {
                    "true" -> MtValue.Bool(true)
                    "false" -> MtValue.Bool(false)
                    else -> null
                }
            }

            PropType.COLOR -> {
                parseColor(trimmed)
            }

            PropType.TOKEN -> {
                MtValue.TokenRef(trimmed.removePrefix("token:"))
            }

            PropType.BINDING -> {
                MtValue.Binding(trimmed.trim('{', '}'))
            }

            PropType.LIST, PropType.MAP -> {
                null
            }
        }
    }

    private fun parseColor(text: String): MtValue? {
        val hex = text.removePrefix("#")
        if (hex.length != 6 && hex.length != 8) return null
        val parsed = hex.toLongOrNull(16) ?: return null
        val argb = if (hex.length == 6) 0xFF000000L or parsed else parsed
        return MtValue.Color(argb)
    }

    private fun formatNumber(value: Double): String {
        if (value == value.toLong().toDouble()) return value.toLong().toString()
        val scaled = (value * 100.0).toLong()
        val whole = scaled / 100L
        val fraction = (scaled % 100L).toString().padStart(2, '0').trimEnd('0')
        return whole.toString() + "." + fraction
    }
}

/**
 * Readiness of a document for one target.
 */
public data class TargetReadiness(
    val target: MtTarget,
    val score: Int,
    val blocking: Int,
    val losses: List<String>,
    val ready: Boolean,
)

/**
 * Per-target readiness reports for a document.
 */
public object CatalogReadiness {
    /**
     * Readiness for [document] on [target]; ready means no blocking nodes
     * and a score at or above [minScore].
     */
    public fun forTarget(
        document: MtDocument,
        target: MtTarget,
        minScore: Int = 70,
    ): TargetReadiness {
        val roots =
            document.screens.map { it.root } +
                document.components.map { it.root }
        val blocking = roots.sumOf { MtCatalog.blockingNodes(it, target).size }
        val score = MtCatalog.documentScore(document, target)
        return TargetReadiness(
            target = target,
            score = score,
            blocking = blocking,
            losses = MtCatalog.documentLosses(document, target),
            ready = blocking == 0 && score >= minScore,
        )
    }

    /**
     * Readiness for every target, best score first.
     */
    public fun allTargets(document: MtDocument): List<TargetReadiness> =
        MtTarget
            .values()
            .map { forTarget(document, it) }
            .sortedByDescending { it.score }

    /**
     * Targets the document can ship to today.
     */
    public fun shippableTargets(document: MtDocument): List<MtTarget> =
        allTargets(document).filter { it.ready }.map { it.target }

    /**
     * One-line readiness summary.
     */
    public fun summary(document: MtDocument): String =
        allTargets(document).joinToString(", ") { readiness ->
            readiness.target.name.lowercase() + " " + readiness.score +
                if (readiness.ready) " ready" else " blocked"
        }
}

/**
 * Palette grouping of catalog entries for the insert panel.
 */
public object CatalogPalette {
    /**
     * Entries grouped by category for palette sections.
     */
    public fun sections(target: MtTarget? = null): Map<CatalogCategory, List<CatalogEntry>> =
        CatalogCategory
            .values()
            .associateWith { category ->
                MtCatalog.byCategory(category).filter { entry ->
                    target == null ||
                        entry.level(target) != SupportLevel.UNSUPPORTED
                }
            }.filterValues { it.isNotEmpty() }

    /**
     * Frequently inserted kinds, in palette order.
     */
    public val frequentKinds: List<String> =
        listOf(
            "Text",
            "Button",
            "Column",
            "Row",
            "Image",
            "Card",
            "TextField",
            "List",
            "Icon",
            "Spacer",
        )

    /**
     * Frequent entries that are generatable on [target].
     */
    public fun frequent(target: MtTarget? = null): List<CatalogEntry> =
        frequentKinds
            .mapNotNull { MtCatalog.byKind(it) }
            .filter { entry ->
                target == null ||
                    entry.level(target) != SupportLevel.UNSUPPORTED
            }

    /**
     * Recently used kinds first, then the rest of the catalog.
     */
    public fun withRecents(recentKinds: List<String>): List<CatalogEntry> {
        val recents =
            recentKinds
                .distinct()
                .mapNotNull { MtCatalog.byKind(it) }
        val rest =
            MtCatalog.entries
                .filter { it !in recents }
                .sortedBy { it.kind }
        return recents + rest
    }
}
