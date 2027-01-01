package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for TopBar (navigation) in this target.
 * Variants: material, cupertino, large, medium, transparent. Declared loss: safe area inset must be added by the
 * screen wrapper
 */
public object DrnTopBarEmitter {
    /**
     * Emits TopBar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the TopBar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { View, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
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
                DrnLoss(
                    "reactnative.topbar.variant.unknown",
                    "TopBar",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "cupertino" -> "cupertino"
                "large" -> "large"
                "medium" -> "medium"
                "transparent" -> "transparent"
                else -> "material"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("title")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.topbar.title.blank",
                        "TopBar",
                        "title",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "title={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.topbar.background.alpha",
                        "TopBar",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.topbar.foreground.alpha",
                        "TopBar",
                        "foreground",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.topbar.elevation.clamp",
                        "TopBar",
                        "elevation",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "elevation: " + converted
        }
        node.prop("centerTitle")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "alignItems: " + converted + " ? 'center' : 'flex-start'"
        }
        node.prop("showBack")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "showBack={" + (converted) + "}"
        }
        node.prop("onBack")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.topbar.onBack.empty",
                        "TopBar",
                        "onBack",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onBack={" + (converted) + "}"
        }
        node.prop("actions")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.topbar.actions.empty",
                        "TopBar",
                        "actions",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "actions={" + (converted) + "}"
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.topbar.height.clamp",
                        "TopBar",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "height: " + converted
        }
        if (node.hasProp("pinned")) {
            losses +=
                DrnLoss(
                    "reactnative.topbar.pinned",
                    "TopBar",
                    "pinned",
                    DrnLossSeverity.DECLARED,
                    "safe area inset must be added by the screen wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("floating")) {
            losses +=
                DrnLoss(
                    "reactnative.topbar.floating",
                    "TopBar",
                    "floating",
                    DrnLossSeverity.DECLARED,
                    "safe area inset must be added by the screen wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("scrolledElevation")) {
            losses +=
                DrnLoss(
                    "reactnative.topbar.scrolledElevation",
                    "TopBar",
                    "scrolledElevation",
                    DrnLossSeverity.DECLARED,
                    "safe area inset must be added by the screen wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "header")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "topBar"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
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
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("pinned", "floating", "scrolledElevation")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.topbar.summary",
                "TopBar",
                "component",
                DrnLossSeverity.DECLARED,
                "safe area inset must be added by the screen wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.topbar.pinned",
                "TopBar",
                "pinned",
                DrnLossSeverity.DECLARED,
                "safe area inset must be added by the screen wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.topbar.floating",
                "TopBar",
                "floating",
                DrnLossSeverity.DECLARED,
                "safe area inset must be added by the screen wrapper",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.topbar.scrolledElevation",
                "TopBar",
                "scrolledElevation",
                DrnLossSeverity.DECLARED,
                "safe area inset must be added by the screen wrapper",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: TopBar owns interactive state"
        } else {
            DrnState.decision(node)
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
 * Variants: material, cupertino, legacy, rail. Declared loss: indicator pill is a custom animated view
 */
public object DrnBottomBarEmitter {
    /**
     * Emits BottomBar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the BottomBar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { View, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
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
                DrnLoss(
                    "reactnative.bottombar.variant.unknown",
                    "BottomBar",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "cupertino" -> "cupertino"
                "legacy" -> "legacy"
                "rail" -> "rail"
                else -> "material"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("selectedIndex")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.bottombar.selectedIndex.empty",
                        "BottomBar",
                        "selectedIndex",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "selectedIndex={" + (converted) + "}"
        }
        node.prop("onSelect")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.bottombar.onSelect.empty",
                        "BottomBar",
                        "onSelect",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onSelect={" + (converted) + "}"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.bottombar.background.alpha",
                        "BottomBar",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("indicatorColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.bottombar.indicatorColor.alpha",
                        "BottomBar",
                        "indicatorColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.bottombar.elevation.clamp",
                        "BottomBar",
                        "elevation",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "elevation: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.bottombar.height.clamp",
                        "BottomBar",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "height: " + converted
        }
        node.prop("labelBehavior")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "always" -> {
                        "true"
                    }

                    "selected" -> {
                        "true"
                    }

                    "never" -> {
                        "false"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.bottombar.labelBehavior.unknown",
                                "BottomBar",
                                "labelBehavior",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "true"
                    }
                }
            jsxProps += "showLabel={" + (converted) + "}"
        }
        if (node.hasProp("animationDuration")) {
            losses +=
                DrnLoss(
                    "reactnative.bottombar.animationDuration",
                    "BottomBar",
                    "animationDuration",
                    DrnLossSeverity.DECLARED,
                    "indicator pill is a custom animated view",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("shadowColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.bottombar.shadowColor.alpha",
                        "BottomBar",
                        "shadowColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "shadowColor: " + converted
        }
        if (node.hasProp("surfaceTint")) {
            losses +=
                DrnLoss(
                    "reactnative.bottombar.surfaceTint",
                    "BottomBar",
                    "surfaceTint",
                    DrnLossSeverity.DECLARED,
                    "indicator pill is a custom animated view",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "tablist")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("tablist") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.bottombar.a11y.touch",
                    "BottomBar",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "bottomBar"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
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
            "shadowColor",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("animationDuration", "surfaceTint")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.bottombar.summary",
                "BottomBar",
                "component",
                DrnLossSeverity.DECLARED,
                "indicator pill is a custom animated view",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.bottombar.animationDuration",
                "BottomBar",
                "animationDuration",
                DrnLossSeverity.DECLARED,
                "indicator pill is a custom animated view",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.bottombar.surfaceTint",
                "BottomBar",
                "surfaceTint",
                DrnLossSeverity.DECLARED,
                "indicator pill is a custom animated view",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: BottomBar owns interactive state"
        } else {
            DrnState.decision(node)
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
 * Variants: material, segmented, cupertino, scrollable. Declared loss: tab panels and swipe are custom
 */
public object DrnTabsEmitter {
    /**
     * Emits Tabs source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Tabs mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { View, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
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
                DrnLoss(
                    "reactnative.tabs.variant.unknown",
                    "Tabs",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "segmented" -> "segmented"
                "cupertino" -> "cupertino"
                "scrollable" -> "scrollable"
                else -> "material"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("selectedIndex")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.selectedIndex.empty",
                        "Tabs",
                        "selectedIndex",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "selectedIndex={" + (converted) + "}"
        }
        node.prop("onSelect")?.let { value ->
            val converted = DrnValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.onSelect.empty",
                        "Tabs",
                        "onSelect",
                        DrnLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            jsxProps += "onSelect={" + (converted) + "}"
        }
        node.prop("indicatorColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.indicatorColor.alpha",
                        "Tabs",
                        "indicatorColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "borderBottomColor: " + converted
        }
        node.prop("labelColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.labelColor.alpha",
                        "Tabs",
                        "labelColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("unselectedColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.unselectedColor.alpha",
                        "Tabs",
                        "unselectedColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("indicatorWeight")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 16.0) {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.indicatorWeight.clamp",
                        "Tabs",
                        "indicatorWeight",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 16.0)), ctx)
            styleEntries += "borderBottomWidth: " + converted
        }
        node.prop("scrollable")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "horizontal={" + (converted) + "}"
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.padding.clamp",
                        "Tabs",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        node.prop("dividerColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.tabs.dividerColor.alpha",
                        "Tabs",
                        "dividerColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "borderBottomColor: " + converted
        }
        if (node.hasProp("splashRadius")) {
            losses +=
                DrnLoss(
                    "reactnative.tabs.splashRadius",
                    "Tabs",
                    "splashRadius",
                    DrnLossSeverity.DECLARED,
                    "tab panels and swipe are custom",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "tablist")
        jsxProps += "accessibilityRole={" + DrnValues.stringLiteral("tablist") + "}"
        val touchSize = (node.prop("height") as? MtValue.Number)?.value ?: 48.0
        if (!DrnA11y.meetsTouchTarget(touchSize, touchSize)) {
            losses +=
                DrnLoss(
                    "reactnative.tabs.a11y.touch",
                    "Tabs",
                    "height",
                    DrnLossSeverity.APPROXIMATED,
                    "touch target below the platform minimum",
                    "enlarge hitSlop",
                )
            jsxProps += "hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}"
        }
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "tabs"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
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
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("splashRadius")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.tabs.summary",
                "Tabs",
                "component",
                DrnLossSeverity.DECLARED,
                "tab panels and swipe are custom",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.tabs.splashRadius",
                "Tabs",
                "splashRadius",
                DrnLossSeverity.DECLARED,
                "tab panels and swipe are custom",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Tabs owns interactive state"
        } else {
            DrnState.decision(node)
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
