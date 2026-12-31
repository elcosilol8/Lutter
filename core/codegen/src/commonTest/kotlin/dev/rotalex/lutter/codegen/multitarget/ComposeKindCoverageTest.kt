/**
 * Node kind coverage tests for the Compose backend.
 */
package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.compose.ComposeMpBackend
import kotlin.test.Test
import kotlin.test.assertTrue

/** Node kind coverage for the Compose backend. */
class ComposeKindCoverageTest {
    /** Column nodes generate their Compose realization. */
    @Test
    fun columnKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Column",
                        mtNumber("gap", 8.0),
                        children =
                            listOf(
                                mtNode(
                                    "a",
                                    "Text",
                                    mtText(
                                        "text",
                                        "A",
                                    ),
                                ),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Column("),
            "Expected marker for Column in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Row nodes generate their Compose realization. */
    @Test
    fun rowKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Row",
                        mtNumber("gap", 8.0),
                        children = listOf(mtNode("a", "Text", mtText("text", "A"))),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Row("),
            "Expected marker for Row in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Box nodes generate their Compose realization. */
    @Test
    fun boxKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Box",
                        mtText("alignment", "center"),
                        children =
                            listOf(
                                mtNode(
                                    "a",
                                    "Text",
                                    mtText("text", "A"),
                                ),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Box("),
            "Expected marker for Box in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Text nodes generate their Compose realization. */
    @Test
    fun textKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Text", mtText("text", "Hello"), mtNumber("fontSize", 18.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Text("),
            "Expected marker for Text in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Button nodes generate their Compose realization. */
    @Test
    fun buttonKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Button", mtText("label", "Go"), mtText("onClick", "onGo")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Button("),
            "Expected marker for Button in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Image nodes generate their Compose realization. */
    @Test
    fun imageKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Image", mtText("src", "hero_banner"), mtText("contentDescription", "Hero")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("painterResource"),
            "Expected marker for Image in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Icon nodes generate their Compose realization. */
    @Test
    fun iconKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Icon", mtText("icon", "home"), mtText("contentDescription", "Home")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Icons.Filled.Home"),
            "Expected marker for Icon in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** TextField nodes generate their Compose realization. */
    @Test
    fun textFieldKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "TextField", mtText("label", "Name"), mtBind("value", "state.name")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("OutlinedTextField("),
            "Expected marker for TextField in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Switch nodes generate their Compose realization. */
    @Test
    fun switchKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Switch", mtText("label", "On"), mtBind("checked", "state.enabledFlag")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Switch("),
            "Expected marker for Switch in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Checkbox nodes generate their Compose realization. */
    @Test
    fun checkboxKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Checkbox", mtText("label", "Agree"), mtBool("checked", true)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Checkbox("),
            "Expected marker for Checkbox in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Slider nodes generate their Compose realization. */
    @Test
    fun sliderKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Slider", mtNumber("value", 3.0), mtNumber("min", 0.0), mtNumber("max", 10.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Slider("),
            "Expected marker for Slider in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Card nodes generate their Compose realization. */
    @Test
    fun cardKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Card",
                        mtNumber("padding", 12.0),
                        children =
                            listOf(
                                mtNode(
                                    "a",
                                    "Text",
                                    mtText("text", "A"),
                                ),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("ElevatedCard("),
            "Expected marker for Card in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** List nodes generate their Compose realization. */
    @Test
    fun listKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "List",
                        mtBind("items", "state.tasks"),
                        children =
                            listOf(
                                mtNode(
                                    "i",
                                    "ListItem",
                                    mtBind("headline", "item.title"),
                                ),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("LazyColumn("),
            "Expected marker for List in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** ListItem nodes generate their Compose realization. */
    @Test
    fun listItemKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "ListItem", mtText("headline", "Title"), mtText("supportingText", "Sub")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("ListItem("),
            "Expected marker for ListItem in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** TopBar nodes generate their Compose realization. */
    @Test
    fun topBarKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "TopBar", mtText("title", "Home"), mtText("icon", "menu")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("TopAppBar("),
            "Expected marker for TopBar in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** BottomBar nodes generate their Compose realization. */
    @Test
    fun bottomBarKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "BottomBar",
                        children =
                            listOf(
                                mtNode(
                                    "a",
                                    "Text",
                                    mtText("label", "Home"),
                                    mtText("icon", "home"),
                                ),
                                mtNode(
                                    "b",
                                    "Text",
                                    mtText("label", "Search"),
                                    mtText(
                                        "icon",
                                        "search",
                                    ),
                                ),
                                mtNode("c", "Text", mtText("label", "Profile"), mtText("icon", "person")),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("NavigationBar("),
            "Expected marker for BottomBar in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Tabs nodes generate their Compose realization. */
    @Test
    fun tabsKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Tabs",
                        children =
                            listOf(
                                mtNode("a", "Text", mtText("label", "One")),
                                mtNode(
                                    "b",
                                    "Text",
                                    mtText("label", "Two"),
                                ),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("TabRow("),
            "Expected marker for Tabs in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Chip nodes generate their Compose realization. */
    @Test
    fun chipKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Chip", mtText("label", "Filter"), mtBool("checked", true)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("FilterChip("),
            "Expected marker for Chip in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Fab nodes generate their Compose realization. */
    @Test
    fun fabKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Fab", mtText("icon", "add"), mtText("onClick", "onAdd")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("FloatingActionButton("),
            "Expected marker for Fab in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Dialog nodes generate their Compose realization. */
    @Test
    fun dialogKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Dialog",
                        mtText("title", "Sure"),
                        mtText("text", "Really"),
                        mtBind(
                            "visible",
                            "state.showDialog",
                        ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("AlertDialog("),
            "Expected marker for Dialog in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Spacer nodes generate their Compose realization. */
    @Test
    fun spacerKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Spacer", mtNumber("height", 24.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Spacer("),
            "Expected marker for Spacer in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Divider nodes generate their Compose realization. */
    @Test
    fun dividerKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Divider"),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("HorizontalDivider("),
            "Expected marker for Divider in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Progress nodes generate their Compose realization. */
    @Test
    fun progressKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Progress", mtNumber("value", 0.5), mtNumber("min", 0.0), mtNumber("max", 1.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("LinearProgressIndicator("),
            "Expected marker for Progress in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Avatar nodes generate their Compose realization. */
    @Test
    fun avatarKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Avatar", mtText("text", "Ada Lovelace"), mtNumber("size", 40.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("CircleShape"),
            "Expected marker for Avatar in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Badge nodes generate their Compose realization. */
    @Test
    fun badgeKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Badge", mtNumber("count", 5.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Badge("),
            "Expected marker for Badge in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Scaffold nodes generate their Compose realization. */
    @Test
    fun scaffoldKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Scaffold", children = listOf(mtNode("c", "Text", mtText("text", "Body")))),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("Scaffold("),
            "Expected marker for Scaffold in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Scroll nodes generate their Compose realization. */
    @Test
    fun scrollKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Scroll", children = listOf(mtNode("a", "Text", mtText("text", "A")))),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("verticalScroll"),
            "Expected marker for Scroll in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Grid nodes generate their Compose realization. */
    @Test
    fun gridKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Grid",
                        mtNumber("columns", 3.0),
                        mtBind("items", "state.cells"),
                        children = listOf(mtNode("i", "Text", mtBind("text", "item.title"))),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("LazyVerticalGrid("),
            "Expected marker for Grid in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** ComponentInstance nodes generate their Compose realization. */
    @Test
    fun componentInstanceKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode("n", "ComponentInstance", mtText("component", "SampleCard"), mtText("title", "Hi")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("SampleCard("),
            "Expected marker for ComponentInstance in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Conditional nodes generate their Compose realization. */
    @Test
    fun conditionalKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Conditional",
                        mtBind("condition", "state.showExtra"),
                        children =
                            listOf(
                                mtNode(
                                    "a",
                                    "Text",
                                    mtText("text", "Extra"),
                                ),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("if (state.showExtra)"),
            "Expected marker for Conditional in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Repeat nodes generate their Compose realization. */
    @Test
    fun repeatKind() {
        val result =
            ComposeMpBackend().generate(
                singleNodeDocument(
                    mtNode(
                        "n",
                        "Repeat",
                        mtBind("items", "state.tags"),
                        children =
                            listOf(
                                mtNode(
                                    "i",
                                    "Chip",
                                    mtBind("label", "item.label"),
                                ),
                            ),
                    ),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("for (item in state.tags)"),
            "Expected marker for Repeat in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }
}
