package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Coverage for the remaining widget kinds and prop combinations.
 */
class FlutterMoreWidgetsTest {
    private fun screenOf(root: MtNode): String {
        val document =
            FlutterFixtures.document(
                screens = listOf(FlutterFixtures.screen("home", "Home", root, route = "/")),
            )
        return FlutterBackend().generate(document).fileContent("lib/screens/home_screen.dart")
    }

    @Test
    fun boxBecomesStack() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Box",
                    "alignment" to FlutterFixtures.text("center"),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "bg",
                                "Box",
                                "background" to MtValue.Color(0xFFEEEEEE),
                                "width" to FlutterFixtures.number(200.0),
                                "height" to FlutterFixtures.number(120.0),
                            ),
                            FlutterFixtures.node(
                                "label",
                                "Text",
                                "text" to FlutterFixtures.text("Overlay"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("Stack("))
        assertTrue(screen.contains("alignment: Alignment.center"))
        assertTrue(screen.contains("DecoratedBox("))
        assertTrue(screen.contains("color: Color(0xFFEEEEEE)"))
        assertTrue(screen.contains("width: 200.0"))
        assertTrue(screen.contains("height: 120.0"))
    }

    @Test
    fun singleChildBoxWithAlignmentBecomesAlign() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Box",
                    "alignment" to FlutterFixtures.text("bottomRight"),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "label",
                                "Text",
                                "text" to FlutterFixtures.text("Corner"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("Align("))
        assertTrue(screen.contains("alignment: Alignment.bottomRight"))
    }

    @Test
    fun scrollView() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Scroll",
                    "padding" to FlutterFixtures.number(16.0),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "body",
                                "Column",
                                children =
                                    listOf(
                                        FlutterFixtures.node(
                                            "t",
                                            "Text",
                                            "text" to FlutterFixtures.text("Long"),
                                        ),
                                    ),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("SingleChildScrollView("))
        assertTrue(screen.contains("padding: EdgeInsets.all(16.0)"))
    }

    @Test
    fun horizontalScrollAndList() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "List",
                    "scrollDirection" to FlutterFixtures.text("horizontal"),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "a",
                                "Chip",
                                "text" to FlutterFixtures.text("A"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("ListView("))
        assertTrue(screen.contains("scrollDirection: Axis.horizontal"))
    }

    @Test
    fun avatarInitialsAndImage() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Row",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "a",
                                "Avatar",
                                "text" to FlutterFixtures.text("Ada Lovelace"),
                                "size" to FlutterFixtures.number(48.0),
                            ),
                            FlutterFixtures.node(
                                "b",
                                "Avatar",
                                "src" to FlutterFixtures.text("assets/images/me.png"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("CircleAvatar("))
        assertTrue(screen.contains("radius: 24.0"))
        assertTrue(screen.contains("Text('AL')"))
        assertTrue(screen.contains("AssetImage('assets/images/me.png')"))
    }

    @Test
    fun badgeWithChild() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Badge",
                    "count" to FlutterFixtures.number(3.0),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "icon",
                                "Icon",
                                "icon" to FlutterFixtures.text("notifications"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("Badge("))
        assertTrue(screen.contains("label: Text('3')"))
        assertTrue(screen.contains("Icons.notifications"))
    }

    @Test
    fun dividerAndSpacer() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Column",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "d",
                                "Divider",
                                "thickness" to FlutterFixtures.number(2.0),
                                "indent" to FlutterFixtures.number(16.0),
                            ),
                            FlutterFixtures.node("s", "Spacer"),
                            FlutterFixtures.node(
                                "s2",
                                "Spacer",
                                "height" to FlutterFixtures.number(24.0),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("Divider("))
        assertTrue(screen.contains("thickness: 2.0"))
        assertTrue(screen.contains("indent: 16.0"))
        assertTrue(screen.contains("Spacer()"))
        assertTrue(screen.contains("SizedBox(height: 24.0)"))
    }

    @Test
    fun circularProgressIndeterminate() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Progress",
                    "variant" to FlutterFixtures.text("circular"),
                ),
            )
        assertTrue(screen.contains("CircularProgressIndicator("))
        assertFalse(screen.contains("value:"))
    }

    @Test
    fun chipWithDelete() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Chip",
                    "text" to FlutterFixtures.text("Tag"),
                    "onDeleted" to FlutterFixtures.text("removeTag"),
                ),
            )
        assertTrue(screen.contains("InputChip("))
        assertTrue(screen.contains("onDeleted:"))
        assertTrue(screen.contains("appActions.removeTag(context);"))
    }

    @Test
    fun extendedFab() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Scaffold",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "body",
                                "Text",
                                "text" to FlutterFixtures.text("Body"),
                                slot = "body",
                            ),
                            FlutterFixtures.node(
                                "fab",
                                "Fab",
                                "icon" to FlutterFixtures.text("edit"),
                                "label" to FlutterFixtures.text("Compose"),
                                "onClick" to FlutterFixtures.text("navigate:/compose"),
                                slot = "fab",
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("FloatingActionButton.extended("))
        assertTrue(screen.contains("label: Text('Compose')"))
        assertTrue(screen.contains("floatingActionButton:"))
    }

    @Test
    fun scaffoldDrawerAndBottomBarSlots() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Scaffold",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "drawerContent",
                                "Column",
                                slot = "drawer",
                                children =
                                    listOf(
                                        FlutterFixtures.node(
                                            "drawerText",
                                            "Text",
                                            "text" to FlutterFixtures.text("Menu"),
                                        ),
                                    ),
                            ),
                            FlutterFixtures.node(
                                "body",
                                "Text",
                                "text" to FlutterFixtures.text("Body"),
                                slot = "body",
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("drawer: Drawer("))
        assertTrue(screen.contains("body:"))
    }

    @Test
    fun topBarActions() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Scaffold",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "bar",
                                "TopBar",
                                "title" to FlutterFixtures.text("Home"),
                                slot = "topBar",
                                children =
                                    listOf(
                                        FlutterFixtures.node(
                                            "search",
                                            "Icon",
                                            "icon" to FlutterFixtures.text("search"),
                                            "onClick" to FlutterFixtures.text("openSearch"),
                                        ),
                                        FlutterFixtures.node(
                                            "more",
                                            "Icon",
                                            "icon" to FlutterFixtures.text("moreVert"),
                                        ),
                                    ),
                            ),
                            FlutterFixtures.node(
                                "body",
                                "Text",
                                "text" to FlutterFixtures.text("Body"),
                                slot = "body",
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("AppBar("))
        assertTrue(screen.contains("actions:"))
        assertTrue(screen.contains("IconButton("))
        assertTrue(screen.contains("Icons.search"))
        assertTrue(screen.contains("appActions.openSearch(context);"))
    }

    @Test
    fun selectableText() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Text",
                    "text" to FlutterFixtures.text("Copy me"),
                    "selectable" to FlutterFixtures.bool(true),
                ),
            )
        assertTrue(screen.contains("SelectableText('Copy me')"))
    }

    @Test
    fun rowArrangementAndGap() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Row",
                    "arrangement" to FlutterFixtures.text("spaceBetween"),
                    "alignment" to FlutterFixtures.text("start"),
                    "gap" to FlutterFixtures.number(12.0),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "a",
                                "Text",
                                "text" to FlutterFixtures.text("A"),
                            ),
                            FlutterFixtures.node(
                                "b",
                                "Text",
                                "text" to FlutterFixtures.text("B"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("mainAxisAlignment: MainAxisAlignment.spaceBetween"))
        assertTrue(screen.contains("crossAxisAlignment: CrossAxisAlignment.start"))
        assertTrue(screen.contains("SizedBox(width: 12.0)"))
    }

    @Test
    fun flexChildBecomesExpanded() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Row",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "a",
                                "Text",
                                "text" to FlutterFixtures.text("Wide"),
                                "flex" to FlutterFixtures.number(2.0),
                            ),
                            FlutterFixtures.node(
                                "b",
                                "Text",
                                "text" to FlutterFixtures.text("Narrow"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("Expanded("))
        assertTrue(screen.contains("flex: 2"))
    }

    @Test
    fun marginAndPaddingTogether() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Text",
                    "text" to FlutterFixtures.text("Boxed"),
                    "padding" to FlutterFixtures.number(8.0),
                    "margin" to
                        MtValue.ListValue(
                            listOf(MtValue.Number(16.0), MtValue.Number(4.0)),
                        ),
                ),
            )
        assertTrue(screen.contains("EdgeInsets.all(8.0)"))
        assertTrue(
            screen.contains(
                "EdgeInsets.symmetric(horizontal: 16.0, vertical: 4.0)",
            ),
        )
    }

    @Test
    fun keyPropBecomesKeyedSubtree() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Text",
                    "text" to FlutterFixtures.text("Keyed"),
                    "key" to FlutterFixtures.text("my-key"),
                ),
            )
        assertTrue(screen.contains("KeyedSubtree("))
        assertTrue(screen.contains("ValueKey('my-key')"))
    }

    @Test
    fun tapOnNonButtonBecomesGestureDetector() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Card",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "inner",
                                "Text",
                                "text" to FlutterFixtures.text("Tap"),
                                "onClick" to FlutterFixtures.text("openDetail"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("GestureDetector("))
        assertTrue(screen.contains("onTap:"))
    }

    @Test
    fun cardTapBecomesInkWell() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Card",
                    "onClick" to FlutterFixtures.text("openDetail"),
                    "padding" to FlutterFixtures.number(16.0),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "inner",
                                "Text",
                                "text" to FlutterFixtures.text("Card"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("InkWell("))
        assertTrue(screen.contains("appActions.openDetail(context);"))
    }

    @Test
    fun repeatStandaloneWrapsInColumn() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Repeat",
                    "items" to FlutterFixtures.binding("tags"),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "tag",
                                "Text",
                                "text" to FlutterFixtures.binding("item"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("Column("))
        assertTrue(screen.contains("for (final item in state.tags)"))
    }

    @Test
    fun conditionalWithoutElse() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Conditional",
                    "condition" to FlutterFixtures.binding("showIt"),
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "then",
                                "Text",
                                "text" to FlutterFixtures.text("Shown"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("state.showIt"))
        assertTrue(screen.contains("SizedBox.shrink()"))
    }

    @Test
    fun componentWithChildParam() {
        val panel =
            MtComponent(
                id = MtId("panel"),
                name = "Panel",
                params =
                    listOf(
                        MtParam("title", "String", required = true),
                        MtParam("child", "Widget", required = true),
                    ),
                root =
                    FlutterFixtures.node(
                        "col",
                        "Column",
                        children =
                            listOf(
                                FlutterFixtures.node(
                                    "title",
                                    "Text",
                                    "text" to FlutterFixtures.binding("title"),
                                ),
                                FlutterFixtures.node(
                                    "slot",
                                    "ComponentInstance",
                                    "component" to FlutterFixtures.text("Panel"),
                                ),
                            ),
                    ),
            )
        val document =
            FlutterFixtures.document(
                components = listOf(panel),
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "ComponentInstance",
                                "component" to FlutterFixtures.text("Panel"),
                                "title" to FlutterFixtures.text("Section"),
                                children =
                                    listOf(
                                        FlutterFixtures.node(
                                            "inner",
                                            "Text",
                                            "text" to FlutterFixtures.text("Inside"),
                                        ),
                                    ),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("Panel("))
        assertTrue(screen.contains("title: 'Section'"))
        assertTrue(screen.contains("child:"))
        assertTrue(screen.contains("Inside"))
        val component = result.fileContent("lib/widgets/panel.dart")
        assertTrue(component.contains("final Widget child;"))
        assertTrue(component.contains("required this.child"))
    }

    @Test
    fun initialsHelper() {
        val context =
            FlutterEmitContext(
                FlutterFixtures.helloDocument(),
                FlutterOptions(),
                FlutterReport(),
            )
        val emitter =
            FlutterWidgetEmitter(
                FlutterScope(context, emptyList()),
            )
        assertEquals("AL", emitter.initialsOf("Ada Lovelace"))
        assertEquals("A", emitter.initialsOf("Ada"))
        assertEquals("", emitter.initialsOf(""))
    }

    @Test
    fun disabledControls() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Column",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "sw",
                                "Switch",
                                "label" to FlutterFixtures.text("Off"),
                                "checked" to FlutterFixtures.bool(false),
                                "enabled" to FlutterFixtures.bool(false),
                            ),
                            FlutterFixtures.node(
                                "sl",
                                "Slider",
                                "value" to FlutterFixtures.number(0.5),
                                "enabled" to FlutterFixtures.bool(false),
                            ),
                            FlutterFixtures.node(
                                "tf",
                                "TextField",
                                "label" to FlutterFixtures.text("Name"),
                                "enabled" to FlutterFixtures.bool(false),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("onChanged: null"))
        assertTrue(screen.contains("enabled: false"))
    }

    @Test
    fun setAndClearActions() {
        val screen =
            screenOf(
                FlutterFixtures.node(
                    "root",
                    "Column",
                    children =
                        listOf(
                            FlutterFixtures.node(
                                "setBtn",
                                "Button",
                                "text" to FlutterFixtures.text("Reset tab"),
                                "onClick" to FlutterFixtures.text("set:selectedTab=0"),
                            ),
                            FlutterFixtures.node(
                                "clearBtn",
                                "Button",
                                "text" to FlutterFixtures.text("Clear"),
                                "onClick" to FlutterFixtures.text("clear:query"),
                            ),
                        ),
                ),
            )
        assertTrue(screen.contains("context.read<AppState>().setSelectedTab(0);"))
        assertTrue(screen.contains("context.read<AppState>().setQuery('');"))
    }
}
