package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Declared losses: document features the Flutter output does not reproduce
 * exactly, detected in one walk so the loss list is complete even for
 * nodes an emitter would otherwise handle silently.
 *
 * A loss is not an error. It is the backend keeping its contract that
 * nothing is dropped or approximated without saying so, in the result, in
 * the generated README and in diagnostics.
 */
public object FlutterLosses {
    /**
     * Props that always lose fidelity on Flutter, with the reason.
     */
    public val lossyProps: Map<String, String> =
        mapOf(
            "gradient" to "gradients are rendered as a solid background colour",
            "blur" to "backdrop blur is not generated; the surface stays opaque",
            "shadow" to "custom shadows are approximated with a single soft box shadow",
            "animation" to "node animations are not generated; the end state is rendered",
            "transition" to "transitions between states are not generated",
            "transform" to "arbitrary transforms are not generated",
            "rotation" to "rotation is not generated",
            "scale" to "scale transforms are not generated",
            "clip" to "custom clip paths are replaced with rectangular clipping",
            "blendMode" to "blend modes are not generated",
            "filter" to "image filters are not generated",
            "backdrop" to "backdrop effects are not generated",
            "hover" to "hover states are not generated for touch first output",
            "pressed" to "pressed state styling is left to Material defaults",
            "focus" to "custom focus styling is left to Material defaults",
            "cursor" to "mouse cursors are not generated",
            "draggable" to "drag gestures are not generated",
            "swipe" to "swipe gestures are not generated",
            "longPress" to "long press handlers are not generated",
            "doubleTap" to "double tap handlers are not generated",
        )

    /**
     * Detects every declared loss in [document] under [options] and
     * records them on [report].
     */
    public fun detect(
        document: MtDocument,
        options: FlutterOptions,
        report: FlutterReport,
    ) {
        val roots = document.screens.map { it.root } + document.components.map { it.root }
        for (root in roots) {
            for (node in walkNodes(root)) {
                detectNode(node, document, options, report)
            }
        }
        if (options.stateStrategy == FlutterStateStrategy.NONE) {
            val hasBindings =
                roots.any { root ->
                    walkNodes(root).any { node ->
                        node.props.any { it.value is MtValue.Binding }
                    }
                }
            if (hasBindings) {
                report.loss(
                    "document bindings render as placeholders because the state strategy is none",
                )
            }
        }
        if (options.navigationStrategy == FlutterNavigationStrategy.NONE &&
            document.screens.size > 1
        ) {
            report.loss(
                "only the entry screen is reachable because navigation is disabled",
            )
        }
        if (!options.useMaterial3) {
            report.loss(
                "Material 2 output approximates Material 3 document styling",
            )
        }
    }

    private fun detectNode(
        node: MtNode,
        document: MtDocument,
        options: FlutterOptions,
        report: FlutterReport,
    ) {
        for (prop in node.props) {
            lossyProps[prop.name]?.let { reason ->
                report.lossAt(
                    "prop '${prop.name}' on ${node.kind} node '${node.id.value}': $reason",
                    node.id,
                )
            }
        }
        when (node.kind) {
            "Box" -> {
                val positioned =
                    node.children.any {
                        it.hasProp("left") ||
                            it.hasProp("top") ||
                            it.hasProp("right") ||
                            it.hasProp("bottom")
                    }
                if (positioned) {
                    report.lossAt(
                        "absolute positioning inside box '${node.id.value}' is approximated with stack alignment",
                        node.id,
                    )
                }
            }

            "Text" -> {
                val family = node.textOrNull("fontFamily")
                if (family != null) {
                    val declared =
                        document.resources.any {
                            it.kind.equals("font", ignoreCase = true) &&
                                FlutterResources
                                    .fontDeclarations(document)
                                    .any { declaration -> declaration.family == family }
                        }
                    if (!declared) {
                        report.lossAt(
                            "font family '$family' is not bundled as a font resource; " +
                                "Flutter falls back to the platform font",
                            node.id,
                        )
                    }
                }
            }

            "Image" -> {
                val src = node.textOrNull("src")
                if (src != null && src.endsWith(".svg", ignoreCase = true)) {
                    report.lossAt(
                        "SVG image '$src' needs the flutter_svg package, which is not generated; " +
                            "it is emitted as a raster asset reference",
                        node.id,
                    )
                }
            }

            "List" -> {
                if (node.boolPropOrNull("virtualized") == false && node.children.size > 50) {
                    report.lossAt(
                        "list '${node.id.value}' renders ${node.children.size} children eagerly",
                        node.id,
                    )
                }
            }

            "Dialog" -> {
                if (node.boolPropOrNull("dismissible") == false) {
                    report.lossAt(
                        "non-dismissible dialog '${node.id.value}' is generated as a standard alert dialog",
                        node.id,
                    )
                }
            }

            "Scaffold" -> {
                val drawers = node.children.count { it.slot == "drawer" }
                if (drawers > 1) {
                    report.lossAt(
                        "scaffold '${node.id.value}' declares $drawers drawers; only the last is generated",
                        node.id,
                    )
                }
            }

            else -> {
                Unit
            }
        }
        val elevation = node.numberPropOrNull("elevation")
        if (elevation != null &&
            elevation > 0.0 &&
            node.kind !in setOf("Card", "Button", "Fab")
        ) {
            report.lossAt(
                "elevation on ${node.kind} node '${node.id.value}' is approximated with a box shadow",
                node.id,
            )
        }
        val radius = FlutterRadius.parse(node.prop("cornerRadius"))
        if (radius != null && !radius.isUniform && node.kind == "Button") {
            report.lossAt(
                "per-corner radius on button '${node.id.value}' is kept, but Material " +
                    "state overlays may clip differently",
                node.id,
            )
        }
        if (options.actionStrategy == FlutterActionStrategy.INLINE) {
            val action = node.textOrNull("onClick")
            if (action != null && FlutterActions.parse(action) is FlutterAction.Custom) {
                report.lossAt(
                    "custom action '$action' on node '${node.id.value}' is a no-op under the inline strategy",
                    node.id,
                )
            }
        }
    }

    /**
     * The full loss catalogue as documentation lines, for editor help.
     */
    public fun catalogue(): List<String> =
        lossyProps.entries.sortedBy { it.key }.map { (prop, reason) ->
            "$prop: $reason"
        }
}
