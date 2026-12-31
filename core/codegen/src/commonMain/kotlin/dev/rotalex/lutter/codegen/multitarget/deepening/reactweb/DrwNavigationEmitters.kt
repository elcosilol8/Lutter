package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for TopBar (navigation) in this target.
 * Variants: material, cupertino, large, medium, transparent. Declared loss: scrolled elevation needs scroll
 * listener toggling a class
 */
public object DrwTopBarEmitter {
    /**
     * Emits TopBar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the TopBar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './TopBar.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.topbar.variant.unknown",
                    "TopBar",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "header"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "cupertino" -> "cupertino"
                "large" -> "large"
                "medium" -> "medium"
                "transparent" -> "transparent"
                else -> "material"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("title")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.topbar.title.blank",
                        "TopBar",
                        "title",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "data-title={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.topbar.background.alpha",
                        "TopBar",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.topbar.foreground.alpha",
                        "TopBar",
                        "foreground",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.topbar.elevation.clamp",
                        "TopBar",
                        "elevation",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "box-shadow: 0 " + converted + "px 4px rgba(0,0,0,0.2)"
        }
        node.prop("centerTitle")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "text-align: center" else "text-align: start"
        }
        node.prop("showBack")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-back={" + (converted) + "}"
        }
        node.prop("onBack")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.topbar.onBack.empty",
                        "TopBar",
                        "onBack",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-on-back={" + (converted) + "}"
        }
        node.prop("actions")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.topbar.actions.empty",
                        "TopBar",
                        "actions",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-actions={" + (converted) + "}"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.topbar.height.clamp",
                        "TopBar",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "height: " + converted + "px"
        }
        node.prop("pinned")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "position: sticky" else "position: static"
        }
        node.prop("floating")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "position: fixed" else "position: static"
        }
        node.prop("scrolledElevation")?.let { value ->
            val converted = DrwValues.number(value, ctx)
            declarations += "box-shadow: 0 " + converted + "px 8px rgba(0,0,0,0.25)"
        }
        attrs += DrwA11y.args(node, ctx, "banner")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("TopBar", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("TopBar", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("TopBar", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("material", "cupertino", "large", "medium", "transparent")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "title",
            "background",
            "foreground",
            "elevation",
            "centerTitle",
            "showBack",
            "onBack",
            "actions",
            "height",
            "pinned",
            "floating",
            "scrolledElevation",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.topbar.summary",
                "TopBar",
                "component",
                DrwLossSeverity.DECLARED,
                "scrolled elevation needs scroll listener toggling a class",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: TopBar owns interactive state"
        } else {
            DrwState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-topbar"),
            "TopBar",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("title", MtValue.Text("Sample title")),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("foreground", MtValue.Color(0xFF6750A4L)),
                MtProp("elevation", MtValue.Number(16.0)),
                MtProp("centerTitle", MtValue.Bool(true)),
            ),
            listOf(MtNode(MtId("sample-topbar-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for BottomBar (navigation) in this target.
 * Variants: material, cupertino, legacy, rail. Declared loss: selected tab needs aria-current management
 */
public object DrwBottomBarEmitter {
    /**
     * Emits BottomBar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the BottomBar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy ==
            DrwStyleStrategy.CSS_MODULE
        ) {
            imports += "import styles from './BottomBar.module.css';"
        }
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.bottombar.variant.unknown",
                    "BottomBar",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "nav"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "cupertino" -> "cupertino"
                "legacy" -> "legacy"
                "rail" -> "rail"
                else -> "material"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("selectedIndex")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.selectedIndex.empty",
                        "BottomBar",
                        "selectedIndex",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-selected={" + (converted) + "}"
        }
        node.prop("onSelect")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.onSelect.empty",
                        "BottomBar",
                        "onSelect",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-on-select={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.background.alpha",
                        "BottomBar",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("indicatorColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.indicatorColor.alpha",
                        "BottomBar",
                        "indicatorColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.elevation.clamp",
                        "BottomBar",
                        "elevation",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "box-shadow: 0 -" + converted + "px 4px rgba(0,0,0,0.2)"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.height.clamp",
                        "BottomBar",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "height: " + converted + "px"
        }
        node.prop("labelBehavior")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "always" -> {
                        "block"
                    }

                    "selected" -> {
                        "block"
                    }

                    "never" -> {
                        "none"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.bottombar.labelBehavior.unknown",
                                "BottomBar",
                                "labelBehavior",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "block"
                    }
                }
            declarations += "display: " + converted
        }
        node.prop("animationDuration")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 5000.0) {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.animationDuration.clamp",
                        "BottomBar",
                        "animationDuration",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 5000.0)), ctx)
            declarations += "transition-duration: " + converted + "ms"
        }
        node.prop("shadowColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.shadowColor.alpha",
                        "BottomBar",
                        "shadowColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "box-shadow-color: " + converted
        }
        node.prop("surfaceTint")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.bottombar.surfaceTint.alpha",
                        "BottomBar",
                        "surfaceTint",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "navigation")
        if (ctx.options.semantic && tag == "div") attrs += "role={'navigation'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.bottombar.a11y.label",
                    "BottomBar",
                    "accessibilityLabel",
                    DrwLossSeverity.APPROXIMATED,
                    "interactive element without an accessible name",
                    "derive the name from visible text",
                )
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("BottomBar", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("BottomBar", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("BottomBar", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("material", "cupertino", "legacy", "rail")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "selectedIndex",
            "onSelect",
            "background",
            "indicatorColor",
            "elevation",
            "height",
            "labelBehavior",
            "animationDuration",
            "shadowColor",
            "surfaceTint",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.bottombar.summary",
                "BottomBar",
                "component",
                DrwLossSeverity.DECLARED,
                "selected tab needs aria-current management",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: BottomBar owns interactive state"
        } else {
            DrwState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-bottombar"),
            "BottomBar",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("selectedIndex", MtValue.Binding("state.selectedIndex")),
                MtProp("onSelect", MtValue.Binding("state.onSelect")),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("indicatorColor", MtValue.Color(0xFF6750A4L)),
                MtProp("elevation", MtValue.Number(16.0)),
            ),
            listOf(MtNode(MtId("sample-bottombar-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}

/**
 * Deepening emitter for Tabs (navigation) in this target.
 * Variants: material, segmented, cupertino, scrollable. Declared loss: arrow-key tab navigation must be implemented
 * manually
 */
public object DrwTabsEmitter {
    /**
     * Emits Tabs source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Tabs mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Tabs.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrwLoss(
                    "reactweb.tabs.variant.unknown",
                    "Tabs",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "div"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "segmented" -> "segmented"
                "cupertino" -> "cupertino"
                "scrollable" -> "scrollable"
                else -> "material"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("selectedIndex")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.selectedIndex.empty",
                        "Tabs",
                        "selectedIndex",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-selected={" + (converted) + "}"
        }
        node.prop("onSelect")?.let { value ->
            val converted = DrwValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.onSelect.empty",
                        "Tabs",
                        "onSelect",
                        DrwLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            attrs += "data-on-select={" + (converted) + "}"
        }
        node.prop("indicatorColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.indicatorColor.alpha",
                        "Tabs",
                        "indicatorColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "border-bottom-color: " + converted
        }
        node.prop("labelColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.labelColor.alpha",
                        "Tabs",
                        "labelColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("unselectedColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.unselectedColor.alpha",
                        "Tabs",
                        "unselectedColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("indicatorWeight")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 16.0) {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.indicatorWeight.clamp",
                        "Tabs",
                        "indicatorWeight",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 16.0)), ctx)
            declarations += "border-bottom-width: " + converted + "px"
        }
        node.prop("scrollable")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "overflow-x: auto" else "overflow-x: visible"
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.padding.clamp",
                        "Tabs",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        node.prop("dividerColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.dividerColor.alpha",
                        "Tabs",
                        "dividerColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "border-bottom-color: " + converted
        }
        node.prop("splashRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 64.0) {
                losses +=
                    DrwLoss(
                        "reactweb.tabs.splashRadius.clamp",
                        "Tabs",
                        "splashRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 64.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        attrs += DrwA11y.args(node, ctx, "tablist")
        if (ctx.options.semantic && tag == "div") attrs += "role={'tablist'}"
        if (node.prop("accessibilityLabel") == null && node.prop("label") == null && node.prop("title") == null) {
            losses +=
                DrwLoss(
                    "reactweb.tabs.a11y.label",
                    "Tabs",
                    "accessibilityLabel",
                    DrwLossSeverity.APPROXIMATED,
                    "interactive element without an accessible name",
                    "derive the name from visible text",
                )
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Tabs", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Tabs", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Tabs", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("material", "segmented", "cupertino", "scrollable")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "selectedIndex",
            "onSelect",
            "indicatorColor",
            "labelColor",
            "unselectedColor",
            "indicatorWeight",
            "scrollable",
            "padding",
            "dividerColor",
            "splashRadius",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.tabs.summary",
                "Tabs",
                "component",
                DrwLossSeverity.DECLARED,
                "arrow-key tab navigation must be implemented manually",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Tabs owns interactive state"
        } else {
            DrwState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-tabs"),
            "Tabs",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("selectedIndex", MtValue.Binding("state.selectedIndex")),
                MtProp("onSelect", MtValue.Binding("state.onSelect")),
                MtProp("indicatorColor", MtValue.Color(0xFF6750A4L)),
                MtProp("labelColor", MtValue.Color(0xFF6750A4L)),
                MtProp("unselectedColor", MtValue.Color(0xFF6750A4L)),
            ),
            listOf(MtNode(MtId("sample-tabs-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}
