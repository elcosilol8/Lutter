package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId

/**
 * Screen layout presets built from auto-layout primitives (pending idea
 * 12 companion): starting points that already follow spacing, touch
 * target and safe-area rules, used by the new-screen flow and by tests
 * as realistic solver inputs.
 */
public object MtLayoutPresets {
    private fun text(
        id: String,
        content: String,
        fontSize: Double = 14.0,
    ) = MtLayoutNode(
        id = MtId(id),
        kind = "Text",
        text = content,
        fontSize = fontSize,
    )

    private fun button(
        id: String,
        label: String,
        fill: Boolean = false,
    ) = MtLayoutNode(
        id = MtId(id),
        kind = "Button",
        text = label,
        widthSizing = if (fill) MtAxisSizing.fill() else MtAxisSizing.hug(),
        heightSizing = MtAxisSizing.fixed(48.0),
    )

    private fun field(
        id: String,
        label: String,
    ) = MtLayoutNode(
        id = MtId(id),
        kind = "TextField",
        text = label,
        widthSizing = MtAxisSizing.fill(),
        heightSizing = MtAxisSizing.fixed(56.0),
    )

    private fun column(
        id: String,
        children: List<MtLayoutNode>,
        gap: Double = 16.0,
        padding: MtInsets = MtInsets.all(16.0),
    ) = MtLayoutNode(
        id = MtId(id),
        kind = "Column",
        layout =
            MtAutoLayout(
                direction = MtLayoutDirection.VERTICAL,
                gap = gap,
                padding = padding,
            ),
        widthSizing = MtAxisSizing.fill(),
        heightSizing = MtAxisSizing.fill(),
        children = children,
    )

    /** Login form: title, two fields, primary and secondary actions. */
    public fun login(): MtLayoutNode =
        column(
            "login",
            listOf(
                text("login-title", "Welcome back", 28.0),
                text("login-subtitle", "Sign in to continue", 14.0),
                field("login-email", "Email"),
                field("login-password", "Password"),
                button("login-submit", "Sign in", fill = true),
                button("login-forgot", "Forgot password"),
            ),
            gap = 16.0,
            padding = MtInsets.symmetric(24.0, 32.0),
        )

    /** List screen: top bar, search field and repeated items. */
    public fun listScreen(itemCount: Int = 6): MtLayoutNode {
        val items =
            (1..itemCount).map { index ->
                MtLayoutNode(
                    id = MtId("item-" + index),
                    kind = "ListItem",
                    text = "Item " + index,
                    widthSizing = MtAxisSizing.fill(),
                    heightSizing = MtAxisSizing.fixed(56.0),
                )
            }
        return column(
            "list",
            listOf(
                MtLayoutNode(
                    id = MtId("list-topbar"),
                    kind = "TopBar",
                    text = "Items",
                    widthSizing = MtAxisSizing.fill(),
                    heightSizing = MtAxisSizing.fixed(56.0),
                ),
                field("list-search", "Search"),
            ) + items,
            gap = 8.0,
        )
    }

    /** Detail screen: hero image, title, body and action row. */
    public fun detail(): MtLayoutNode =
        column(
            "detail",
            listOf(
                MtLayoutNode(
                    id = MtId("detail-hero"),
                    kind = "Image",
                    widthSizing = MtAxisSizing.fill(),
                    heightSizing = MtAxisSizing.fixed(220.0),
                ),
                text("detail-title", "Detail title", 24.0),
                text(
                    "detail-body",
                    "A longer body text that wraps across several lines " +
                        "when the preview width is narrow.",
                    14.0,
                ),
                MtLayoutNode(
                    id = MtId("detail-actions"),
                    kind = "Row",
                    layout =
                        MtAutoLayout(
                            direction = MtLayoutDirection.HORIZONTAL,
                            gap = 12.0,
                        ),
                    widthSizing = MtAxisSizing.fill(),
                    children =
                        listOf(
                            button("detail-primary", "Save", fill = true),
                            button("detail-secondary", "Cancel", fill = true),
                        ),
                ),
            ),
        )

    /** Dashboard: stat cards in a two-column grid above a list. */
    public fun dashboard(): MtLayoutNode {
        val cards =
            (1..4).map { index ->
                MtLayoutNode(
                    id = MtId("stat-" + index),
                    kind = "Card",
                    layout =
                        MtAutoLayout(
                            direction = MtLayoutDirection.VERTICAL,
                            gap = 4.0,
                            padding = MtInsets.all(16.0),
                        ),
                    widthSizing = MtAxisSizing.fill(),
                    heightSizing = MtAxisSizing.fixed(96.0),
                    children =
                        listOf(
                            text("stat-value-" + index, (index * 128).toString(), 24.0),
                            text("stat-label-" + index, "Metric " + index, 12.0),
                        ),
                )
            }
        return column(
            "dashboard",
            listOf(
                text("dashboard-title", "Dashboard", 28.0),
                MtLayoutNode(
                    id = MtId("dashboard-grid"),
                    kind = "Grid",
                    layout =
                        MtAutoLayout(
                            direction = MtLayoutDirection.GRID,
                            gap = 12.0,
                            gridColumns = 2,
                        ),
                    widthSizing = MtAxisSizing.fill(),
                    heightSizing = MtAxisSizing.fixed(204.0),
                    children = cards,
                ),
                button("dashboard-action", "View report", fill = true),
            ),
        )
    }

    /** Settings screen: grouped switches and rows. */
    public fun settings(): MtLayoutNode {
        val rows =
            listOf("Notifications", "Dark theme", "Sync", "Analytics")
                .mapIndexed { index, label ->
                    MtLayoutNode(
                        id = MtId("setting-row-" + index),
                        kind = "Row",
                        layout =
                            MtAutoLayout(
                                direction = MtLayoutDirection.HORIZONTAL,
                                gap = 12.0,
                                alignV = MtAlignV.CENTER,
                                arrangement = MtArrangement.SPACE_BETWEEN,
                            ),
                        widthSizing = MtAxisSizing.fill(),
                        heightSizing = MtAxisSizing.fixed(56.0),
                        children =
                            listOf(
                                text("setting-label-" + index, label, 16.0),
                                MtLayoutNode(
                                    id = MtId("setting-switch-" + index),
                                    kind = "Switch",
                                    widthSizing = MtAxisSizing.fixed(52.0),
                                    heightSizing = MtAxisSizing.fixed(48.0),
                                ),
                            ),
                    )
                }
        return column(
            "settings",
            listOf(text("settings-title", "Settings", 28.0)) + rows,
            gap = 8.0,
        )
    }

    /** All presets by id, for the new-screen picker. */
    public fun all(): Map<String, MtLayoutNode> =
        mapOf(
            "login" to login(),
            "list" to listScreen(),
            "detail" to detail(),
            "dashboard" to dashboard(),
            "settings" to settings(),
        )
}

/**
 * Baseline alignment and intrinsic minimums (pending idea 12 companion):
 * text baselines inside rows, and the minimum width a node needs before
 * its content clips, used by overflow prediction.
 */
public object MtBaseline {
    /** Baseline offset from the top of a text node. */
    public fun baselineOffset(fontSize: Double): Double = MtTextMeasure.lineHeight(fontSize) * 0.8

    /**
     * Top offsets aligning children of a row on a shared baseline.
     * Non-text children align their bottom to the baseline plus descent.
     */
    public fun rowBaselineOffsets(
        children: List<MtLayoutNode>,
        childHeights: List<Double>,
    ): List<Double> {
        val baselines =
            children.indices.map { i ->
                val child = children[i]
                if (child.text.isNotEmpty()) {
                    baselineOffset(child.fontSize)
                } else {
                    childHeights[i] * 0.8
                }
            }
        val maxBaseline = baselines.maxOrNull() ?: 0.0
        return baselines.map { maxBaseline - it }
    }

    /** Minimum width before [node] content clips, ignoring fill sizing. */
    public fun minContentWidth(node: MtLayoutNode): Double {
        val layout = node.layout
        if (layout == null || node.visibleChildren.isEmpty()) {
            return when {
                node.text.isNotEmpty() -> {
                    val longestWord =
                        node.text
                            .split(" ")
                            .maxOfOrNull { MtTextMeasure.textWidth(it, node.fontSize) }
                            ?: 0.0
                    longestWord
                }

                else -> {
                    (node.intrinsic ?: MtIntrinsicSizes.forKind(node.kind)).width
                }
            }
        }
        val childMins =
            node.visibleChildren.map {
                minContentWidth(it) + it.margin.horizontal
            }
        val content =
            when (layout.direction) {
                MtLayoutDirection.HORIZONTAL -> {
                    mtStackExtent(childMins, layout.gap)
                }

                MtLayoutDirection.GRID -> {
                    val cell = childMins.maxOrNull() ?: 0.0
                    cell * layout.gridColumns + layout.gap * (layout.gridColumns - 1)
                }

                else -> {
                    childMins.maxOrNull() ?: 0.0
                }
            }
        return content + layout.padding.horizontal
    }

    /** True when [node] fits [availableWidth] without clipping. */
    public fun fitsWidth(
        node: MtLayoutNode,
        availableWidth: Double,
    ): Boolean = minContentWidth(node) <= availableWidth
}
