package dev.rotalex.lutter.model.multitarget

/**
 * Typed node builders. Every builder accepts extra props and a slot so
 * callers are never blocked by the typed surface.
 */
public object MtBuilders {
    /**
     * Merges extra props over the typed ones: a repeated name replaces the
     * earlier value instead of producing a duplicate prop, matching the
     * last write wins rule of the node scope builder.
     */
    private fun addExtraProps(
        props: MutableList<MtProp>,
        extraProps: List<MtProp>,
    ) {
        for (extra in extraProps) {
            props.removeAll { it.name == extra.name }
            props.add(extra)
        }
    }

    /**
     * Generic builder for any kind, including future kinds.
     */
    public fun node(
        id: String,
        kind: String,
        props: List<MtProp> = emptyList(),
        children: List<MtNode> = emptyList(),
        slot: String? = null,
    ): MtNode = MtNode(MtId(id), kind, props, children, slot)

    /**
     * Builds a prop list from pairs, dropping null values.
     */
    public fun propsOf(vararg pairs: Pair<String, MtValue?>): List<MtProp> =
        pairs.mapNotNull { (name, value) -> value?.let { MtProp(name, it) } }

    /**
     * Builds a Column node.
     */
    public fun column(
        id: String,
        gap: Double? = null,
        padding: Double? = null,
        alignment: String? = null,
        arrangement: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (gap != null) props.add(MtProp("gap", MtValue.Number(gap)))
        if (padding != null) props.add(MtProp("padding", MtValue.Number(padding)))
        if (alignment != null) props.add(MtProp("alignment", MtValue.Text(alignment)))
        if (arrangement != null) props.add(MtProp("arrangement", MtValue.Text(arrangement)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Column", props, children, slot)
    }

    /**
     * Builds a Row node.
     */
    public fun row(
        id: String,
        gap: Double? = null,
        padding: Double? = null,
        alignment: String? = null,
        arrangement: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (gap != null) props.add(MtProp("gap", MtValue.Number(gap)))
        if (padding != null) props.add(MtProp("padding", MtValue.Number(padding)))
        if (alignment != null) props.add(MtProp("alignment", MtValue.Text(alignment)))
        if (arrangement != null) props.add(MtProp("arrangement", MtValue.Text(arrangement)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Row", props, children, slot)
    }

    /**
     * Builds a Box node.
     */
    public fun box(
        id: String,
        padding: Double? = null,
        alignment: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (padding != null) props.add(MtProp("padding", MtValue.Number(padding)))
        if (alignment != null) props.add(MtProp("alignment", MtValue.Text(alignment)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Box", props, children, slot)
    }

    /**
     * Builds a Text node.
     */
    public fun text(
        id: String,
        text: String,
        fontSize: Double? = null,
        fontWeight: String? = null,
        color: MtValue? = null,
        alignment: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("text", MtValue.Text(text)))
        if (alignment != null) props.add(MtProp("alignment", MtValue.Text(alignment)))
        if (fontSize != null) props.add(MtProp("fontSize", MtValue.Number(fontSize)))
        if (fontWeight != null) props.add(MtProp("fontWeight", MtValue.Text(fontWeight)))
        if (color != null) props.add(MtProp("color", color))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Text", props, emptyList(), slot)
    }

    /**
     * Builds a Button node.
     */
    public fun button(
        id: String,
        label: String,
        onClick: String? = null,
        enabled: Boolean? = null,
        variant: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("label", MtValue.Text(label)))
        if (onClick != null) props.add(MtProp("onClick", MtValue.Text(onClick)))
        if (enabled != null) props.add(MtProp("enabled", MtValue.Bool(enabled)))
        if (variant != null) props.add(MtProp("variant", MtValue.Text(variant)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Button", props, emptyList(), slot)
    }

    /**
     * Builds a Image node.
     */
    public fun image(
        id: String,
        src: String,
        contentDescription: String? = null,
        width: Double? = null,
        height: Double? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("src", MtValue.Text(src)))
        if (contentDescription != null) props.add(MtProp("contentDescription", MtValue.Text(contentDescription)))
        if (width != null) props.add(MtProp("width", MtValue.Number(width)))
        if (height != null) props.add(MtProp("height", MtValue.Number(height)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Image", props, emptyList(), slot)
    }

    /**
     * Builds a Icon node.
     */
    public fun icon(
        id: String,
        icon: String,
        color: MtValue? = null,
        contentDescription: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("icon", MtValue.Text(icon)))
        if (color != null) props.add(MtProp("color", color))
        if (contentDescription != null) props.add(MtProp("contentDescription", MtValue.Text(contentDescription)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Icon", props, emptyList(), slot)
    }

    /**
     * Builds a TextField node.
     */
    public fun textField(
        id: String,
        label: String,
        placeholder: String? = null,
        value: MtValue? = null,
        keyboardType: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("label", MtValue.Text(label)))
        if (placeholder != null) props.add(MtProp("placeholder", MtValue.Text(placeholder)))
        if (value != null) props.add(MtProp("value", value))
        if (keyboardType != null) props.add(MtProp("keyboardType", MtValue.Text(keyboardType)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "TextField", props, emptyList(), slot)
    }

    /**
     * Builds a Switch node.
     */
    public fun switch(
        id: String,
        checked: MtValue,
        label: String? = null,
        onClick: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("checked", checked))
        if (label != null) props.add(MtProp("label", MtValue.Text(label)))
        if (onClick != null) props.add(MtProp("onClick", MtValue.Text(onClick)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Switch", props, emptyList(), slot)
    }

    /**
     * Builds a Checkbox node.
     */
    public fun checkbox(
        id: String,
        checked: MtValue,
        label: String? = null,
        onClick: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("checked", checked))
        if (label != null) props.add(MtProp("label", MtValue.Text(label)))
        if (onClick != null) props.add(MtProp("onClick", MtValue.Text(onClick)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Checkbox", props, emptyList(), slot)
    }

    /**
     * Builds a Slider node.
     */
    public fun slider(
        id: String,
        value: MtValue,
        min: Double? = null,
        max: Double? = null,
        label: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("value", value))
        if (min != null) props.add(MtProp("min", MtValue.Number(min)))
        if (max != null) props.add(MtProp("max", MtValue.Number(max)))
        if (label != null) props.add(MtProp("label", MtValue.Text(label)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Slider", props, emptyList(), slot)
    }

    /**
     * Builds a Card node.
     */
    public fun card(
        id: String,
        padding: Double? = null,
        cornerRadius: Double? = null,
        elevation: Double? = null,
        onClick: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (padding != null) props.add(MtProp("padding", MtValue.Number(padding)))
        if (cornerRadius != null) props.add(MtProp("cornerRadius", MtValue.Number(cornerRadius)))
        if (elevation != null) props.add(MtProp("elevation", MtValue.Number(elevation)))
        if (onClick != null) props.add(MtProp("onClick", MtValue.Text(onClick)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Card", props, children, slot)
    }

    /**
     * Builds a List node.
     */
    public fun list(
        id: String,
        gap: Double? = null,
        padding: Double? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (gap != null) props.add(MtProp("gap", MtValue.Number(gap)))
        if (padding != null) props.add(MtProp("padding", MtValue.Number(padding)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "List", props, children, slot)
    }

    /**
     * Builds a ListItem node.
     */
    public fun listItem(
        id: String,
        label: String,
        subtitle: String? = null,
        icon: String? = null,
        onClick: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("label", MtValue.Text(label)))
        if (subtitle != null) props.add(MtProp("subtitle", MtValue.Text(subtitle)))
        if (icon != null) props.add(MtProp("icon", MtValue.Text(icon)))
        if (onClick != null) props.add(MtProp("onClick", MtValue.Text(onClick)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "ListItem", props, children, slot)
    }

    /**
     * Builds a TopBar node.
     */
    public fun topBar(
        id: String,
        label: String,
        background: MtValue? = null,
        color: MtValue? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("label", MtValue.Text(label)))
        if (background != null) props.add(MtProp("background", background))
        if (color != null) props.add(MtProp("color", color))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "TopBar", props, children, slot)
    }

    /**
     * Builds a BottomBar node.
     */
    public fun bottomBar(
        id: String,
        background: MtValue? = null,
        color: MtValue? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (background != null) props.add(MtProp("background", background))
        if (color != null) props.add(MtProp("color", color))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "BottomBar", props, children, slot)
    }

    /**
     * Builds a Tabs node.
     */
    public fun tabs(
        id: String,
        value: MtValue? = null,
        background: MtValue? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (value != null) props.add(MtProp("value", value))
        if (background != null) props.add(MtProp("background", background))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Tabs", props, children, slot)
    }

    /**
     * Builds a Chip node.
     */
    public fun chip(
        id: String,
        label: String,
        icon: String? = null,
        checked: Boolean? = null,
        onClick: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("label", MtValue.Text(label)))
        if (icon != null) props.add(MtProp("icon", MtValue.Text(icon)))
        if (checked != null) props.add(MtProp("checked", MtValue.Bool(checked)))
        if (onClick != null) props.add(MtProp("onClick", MtValue.Text(onClick)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Chip", props, emptyList(), slot)
    }

    /**
     * Builds a Fab node.
     */
    public fun fab(
        id: String,
        icon: String,
        label: String? = null,
        onClick: String? = null,
        contentDescription: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("icon", MtValue.Text(icon)))
        if (label != null) props.add(MtProp("label", MtValue.Text(label)))
        if (onClick != null) props.add(MtProp("onClick", MtValue.Text(onClick)))
        if (contentDescription != null) props.add(MtProp("contentDescription", MtValue.Text(contentDescription)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Fab", props, emptyList(), slot)
    }

    /**
     * Builds a Dialog node.
     */
    public fun dialog(
        id: String,
        label: String,
        text: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("label", MtValue.Text(label)))
        if (text != null) props.add(MtProp("text", MtValue.Text(text)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Dialog", props, children, slot)
    }

    /**
     * Builds a Spacer node.
     */
    public fun spacer(
        id: String,
        width: Double? = null,
        height: Double? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (width != null) props.add(MtProp("width", MtValue.Number(width)))
        if (height != null) props.add(MtProp("height", MtValue.Number(height)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Spacer", props, emptyList(), slot)
    }

    /**
     * Builds a Divider node.
     */
    public fun divider(
        id: String,
        color: MtValue? = null,
        margin: Double? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (color != null) props.add(MtProp("color", color))
        if (margin != null) props.add(MtProp("margin", MtValue.Number(margin)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Divider", props, emptyList(), slot)
    }

    /**
     * Builds a Progress node.
     */
    public fun progress(
        id: String,
        value: MtValue? = null,
        min: Double? = null,
        max: Double? = null,
        label: String? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (value != null) props.add(MtProp("value", value))
        if (min != null) props.add(MtProp("min", MtValue.Number(min)))
        if (max != null) props.add(MtProp("max", MtValue.Number(max)))
        if (label != null) props.add(MtProp("label", MtValue.Text(label)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Progress", props, emptyList(), slot)
    }

    /**
     * Builds a Avatar node.
     */
    public fun avatar(
        id: String,
        label: String? = null,
        src: String? = null,
        width: Double? = null,
        height: Double? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (label != null) props.add(MtProp("label", MtValue.Text(label)))
        if (src != null) props.add(MtProp("src", MtValue.Text(src)))
        if (width != null) props.add(MtProp("width", MtValue.Number(width)))
        if (height != null) props.add(MtProp("height", MtValue.Number(height)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Avatar", props, emptyList(), slot)
    }

    /**
     * Builds a Badge node.
     */
    public fun badge(
        id: String,
        text: String,
        background: MtValue? = null,
        color: MtValue? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("text", MtValue.Text(text)))
        if (background != null) props.add(MtProp("background", background))
        if (color != null) props.add(MtProp("color", color))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Badge", props, emptyList(), slot)
    }

    /**
     * Builds a Scaffold node.
     */
    public fun scaffold(
        id: String,
        background: MtValue? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (background != null) props.add(MtProp("background", background))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Scaffold", props, children, slot)
    }

    /**
     * Builds a Scroll node.
     */
    public fun scroll(
        id: String,
        orientation: String? = null,
        padding: Double? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (orientation != null) props.add(MtProp("orientation", MtValue.Text(orientation)))
        if (padding != null) props.add(MtProp("padding", MtValue.Number(padding)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Scroll", props, children, slot)
    }

    /**
     * Builds a Grid node.
     */
    public fun grid(
        id: String,
        columns: Double? = null,
        gap: Double? = null,
        padding: Double? = null,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        if (columns != null) props.add(MtProp("columns", MtValue.Number(columns)))
        if (gap != null) props.add(MtProp("gap", MtValue.Number(gap)))
        if (padding != null) props.add(MtProp("padding", MtValue.Number(padding)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Grid", props, children, slot)
    }

    /**
     * Builds a ComponentInstance node.
     */
    public fun componentInstance(
        id: String,
        component: String,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("component", MtValue.Text(component)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "ComponentInstance", props, children, slot)
    }

    /**
     * Builds a Conditional node.
     */
    public fun conditional(
        id: String,
        condition: String,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("condition", MtValue.Text(condition)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Conditional", props, children, slot)
    }

    /**
     * Builds a Repeat node.
     */
    public fun repeat(
        id: String,
        items: String,
        extraProps: List<MtProp> = emptyList(),
        slot: String? = null,
        children: List<MtNode> = emptyList(),
    ): MtNode {
        val props = mutableListOf<MtProp>()
        props.add(MtProp("items", MtValue.Text(items)))
        addExtraProps(props, extraProps)
        return MtNode(MtId(id), "Repeat", props, children, slot)
    }

    /**
     * Builds a screen wrapping the given root.
     */
    public fun screen(
        id: String,
        name: String,
        route: String,
        root: MtNode,
    ): MtScreen = MtScreen(MtId(id), name, root, route)

    /**
     * Builds a document with the current schema version.
     */
    public fun document(
        id: String,
        name: String,
        screens: List<MtScreen> = emptyList(),
        theme: MtTheme = MtTheme("default"),
        components: List<MtComponent> = emptyList(),
        resources: List<MtResource> = emptyList(),
    ): MtDocument =
        MtDocument(
            id = MtId(id),
            name = name,
            schemaVersion = MtSchema.CURRENT_VERSION,
            screens = screens,
            theme = theme,
            components = components,
            resources = resources,
        )

    /**
     * Builds a component definition.
     */
    public fun component(
        id: String,
        name: String,
        root: MtNode,
        params: List<MtParam> = emptyList(),
    ): MtComponent = MtComponent(MtId(id), name, root, params)

    /**
     * Builds an instance of a component with argument props.
     */
    public fun instance(
        id: String,
        component: String,
        arguments: Map<String, MtValue> = emptyMap(),
        children: List<MtNode> = emptyList(),
        slot: String? = null,
    ): MtNode {
        val props = mutableListOf(MtProp("component", MtValue.Text(component)))
        for ((name, value) in arguments) props.add(MtProp(name, value))
        return MtNode(MtId(id), MtNodeKinds.COMPONENT_INSTANCE, props, children, slot)
    }
}

/**
 * Mutable builder scope for nested node construction.
 */
public class MtNodeScope(
    private val id: String,
    private val kind: String,
) {
    private val props = mutableListOf<MtProp>()
    private val children = mutableListOf<MtNode>()
    private var slot: String? = null

    /**
     * Sets a property.
     */
    public fun prop(
        name: String,
        value: MtValue,
    ) {
        props.removeAll { it.name == name }
        props.add(MtProp(name, value))
    }

    /**
     * Sets a text property.
     */
    public fun text(
        name: String,
        value: String,
    ): Unit = prop(name, MtValue.Text(value))

    /**
     * Sets a numeric property.
     */
    public fun number(
        name: String,
        value: Double,
    ): Unit = prop(name, MtValue.Number(value))

    /**
     * Sets a boolean property.
     */
    public fun bool(
        name: String,
        value: Boolean,
    ): Unit = prop(name, MtValue.Bool(value))

    /**
     * Sets a token reference property.
     */
    public fun token(
        name: String,
        tokenName: String,
    ): Unit = prop(name, MtValue.TokenRef(tokenName))

    /**
     * Sets a binding property.
     */
    public fun binding(
        name: String,
        path: String,
    ): Unit = prop(name, MtValue.Binding(path))

    /**
     * Assigns this node to a slot of its parent.
     */
    public fun slot(name: String) {
        slot = name
    }

    /**
     * Adds an already built child.
     */
    public fun child(node: MtNode) {
        children.add(node)
    }

    /**
     * Adds a child built in a nested scope.
     */
    public fun child(
        id: String,
        kind: String,
        block: MtNodeScope.() -> Unit = {},
    ) {
        children.add(mtNode(id, kind, block))
    }

    /**
     * Materializes the node.
     */
    public fun build(): MtNode = MtNode(MtId(id), kind, props.toList(), children.toList(), slot)
}

/**
 * Builds a node with a nested scope.
 */
public fun mtNode(
    id: String,
    kind: String,
    block: MtNodeScope.() -> Unit = {},
): MtNode {
    val scope = MtNodeScope(id, kind)
    scope.block()
    return scope.build()
}

/**
 * Builds a document with a small declarative scope.
 */
public class MtDocumentScope(
    private val id: String,
    private val name: String,
) {
    private val screens = mutableListOf<MtScreen>()
    private val components = mutableListOf<MtComponent>()
    private val resources = mutableListOf<MtResource>()
    private var theme: MtTheme = MtTheme("default")

    /**
     * Adds a screen.
     */
    public fun screen(
        id: String,
        name: String,
        route: String = "",
        root: MtNode,
    ) {
        screens.add(MtScreen(MtId(id), name, root, route))
    }

    /**
     * Adds a screen whose root node is built by a lambda.
     */
    public fun screen(
        id: String,
        name: String,
        route: String,
        root: () -> MtNode,
    ) {
        screens.add(MtScreen(MtId(id), name, root(), route))
    }

    /**
     * Adds a component.
     */
    public fun component(
        id: String,
        name: String,
        root: MtNode,
        params: List<MtParam> = emptyList(),
    ) {
        components.add(MtComponent(MtId(id), name, root, params))
    }

    /**
     * Adds a resource.
     */
    public fun resource(
        id: String,
        kind: String,
        name: String,
        value: String,
    ) {
        resources.add(MtResource(MtId(id), kind, name, value))
    }

    /**
     * Sets the theme.
     */
    public fun theme(theme: MtTheme) {
        this.theme = theme
    }

    /**
     * Materializes the document.
     */
    public fun build(): MtDocument = MtBuilders.document(id, name, screens, theme, components, resources)
}

/**
 * Builds a document with a declarative scope.
 */
public fun mtDocument(
    id: String,
    name: String,
    block: MtDocumentScope.() -> Unit,
): MtDocument {
    val scope = MtDocumentScope(id, name)
    scope.block()
    return scope.build()
}
