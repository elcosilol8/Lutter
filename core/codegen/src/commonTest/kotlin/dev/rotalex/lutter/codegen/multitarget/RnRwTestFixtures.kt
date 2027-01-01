package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Shared builders for multi-target backend tests.
 */
internal object RnRwTestFixtures {
    /** Text prop pair. */
    fun text(
        name: String,
        value: String,
    ): Pair<String, MtValue> = name to MtValue.Text(value)

    /** Number prop pair. */
    fun num(
        name: String,
        value: Double,
    ): Pair<String, MtValue> = name to MtValue.Number(value)

    /** Boolean prop pair. */
    fun bool(
        name: String,
        value: Boolean,
    ): Pair<String, MtValue> = name to MtValue.Bool(value)

    /** Color prop pair from ARGB. */
    fun color(
        name: String,
        argb: Long,
    ): Pair<String, MtValue> = name to MtValue.Color(argb)

    /** Token reference prop pair. */
    fun token(
        name: String,
        tokenName: String,
    ): Pair<String, MtValue> = name to MtValue.TokenRef(tokenName)

    /** Binding prop pair. */
    fun binding(
        name: String,
        path: String,
    ): Pair<String, MtValue> = name to MtValue.Binding(path)

    /** Node builder with prop pairs. */
    fun node(
        id: String,
        kind: String,
        vararg props: Pair<String, MtValue>,
        children: List<MtNode> = emptyList(),
        slot: String? = null,
    ): MtNode =
        MtNode(
            id = MtId(id),
            kind = kind,
            props = props.map { MtProp(it.first, it.second) },
            children = children,
            slot = slot,
        )

    /** Document with one screen wrapping the given root. */
    fun document(
        root: MtNode,
        screenName: String = "Home",
        route: String = "/home",
        theme: MtTheme = MtTheme("default"),
        components: List<MtComponent> = emptyList(),
        resources: List<MtResource> = emptyList(),
        name: String = "Sample App",
    ): MtDocument =
        MtDocument(
            id = MtId("doc-1"),
            name = name,
            screens =
                listOf(
                    MtScreen(id = MtId("screen-1"), name = screenName, root = root, route = route),
                ),
            theme = theme,
            components = components,
            resources = resources,
        )

    /** Document with several screens. */
    fun multiScreenDocument(): MtDocument =
        MtDocument(
            id = MtId("doc-multi"),
            name = "Shop",
            screens =
                listOf(
                    MtScreen(
                        id = MtId("s-home"),
                        name = "Home",
                        route = "/home",
                        root =
                            node(
                                "home-root",
                                "Column",
                                children =
                                    listOf(
                                        node("home-title", "Text", text("text", "Welcome")),
                                        node(
                                            "home-go",
                                            "Button",
                                            text("label", "Open profile"),
                                            text("route", "/profile/:userId"),
                                            text("onClick", "openProfile"),
                                        ),
                                    ),
                            ),
                    ),
                    MtScreen(
                        id = MtId("s-profile"),
                        name = "Profile",
                        route = "/profile/:userId",
                        root =
                            node(
                                "profile-root",
                                "Column",
                                children =
                                    listOf(
                                        node("profile-name", "Text", binding("text", "props.userName")),
                                    ),
                            ),
                    ),
                    MtScreen(
                        id = MtId("s-settings"),
                        name = "Settings",
                        route = "/settings",
                        root =
                            node(
                                "settings-root",
                                "Column",
                                children =
                                    listOf(
                                        node(
                                            "settings-dark",
                                            "Switch",
                                            text("label", "Dark mode"),
                                            bool("checked", true),
                                        ),
                                    ),
                            ),
                    ),
                ),
        )

    /** Reusable card component with typed params. */
    fun profileCardComponent(): MtComponent =
        MtComponent(
            id = MtId("comp-card"),
            name = "ProfileCard",
            params =
                listOf(
                    MtParam(name = "title", type = "String", required = true),
                    MtParam(name = "subtitle", type = "String?"),
                    MtParam(name = "count", type = "Int", default = MtValue.Number(0.0)),
                    MtParam(name = "tags", type = "List<String>"),
                    MtParam(name = "onSelect", type = "(String) -> Unit"),
                ),
            root =
                node(
                    "card-root",
                    "Card",
                    num("padding", 20.0),
                    num("cornerRadius", 16.0),
                    num("elevation", 3.0),
                    children =
                        listOf(
                            node("card-title", "Text", binding("text", "props.title")),
                            node("card-subtitle", "Text", binding("text", "props.subtitle")),
                            node(
                                "card-button",
                                "Button",
                                text("label", "Select"),
                                text("onClick", "select"),
                            ),
                        ),
                ),
        )

    /** One node of every kind with representative props. */
    fun everyKindNode(kind: String): MtNode =
        when (kind) {
            "Column" -> {
                node(
                    "n-column",
                    "Column",
                    num("padding", 16.0),
                    num("gap", 12.0),
                    children = listOf(node("n-column-text", "Text", text("text", "Column body"))),
                )
            }

            "Row" -> {
                node(
                    "n-row",
                    "Row",
                    text("alignment", "center"),
                    num("gap", 8.0),
                    children = listOf(node("n-row-text", "Text", text("text", "Row body"))),
                )
            }

            "Box" -> {
                node(
                    "n-box",
                    "Box",
                    num("width", 120.0),
                    num("height", 80.0),
                    children = listOf(node("n-box-text", "Text", text("text", "Box body"))),
                )
            }

            "Text" -> {
                node(
                    "n-text",
                    "Text",
                    text("text", "Hello world"),
                    num("fontSize", 18.0),
                    text("fontWeight", "semibold"),
                )
            }

            "Button" -> {
                node(
                    "n-button",
                    "Button",
                    text("label", "Save"),
                    text("onClick", "save"),
                    text("icon", "check"),
                )
            }

            "Image" -> {
                node(
                    "n-image",
                    "Image",
                    text("src", "https://example.com/cat.png"),
                    text("contentDescription", "A cat"),
                )
            }

            "Icon" -> {
                node("n-icon", "Icon", text("icon", "favorite"), num("size", 28.0))
            }

            "TextField" -> {
                node(
                    "n-field",
                    "TextField",
                    text("label", "Email"),
                    text("placeholder", "you@example.com"),
                    text("keyboardType", "email"),
                    binding("value", "props.email"),
                )
            }

            "Switch" -> {
                node(
                    "n-switch",
                    "Switch",
                    text("label", "Notifications"),
                    bool("checked", true),
                )
            }

            "Checkbox" -> {
                node(
                    "n-checkbox",
                    "Checkbox",
                    text("label", "Accept terms"),
                    bool("checked", false),
                )
            }

            "Slider" -> {
                node(
                    "n-slider",
                    "Slider",
                    text("label", "Volume"),
                    num("min", 0.0),
                    num("max", 10.0),
                    num("value", 4.0),
                    num("step", 1.0),
                )
            }

            "Card" -> {
                node(
                    "n-card",
                    "Card",
                    text("title", "Card title"),
                    children = listOf(node("n-card-text", "Text", text("text", "Card body"))),
                )
            }

            "List" -> {
                node(
                    "n-list",
                    "List",
                    children =
                        listOf(
                            node("n-list-item-1", "ListItem", text("title", "First")),
                            node("n-list-item-2", "ListItem", text("title", "Second")),
                        ),
                )
            }

            "ListItem" -> {
                node(
                    "n-item",
                    "ListItem",
                    text("title", "Inbox"),
                    text("subtitle", "3 unread"),
                    text("icon", "mail"),
                    text("onClick", "openInbox"),
                )
            }

            "TopBar" -> {
                node("n-topbar", "TopBar", text("title", "Dashboard"))
            }

            "BottomBar" -> {
                node(
                    "n-bottombar",
                    "BottomBar",
                    children =
                        listOf(
                            node("n-tab-home", "Text", text("text", "Home")),
                            node("n-tab-search", "Text", text("text", "Search")),
                        ),
                )
            }

            "Tabs" -> {
                node(
                    "n-tabs",
                    "Tabs",
                    "tabs" to
                        MtValue.ListValue(
                            listOf(MtValue.Text("Overview"), MtValue.Text("Details")),
                        ),
                    children =
                        listOf(
                            node(
                                "n-panel-1",
                                "Text",
                                text("text", "Overview panel"),
                                slot = "panel",
                            ),
                            node(
                                "n-panel-2",
                                "Text",
                                text("text", "Details panel"),
                                slot = "panel",
                            ),
                        ),
                )
            }

            "Chip" -> {
                node(
                    "n-chip",
                    "Chip",
                    text("label", "Filter"),
                    bool("selected", true),
                )
            }

            "Fab" -> {
                node(
                    "n-fab",
                    "Fab",
                    text("icon", "add"),
                    text("contentDescription", "Create item"),
                    text("onClick", "create"),
                )
            }

            "Dialog" -> {
                node(
                    "n-dialog",
                    "Dialog",
                    text("title", "Delete item?"),
                    text("onClose", "cancelDelete"),
                    children =
                        listOf(
                            node("n-dialog-text", "Text", text("text", "This cannot be undone.")),
                        ),
                )
            }

            "Spacer" -> {
                node("n-spacer", "Spacer", num("size", 24.0))
            }

            "Divider" -> {
                node("n-divider", "Divider", num("thickness", 2.0))
            }

            "Progress" -> {
                node(
                    "n-progress",
                    "Progress",
                    num("value", 0.6),
                    text("contentDescription", "Upload progress"),
                )
            }

            "Avatar" -> {
                node("n-avatar", "Avatar", text("label", "Ada Lovelace"))
            }

            "Badge" -> {
                node("n-badge", "Badge", text("text", "9"))
            }

            "Scaffold" -> {
                node(
                    "n-scaffold",
                    "Scaffold",
                    children =
                        listOf(
                            node("n-scaffold-bar", "TopBar", text("title", "App"), slot = "topBar"),
                            node(
                                "n-scaffold-body",
                                "Text",
                                text("text", "Scaffold body"),
                                slot = "content",
                            ),
                            node(
                                "n-scaffold-fab",
                                "Fab",
                                text("icon", "add"),
                                text("contentDescription", "Add"),
                                slot = "fab",
                            ),
                        ),
                )
            }

            "Scroll" -> {
                node(
                    "n-scroll",
                    "Scroll",
                    num("gap", 10.0),
                    children = listOf(node("n-scroll-text", "Text", text("text", "Scrollable"))),
                )
            }

            "Grid" -> {
                node(
                    "n-grid",
                    "Grid",
                    num("columns", 3.0),
                    num("gap", 12.0),
                    children =
                        listOf(
                            node("n-grid-1", "Text", text("text", "One")),
                            node("n-grid-2", "Text", text("text", "Two")),
                            node("n-grid-3", "Text", text("text", "Three")),
                        ),
                )
            }

            "ComponentInstance" -> {
                node(
                    "n-instance",
                    "ComponentInstance",
                    text("component", "ProfileCard"),
                    text("title", "Ada"),
                    num("count", 3.0),
                )
            }

            "Conditional" -> {
                node(
                    "n-conditional",
                    "Conditional",
                    binding("condition", "props.showBanner"),
                    children =
                        listOf(
                            node("n-cond-then", "Text", text("text", "Banner"), slot = "then"),
                            node("n-cond-else", "Text", text("text", "No banner"), slot = "else"),
                        ),
                )
            }

            "Repeat" -> {
                node(
                    "n-repeat",
                    "Repeat",
                    binding("items", "props.items"),
                    text("key", "id"),
                    children =
                        listOf(
                            node("n-repeat-text", "Text", binding("text", "item.title")),
                        ),
                )
            }

            else -> {
                node("n-unknown", kind)
            }
        }

    /** Document containing every kind under one column. */
    fun everyKindDocument(): MtDocument {
        val kinds =
            listOf(
                "Column",
                "Row",
                "Box",
                "Text",
                "Button",
                "Image",
                "Icon",
                "TextField",
                "Switch",
                "Checkbox",
                "Slider",
                "Card",
                "List",
                "ListItem",
                "TopBar",
                "BottomBar",
                "Tabs",
                "Chip",
                "Fab",
                "Dialog",
                "Spacer",
                "Divider",
                "Progress",
                "Avatar",
                "Badge",
                "Scaffold",
                "Scroll",
                "Grid",
                "ComponentInstance",
                "Conditional",
                "Repeat",
            )
        return document(
            root =
                node(
                    "root",
                    "Column",
                    num("padding", 16.0),
                    children = kinds.map { everyKindNode(it) },
                ),
            components = listOf(profileCardComponent()),
        )
    }

    /** Content of a generated file, failing when absent. */
    fun fileContent(
        result: MtGenerationResult,
        path: String,
    ): String =
        result.files.firstOrNull { it.path == path }?.content
            ?: error(
                "Missing generated file $path; have " +
                    result.files.joinToString(", ") { it.path },
            )

    /** All generated contents joined for marker searches. */
    fun allContent(result: MtGenerationResult): String = result.files.joinToString("\n") { it.content }

    /** Generated file paths. */
    fun paths(result: MtGenerationResult): List<String> = result.files.map { it.path }
}
