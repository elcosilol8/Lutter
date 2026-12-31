
package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.androidxml.AndroidXmlBackend
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Node kind coverage tests for the Android backend.
 *
 * Node kind coverage for the Android backend.
 */
class AndroidKindCoverageTest {
    /** Column nodes generate their Android realization. */
    @Test
    fun columnKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("android:orientation=\"vertical\""),
            "Expected marker for Column in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Row nodes generate their Android realization. */
    @Test
    fun rowKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("android:orientation=\"horizontal\""),
            "Expected marker for Row in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Box nodes generate their Android realization. */
    @Test
    fun boxKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("<FrameLayout"),
            "Expected marker for Box in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Text nodes generate their Android realization. */
    @Test
    fun textKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Text", mtText("text", "Hello"), mtNumber("fontSize", 18.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("<TextView"),
            "Expected marker for Text in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Button nodes generate their Android realization. */
    @Test
    fun buttonKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Button", mtText("label", "Go"), mtText("onClick", "onGo")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("MaterialButton"),
            "Expected marker for Button in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Image nodes generate their Android realization. */
    @Test
    fun imageKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Image", mtText("src", "hero_banner"), mtText("contentDescription", "Hero")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("@drawable/hero_banner"),
            "Expected marker for Image in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Icon nodes generate their Android realization. */
    @Test
    fun iconKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Icon", mtText("icon", "home"), mtText("contentDescription", "Home")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("@drawable/ic_home"),
            "Expected marker for Icon in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** TextField nodes generate their Android realization. */
    @Test
    fun textFieldKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "TextField", mtText("label", "Name"), mtBind("value", "state.name")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("TextInputLayout"),
            "Expected marker for TextField in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Switch nodes generate their Android realization. */
    @Test
    fun switchKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Switch", mtText("label", "On"), mtBind("checked", "state.enabledFlag")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("MaterialSwitch"),
            "Expected marker for Switch in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Checkbox nodes generate their Android realization. */
    @Test
    fun checkboxKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Checkbox", mtText("label", "Agree"), mtBool("checked", true)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("MaterialCheckBox"),
            "Expected marker for Checkbox in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Slider nodes generate their Android realization. */
    @Test
    fun sliderKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Slider", mtNumber("value", 3.0), mtNumber("min", 0.0), mtNumber("max", 10.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("com.google.android.material.slider.Slider"),
            "Expected marker for Slider in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Card nodes generate their Android realization. */
    @Test
    fun cardKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("MaterialCardView"),
            "Expected marker for Card in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** List nodes generate their Android realization. */
    @Test
    fun listKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("RecyclerView"),
            "Expected marker for List in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** ListItem nodes generate their Android realization. */
    @Test
    fun listItemKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "ListItem", mtText("headline", "Title"), mtText("supportingText", "Sub")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("android:minHeight=\"56dp\""),
            "Expected marker for ListItem in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** TopBar nodes generate their Android realization. */
    @Test
    fun topBarKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "TopBar", mtText("title", "Home"), mtText("icon", "menu")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("MaterialToolbar"),
            "Expected marker for TopBar in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** BottomBar nodes generate their Android realization. */
    @Test
    fun bottomBarKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("BottomNavigationView"),
            "Expected marker for BottomBar in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Tabs nodes generate their Android realization. */
    @Test
    fun tabsKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("TabLayout"),
            "Expected marker for Tabs in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Chip nodes generate their Android realization. */
    @Test
    fun chipKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Chip", mtText("label", "Filter"), mtBool("checked", true)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("com.google.android.material.chip.Chip"),
            "Expected marker for Chip in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Fab nodes generate their Android realization. */
    @Test
    fun fabKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Fab", mtText("icon", "add"), mtText("onClick", "onAdd")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("FloatingActionButton"),
            "Expected marker for Fab in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Dialog nodes generate their Android realization. */
    @Test
    fun dialogKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("dialog_single_n"),
            "Expected marker for Dialog in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Spacer nodes generate their Android realization. */
    @Test
    fun spacerKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Spacer", mtNumber("height", 24.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("<Space"),
            "Expected marker for Spacer in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Divider nodes generate their Android realization. */
    @Test
    fun dividerKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Divider"),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("<View"),
            "Expected marker for Divider in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Progress nodes generate their Android realization. */
    @Test
    fun progressKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Progress", mtNumber("value", 0.5), mtNumber("min", 0.0), mtNumber("max", 1.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("LinearProgressIndicator"),
            "Expected marker for Progress in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Avatar nodes generate their Android realization. */
    @Test
    fun avatarKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Avatar", mtText("text", "Ada Lovelace"), mtNumber("size", 40.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("AL"),
            "Expected marker for Avatar in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Badge nodes generate their Android realization. */
    @Test
    fun badgeKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Badge", mtNumber("count", 5.0)),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("lutter_badge_background"),
            "Expected marker for Badge in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Scaffold nodes generate their Android realization. */
    @Test
    fun scaffoldKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Scaffold", children = listOf(mtNode("c", "Text", mtText("text", "Body")))),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("CoordinatorLayout"),
            "Expected marker for Scaffold in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Scroll nodes generate their Android realization. */
    @Test
    fun scrollKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "Scroll", children = listOf(mtNode("a", "Text", mtText("text", "A")))),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("NestedScrollView"),
            "Expected marker for Scroll in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Grid nodes generate their Android realization. */
    @Test
    fun gridKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("GridLayoutManager"),
            "Expected marker for Grid in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** ComponentInstance nodes generate their Android realization. */
    @Test
    fun componentInstanceKind() {
        val result =
            AndroidXmlBackend().generate(
                singleNodeDocument(
                    mtNode("n", "ComponentInstance", mtText("component", "SampleCard"), mtText("title", "Hi")),
                ),
            )
        val combined = result.files.joinToString("\n") { it.content }
        assertTrue(
            combined.contains("@layout/component_sample_card"),
            "Expected marker for ComponentInstance in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Conditional nodes generate their Android realization. */
    @Test
    fun conditionalKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("android:visibility=\"gone\""),
            "Expected marker for Conditional in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }

    /** Repeat nodes generate their Android realization. */
    @Test
    fun repeatKind() {
        val result =
            AndroidXmlBackend().generate(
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
            combined.contains("RecyclerView"),
            "Expected marker for Repeat in generated output",
        )
        assertTrue(result.files.isNotEmpty())
        assertTrue(result.diagnostics.none { it.code.endsWith("unknownKind") })
    }
}
