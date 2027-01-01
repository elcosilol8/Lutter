package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue

/** Palette category of a node template. */
public enum class MtTemplateCategory(
    public val label: String,
) {
    LAYOUT("Layout"),
    CONTAINER("Container"),
    NAVIGATION("Navigation"),
    ACTION("Action"),
    CONTENT("Content"),
    INPUT("Input"),
    DATA("Data"),
    LOGIC("Logic"),
}

/** One palette entry: kind, category and the props a fresh node starts with. */
public data class MtNodeTemplate(
    val kind: String,
    val category: MtTemplateCategory,
    val defaultProps: List<MtProp>,
    val acceptsChildren: Boolean,
) {
    /** Creates a fresh node of this kind with [id]. */
    public fun create(id: MtId): MtNode =
        MtNode(
            id = id,
            kind = kind,
            props = defaultProps,
        )

    /** Badge for the active target set, from the capability matrix. */
    public fun badge(targets: MtTargetSelectorState): MtPaletteBadge = mtPaletteBadge(kind, targets)
}

/**
 * Palette templates for every node kind (idea 41 companion): default
 * props make a dropped node immediately visible and editable on every
 * target, and categories group the palette without a long flat list.
 */
public object MtNodeFactory {
    /** All templates in palette order. */
    public val templates: List<MtNodeTemplate> =
        listOf(
            MtNodeTemplate(
                kind = "Column",
                category = MtTemplateCategory.LAYOUT,
                defaultProps =
                    listOf(
                        MtProp("gap", MtValue.Number(8.0)),
                        MtProp("padding", MtValue.Number(16.0)),
                    ),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Row",
                category = MtTemplateCategory.LAYOUT,
                defaultProps =
                    listOf(
                        MtProp("gap", MtValue.Number(8.0)),
                        MtProp("padding", MtValue.Number(16.0)),
                    ),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Box",
                category = MtTemplateCategory.LAYOUT,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Grid",
                category = MtTemplateCategory.LAYOUT,
                defaultProps =
                    listOf(
                        MtProp("gap", MtValue.Number(8.0)),
                        MtProp("columns", MtValue.Number(2.0)),
                    ),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Scroll",
                category = MtTemplateCategory.LAYOUT,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Scaffold",
                category = MtTemplateCategory.LAYOUT,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Card",
                category = MtTemplateCategory.CONTAINER,
                defaultProps =
                    listOf(
                        MtProp("padding", MtValue.Number(16.0)),
                        MtProp("cornerRadius", MtValue.Number(12.0)),
                        MtProp("elevation", MtValue.Number(2.0)),
                    ),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Dialog",
                category = MtTemplateCategory.CONTAINER,
                defaultProps =
                    listOf(
                        MtProp("padding", MtValue.Number(24.0)),
                        MtProp("cornerRadius", MtValue.Number(16.0)),
                    ),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Tabs",
                category = MtTemplateCategory.NAVIGATION,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "TopBar",
                category = MtTemplateCategory.NAVIGATION,
                defaultProps =
                    listOf(
                        MtProp("label", MtValue.Text("Title")),
                    ),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "BottomBar",
                category = MtTemplateCategory.NAVIGATION,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Fab",
                category = MtTemplateCategory.ACTION,
                defaultProps =
                    listOf(
                        MtProp("icon", MtValue.Text("add")),
                        MtProp("contentDescription", MtValue.Text("Add")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Button",
                category = MtTemplateCategory.ACTION,
                defaultProps =
                    listOf(
                        MtProp("label", MtValue.Text("Button")),
                        MtProp("onClick", MtValue.Text("onButtonClick")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Chip",
                category = MtTemplateCategory.ACTION,
                defaultProps =
                    listOf(
                        MtProp("label", MtValue.Text("Chip")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Text",
                category = MtTemplateCategory.CONTENT,
                defaultProps =
                    listOf(
                        MtProp("text", MtValue.Text("Text")),
                        MtProp("fontSize", MtValue.Number(14.0)),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Image",
                category = MtTemplateCategory.CONTENT,
                defaultProps =
                    listOf(
                        MtProp("src", MtValue.Text("placeholder")),
                        MtProp("contentDescription", MtValue.Text("Image")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Icon",
                category = MtTemplateCategory.CONTENT,
                defaultProps =
                    listOf(
                        MtProp("icon", MtValue.Text("star")),
                        MtProp("contentDescription", MtValue.Text("Icon")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Avatar",
                category = MtTemplateCategory.CONTENT,
                defaultProps =
                    listOf(
                        MtProp("contentDescription", MtValue.Text("Avatar")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Badge",
                category = MtTemplateCategory.CONTENT,
                defaultProps =
                    listOf(
                        MtProp("label", MtValue.Text("1")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Divider",
                category = MtTemplateCategory.CONTENT,
                defaultProps = emptyList(),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Spacer",
                category = MtTemplateCategory.CONTENT,
                defaultProps =
                    listOf(
                        MtProp("height", MtValue.Number(8.0)),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Progress",
                category = MtTemplateCategory.CONTENT,
                defaultProps =
                    listOf(
                        MtProp("value", MtValue.Number(0.5)),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "TextField",
                category = MtTemplateCategory.INPUT,
                defaultProps =
                    listOf(
                        MtProp("label", MtValue.Text("Label")),
                        MtProp("placeholder", MtValue.Text("Enter text")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Switch",
                category = MtTemplateCategory.INPUT,
                defaultProps =
                    listOf(
                        MtProp("checked", MtValue.Bool(false)),
                        MtProp("label", MtValue.Text("Switch")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Checkbox",
                category = MtTemplateCategory.INPUT,
                defaultProps =
                    listOf(
                        MtProp("checked", MtValue.Bool(false)),
                        MtProp("label", MtValue.Text("Checkbox")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Slider",
                category = MtTemplateCategory.INPUT,
                defaultProps =
                    listOf(
                        MtProp("value", MtValue.Number(0.5)),
                        MtProp("min", MtValue.Number(0.0)),
                        MtProp("max", MtValue.Number(1.0)),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "List",
                category = MtTemplateCategory.DATA,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "ListItem",
                category = MtTemplateCategory.DATA,
                defaultProps =
                    listOf(
                        MtProp("label", MtValue.Text("Item")),
                    ),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "ComponentInstance",
                category = MtTemplateCategory.DATA,
                defaultProps = emptyList(),
                acceptsChildren = false,
            ),
            MtNodeTemplate(
                kind = "Conditional",
                category = MtTemplateCategory.LOGIC,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
            MtNodeTemplate(
                kind = "Repeat",
                category = MtTemplateCategory.LOGIC,
                defaultProps = emptyList(),
                acceptsChildren = true,
            ),
        )

    private val byKind: Map<String, MtNodeTemplate> =
        templates.associateBy { it.kind }

    public fun template(kind: String): MtNodeTemplate? = byKind[kind]

    public fun ofCategory(category: MtTemplateCategory): List<MtNodeTemplate> =
        templates.filter { it.category == category }

    /** Categories present in the palette, in display order. */
    public fun categories(): List<MtTemplateCategory> =
        MtTemplateCategory.entries.filter { ofCategory(it).isNotEmpty() }

    /** Palette search by kind name. */
    public fun search(query: String): List<MtNodeTemplate> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return templates
        return templates.filter { it.kind.lowercase().contains(q) }
    }

    /**
     * Creates a node with a unique id derived from the kind, given the
     * ids already in the document.
     */
    public fun createUnique(
        kind: String,
        existing: Set<MtId>,
    ): MtNode {
        val template =
            byKind[kind]
                ?: MtNodeTemplate(kind, MtTemplateCategory.CONTENT, emptyList(), false)
        return template.create(MtNaming.uniqueId(kind, existing))
    }

    /** Templates fully supported on [target], for a filtered palette. */
    public fun nativeOn(target: MtTarget): List<MtNodeTemplate> =
        templates.filter { MtCapabilityMatrix.isNative(target, it.kind) }

    /** Templates that would be lossy on [target]. */
    public fun lossyOn(target: MtTarget): List<MtNodeTemplate> =
        templates.filter {
            MtCapabilityMatrix.support(target, it.kind).isLossy
        }
}
