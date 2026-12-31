
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Kotlin binding, listener, adapter and dialog generation for Android.
 *
 * Simple class name for a fully qualified Android view class.
 */
internal fun androidSimpleClassName(viewClass: String): String = viewClass.substringAfterLast('.')

/** Property name for a view identifier inside a binding class. */
internal fun androidViewPropertyName(id: String): String = androidCamelCase(id, "view")

/**
 * Generates the binding file for one screen: typed view references, the
 * listener contract, state updates, event wiring, collection adapters and
 * dialog helpers.
 */
internal fun generateAndroidBindingFile(
    document: MtDocument,
    screen: MtScreen,
    options: AndroidXmlBackendOptions,
    views: List<AndroidViewRef>,
): MtGeneratedFile {
    val imports = linkedSetOf<String>()
    imports.add("android.view.View")
    imports.add(options.packageName + ".R")
    if (options.generateState) {
        imports.add(options.subPackage("state") + "." + androidStateName(screen.name))
    }
    for (view in views) imports.add(view.viewClass)
    val body = mutableListOf<String>()
    body.addAll(androidListenerLines(screen))
    body.add("")
    body.addAll(androidBindingClassLines(document, screen, options, views, imports))
    val adapters = androidAdapterLines(document, screen, options, imports)
    if (adapters.isNotEmpty()) {
        body.add("")
        body.addAll(adapters)
    }
    val content =
        androidKotlinFile(
            options.subPackage("binding"),
            imports,
            body,
            "Generated binding for the " + screen.name + " screen. Regenerate instead of editing.",
        )
    return MtGeneratedFile(
        options.kotlinFilePath(
            "binding",
            androidPascalCase(screen.name, "Screen") + "Binding.kt",
        ),
        content,
    )
}

/** Listener interface declaration lines for a screen. */
internal fun androidListenerLines(screen: MtScreen): List<String> {
    val methods = collectAndroidListenerMethods(screen.root)
    val type = androidListenerName(screen.name)
    val lines = mutableListOf<String>()
    lines.add("/** User actions emitted by the " + screen.name + " screen. */")
    lines.add("interface $type {")
    if (methods.isEmpty()) {
        lines.add("    /** Placeholder action for screens without interactions. */")
        lines.add("    fun onAction()")
    }
    for (method in methods) {
        lines.add("    /** Action from " + method.origin + ". */")
        lines.add("    fun " + method.name + "(" + method.parameters + ")")
    }
    lines.add("}")
    lines.add("")
    lines.add("/** No-op listener used by previews and tests. */")
    lines.add("object NoOp$type : $type {")
    if (methods.isEmpty()) lines.add("    override fun onAction() = Unit")
    for (method in methods) {
        lines.add("    override fun " + method.name + "(" + method.parameters + ") = Unit")
    }
    lines.add("}")
    return lines
}

/** Binding class declaration lines for a screen. */
internal fun androidBindingClassLines(
    document: MtDocument,
    screen: MtScreen,
    options: AndroidXmlBackendOptions,
    views: List<AndroidViewRef>,
    imports: MutableSet<String>,
): List<String> {
    val binding = androidBindingName(screen.name)
    val listener = androidListenerName(screen.name)
    val state = androidStateName(screen.name)
    val uniqueViews = views.distinctBy { it.id }
    val lines = mutableListOf<String>()
    lines.add("/** Typed references to the views of the " + screen.name + " layout. */")
    lines.add("class $binding private constructor(")
    lines.add("    /** Root view of the inflated layout. */")
    lines.add("    val root: View,")
    val allocator = AndroidNameAllocator()
    val properties = mutableMapOf<String, String>()
    for (view in uniqueViews) {
        val property = allocator.claim(androidViewPropertyName(view.id))
        properties[view.id] = property
        lines.add("    /** View " + view.id + " for node " + view.node.id.value + ". */")
        lines.add("    val $property: " + androidSimpleClassName(view.viewClass) + ",")
    }
    lines.add(") {")
    lines.add("    /** Applies state and wires listeners. */")
    lines.add("    fun bind(state: $state, listener: $listener) {")
    lines.add("        update(state)")
    lines.addAll(androidListenerWiringLines(screen, uniqueViews, properties, imports))
    lines.add("    }")
    lines.add("")
    lines.add("    /** Applies immutable state to every bound view. */")
    lines.add("    fun update(state: $state) {")
    lines.addAll(androidUpdateLines(screen, uniqueViews, properties, imports))
    lines.add("    }")
    val dialogLines = androidDialogHelperLines(screen, imports)
    if (dialogLines.isNotEmpty()) {
        lines.add("")
        lines.addAll(dialogLines)
    }
    lines.add("")
    lines.add("    /** Factory for inflating and binding the layout. */")
    lines.add("    companion object {")
    lines.add("        /** Binds an already inflated root view. */")
    lines.add("        fun bind(root: View): $binding = $binding(")
    lines.add("            root = root,")
    for (view in uniqueViews) {
        val property = properties.getValue(view.id)
        lines.add(
            "            $property = root.findViewById(R.id." + view.id + "),",
        )
    }
    lines.add("        )")
    lines.add("")
    lines.add("        /** Inflates the layout and binds it. */")
    imports.add("android.view.LayoutInflater")
    imports.add("android.view.ViewGroup")
    lines.add(
        "        fun inflate(inflater: LayoutInflater, parent: ViewGroup?): $binding =",
    )
    lines.add(
        "            bind(inflater.inflate(R.layout." + androidScreenLayoutName(screen.name) +
            ", parent, false))",
    )
    lines.add("    }")
    lines.add("}")
    return lines
}

/** State update statements for bound views. */
internal fun androidUpdateLines(
    screen: MtScreen,
    views: List<AndroidViewRef>,
    properties: Map<String, String>,
    imports: MutableSet<String>,
): List<String> {
    val lines = mutableListOf<String>()
    val fields = collectAndroidStateFields(screen.root).map { it.name }.toSet()
    for (view in views) {
        val property = properties[view.id] ?: continue
        val node = view.node
        if (view.viewClass.endsWith("TextInputLayout")) continue
        if (view.viewClass.endsWith("ViewPager2")) continue
        for (prop in node.props) {
            val value = prop.value
            if (value !is MtValue.Binding) continue
            if (androidBindingSegments(value.path).firstOrNull() in setOf("item", "theme")) continue
            val field = androidBindingFieldName(value.path)
            if (field !in fields) continue
            val statement = androidUpdateStatement(node, prop.name, property, field, imports)
            if (statement != null) lines.add("        $statement")
        }
        if (node.kind == "Conditional") {
            val condition = node.prop("condition") ?: node.prop("visible")
            if (condition is MtValue.Binding) {
                val field = androidBindingFieldName(condition.path)
                if (field in fields) {
                    lines.add(
                        "        $property.visibility = if (state.$field) View.VISIBLE else View.GONE",
                    )
                }
            }
        }
    }
    if (lines.isEmpty()) {
        lines.add("        root.isEnabled = true")
    }
    return lines
}

/** One state update statement for a bound property. */
internal fun androidUpdateStatement(
    node: MtNode,
    propName: String,
    property: String,
    field: String,
    imports: MutableSet<String>,
): String? =
    when {
        node.kind == "TextField" && propName in setOf("value", "text") -> {
            "if ($property.text.toString() != state.$field) $property.setText(state.$field)"
        }

        propName in setOf("text", "label", "title", "headline", "supportingText") &&
            node.kind in setOf("Text", "Button", "Chip", "Switch", "Checkbox", "ListItem", "TopBar") -> {
            if (node.kind == "TopBar") {
                "$property.title = state.$field"
            } else {
                "$property.text = state.$field"
            }
        }

        propName in setOf("checked", "selected") &&
            node.kind in setOf("Switch", "Checkbox", "Chip", "Card") -> {
            "$property.isChecked = state.$field"
        }

        node.kind == "Slider" && propName == "value" -> {
            "$property.value = state.$field.coerceIn($property.valueFrom, $property.valueTo)"
        }

        node.kind == "Progress" && propName == "value" -> {
            "$property.progress = (state.$field * $property.max).toInt().coerceIn(0, $property.max)"
        }

        propName == "visible" -> {
            "$property.visibility = if (state.$field) View.VISIBLE else View.GONE"
        }

        propName == "enabled" -> {
            "$property.isEnabled = state.$field"
        }

        propName == "contentDescription" -> {
            "$property.contentDescription = state.$field"
        }

        node.kind == "Tabs" && propName == "selectedIndex" -> {
            "$property.getTabAt(state.$field)?.select()"
        }

        else -> {
            null
        }
    }

/** Listener wiring statements for interactive views. */
internal fun androidListenerWiringLines(
    screen: MtScreen,
    views: List<AndroidViewRef>,
    properties: Map<String, String>,
    imports: MutableSet<String>,
): List<String> {
    val lines = mutableListOf<String>()
    val methods = collectAndroidListenerMethods(screen.root).map { it.name }.toSet()
    for (view in views) {
        val property = properties[view.id] ?: continue
        val node = view.node
        if (view.viewClass.endsWith("TextInputLayout")) continue
        if (view.viewClass.endsWith("ViewPager2")) continue
        val route = node.androidFirstText("route")
        val action = node.androidFirstText("onClick", "action")
        when {
            route != null && "onNavigate" in methods -> {
                lines.add(
                    "        $property.setOnClickListener { listener.onNavigate(" +
                        androidKotlinStringLiteral(route) + ") }",
                )
            }

            action != null -> {
                val method = androidCamelCase(action, "onAction")
                if (method in methods) {
                    lines.add("        $property.setOnClickListener { listener.$method() }")
                }
            }
        }
        when (node.kind) {
            "TextField" -> {
                val method = androidChangeListenerName(node, "text")
                if (method in methods) {
                    imports.add("android.text.Editable")
                    imports.add("android.text.TextWatcher")
                    lines.add("        $property.addTextChangedListener(object : TextWatcher {")
                    lines.add(
                        "            override fun beforeTextChanged(s: CharSequence?, start: Int, count: " +
                            "Int, after: Int) = Unit",
                    )
                    lines.add(
                        "            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, " +
                            "count: Int) = Unit",
                    )
                    lines.add("            override fun afterTextChanged(s: Editable?) {")
                    lines.add("                listener.$method(s?.toString().orEmpty())")
                    lines.add("            }")
                    lines.add("        })")
                }
            }

            "Switch", "Checkbox", "Chip" -> {
                val method = androidChangeListenerName(node, "checked")
                if (method in methods) {
                    lines.add(
                        "        $property.setOnCheckedChangeListener { _, checked -> listener.$method(checked) }",
                    )
                }
            }

            "Slider" -> {
                val method = androidChangeListenerName(node, "value")
                if (method in methods) {
                    lines.add(
                        "        $property.addOnChangeListener { _, value, fromUser -> " +
                            "if (fromUser) listener.$method(value) }",
                    )
                }
            }

            "Tabs" -> {
                val method = "on" + androidPascalCase(node.id.value, "Selection") + "Selected"
                if (method in methods) {
                    imports.add("com.google.android.material.tabs.TabLayout")
                    lines.add("        $property.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {")
                    lines.add("            override fun onTabSelected(tab: TabLayout.Tab) {")
                    lines.add("                listener.$method(tab.position)")
                    lines.add("            }")
                    lines.add("            override fun onTabUnselected(tab: TabLayout.Tab) = Unit")
                    lines.add("            override fun onTabReselected(tab: TabLayout.Tab) = Unit")
                    lines.add("        })")
                }
            }

            "BottomBar" -> {
                val method = "on" + androidPascalCase(node.id.value, "Selection") + "Selected"
                val items = androidBarItems(node)
                if (method in methods || items.any { it.route != null }) {
                    lines.add("        $property.setOnItemSelectedListener { item ->")
                    lines.add("            when (item.itemId) {")
                    for ((index, item) in items.withIndex()) {
                        val menuId =
                            "menu_" + androidResourceName(screen.name + "_" + node.id.value, "bottom") +
                                "_" + androidResourceName(item.label, "item") + "_" + index
                        val body =
                            if (item.route != null) {
                                "listener.onNavigate(" + androidKotlinStringLiteral(item.route) + ")"
                            } else {
                                "listener.$method($index)"
                            }
                        lines.add("                R.id.$menuId -> { $body; true }")
                    }
                    lines.add("                else -> false")
                    lines.add("            }")
                    lines.add("        }")
                }
            }

            "TopBar" -> {
                val actions = node.androidSlotChildren("actions")
                if (actions.isNotEmpty()) {
                    lines.add("        $property.setOnMenuItemClickListener { item ->")
                    lines.add("            when (item.itemId) {")
                    for ((index, actionNode) in actions.withIndex()) {
                        val label =
                            actionNode.androidFirstText("label", "text", "title")
                                ?: actionNode.id.value
                        val menuId =
                            "menu_" + androidResourceName(screen.name + "_" + node.id.value, "toolbar") +
                                "_" + androidResourceName(label, "item") + "_" + index
                        val routeValue = actionNode.androidFirstText("route")
                        val actionName = actionNode.androidFirstText("onClick", "action")
                        val body =
                            when {
                                routeValue != null -> {
                                    "listener.onNavigate(" + androidKotlinStringLiteral(routeValue) + ")"
                                }

                                actionName != null -> {
                                    "listener." + androidCamelCase(actionName, "onAction") + "()"
                                }

                                else -> {
                                    "Unit"
                                }
                            }
                        lines.add("                R.id.$menuId -> { $body; true }")
                    }
                    lines.add("                else -> false")
                    lines.add("            }")
                    lines.add("        }")
                }
                if (node.androidFirstText("icon", "leadingIcon", "navigationIcon") != null) {
                    val navAction = node.androidFirstText("onClick", "action")
                    val body =
                        if (navAction != null) {
                            "listener." + androidCamelCase(navAction, "onAction") + "()"
                        } else {
                            "listener.onNavigate(\"back\")"
                        }
                    lines.add("        $property.setNavigationOnClickListener { $body }")
                }
            }

            else -> {
                Unit
            }
        }
    }
    if (lines.isEmpty()) {
        lines.add("        root.setOnClickListener(null)")
    }
    return lines
}

/** Dialog helper methods inside the binding class. */
internal fun androidDialogHelperLines(
    screen: MtScreen,
    imports: MutableSet<String>,
): List<String> {
    val dialogs = collectAndroidDialogs(screen.root)
    if (dialogs.isEmpty()) return emptyList()
    imports.add("android.content.Context")
    imports.add("android.view.LayoutInflater")
    imports.add("androidx.appcompat.app.AlertDialog")
    val listener = androidListenerName(screen.name)
    val lines = mutableListOf<String>()
    for (dialog in dialogs) {
        val function = "show" + androidPascalCase(dialog.id.value, "Dialog")
        val layout = "dialog_" + androidResourceName(screen.name + "_" + dialog.id.value, "dialog")
        val confirm = dialog.androidFirstText("confirmLabel") ?: "OK"
        val dismiss = dialog.androidFirstText("dismissLabel")
        val action = dialog.androidFirstText("onClick", "action")
        lines.add("    /** Shows the " + dialog.id.value + " dialog. */")
        lines.add("    fun $function(context: Context, listener: $listener) {")
        lines.add("        val content = LayoutInflater.from(context).inflate(R.layout.$layout, null)")
        lines.add("        val builder = AlertDialog.Builder(context).setView(content)")
        val confirmBody =
            if (action != null) {
                "listener." + androidCamelCase(action, "onAction") + "()"
            } else {
                "Unit"
            }
        lines.add(
            "        builder.setPositiveButton(" + androidKotlinStringLiteral(confirm) +
                ") { _, _ -> $confirmBody }",
        )
        if (dismiss != null) {
            val dismissAction = dialog.androidFirstText("onDismiss")
            val dismissBody =
                if (dismissAction != null) {
                    "listener." + androidCamelCase(dismissAction, "onDismiss") + "()"
                } else {
                    "Unit"
                }
            lines.add(
                "        builder.setNegativeButton(" + androidKotlinStringLiteral(dismiss) +
                    ") { _, _ -> $dismissBody }",
            )
        }
        lines.add("        builder.show()")
        lines.add("    }")
        lines.add("")
    }
    return lines.dropLastWhile { it.isEmpty() }
}

/** RecyclerView adapter classes for collection nodes in a screen. */
internal fun androidAdapterLines(
    document: MtDocument,
    screen: MtScreen,
    options: AndroidXmlBackendOptions,
    imports: MutableSet<String>,
): List<String> {
    val collections = collectAndroidCollections(screen.root)
    if (collections.isEmpty()) return emptyList()
    imports.add("android.view.LayoutInflater")
    imports.add("android.view.View")
    imports.add("android.view.ViewGroup")
    imports.add("android.widget.TextView")
    imports.add("androidx.recyclerview.widget.RecyclerView")
    val lines = mutableListOf<String>()
    for (collection in collections) {
        val adapter =
            androidPascalCase(screen.name, "Screen") +
                androidPascalCase(collection.id.value, "Items") + "Adapter"
        val itemLayout = "item_" + androidResourceName(screen.name + "_" + collection.id.value, "item")
        if (lines.isNotEmpty()) lines.add("")
        lines.add("/** Adapter for the " + collection.id.value + " collection. */")
        lines.add("class $adapter(")
        lines.add("    private var items: List<String> = emptyList(),")
        lines.add("    private val onItemClick: (String) -> Unit = { },")
        lines.add(") : RecyclerView.Adapter<$adapter.Holder>() {")
        lines.add("    /** Replaces the displayed items. */")
        lines.add("    fun setItems(values: List<String>) {")
        lines.add("        items = values")
        lines.add("        notifyDataSetChanged()")
        lines.add("    }")
        lines.add("")
        lines.add("    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {")
        lines.add("        val view = LayoutInflater.from(parent.context)")
        lines.add("            .inflate(R.layout.$itemLayout, parent, false)")
        lines.add("        return Holder(view)")
        lines.add("    }")
        lines.add("")
        lines.add("    override fun onBindViewHolder(holder: Holder, position: Int) {")
        lines.add("        holder.bind(items[position], onItemClick)")
        lines.add("    }")
        lines.add("")
        lines.add("    override fun getItemCount(): Int = items.size")
        lines.add("")
        lines.add("    /** View holder binding one item label. */")
        lines.add("    class Holder(private val rootView: View) : RecyclerView.ViewHolder(rootView) {")
        lines.add("        /** Binds one item value. */")
        lines.add("        fun bind(value: String, onItemClick: (String) -> Unit) {")
        lines.add("            findFirstTextView(rootView)?.text = value")
        lines.add("            rootView.setOnClickListener { onItemClick(value) }")
        lines.add("        }")
        lines.add("")
        lines.add("        private fun findFirstTextView(view: View): TextView? {")
        lines.add("            if (view is TextView) return view")
        lines.add("            if (view is ViewGroup) {")
        lines.add("                for (index in 0 until view.childCount) {")
        lines.add("                    val found = findFirstTextView(view.getChildAt(index))")
        lines.add("                    if (found != null) return found")
        lines.add("                }")
        lines.add("            }")
        lines.add("            return null")
        lines.add("        }")
        lines.add("    }")
        lines.add("}")
    }
    return lines
}
