/**
 * Shared representative documents for codegen backend tests.
 */
package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.mtNode

/** Builds a node with the given properties and children. */
internal fun mtNode(
    id: String,
    kind: String,
    vararg props: MtProp,
    children: List<MtNode> = emptyList(),
    slot: String? = null,
): MtNode = MtNode(MtId(id), kind, props.toList(), children, slot)

/** Text property shorthand. */
internal fun mtText(
    name: String,
    value: String,
): MtProp = MtProp(name, MtValue.Text(value))

/** Number property shorthand. */
internal fun mtNumber(
    name: String,
    value: Double,
): MtProp = MtProp(name, MtValue.Number(value))

/** Boolean property shorthand. */
internal fun mtBool(
    name: String,
    value: Boolean,
): MtProp = MtProp(name, MtValue.Bool(value))

/** Color property shorthand. */
internal fun mtColor(
    name: String,
    argb: Long,
): MtProp = MtProp(name, MtValue.Color(argb))

/** Binding property shorthand. */
internal fun mtBind(
    name: String,
    path: String,
): MtProp = MtProp(name, MtValue.Binding(path))

/** Token reference property shorthand. */
internal fun mtToken(
    name: String,
    token: String,
): MtProp = MtProp(name, MtValue.TokenRef(token))

/** Minimal hello document with a title and a button. */
internal fun helloDocument(): MtDocument =
    MtDocument(
        id = MtId("hello-doc"),
        name = "Hello",
        screens =
            listOf(
                MtScreen(
                    id = MtId("home"),
                    name = "Home",
                    route = "home",
                    root =
                        mtNode(
                            "root",
                            "Column",
                            mtNumber("padding", 16.0),
                            mtNumber("gap", 12.0),
                            children =
                                listOf(
                                    mtNode("title", "Text", mtText("text", "Hello Lutter")),
                                    mtNode(
                                        "cta",
                                        "Button",
                                        mtText("label", "Continue"),
                                        mtText("onClick", "onContinue"),
                                    ),
                                ),
                        ),
                ),
            ),
    )

/** Form document exercising inputs, bindings and validation text. */
internal fun formDocument(): MtDocument =
    MtDocument(
        id = MtId("form-doc"),
        name = "Profile form",
        screens =
            listOf(
                MtScreen(
                    id = MtId("profile"),
                    name = "Profile",
                    route = "profile",
                    root =
                        mtNode(
                            "root",
                            "Scroll",
                            children =
                                listOf(
                                    mtNode(
                                        "form",
                                        "Column",
                                        mtNumber("padding", 20.0),
                                        mtNumber("gap", 16.0),
                                        children =
                                            listOf(
                                                mtNode(
                                                    "heading",
                                                    "Text",
                                                    mtText("text", "Your profile"),
                                                    mtNumber("fontSize", 24.0),
                                                    mtNumber("fontWeight", 700.0),
                                                ),
                                                mtNode(
                                                    "nameField",
                                                    "TextField",
                                                    mtText("label", "Name"),
                                                    mtText("placeholder", "Ada Lovelace"),
                                                    mtBind("value", "state.name"),
                                                    mtText("leadingIcon", "person"),
                                                ),
                                                mtNode(
                                                    "emailField",
                                                    "TextField",
                                                    mtText("label", "Email"),
                                                    mtBind("value", "state.email"),
                                                    mtText("inputType", "email"),
                                                    mtText("helperText", "We never share it"),
                                                ),
                                                mtNode(
                                                    "passwordField",
                                                    "TextField",
                                                    mtText("label", "Password"),
                                                    mtBind("value", "state.password"),
                                                    mtText("inputType", "password"),
                                                ),
                                                mtNode(
                                                    "notifications",
                                                    "Switch",
                                                    mtText("label", "Notifications"),
                                                    mtBind("checked", "state.notificationsEnabled"),
                                                ),
                                                mtNode(
                                                    "terms",
                                                    "Checkbox",
                                                    mtText("label", "Accept terms"),
                                                    mtBind("checked", "state.termsAccepted"),
                                                ),
                                                mtNode(
                                                    "volume",
                                                    "Slider",
                                                    mtText("label", "Volume"),
                                                    mtBind("value", "state.volume"),
                                                    mtNumber("min", 0.0),
                                                    mtNumber("max", 10.0),
                                                    mtNumber("steps", 9.0),
                                                ),
                                                mtNode(
                                                    "save",
                                                    "Button",
                                                    mtText("label", "Save"),
                                                    mtText("onClick", "onSave"),
                                                    mtBool("fillMaxWidth", true),
                                                ),
                                            ),
                                    ),
                                ),
                        ),
                ),
            ),
    )

/** Dashboard document exercising scaffold, chrome, collections and feedback. */
internal fun dashboardDocument(): MtDocument =
    MtDocument(
        id = MtId("dashboard-doc"),
        name = "Dashboard",
        theme =
            MtTheme(
                name = "brand",
                tokens =
                    mapOf(
                        "primary" to MtValue.Color(0xFF2E7D32),
                        "onPrimary" to MtValue.Color(0xFFFFFFFF),
                        "surface" to MtValue.Color(0xFFF7F7F2),
                        "dark.primary" to MtValue.Color(0xFF81C784),
                        "dark.surface" to MtValue.Color(0xFF101410),
                        "brandAccent" to MtValue.Color(0xFFFFC300),
                        "spacingMedium" to MtValue.Number(16.0),
                        "cornerLarge" to MtValue.Number(20.0),
                        "large" to MtValue.Number(20.0),
                        "titleLarge" to MtValue.Number(22.0),
                    ),
            ),
        components =
            listOf(
                MtComponent(
                    id = MtId("stat-card"),
                    name = "StatCard",
                    params =
                        listOf(
                            MtParam("title", "String", required = true),
                            MtParam("value", "String", default = MtValue.Text("0")),
                            MtParam("highlighted", "Boolean", default = MtValue.Bool(false)),
                        ),
                    root =
                        mtNode(
                            "statRoot",
                            "Card",
                            mtNumber("padding", 16.0),
                            mtNumber("cornerRadius", 16.0),
                            children =
                                listOf(
                                    mtNode("statTitle", "Text", mtBind("text", "title")),
                                    mtNode(
                                        "statValue",
                                        "Text",
                                        mtBind("text", "value"),
                                        mtNumber("fontSize", 28.0),
                                        mtNumber("fontWeight", 700.0),
                                    ),
                                ),
                        ),
                ),
            ),
        resources =
            listOf(
                MtResource(MtId("res-welcome"), "string", "welcome_message", "Welcome back"),
                MtResource(MtId("res-hero"), "image", "hero_banner", "hero_banner"),
            ),
        screens =
            listOf(
                MtScreen(
                    id = MtId("dashboard"),
                    name = "Dashboard",
                    route = "dashboard",
                    root =
                        mtNode(
                            "scaffold",
                            "Scaffold",
                            children =
                                listOf(
                                    mtNode(
                                        "topBar",
                                        "TopBar",
                                        mtText("title", "Dashboard"),
                                        mtText("icon", "menu"),
                                        slot = "topBar",
                                        children =
                                            listOf(
                                                mtNode(
                                                    "searchAction",
                                                    "Icon",
                                                    mtText("icon", "search"),
                                                    mtText("label", "Search"),
                                                    mtText("route", "search"),
                                                    slot = "actions",
                                                ),
                                                mtNode(
                                                    "alertsAction",
                                                    "Icon",
                                                    mtText("icon", "notifications"),
                                                    mtText("label", "Alerts"),
                                                    mtText("onClick", "onAlerts"),
                                                    slot = "actions",
                                                ),
                                            ),
                                    ),
                                    mtNode(
                                        "content",
                                        "Column",
                                        mtNumber("padding", 16.0),
                                        mtNumber("gap", 16.0),
                                        children =
                                            listOf(
                                                mtNode(
                                                    "header",
                                                    "Row",
                                                    mtNumber("gap", 12.0),
                                                    mtText("alignment", "center"),
                                                    children =
                                                        listOf(
                                                            mtNode(
                                                                "avatar",
                                                                "Avatar",
                                                                mtText("text", "Ada Lovelace"),
                                                                mtNumber("size", 48.0),
                                                            ),
                                                            mtNode(
                                                                "greeting",
                                                                "Text",
                                                                mtBind("text", "state.greeting"),
                                                                mtNumber("fontSize", 20.0),
                                                            ),
                                                            mtNode(
                                                                "alertBadge",
                                                                "Badge",
                                                                mtNumber("count", 3.0),
                                                                children =
                                                                    listOf(
                                                                        mtNode(
                                                                            "bell",
                                                                            "Icon",
                                                                            mtText("icon", "notifications"),
                                                                        ),
                                                                    ),
                                                            ),
                                                        ),
                                                ),
                                                mtNode(
                                                    "hero",
                                                    "Image",
                                                    mtText("src", "hero_banner"),
                                                    mtText("contentDescription", "Hero banner"),
                                                    mtNumber("height", 160.0),
                                                    mtBool("fillMaxWidth", true),
                                                    mtNumber("cornerRadius", 16.0),
                                                ),
                                                mtNode(
                                                    "stats",
                                                    "Row",
                                                    mtNumber("gap", 12.0),
                                                    children =
                                                        listOf(
                                                            mtNode(
                                                                "statOne",
                                                                "ComponentInstance",
                                                                mtText("component", "StatCard"),
                                                                mtText("title", "Tasks"),
                                                                mtText("value", "12"),
                                                            ),
                                                            mtNode(
                                                                "statTwo",
                                                                "ComponentInstance",
                                                                mtText("component", "StatCard"),
                                                                mtText("title", "Streak"),
                                                                mtBind("value", "state.streakLabel"),
                                                                mtBool("highlighted", true),
                                                            ),
                                                        ),
                                                ),
                                                mtNode(
                                                    "filters",
                                                    "Row",
                                                    mtNumber("gap", 8.0),
                                                    children =
                                                        listOf(
                                                            mtNode(
                                                                "filterAll",
                                                                "Chip",
                                                                mtText("label", "All"),
                                                                mtBool("checked", true),
                                                            ),
                                                            mtNode(
                                                                "filterMine",
                                                                "Chip",
                                                                mtText("label", "Mine"),
                                                                mtBind("checked", "state.onlyMine"),
                                                            ),
                                                        ),
                                                ),
                                                mtNode(
                                                    "progress",
                                                    "Progress",
                                                    mtBind("value", "state.completion"),
                                                    mtNumber("min", 0.0),
                                                    mtNumber("max", 1.0),
                                                ),
                                                mtNode(
                                                    "tabs",
                                                    "Tabs",
                                                    mtBind("selectedIndex", "state.selectedTab"),
                                                    children =
                                                        listOf(
                                                            mtNode(
                                                                "tabToday",
                                                                "Text",
                                                                mtText("label", "Today"),
                                                                mtText("icon", "today"),
                                                            ),
                                                            mtNode(
                                                                "tabWeek",
                                                                "Text",
                                                                mtText("label", "Week"),
                                                                mtText("icon", "calendar"),
                                                            ),
                                                        ),
                                                ),
                                                mtNode(
                                                    "taskList",
                                                    "List",
                                                    mtBind("items", "state.tasks"),
                                                    children =
                                                        listOf(
                                                            mtNode(
                                                                "taskItem",
                                                                "ListItem",
                                                                mtBind("headline", "item.title"),
                                                                mtBind("supportingText", "item.subtitle"),
                                                                mtText("leadingIcon", "check"),
                                                            ),
                                                        ),
                                                ),
                                                mtNode(
                                                    "maybeBanner",
                                                    "Conditional",
                                                    mtBind("condition", "state.showBanner"),
                                                    children =
                                                        listOf(
                                                            mtNode(
                                                                "banner",
                                                                "Card",
                                                                mtNumber("padding", 12.0),
                                                                children =
                                                                    listOf(
                                                                        mtNode(
                                                                            "bannerText",
                                                                            "Text",
                                                                            mtText("text", "New features available"),
                                                                        ),
                                                                    ),
                                                            ),
                                                        ),
                                                ),
                                                mtNode(
                                                    "tagRepeat",
                                                    "Repeat",
                                                    mtBind("items", "state.tags"),
                                                    mtText("itemKey", "item.id"),
                                                    children =
                                                        listOf(
                                                            mtNode("tagChip", "Chip", mtBind("label", "item.label")),
                                                        ),
                                                ),
                                                mtNode(
                                                    "confirmDialog",
                                                    "Dialog",
                                                    mtText("title", "Delete task"),
                                                    mtText("text", "This cannot be undone"),
                                                    mtText("confirmLabel", "Delete"),
                                                    mtText("dismissLabel", "Cancel"),
                                                    mtBind("visible", "state.showDeleteDialog"),
                                                    mtText("onClick", "onConfirmDelete"),
                                                ),
                                            ),
                                    ),
                                    mtNode(
                                        "bottomBar",
                                        "BottomBar",
                                        slot = "bottomBar",
                                        children =
                                            listOf(
                                                mtNode(
                                                    "navHome",
                                                    "Text",
                                                    mtText("label", "Home"),
                                                    mtText("icon", "home"),
                                                    mtText("route", "dashboard"),
                                                ),
                                                mtNode(
                                                    "navSearch",
                                                    "Text",
                                                    mtText("label", "Search"),
                                                    mtText("icon", "search"),
                                                    mtText("route", "search"),
                                                ),
                                                mtNode(
                                                    "navProfile",
                                                    "Text",
                                                    mtText("label", "Profile"),
                                                    mtText("icon", "person"),
                                                    mtText("route", "profile"),
                                                ),
                                            ),
                                    ),
                                    mtNode(
                                        "addFab",
                                        "Fab",
                                        mtText("icon", "add"),
                                        mtText("label", "New task"),
                                        mtText("onClick", "onAddTask"),
                                        slot = "fab",
                                    ),
                                ),
                        ),
                ),
                MtScreen(
                    id = MtId("search"),
                    name = "Search",
                    route = "search",
                    root =
                        mtNode(
                            "searchRoot",
                            "Column",
                            mtNumber("padding", 16.0),
                            children =
                                listOf(
                                    mtNode(
                                        "query",
                                        "TextField",
                                        mtText("label", "Search tasks"),
                                        mtBind("value", "state.query"),
                                        mtText("inputType", "search"),
                                    ),
                                    mtNode(
                                        "results",
                                        "Grid",
                                        mtNumber("columns", 2.0),
                                        mtNumber("gap", 12.0),
                                        mtBind("items", "state.results"),
                                        children =
                                            listOf(
                                                mtNode(
                                                    "resultCard",
                                                    "Card",
                                                    mtNumber("padding", 12.0),
                                                    children =
                                                        listOf(
                                                            mtNode("resultTitle", "Text", mtBind("text", "item.title")),
                                                        ),
                                                ),
                                            ),
                                    ),
                                ),
                        ),
                ),
                MtScreen(
                    id = MtId("detail"),
                    name = "TaskDetail",
                    route = "task/{taskId}",
                    root =
                        mtNode(
                            "detailRoot",
                            "Column",
                            mtNumber("padding", 16.0),
                            children =
                                listOf(
                                    mtNode("detailTitle", "Text", mtBind("text", "state.title")),
                                    mtNode("detailBody", "Text", mtBind("text", "state.body")),
                                    mtNode(
                                        "backButton",
                                        "Button",
                                        mtText("label", "Back"),
                                        mtText("route", "back"),
                                    ),
                                ),
                        ),
                ),
            ),
    )

/** Document with malformed input for diagnostics tests. */
internal fun brokenDocument(): MtDocument =
    MtDocument(
        id = MtId("broken-doc"),
        name = "Broken",
        screens =
            listOf(
                MtScreen(
                    id = MtId("broken"),
                    name = "Broken",
                    route = "broken",
                    root =
                        mtNode(
                            "root",
                            "Column",
                            children =
                                listOf(
                                    mtNode("dup", "Text", mtText("text", "One")),
                                    mtNode("dup", "Text", mtText("text", "Two")),
                                    mtNode("mystery", "Hologram", mtText("text", "Boo")),
                                    mtNode(
                                        "badSlider",
                                        "Slider",
                                        mtNumber("min", 10.0),
                                        mtNumber("max", 1.0),
                                        mtNumber("value", 50.0),
                                    ),
                                    mtNode(
                                        "ghost",
                                        "ComponentInstance",
                                        mtText("component", "MissingCard"),
                                    ),
                                    mtNode(
                                        "remote",
                                        "Image",
                                        mtText("src", "https:" + "/" + "/example.com/hero.png"),
                                    ),
                                    mtNode("oddIcon", "Icon", mtText("icon", "rocketShip")),
                                    mtNode(
                                        "nowhere",
                                        "Button",
                                        mtText("label", "Go"),
                                        mtText("route", "nowhere"),
                                    ),
                                ),
                        ),
                ),
                MtScreen(
                    id = MtId("broken-two"),
                    name = "Broken",
                    route = "broken",
                    root = mtNode("rootTwo", "Text", mtText("text", "Again")),
                ),
            ),
    )

/** Empty document without screens, components or resources. */
internal fun emptyDocument(): MtDocument =
    MtDocument(
        id = MtId("empty-doc"),
        name = "Empty",
    )

/** Single screen document wrapping one node for kind coverage tests. */
internal fun singleNodeDocument(node: MtNode): MtDocument =
    MtDocument(
        id = MtId("single-doc"),
        name = "Single",
        components =
            listOf(
                MtComponent(
                    id = MtId("sample"),
                    name = "SampleCard",
                    params = listOf(MtParam("title", "String", required = true)),
                    root =
                        mtNode(
                            "sampleRoot",
                            "Card",
                            children = listOf(mtNode("sampleTitle", "Text", mtBind("text", "title"))),
                        ),
                ),
            ),
        screens =
            listOf(
                MtScreen(
                    id = MtId("single"),
                    name = "Single",
                    route = "single",
                    root = mtNode("root", "Column", children = listOf(node)),
                ),
            ),
    )
