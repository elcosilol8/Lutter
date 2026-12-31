package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for TopBar (navigation) in this target.
 * Variants: material, cupertino, large, medium, transparent. Declared loss: pinned and floating only apply to
 * SliverAppBar
 */
public object DfTopBarEmitter {
    /**
     * Emits TopBar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the TopBar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.topbar.variant.unknown",
                    "TopBar",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "material" -> "AppBar"
                "cupertino" -> "CupertinoNavigationBar"
                "large" -> "SliverAppBar.large"
                "medium" -> "SliverAppBar.medium"
                "transparent" -> "AppBar"
                else -> "AppBar"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoNavigationBar"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "material") {
            losses +=
                DfLoss(
                    "flutter.topbar.adaptive",
                    "TopBar",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("title")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.topbar.title.blank",
                        "TopBar",
                        "title",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "title: Text(" + converted + ")"
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.topbar.background.alpha",
                        "TopBar",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.topbar.foreground.alpha",
                        "TopBar",
                        "foreground",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "foregroundColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DfLoss(
                        "flutter.topbar.elevation.clamp",
                        "TopBar",
                        "elevation",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            args += "elevation: " + converted
        }
        node.prop("centerTitle")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "centerTitle: " + converted
        }
        node.prop("showBack")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "automaticallyImplyLeading: " + converted
        }
        node.prop("onBack")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.topbar.onBack.empty",
                        "TopBar",
                        "onBack",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "leading: IconButton(icon: const Icon(Icons.arrow_back), onPressed: " + converted + ")"
        }
        node.prop("actions")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.topbar.actions.empty",
                        "TopBar",
                        "actions",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "actions: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DfLoss(
                        "flutter.topbar.height.clamp",
                        "TopBar",
                        "height",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            args += "toolbarHeight: " + converted
        }
        node.prop("pinned")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "pinned: " + converted
        }
        node.prop("floating")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "floating: " + converted
        }
        node.prop("scrolledElevation")?.let { value ->
            val converted = DfValues.number(value, ctx)
            args += "scrolledUnderElevation: " + converted
        }
        args += DfA11y.args(node, ctx, "banner")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("actions:") }) {
            args += "actions: [" + children.joinToString(", ") + "]"
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.topbar.summary",
                "TopBar",
                "component",
                DfLossSeverity.DECLARED,
                "pinned and floating only apply to SliverAppBar",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: TopBar owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: material, cupertino, legacy, rail. Declared loss: rail variant belongs in a Row, not Scaffold bottom bar
 */
public object DfBottomBarEmitter {
    /**
     * Emits BottomBar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the BottomBar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.bottombar.variant.unknown",
                    "BottomBar",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "material" -> "NavigationBar"
                "cupertino" -> "CupertinoTabBar"
                "legacy" -> "BottomNavigationBar"
                "rail" -> "NavigationRail"
                else -> "NavigationBar"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoTabBar"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "material") {
            losses +=
                DfLoss(
                    "flutter.bottombar.adaptive",
                    "BottomBar",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("selectedIndex")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.bottombar.selectedIndex.empty",
                        "BottomBar",
                        "selectedIndex",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "selectedIndex: " + converted
        }
        node.prop("onSelect")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.bottombar.onSelect.empty",
                        "BottomBar",
                        "onSelect",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onDestinationSelected: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.bottombar.background.alpha",
                        "BottomBar",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("indicatorColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.bottombar.indicatorColor.alpha",
                        "BottomBar",
                        "indicatorColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "indicatorColor: " + converted
        }
        node.prop("elevation")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DfLoss(
                        "flutter.bottombar.elevation.clamp",
                        "BottomBar",
                        "elevation",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            args += "elevation: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DfLoss(
                        "flutter.bottombar.height.clamp",
                        "BottomBar",
                        "height",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            args += "height: " + converted
        }
        node.prop("labelBehavior")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "always" -> {
                        "NavigationDestinationLabelBehavior.alwaysShow"
                    }

                    "selected" -> {
                        "NavigationDestinationLabelBehavior.onlyShowSelected"
                    }

                    "never" -> {
                        "NavigationDestinationLabelBehavior.alwaysHide"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.bottombar.labelBehavior.unknown",
                                "BottomBar",
                                "labelBehavior",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "NavigationDestinationLabelBehavior.alwaysShow"
                    }
                }
            args += "labelBehavior: " + converted
        }
        node.prop("animationDuration")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 5000.0) {
                losses +=
                    DfLoss(
                        "flutter.bottombar.animationDuration.clamp",
                        "BottomBar",
                        "animationDuration",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 5000.0)), ctx)
            args += "animationDuration: Duration(milliseconds: " + converted + ".toInt())"
        }
        node.prop("shadowColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.bottombar.shadowColor.alpha",
                        "BottomBar",
                        "shadowColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "shadowColor: " + converted
        }
        node.prop("surfaceTint")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.bottombar.surfaceTint.alpha",
                        "BottomBar",
                        "surfaceTint",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "surfaceTintColor: " + converted
        }
        args += DfA11y.args(node, ctx, "navigation")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.bottombar.a11y.label",
                    "BottomBar",
                    "accessibilityLabel",
                    DfLossSeverity.APPROXIMATED,
                    "interactive component without an explicit label",
                    "derive the label from visible text",
                )
        }
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("destinations:") }) {
            args += "destinations: [" + children.joinToString(", ") + "]"
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.bottombar.summary",
                "BottomBar",
                "component",
                DfLossSeverity.DECLARED,
                "rail variant belongs in a Row, not Scaffold bottom bar",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: BottomBar owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: material, segmented, cupertino, scrollable. Declared loss: TabBar needs a TabController from state
 */
public object DfTabsEmitter {
    /**
     * Emits Tabs source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Tabs mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.tabs.variant.unknown",
                    "Tabs",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "material" -> "TabBar"
                "segmented" -> "SegmentedButton"
                "cupertino" -> "CupertinoSegmentedControl"
                "scrollable" -> "TabBar"
                else -> "TabBar"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoSegmentedControl"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "material") {
            losses +=
                DfLoss(
                    "flutter.tabs.adaptive",
                    "Tabs",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("selectedIndex")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.tabs.selectedIndex.empty",
                        "Tabs",
                        "selectedIndex",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "controller: " + converted
        }
        node.prop("onSelect")?.let { value ->
            val converted = DfValues.expr(value, ctx)
            if (converted == "null") {
                losses +=
                    DfLoss(
                        "flutter.tabs.onSelect.empty",
                        "Tabs",
                        "onSelect",
                        DfLossSeverity.DROPPED,
                        "empty expression",
                        "supply a binding or handler",
                    )
            }
            args += "onTap: " + converted
        }
        node.prop("indicatorColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.tabs.indicatorColor.alpha",
                        "Tabs",
                        "indicatorColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "indicatorColor: " + converted
        }
        node.prop("labelColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.tabs.labelColor.alpha",
                        "Tabs",
                        "labelColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "labelColor: " + converted
        }
        node.prop("unselectedColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.tabs.unselectedColor.alpha",
                        "Tabs",
                        "unselectedColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "unselectedLabelColor: " + converted
        }
        node.prop("indicatorWeight")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 16.0) {
                losses +=
                    DfLoss(
                        "flutter.tabs.indicatorWeight.clamp",
                        "Tabs",
                        "indicatorWeight",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 16.0)), ctx)
            args += "indicatorWeight: " + converted
        }
        node.prop("scrollable")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "isScrollable: " + converted
        }
        node.prop("padding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.tabs.padding.clamp",
                        "Tabs",
                        "padding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "padding: EdgeInsets.all(" + converted + ")"
        }
        node.prop("dividerColor")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.tabs.dividerColor.alpha",
                        "Tabs",
                        "dividerColor",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "dividerColor: " + converted
        }
        node.prop("splashRadius")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 64.0) {
                losses +=
                    DfLoss(
                        "flutter.tabs.splashRadius.clamp",
                        "Tabs",
                        "splashRadius",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 64.0)), ctx)
            args += "splashBorderRadius: BorderRadius.circular(" + converted + ")"
        }
        args += DfA11y.args(node, ctx, "tablist")
        if (ctx.options.accessibility &&
            node.prop("accessibilityLabel") == null &&
            node.prop("label") == null &&
            node.prop("title") == null
        ) {
            losses +=
                DfLoss(
                    "flutter.tabs.a11y.label",
                    "Tabs",
                    "accessibilityLabel",
                    DfLossSeverity.APPROXIMATED,
                    "interactive component without an explicit label",
                    "derive the label from visible text",
                )
        }
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("tabs:") }) {
            args += "tabs: [" + children.joinToString(", ") + "]"
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.tabs.summary",
                "Tabs",
                "component",
                DfLossSeverity.DECLARED,
                "TabBar needs a TabController from state",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = true || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (true) {
            "stateful: Tabs owns interactive state"
        } else {
            DfState.decision(node)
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
