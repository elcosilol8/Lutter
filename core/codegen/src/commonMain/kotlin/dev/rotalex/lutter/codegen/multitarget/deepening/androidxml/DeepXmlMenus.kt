/**
 * Menu, navigation graph and preference screen XML emission.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * One menu item in a generated menu resource.
 *
 * @property id item id name without the `@+id/` prefix.
 * @property title item title text or string resource.
 * @property icon item icon drawable resource, empty for none.
 * @property showAsAction action bar presentation: never, ifRoom, always or withText.
 * @property orderInCategory ordering inside its category.
 * @property checkable whether the item can be checked.
 * @property checked whether the item starts checked.
 * @property enabled whether the item is enabled.
 * @property visible whether the item is visible.
 * @property shortcut keyboard shortcut character.
 * @property children submenu items, empty for a leaf item.
 */
public data class DeepXmlMenuItem(
    val id: String,
    val title: String,
    val icon: String = "",
    val showAsAction: String = "never",
    val orderInCategory: Int = 0,
    val checkable: Boolean = false,
    val checked: Boolean = false,
    val enabled: Boolean = true,
    val visible: Boolean = true,
    val shortcut: String = "",
    val children: List<DeepXmlMenuItem> = emptyList(),
)

/** Show as action values understood by the menu emitters. */
public val deepXmlShowAsActionValues: Set<String> =
    setOf(
        "never",
        "ifRoom",
        "always",
        "withText",
        "collapseActionView",
    )

/** Emits a menu resource document from items in the given order. */
public fun deepXmlEmitMenu(
    items: List<DeepXmlMenuItem>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val seenIds = mutableSetOf<String>()

    fun validateItem(item: DeepXmlMenuItem) {
        val safeId = deepXmlSanitizeResourceName(item.id, "item")
        if (!seenIds.add(safeId)) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "menu.item.duplicateId",
                    message = "Duplicate menu item id: $safeId",
                    prop = item.id,
                )
        }
        if (item.title.isBlank()) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "menu.item.title.blank",
                    message = "Menu item $safeId has no title",
                    prop = item.id,
                )
        }
        val actions = item.showAsAction.split('|').map { it.trim() }
        for (action in actions) {
            if (action !in deepXmlShowAsActionValues) {
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "menu.item.showAsAction.invalid",
                        message = "Menu item $safeId has invalid showAsAction: $action",
                        prop = item.id,
                    )
            }
        }
        if (item.shortcut.length > 1) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "menu.item.shortcut.length",
                    message = "Menu item $safeId shortcut must be one character",
                    prop = item.id,
                )
        }
        for (child in item.children) validateItem(child)
    }
    for (item in items) validateItem(item)
    val children = items.map { item -> deepXmlMenuItemElement(item) }
    val root = DeepXmlElement("menu", deepXmlRootNamespaces(), children)
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

internal fun deepXmlMenuItemElement(item: DeepXmlMenuItem): DeepXmlElement {
    val attrs = mutableListOf<Pair<String, String>>()
    attrs += "android:id" to deepXmlIdReference(item.id, create = true)
    attrs += "android:title" to item.title
    if (item.icon.isNotEmpty()) attrs += "android:icon" to item.icon
    if (item.showAsAction != "never") {
        attrs += "app:showAsAction" to item.showAsAction
    }
    if (item.orderInCategory != 0) {
        attrs += "android:orderInCategory" to item.orderInCategory.toString()
    }
    if (item.checkable) attrs += "android:checkable" to "true"
    if (item.checked) attrs += "android:checked" to "true"
    if (!item.enabled) attrs += "android:enabled" to "false"
    if (!item.visible) attrs += "android:visible" to "false"
    if (item.shortcut.isNotEmpty()) {
        attrs += "android:alphabeticShortcut" to item.shortcut
    }
    val children =
        if (item.children.isEmpty()) {
            emptyList()
        } else {
            listOf(
                DeepXmlElement(
                    "menu",
                    emptyList(),
                    item.children.map { child -> deepXmlMenuItemElement(child) },
                ),
            )
        }
    return DeepXmlElement("item", attrs, children)
}

/** Emits a checkable menu group wrapping items with a single check behavior. */
public fun deepXmlEmitMenuGroup(
    groupId: String,
    checkableBehavior: String,
    items: List<DeepXmlMenuItem>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    if (checkableBehavior !in setOf("none", "all", "single")) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "menu.group.behavior.invalid",
                message = "Unknown checkable behavior: $checkableBehavior",
                prop = "checkableBehavior",
            )
    }
    val group =
        DeepXmlElement(
            "group",
            listOf(
                "android:id" to deepXmlIdReference(groupId, create = true),
                "android:checkableBehavior" to checkableBehavior,
            ),
            items.map { item -> deepXmlMenuItemElement(item) },
        )
    val root = DeepXmlElement("menu", deepXmlRootNamespaces(), listOf(group))
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

/**
 * One destination in a generated navigation graph.
 *
 * @property id destination id name.
 * @property label destination label shown in app bars.
 * @property fragmentClass fully qualified fragment class name.
 * @property start whether this is the start destination.
 * @property deepLinks deep link URI patterns for the destination.
 * @property arguments navigation argument names with default values.
 */
public data class DeepXmlDestination(
    val id: String,
    val label: String,
    val fragmentClass: String,
    val start: Boolean = false,
    val deepLinks: List<String> = emptyList(),
    val arguments: Map<String, String> = emptyMap(),
)

/** One action between destinations in a navigation graph. */
public data class DeepXmlNavAction(
    val id: String,
    val fromId: String,
    val toId: String,
    val popUpToId: String = "",
    val popUpToInclusive: Boolean = false,
    val singleTop: Boolean = false,
    val enterAnim: String = "",
    val exitAnim: String = "",
)

/** Emits a navigation graph document from destinations and actions. */
public fun deepXmlEmitNavigationGraph(
    graphId: String,
    destinations: List<DeepXmlDestination>,
    actions: List<DeepXmlNavAction> = emptyList(),
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val starts = destinations.filter { it.start }
    if (starts.size != 1) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "navigation.start.count",
                message = "Navigation graph needs exactly one start destination, found ${starts.size}",
                prop = "destinations",
            )
    }
    val destinationIds =
        destinations
            .map {
                deepXmlSanitizeResourceName(it.id)
            }.toSet()
    for (action in actions) {
        if (deepXmlSanitizeResourceName(action.toId) !in destinationIds) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "navigation.action.unknownDestination",
                    message = "Action ${action.id} targets unknown destination ${action.toId}",
                    prop = action.id,
                )
        }
        if (deepXmlSanitizeResourceName(action.fromId) !in destinationIds) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "navigation.action.unknownSource",
                    message = "Action ${action.id} starts at unknown destination ${action.fromId}",
                    prop = action.id,
                )
        }
    }
    val actionsBySource =
        actions.groupBy {
            deepXmlSanitizeResourceName(it.fromId)
        }
    val children =
        destinations.map { destination ->
            val safeId = deepXmlSanitizeResourceName(destination.id)
            val attrs = mutableListOf<Pair<String, String>>()
            attrs += "android:id" to deepXmlIdReference(safeId, create = true)
            attrs += "android:name" to destination.fragmentClass
            attrs += "android:label" to destination.label
            val nested = mutableListOf<DeepXmlElement>()
            for (deepLink in destination.deepLinks) {
                nested +=
                    DeepXmlElement(
                        "deepLink",
                        listOf("app:uri" to deepLink),
                    )
            }
            for ((argument, defaultValue) in destination.arguments.entries.sortedBy { it.key }) {
                val argumentAttrs =
                    mutableListOf(
                        "android:name" to deepXmlSanitizeBindingName(argument, "argument"),
                    )
                if (defaultValue.isNotEmpty()) {
                    argumentAttrs += "android:defaultValue" to defaultValue
                }
                nested += DeepXmlElement("argument", argumentAttrs)
            }
            for (action in actionsBySource[safeId].orEmpty()) {
                val actionAttrs = mutableListOf<Pair<String, String>>()
                actionAttrs += "android:id" to deepXmlIdReference(action.id, create = true)
                actionAttrs += "app:destination" to deepXmlIdReference(action.toId)
                if (action.popUpToId.isNotEmpty()) {
                    actionAttrs += "app:popUpTo" to deepXmlIdReference(action.popUpToId)
                    if (action.popUpToInclusive) {
                        actionAttrs += "app:popUpToInclusive" to "true"
                    }
                }
                if (action.singleTop) actionAttrs += "app:launchSingleTop" to "true"
                if (action.enterAnim.isNotEmpty()) {
                    actionAttrs += "app:enterAnim" to action.enterAnim
                }
                if (action.exitAnim.isNotEmpty()) {
                    actionAttrs += "app:exitAnim" to action.exitAnim
                }
                nested += DeepXmlElement("action", actionAttrs)
            }
            DeepXmlElement("fragment", attrs, nested)
        }
    val rootAttrs = deepXmlRootNamespaces().toMutableList()
    rootAttrs += "android:id" to deepXmlIdReference(graphId, create = true)
    starts.firstOrNull()?.let { start ->
        rootAttrs += "app:startDestination" to deepXmlIdReference(start.id)
    }
    val root = DeepXmlElement("navigation", rootAttrs, children)
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

/** One preference entry in a generated preference screen. */
public data class DeepXmlPreference(
    val key: String,
    val title: String,
    val summary: String = "",
    val kind: String = "preference",
    val defaultValue: String = "",
    val entries: String = "",
    val entryValues: String = "",
    val icon: String = "",
    val dependency: String = "",
)

/** Emits a preference screen document from preference entries. */
public fun deepXmlEmitPreferenceScreen(
    preferences: List<DeepXmlPreference>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val tagByKind =
        mapOf(
            "preference" to "Preference",
            "switch" to "SwitchPreferenceCompat",
            "checkbox" to "CheckBoxPreference",
            "list" to "ListPreference",
            "editText" to "EditTextPreference",
            "seekBar" to "SeekBarPreference",
            "category" to "PreferenceCategory",
        )
    val children =
        preferences.map { preference ->
            val tag = tagByKind[preference.kind]
            if (tag == null) {
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "preference.kind.unknown",
                        message = "Unknown preference kind: ${preference.kind}",
                        prop = preference.key,
                    )
            }
            val attrs = mutableListOf<Pair<String, String>>()
            attrs += "app:key" to deepXmlSanitizeResourceName(preference.key, "preference")
            attrs += "app:title" to preference.title
            if (preference.summary.isNotEmpty()) attrs += "app:summary" to preference.summary
            if (preference.defaultValue.isNotEmpty()) {
                attrs += "app:defaultValue" to preference.defaultValue
            }
            if (preference.entries.isNotEmpty()) attrs += "app:entries" to preference.entries
            if (preference.entryValues.isNotEmpty()) {
                attrs += "app:entryValues" to preference.entryValues
            }
            if (preference.icon.isNotEmpty()) attrs += "app:icon" to preference.icon
            if (preference.dependency.isNotEmpty()) {
                attrs += "app:dependency" to
                    deepXmlSanitizeResourceName(preference.dependency)
            }
            DeepXmlElement(tag ?: "Preference", attrs)
        }
    val root =
        DeepXmlElement(
            "PreferenceScreen",
            deepXmlRootNamespaces(),
            children,
        )
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}
