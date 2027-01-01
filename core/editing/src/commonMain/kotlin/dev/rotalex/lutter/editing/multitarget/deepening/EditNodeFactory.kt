package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One palette template: a node kind with starter properties and starter
 * children, ready to instantiate with fresh identifiers.
 */
public data class EdNodeTemplate(
    val id: String,
    val label: String,
    val category: String,
    val kind: String,
    val props: List<MtProp>,
    val childKinds: List<String>,
    val description: String,
) {
    /**
     * Search text for palette filtering.
     */
    val searchText: String
        get() = (label + " " + category + " " + kind + " " + description).lowercase()
}

/**
 * Catalog of node templates for the insert palette.
 */
public object EdNodeTemplates {
    /**
     * Every template, in catalog order.
     */
    public val all: List<EdNodeTemplate> =
        listOf(
            EdNodeTemplate(
                id = "text-heading",
                label = "Heading",
                category = "Text",
                kind = "Text",
                props =
                    listOf(
                        MtProp("text", MtValue.Text("Heading")),
                        MtProp("fontSize", MtValue.Number(28.0)),
                        MtProp("fontWeight", MtValue.Text("bold")),
                    ),
                childKinds = listOf(),
                description = "Large section heading",
            ),
            EdNodeTemplate(
                id = "text-title",
                label = "Title",
                category = "Text",
                kind = "Text",
                props =
                    listOf(
                        MtProp("text", MtValue.Text("Title")),
                        MtProp("fontSize", MtValue.Number(20.0)),
                        MtProp("fontWeight", MtValue.Text("semibold")),
                    ),
                childKinds = listOf(),
                description = "Screen or card title",
            ),
            EdNodeTemplate(
                id = "text-body",
                label = "Body text",
                category = "Text",
                kind = "Text",
                props = listOf(MtProp("text", MtValue.Text("Body text")), MtProp("fontSize", MtValue.Number(16.0))),
                childKinds = listOf(),
                description = "Paragraph text",
            ),
            EdNodeTemplate(
                id = "text-caption",
                label = "Caption",
                category = "Text",
                kind = "Text",
                props = listOf(MtProp("text", MtValue.Text("Caption")), MtProp("fontSize", MtValue.Number(12.0))),
                childKinds = listOf(),
                description = "Small supporting text",
            ),
            EdNodeTemplate(
                id = "text-label",
                label = "Label",
                category = "Text",
                kind = "Text",
                props =
                    listOf(
                        MtProp("text", MtValue.Text("Label")),
                        MtProp("fontSize", MtValue.Number(14.0)),
                        MtProp("fontWeight", MtValue.Text("medium")),
                    ),
                childKinds = listOf(),
                description = "Form or field label",
            ),
            EdNodeTemplate(
                id = "button-primary",
                label = "Primary button",
                category = "Input",
                kind = "Button",
                props = listOf(MtProp("label", MtValue.Text("Continue")), MtProp("fillMaxWidth", MtValue.Bool(true))),
                childKinds = listOf(),
                description = "Main call to action",
            ),
            EdNodeTemplate(
                id = "button-secondary",
                label = "Secondary button",
                category = "Input",
                kind = "Button",
                props = listOf(MtProp("label", MtValue.Text("Cancel"))),
                childKinds = listOf(),
                description = "Secondary action",
            ),
            EdNodeTemplate(
                id = "button-icon",
                label = "Icon button",
                category = "Input",
                kind = "Fab",
                props = listOf(MtProp("icon", MtValue.Text("add")), MtProp("contentDescription", MtValue.Text("Add"))),
                childKinds = listOf(),
                description = "Floating action",
            ),
            EdNodeTemplate(
                id = "chip-filter",
                label = "Filter chip",
                category = "Input",
                kind = "Chip",
                props = listOf(MtProp("label", MtValue.Text("Filter")), MtProp("checked", MtValue.Bool(false))),
                childKinds = listOf(),
                description = "Toggleable filter",
            ),
            EdNodeTemplate(
                id = "text-field",
                label = "Text field",
                category = "Input",
                kind = "TextField",
                props =
                    listOf(
                        MtProp("label", MtValue.Text("Name")),
                        MtProp("placeholder", MtValue.Text("Enter name")),
                    ),
                childKinds = listOf(),
                description = "Single line input",
            ),
            EdNodeTemplate(
                id = "text-field-email",
                label = "Email field",
                category = "Input",
                kind = "TextField",
                props =
                    listOf(
                        MtProp("label", MtValue.Text("Email")),
                        MtProp(
                            "placeholder",
                            MtValue.Text("you@example.com"),
                        ),
                    ),
                childKinds = listOf(),
                description = "Email input with purpose",
            ),
            EdNodeTemplate(
                id = "text-field-password",
                label = "Password field",
                category = "Input",
                kind = "TextField",
                props =
                    listOf(
                        MtProp("label", MtValue.Text("Password")),
                        MtProp("placeholder", MtValue.Text("Password")),
                    ),
                childKinds = listOf(),
                description = "Password input",
            ),
            EdNodeTemplate(
                id = "switch-row",
                label = "Switch row",
                category = "Input",
                kind = "Row",
                props = listOf(MtProp("gap", MtValue.Number(12.0))),
                childKinds = listOf("Text", "Switch"),
                description = "Label plus switch",
            ),
            EdNodeTemplate(
                id = "checkbox-row",
                label = "Checkbox row",
                category = "Input",
                kind = "Row",
                props = listOf(MtProp("gap", MtValue.Number(12.0))),
                childKinds = listOf("Text", "Checkbox"),
                description = "Label plus checkbox",
            ),
            EdNodeTemplate(
                id = "slider-labeled",
                label = "Labeled slider",
                category = "Input",
                kind = "Column",
                props = listOf(MtProp("gap", MtValue.Number(4.0))),
                childKinds = listOf("Text", "Slider"),
                description = "Label plus slider",
            ),
            EdNodeTemplate(
                id = "card-basic",
                label = "Card",
                category = "Surface",
                kind = "Card",
                props =
                    listOf(
                        MtProp("padding", MtValue.Number(16.0)),
                        MtProp(
                            "cornerRadius",
                            MtValue.Number(12.0),
                        ),
                        MtProp("elevation", MtValue.Number(2.0)),
                    ),
                childKinds = listOf("Column"),
                description = "Padded surface",
            ),
            EdNodeTemplate(
                id = "card-media",
                label = "Media card",
                category = "Surface",
                kind = "Card",
                props = listOf(MtProp("cornerRadius", MtValue.Number(16.0)), MtProp("elevation", MtValue.Number(3.0))),
                childKinds = listOf("Column"),
                description = "Card with image header",
            ),
            EdNodeTemplate(
                id = "list-basic",
                label = "List",
                category = "Collection",
                kind = "List",
                props = listOf(MtProp("gap", MtValue.Number(8.0))),
                childKinds = listOf("ListItem", "ListItem", "ListItem"),
                description = "Vertical list",
            ),
            EdNodeTemplate(
                id = "list-item",
                label = "List item",
                category = "Collection",
                kind = "ListItem",
                props = listOf(MtProp("label", MtValue.Text("Item")), MtProp("fillMaxWidth", MtValue.Bool(true))),
                childKinds = listOf(),
                description = "Tappable row",
            ),
            EdNodeTemplate(
                id = "grid-basic",
                label = "Grid",
                category = "Collection",
                kind = "Grid",
                props = listOf(MtProp("columns", MtValue.Number(2.0)), MtProp("gap", MtValue.Number(12.0))),
                childKinds = listOf("Card", "Card", "Card", "Card"),
                description = "Two column grid",
            ),
            EdNodeTemplate(
                id = "row-actions",
                label = "Action row",
                category = "Layout",
                kind = "Row",
                props = listOf(MtProp("gap", MtValue.Number(12.0)), MtProp("arrangement", MtValue.Text("end"))),
                childKinds = listOf("Button", "Button"),
                description = "Buttons aligned to the end",
            ),
            EdNodeTemplate(
                id = "column-form",
                label = "Form column",
                category = "Layout",
                kind = "Column",
                props = listOf(MtProp("gap", MtValue.Number(16.0)), MtProp("padding", MtValue.Number(16.0))),
                childKinds = listOf("Text", "TextField", "Button"),
                description = "Simple form",
            ),
            EdNodeTemplate(
                id = "box-centered",
                label = "Centered box",
                category = "Layout",
                kind = "Box",
                props = listOf(MtProp("alignment", MtValue.Text("center"))),
                childKinds = listOf("Text"),
                description = "Centered content",
            ),
            EdNodeTemplate(
                id = "spacer-16",
                label = "Spacer 16",
                category = "Layout",
                kind = "Spacer",
                props = listOf(MtProp("height", MtValue.Number(16.0))),
                childKinds = listOf(),
                description = "Fixed vertical space",
            ),
            EdNodeTemplate(
                id = "divider",
                label = "Divider",
                category = "Layout",
                kind = "Divider",
                props = listOf(),
                childKinds = listOf(),
                description = "Hairline separator",
            ),
            EdNodeTemplate(
                id = "image-hero",
                label = "Hero image",
                category = "Media",
                kind = "Image",
                props =
                    listOf(
                        MtProp("src", MtValue.Text("hero")),
                        MtProp(
                            "contentDescription",
                            MtValue.Text("Hero image"),
                        ),
                        MtProp("height", MtValue.Number(200.0)),
                        MtProp(
                            "fillMaxWidth",
                            MtValue.Bool(true),
                        ),
                    ),
                childKinds = listOf(),
                description = "Wide header image",
            ),
            EdNodeTemplate(
                id = "avatar",
                label = "Avatar",
                category = "Media",
                kind = "Avatar",
                props =
                    listOf(
                        MtProp("src", MtValue.Text("avatar")),
                        MtProp(
                            "contentDescription",
                            MtValue.Text("Profile photo"),
                        ),
                        MtProp("width", MtValue.Number(48.0)),
                        MtProp(
                            "height",
                            MtValue.Number(48.0),
                        ),
                    ),
                childKinds = listOf(),
                description = "Profile picture",
            ),
            EdNodeTemplate(
                id = "icon",
                label = "Icon",
                category = "Media",
                kind = "Icon",
                props =
                    listOf(
                        MtProp("icon", MtValue.Text("star")),
                        MtProp(
                            "contentDescription",
                            MtValue.Text("Star"),
                        ),
                        MtProp("width", MtValue.Number(24.0)),
                        MtProp("height", MtValue.Number(24.0)),
                    ),
                childKinds = listOf(),
                description = "Standalone icon",
            ),
            EdNodeTemplate(
                id = "badge",
                label = "Badge",
                category = "Feedback",
                kind = "Badge",
                props = listOf(MtProp("text", MtValue.Text("3"))),
                childKinds = listOf(),
                description = "Count badge",
            ),
            EdNodeTemplate(
                id = "progress",
                label = "Progress bar",
                category = "Feedback",
                kind = "Progress",
                props =
                    listOf(
                        MtProp("fillMaxWidth", MtValue.Bool(true)),
                        MtProp(
                            "contentDescription",
                            MtValue.Text("Loading"),
                        ),
                    ),
                childKinds = listOf(),
                description = "Linear progress",
            ),
            EdNodeTemplate(
                id = "top-bar",
                label = "Top bar",
                category = "Navigation",
                kind = "TopBar",
                props = listOf(MtProp("label", MtValue.Text("Title"))),
                childKinds = listOf(),
                description = "App bar with title",
            ),
            EdNodeTemplate(
                id = "bottom-bar",
                label = "Bottom bar",
                category = "Navigation",
                kind = "BottomBar",
                props = listOf(),
                childKinds = listOf("Icon", "Icon", "Icon"),
                description = "Bottom navigation",
            ),
            EdNodeTemplate(
                id = "tabs",
                label = "Tabs",
                category = "Navigation",
                kind = "Tabs",
                props = listOf(MtProp("label", MtValue.Text("Sections"))),
                childKinds = listOf("Text", "Text", "Text"),
                description = "Tab strip",
            ),
            EdNodeTemplate(
                id = "dialog-confirm",
                label = "Confirm dialog",
                category = "Overlay",
                kind = "Dialog",
                props = listOf(MtProp("label", MtValue.Text("Confirm"))),
                childKinds = listOf("Column"),
                description = "Confirmation dialog",
            ),
            EdNodeTemplate(
                id = "scaffold-basic",
                label = "Scaffold",
                category = "Surface",
                kind = "Scaffold",
                props = listOf(),
                childKinds = listOf("TopBar", "Column"),
                description = "Screen scaffold",
            ),
            EdNodeTemplate(
                id = "scroll-column",
                label = "Scroll column",
                category = "Collection",
                kind = "Scroll",
                props = listOf(),
                childKinds = listOf("Column"),
                description = "Scrollable content",
            ),
        )

    /**
     * Template by identifier, or null.
     */
    public fun template(id: String): EdNodeTemplate? = all.firstOrNull { it.id == id }

    /**
     * Templates of one palette category.
     */
    public fun ofCategory(category: String): List<EdNodeTemplate> = all.filter { it.category == category }

    /**
     * Distinct palette categories in first-use order.
     */
    public fun categories(): List<String> = all.map { it.category }.distinct()

    /**
     * Templates matching every whitespace-separated query token.
     */
    public fun search(query: String): List<EdNodeTemplate> {
        val tokens = query.lowercase().split(" ").filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return all
        return all.filter { template ->
            tokens.all { token -> token in template.searchText }
        }
    }

    /**
     * Instantiates a template with identifiers derived from [baseId],
     * guaranteed unique against [taken].
     */
    public fun instantiate(
        template: EdNodeTemplate,
        baseId: String,
        taken: Set<MtId>,
    ): MtNode {
        val used = taken.map { it.value }.toMutableSet()
        var counter = 0

        fun fresh(suffix: String): MtId {
            var candidate = baseId + suffix
            while (candidate in used) {
                counter += 1
                candidate = baseId + suffix + "-" + counter
            }
            used.add(candidate)
            return MtId(candidate)
        }
        val children =
            template.childKinds.mapIndexed { index, childKind ->
                MtNode(fresh("-child-" + index), childKind)
            }
        return MtNode(
            id = fresh(""),
            kind = template.kind,
            props = template.props,
            children = children,
        )
    }

    /**
     * Insert operation for a template under [parentId] at [index].
     */
    public fun insertOp(
        tree: MtNode,
        template: EdNodeTemplate,
        parentId: MtId,
        index: Int,
    ): EdOp {
        val node =
            instantiate(
                template,
                template.id + "-" + (EdTree.size(tree) + 1),
                EdTree.allIds(tree),
            )
        return EdOp.InsertNode(parentId, index, node)
    }
}

/**
 * Recently and frequently used templates, for palette ordering.
 */
public class EdTemplateUsage {
    private val counts = mutableMapOf<String, Int>()
    private val lastUsedAt = mutableMapOf<String, Long>()

    /**
     * Records one use of a template.
     */
    public fun record(
        templateId: String,
        nowMs: Long,
    ) {
        counts[templateId] = (counts[templateId] ?: 0) + 1
        lastUsedAt[templateId] = nowMs
    }

    /**
     * Use count of a template.
     */
    public fun count(templateId: String): Int = counts[templateId] ?: 0

    /**
     * Templates ranked by use count, then recency, then label.
     */
    public fun ranked(templates: List<EdNodeTemplate>): List<EdNodeTemplate> =
        templates.sortedWith(
            compareByDescending<EdNodeTemplate> { count(it.id) }
                .thenByDescending { lastUsedAt[it.id] ?: 0L }
                .thenBy { it.label },
        )

    /**
     * Most recently used template identifiers, newest first.
     */
    public fun recent(limit: Int): List<String> =
        lastUsedAt.entries
            .sortedByDescending { it.value }
            .take(limit.coerceAtLeast(0))
            .map { it.key }
}
