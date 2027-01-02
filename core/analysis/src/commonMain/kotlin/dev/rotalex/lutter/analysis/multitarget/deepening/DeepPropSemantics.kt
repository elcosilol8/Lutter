package dev.rotalex.lutter.analysis.multitarget.deepening

/**
 * Semantic profile of one property name.
 *
 * The flags drive invalidation granularity: a paint-only change must not
 * remeasure a subtree, an inheritable change must dirty descendants that do
 * not override it, and a tokenable property participates in theme analysis.
 */
public data class DeepPropProfile(
    val name: String,
    val valueType: String,
    val category: String,
    val affectsLayout: Boolean,
    val affectsPaint: Boolean,
    val isTokenable: Boolean,
    val isAnimatable: Boolean,
    val isInheritable: Boolean,
    val unit: String,
) {
    /**
     * True when changing this property can be handled by repaint alone.
     */
    val isPaintOnly: Boolean get() = affectsPaint && !affectsLayout

    /**
     * True when changing this property forces remeasure of the node.
     */
    val forcesRemeasure: Boolean get() = affectsLayout

    /**
     * Invalidation scope a change to this property requires.
     */
    val invalidationScope: DeepInvalidationScope
        get() =
            when {
                isInheritable && affectsLayout -> DeepInvalidationScope.SUBTREE_LAYOUT
                isInheritable -> DeepInvalidationScope.SUBTREE_PAINT
                affectsLayout -> DeepInvalidationScope.NODE_LAYOUT
                affectsPaint -> DeepInvalidationScope.NODE_PAINT
                else -> DeepInvalidationScope.METADATA
            }
}

/**
 * How far a property change must propagate through the tree.
 */
public enum class DeepInvalidationScope {
    METADATA,
    NODE_PAINT,
    NODE_LAYOUT,
    SUBTREE_PAINT,
    SUBTREE_LAYOUT,
    ;

    /**
     * True when this scope includes layout work.
     */
    public val includesLayout: Boolean
        get() = this == NODE_LAYOUT || this == SUBTREE_LAYOUT

    /**
     * True when this scope reaches descendants.
     */
    public val reachesDescendants: Boolean
        get() = this == SUBTREE_PAINT || this == SUBTREE_LAYOUT

    /**
     * The wider of two scopes, for coalescing several changes into one pass.
     */
    public fun widenedWith(other: DeepInvalidationScope): DeepInvalidationScope =
        if (ordinal >= other.ordinal) this else other
}

/**
 * Catalog of property semantics plus classification queries.
 */
public object DeepPropSemantics {
    /**
     * Every known property profile, in catalog order.
     */
    public val all: List<DeepPropProfile> =
        listOf(
            DeepPropProfile(
                name = "text",
                valueType = "text",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "label",
                valueType = "text",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "placeholder",
                valueType = "text",
                category = "CONTENT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "color",
                valueType = "color",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = true,
                unit = "argb",
            ),
            DeepPropProfile(
                name = "background",
                valueType = "color",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "argb",
            ),
            DeepPropProfile(
                name = "fontSize",
                valueType = "dimension",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = true,
                unit = "sp",
            ),
            DeepPropProfile(
                name = "fontWeight",
                valueType = "enum",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = false,
                isInheritable = true,
                unit = "",
            ),
            DeepPropProfile(
                name = "padding",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "margin",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "gap",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "width",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "height",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "fillMaxWidth",
                valueType = "bool",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "fillMaxHeight",
                valueType = "bool",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "alignment",
                valueType = "enum",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "arrangement",
                valueType = "enum",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "cornerRadius",
                valueType = "dimension",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "elevation",
                valueType = "dimension",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "enabled",
                valueType = "bool",
                category = "BEHAVIOR",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "visible",
                valueType = "bool",
                category = "BEHAVIOR",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "contentDescription",
                valueType = "text",
                category = "ACCESSIBILITY",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "onClick",
                valueType = "action",
                category = "BEHAVIOR",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "route",
                valueType = "text",
                category = "BEHAVIOR",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "src",
                valueType = "resource",
                category = "CONTENT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "icon",
                valueType = "resource",
                category = "CONTENT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "checked",
                valueType = "bool",
                category = "BEHAVIOR",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = true,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "value",
                valueType = "number",
                category = "BEHAVIOR",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = true,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "min",
                valueType = "number",
                category = "BEHAVIOR",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "max",
                valueType = "number",
                category = "BEHAVIOR",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "opacity",
                valueType = "number",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "ratio",
            ),
            DeepPropProfile(
                name = "rotation",
                valueType = "number",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = true,
                isInheritable = false,
                unit = "deg",
            ),
            DeepPropProfile(
                name = "scale",
                valueType = "number",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = true,
                isInheritable = false,
                unit = "ratio",
            ),
            DeepPropProfile(
                name = "borderWidth",
                valueType = "dimension",
                category = "PAINT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "borderColor",
                valueType = "color",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "argb",
            ),
            DeepPropProfile(
                name = "shadowColor",
                valueType = "color",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "argb",
            ),
            DeepPropProfile(
                name = "letterSpacing",
                valueType = "dimension",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = false,
                isInheritable = true,
                unit = "sp",
            ),
            DeepPropProfile(
                name = "lineHeight",
                valueType = "dimension",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = false,
                isInheritable = true,
                unit = "sp",
            ),
            DeepPropProfile(
                name = "maxLines",
                valueType = "number",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = true,
                unit = "count",
            ),
            DeepPropProfile(
                name = "textAlign",
                valueType = "enum",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = true,
                unit = "",
            ),
            DeepPropProfile(
                name = "fontFamily",
                valueType = "text",
                category = "CONTENT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = true,
                isAnimatable = false,
                isInheritable = true,
                unit = "",
            ),
            DeepPropProfile(
                name = "weight",
                valueType = "number",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = true,
                isInheritable = false,
                unit = "ratio",
            ),
            DeepPropProfile(
                name = "aspectRatio",
                valueType = "number",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "ratio",
            ),
            DeepPropProfile(
                name = "minWidth",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "minHeight",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "maxWidth",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "maxHeight",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = true,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "offsetX",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "offsetY",
                valueType = "dimension",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = true,
                isInheritable = false,
                unit = "dp",
            ),
            DeepPropProfile(
                name = "zIndex",
                valueType = "number",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "count",
            ),
            DeepPropProfile(
                name = "clip",
                valueType = "bool",
                category = "PAINT",
                affectsLayout = false,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "scrollable",
                valueType = "bool",
                category = "BEHAVIOR",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "focusable",
                valueType = "bool",
                category = "ACCESSIBILITY",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "role",
                valueType = "enum",
                category = "ACCESSIBILITY",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "headingLevel",
                valueType = "number",
                category = "ACCESSIBILITY",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "count",
            ),
            DeepPropProfile(
                name = "liveRegion",
                valueType = "enum",
                category = "ACCESSIBILITY",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "testTag",
                valueType = "text",
                category = "BEHAVIOR",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "component",
                valueType = "text",
                category = "COMPOSITION",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "condition",
                valueType = "binding",
                category = "LOGIC",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "items",
                valueType = "binding",
                category = "LOGIC",
                affectsLayout = true,
                affectsPaint = true,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "key",
                valueType = "text",
                category = "LOGIC",
                affectsLayout = false,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "columns",
                valueType = "number",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "count",
            ),
            DeepPropProfile(
                name = "rows",
                valueType = "number",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "count",
            ),
            DeepPropProfile(
                name = "orientation",
                valueType = "enum",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
            DeepPropProfile(
                name = "reverseLayout",
                valueType = "bool",
                category = "LAYOUT",
                affectsLayout = true,
                affectsPaint = false,
                isTokenable = false,
                isAnimatable = false,
                isInheritable = false,
                unit = "",
            ),
        )

    private val byName: Map<String, DeepPropProfile> = all.associateBy { it.name }

    /**
     * Profile for [name]; unknown properties are conservatively treated as
     * affecting both layout and paint so nothing stale survives.
     */
    public fun profile(name: String): DeepPropProfile =
        byName[name] ?: DeepPropProfile(
            name = name,
            valueType = "unknown",
            category = "UNKNOWN",
            affectsLayout = true,
            affectsPaint = true,
            isTokenable = false,
            isAnimatable = false,
            isInheritable = false,
            unit = "",
        )

    /**
     * True when [name] is a catalogued property.
     */
    public fun isKnown(name: String): Boolean = name in byName

    /**
     * Property names of one category, in catalog order.
     */
    public fun namesOfCategory(category: String): List<String> = all.filter { it.category == category }.map { it.name }

    /**
     * Distinct categories present in the catalog.
     */
    public fun categories(): List<String> = all.map { it.category }.distinct()

    /**
     * Properties that may reference a theme token.
     */
    public fun tokenableNames(): List<String> = all.filter { it.isTokenable }.map { it.name }

    /**
     * Properties an animation system may interpolate.
     */
    public fun animatableNames(): List<String> = all.filter { it.isAnimatable }.map { it.name }

    /**
     * Properties inherited by descendants unless overridden.
     */
    public fun inheritableNames(): List<String> = all.filter { it.isInheritable }.map { it.name }

    /**
     * Widest invalidation scope required by a set of changed properties.
     */
    public fun scopeFor(changedProperties: Collection<String>): DeepInvalidationScope =
        changedProperties.fold(DeepInvalidationScope.METADATA) { scope, name ->
            scope.widenedWith(profile(name).invalidationScope)
        }

    /**
     * True when every changed property can be satisfied by repaint alone.
     */
    public fun isPaintOnlyChange(changedProperties: Collection<String>): Boolean =
        changedProperties.isNotEmpty() &&
            changedProperties.all { profile(it).isPaintOnly }

    /**
     * Changed properties split into layout-affecting and paint-only groups.
     */
    public fun partitionByImpact(changedProperties: Collection<String>): Pair<List<String>, List<String>> {
        val layout = changedProperties.filter { profile(it).affectsLayout }
        val paintOnly = changedProperties.filter { profile(it).isPaintOnly }
        return layout to paintOnly
    }
}
