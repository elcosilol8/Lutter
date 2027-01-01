package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Per-kind validation tests generated from the kind catalog. */
class MtKindRulesTest {
    /** Column with valid shape has no kind errors. */
    @Test
    fun columnValidShape() {
        val root = node("root", "Column", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Column: $found")
        assertFalse("MT1003" in found, "required prop reported for Column: $found")
        assertFalse("MT1004" in found, "leaf children reported for Column: $found")
    }

    /** Empty Column warns MT1007. */
    @Test
    fun columnEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "Column"))))
    }

    /** Row with valid shape has no kind errors. */
    @Test
    fun rowValidShape() {
        val root = node("root", "Row", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Row: $found")
        assertFalse("MT1003" in found, "required prop reported for Row: $found")
        assertFalse("MT1004" in found, "leaf children reported for Row: $found")
    }

    /** Empty Row warns MT1007. */
    @Test
    fun rowEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "Row"))))
    }

    /** Box with valid shape has no kind errors. */
    @Test
    fun boxValidShape() {
        val root = node("root", "Box", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Box: $found")
        assertFalse("MT1003" in found, "required prop reported for Box: $found")
        assertFalse("MT1004" in found, "leaf children reported for Box: $found")
    }

    /** Empty Box warns MT1007. */
    @Test
    fun boxEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "Box"))))
    }

    /** Text with valid shape has no kind errors. */
    @Test
    fun textValidShape() {
        val root = node("root", "Text", "text" to MtValue.Text("Hello"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Text: $found")
        assertFalse("MT1003" in found, "required prop reported for Text: $found")
        assertFalse("MT1004" in found, "leaf children reported for Text: $found")
    }

    /** Text without its required prop reports MT1003. */
    @Test
    fun textMissingRequiredProp() {
        val found = codes(docWith(node("root", "Text")))
        assertTrue("MT1003" in found, "expected MT1003 for Text, got $found")
    }

    /** Text with children reports MT1004. */
    @Test
    fun textRejectsChildren() {
        val root =
            node(
                "root",
                "Text",
                "text" to MtValue.Text("Hello"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Button with valid shape has no kind errors. */
    @Test
    fun buttonValidShape() {
        val root = node("root", "Button", "label" to MtValue.Text("Go"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Button: $found")
        assertFalse("MT1003" in found, "required prop reported for Button: $found")
        assertFalse("MT1004" in found, "leaf children reported for Button: $found")
    }

    /** Button without its required prop reports MT1003. */
    @Test
    fun buttonMissingRequiredProp() {
        val found = codes(docWith(node("root", "Button")))
        assertTrue("MT1003" in found, "expected MT1003 for Button, got $found")
    }

    /** Button with children reports MT1004. */
    @Test
    fun buttonRejectsChildren() {
        val root =
            node(
                "root",
                "Button",
                "label" to MtValue.Text("Go"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Image with valid shape has no kind errors. */
    @Test
    fun imageValidShape() {
        val root = node("root", "Image", "src" to MtValue.Text("a.png"), "contentDescription" to MtValue.Text("A"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Image: $found")
        assertFalse("MT1003" in found, "required prop reported for Image: $found")
        assertFalse("MT1004" in found, "leaf children reported for Image: $found")
    }

    /** Image without its required prop reports MT1003. */
    @Test
    fun imageMissingRequiredProp() {
        val found = codes(docWith(node("root", "Image")))
        assertTrue("MT1003" in found, "expected MT1003 for Image, got $found")
    }

    /** Image with children reports MT1004. */
    @Test
    fun imageRejectsChildren() {
        val root =
            node(
                "root",
                "Image",
                "src" to MtValue.Text("a.png"),
                "contentDescription" to MtValue.Text("A"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Icon with valid shape has no kind errors. */
    @Test
    fun iconValidShape() {
        val root = node("root", "Icon", "icon" to MtValue.Text("star"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Icon: $found")
        assertFalse("MT1003" in found, "required prop reported for Icon: $found")
        assertFalse("MT1004" in found, "leaf children reported for Icon: $found")
    }

    /** Icon without its required prop reports MT1003. */
    @Test
    fun iconMissingRequiredProp() {
        val found = codes(docWith(node("root", "Icon")))
        assertTrue("MT1003" in found, "expected MT1003 for Icon, got $found")
    }

    /** Icon with children reports MT1004. */
    @Test
    fun iconRejectsChildren() {
        val root =
            node(
                "root",
                "Icon",
                "icon" to MtValue.Text("star"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** TextField with valid shape has no kind errors. */
    @Test
    fun textFieldValidShape() {
        val root = node("root", "TextField", "label" to MtValue.Text("Label"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for TextField: $found")
        assertFalse("MT1003" in found, "required prop reported for TextField: $found")
        assertFalse("MT1004" in found, "leaf children reported for TextField: $found")
    }

    /** TextField with children reports MT1004. */
    @Test
    fun textFieldRejectsChildren() {
        val root =
            node(
                "root",
                "TextField",
                "label" to MtValue.Text("Label"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Switch with valid shape has no kind errors. */
    @Test
    fun switchValidShape() {
        val root = node("root", "Switch", "label" to MtValue.Text("Label"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Switch: $found")
        assertFalse("MT1003" in found, "required prop reported for Switch: $found")
        assertFalse("MT1004" in found, "leaf children reported for Switch: $found")
    }

    /** Switch with children reports MT1004. */
    @Test
    fun switchRejectsChildren() {
        val root =
            node(
                "root",
                "Switch",
                "label" to MtValue.Text("Label"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Checkbox with valid shape has no kind errors. */
    @Test
    fun checkboxValidShape() {
        val root = node("root", "Checkbox", "label" to MtValue.Text("Label"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Checkbox: $found")
        assertFalse("MT1003" in found, "required prop reported for Checkbox: $found")
        assertFalse("MT1004" in found, "leaf children reported for Checkbox: $found")
    }

    /** Checkbox with children reports MT1004. */
    @Test
    fun checkboxRejectsChildren() {
        val root =
            node(
                "root",
                "Checkbox",
                "label" to MtValue.Text("Label"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Slider with valid shape has no kind errors. */
    @Test
    fun sliderValidShape() {
        val root = node("root", "Slider", "label" to MtValue.Text("Label"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Slider: $found")
        assertFalse("MT1003" in found, "required prop reported for Slider: $found")
        assertFalse("MT1004" in found, "leaf children reported for Slider: $found")
    }

    /** Slider with children reports MT1004. */
    @Test
    fun sliderRejectsChildren() {
        val root =
            node(
                "root",
                "Slider",
                "label" to MtValue.Text("Label"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Card with valid shape has no kind errors. */
    @Test
    fun cardValidShape() {
        val root = node("root", "Card", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Card: $found")
        assertFalse("MT1003" in found, "required prop reported for Card: $found")
        assertFalse("MT1004" in found, "leaf children reported for Card: $found")
    }

    /** Empty Card warns MT1007. */
    @Test
    fun cardEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "Card"))))
    }

    /** List with valid shape has no kind errors. */
    @Test
    fun listValidShape() {
        val root = node("root", "List", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for List: $found")
        assertFalse("MT1003" in found, "required prop reported for List: $found")
        assertFalse("MT1004" in found, "leaf children reported for List: $found")
    }

    /** Empty List warns MT1007. */
    @Test
    fun listEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "List"))))
    }

    /** ListItem with valid shape has no kind errors. */
    @Test
    fun listItemValidShape() {
        val root =
            node(
                "root",
                "ListItem",
                "label" to MtValue.Text("Label"),
                children =
                    listOf(
                        node(
                            "c0",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                    ),
            )
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for ListItem: $found")
        assertFalse("MT1003" in found, "required prop reported for ListItem: $found")
        assertFalse("MT1004" in found, "leaf children reported for ListItem: $found")
    }

    /** Empty ListItem warns MT1007. */
    @Test
    fun listItemEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "ListItem"))))
    }

    /** TopBar with valid shape has no kind errors. */
    @Test
    fun topBarValidShape() {
        val root =
            node(
                "root",
                "TopBar",
                "label" to MtValue.Text("Label"),
                children =
                    listOf(
                        node(
                            "c0",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                    ),
            )
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for TopBar: $found")
        assertFalse("MT1003" in found, "required prop reported for TopBar: $found")
        assertFalse("MT1004" in found, "leaf children reported for TopBar: $found")
    }

    /** Empty TopBar warns MT1007. */
    @Test
    fun topBarEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "TopBar"))))
    }

    /** TopBar over its child bound reports MT1006. */
    @Test
    fun topBarTooManyChildren() {
        val root =
            node(
                "root",
                "TopBar",
                children =
                    listOf(
                        node("c0", "Text", "text" to MtValue.Text("x")),
                        node("c1", "Text", "text" to MtValue.Text("x")),
                        node("c2", "Text", "text" to MtValue.Text("x")),
                        node("c3", "Text", "text" to MtValue.Text("x")),
                        node("c4", "Text", "text" to MtValue.Text("x")),
                    ),
            )
        assertTrue("MT1006" in codes(docWith(root)))
    }

    /** BottomBar with valid shape has no kind errors. */
    @Test
    fun bottomBarValidShape() {
        val root = node("root", "BottomBar", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for BottomBar: $found")
        assertFalse("MT1003" in found, "required prop reported for BottomBar: $found")
        assertFalse("MT1004" in found, "leaf children reported for BottomBar: $found")
    }

    /** Empty BottomBar warns MT1007. */
    @Test
    fun bottomBarEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "BottomBar"))))
    }

    /** BottomBar over its child bound reports MT1006. */
    @Test
    fun bottomBarTooManyChildren() {
        val root =
            node(
                "root",
                "BottomBar",
                children =
                    listOf(
                        node("c0", "Text", "text" to MtValue.Text("x")),
                        node("c1", "Text", "text" to MtValue.Text("x")),
                        node("c2", "Text", "text" to MtValue.Text("x")),
                        node("c3", "Text", "text" to MtValue.Text("x")),
                        node(
                            "c4",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                        node("c5", "Text", "text" to MtValue.Text("x")),
                        node(
                            "c6",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                    ),
            )
        assertTrue("MT1006" in codes(docWith(root)))
    }

    /** Tabs with valid shape has no kind errors. */
    @Test
    fun tabsValidShape() {
        val root =
            node(
                "root",
                "Tabs",
                "label" to MtValue.Text("Label"),
                children =
                    listOf(
                        node(
                            "c0",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                    ),
            )
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Tabs: $found")
        assertFalse("MT1003" in found, "required prop reported for Tabs: $found")
        assertFalse("MT1004" in found, "leaf children reported for Tabs: $found")
    }

    /** Tabs over its child bound reports MT1006. */
    @Test
    fun tabsTooManyChildren() {
        val root =
            node(
                "root",
                "Tabs",
                children =
                    listOf(
                        node("c0", "Text", "text" to MtValue.Text("x")),
                        node("c1", "Text", "text" to MtValue.Text("x")),
                        node("c2", "Text", "text" to MtValue.Text("x")),
                        node("c3", "Text", "text" to MtValue.Text("x")),
                        node(
                            "c4",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                        node("c5", "Text", "text" to MtValue.Text("x")),
                        node(
                            "c6",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                        node("c7", "Text", "text" to MtValue.Text("x")),
                        node("c8", "Text", "text" to MtValue.Text("x")),
                    ),
            )
        assertTrue("MT1006" in codes(docWith(root)))
    }

    /** Chip with valid shape has no kind errors. */
    @Test
    fun chipValidShape() {
        val root = node("root", "Chip", "label" to MtValue.Text("Tag"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Chip: $found")
        assertFalse("MT1003" in found, "required prop reported for Chip: $found")
        assertFalse("MT1004" in found, "leaf children reported for Chip: $found")
    }

    /** Chip without its required prop reports MT1003. */
    @Test
    fun chipMissingRequiredProp() {
        val found = codes(docWith(node("root", "Chip")))
        assertTrue("MT1003" in found, "expected MT1003 for Chip, got $found")
    }

    /** Chip with children reports MT1004. */
    @Test
    fun chipRejectsChildren() {
        val root =
            node(
                "root",
                "Chip",
                "label" to MtValue.Text("Tag"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Fab with valid shape has no kind errors. */
    @Test
    fun fabValidShape() {
        val root = node("root", "Fab", "label" to MtValue.Text("Label"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Fab: $found")
        assertFalse("MT1003" in found, "required prop reported for Fab: $found")
        assertFalse("MT1004" in found, "leaf children reported for Fab: $found")
    }

    /** Fab with children reports MT1004. */
    @Test
    fun fabRejectsChildren() {
        val root =
            node(
                "root",
                "Fab",
                "label" to MtValue.Text("Label"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Dialog with valid shape has no kind errors. */
    @Test
    fun dialogValidShape() {
        val root =
            node(
                "root",
                "Dialog",
                "label" to MtValue.Text("Label"),
                children =
                    listOf(
                        node(
                            "c0",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                    ),
            )
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Dialog: $found")
        assertFalse("MT1003" in found, "required prop reported for Dialog: $found")
        assertFalse("MT1004" in found, "leaf children reported for Dialog: $found")
    }

    /** Empty Dialog warns MT1007. */
    @Test
    fun dialogEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "Dialog"))))
    }

    /** Spacer with valid shape has no kind errors. */
    @Test
    fun spacerValidShape() {
        val root = node("root", "Spacer")
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Spacer: $found")
        assertFalse("MT1003" in found, "required prop reported for Spacer: $found")
        assertFalse("MT1004" in found, "leaf children reported for Spacer: $found")
    }

    /** Spacer with children reports MT1004. */
    @Test
    fun spacerRejectsChildren() {
        val root =
            node(
                "root",
                "Spacer",
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Divider with valid shape has no kind errors. */
    @Test
    fun dividerValidShape() {
        val root = node("root", "Divider")
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Divider: $found")
        assertFalse("MT1003" in found, "required prop reported for Divider: $found")
        assertFalse("MT1004" in found, "leaf children reported for Divider: $found")
    }

    /** Divider with children reports MT1004. */
    @Test
    fun dividerRejectsChildren() {
        val root =
            node(
                "root",
                "Divider",
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Progress with valid shape has no kind errors. */
    @Test
    fun progressValidShape() {
        val root = node("root", "Progress")
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Progress: $found")
        assertFalse("MT1003" in found, "required prop reported for Progress: $found")
        assertFalse("MT1004" in found, "leaf children reported for Progress: $found")
    }

    /** Progress with children reports MT1004. */
    @Test
    fun progressRejectsChildren() {
        val root =
            node(
                "root",
                "Progress",
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Avatar with valid shape has no kind errors. */
    @Test
    fun avatarValidShape() {
        val root = node("root", "Avatar", "label" to MtValue.Text("Label"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Avatar: $found")
        assertFalse("MT1003" in found, "required prop reported for Avatar: $found")
        assertFalse("MT1004" in found, "leaf children reported for Avatar: $found")
    }

    /** Avatar with children reports MT1004. */
    @Test
    fun avatarRejectsChildren() {
        val root =
            node(
                "root",
                "Avatar",
                "label" to MtValue.Text("Label"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Badge with valid shape has no kind errors. */
    @Test
    fun badgeValidShape() {
        val root = node("root", "Badge", "label" to MtValue.Text("Label"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Badge: $found")
        assertFalse("MT1003" in found, "required prop reported for Badge: $found")
        assertFalse("MT1004" in found, "leaf children reported for Badge: $found")
    }

    /** Badge with children reports MT1004. */
    @Test
    fun badgeRejectsChildren() {
        val root =
            node(
                "root",
                "Badge",
                "label" to MtValue.Text("Label"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Scaffold with valid shape has no kind errors. */
    @Test
    fun scaffoldValidShape() {
        val root = node("root", "Scaffold", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Scaffold: $found")
        assertFalse("MT1003" in found, "required prop reported for Scaffold: $found")
        assertFalse("MT1004" in found, "leaf children reported for Scaffold: $found")
    }

    /** Scroll with valid shape has no kind errors. */
    @Test
    fun scrollValidShape() {
        val root = node("root", "Scroll", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Scroll: $found")
        assertFalse("MT1003" in found, "required prop reported for Scroll: $found")
        assertFalse("MT1004" in found, "leaf children reported for Scroll: $found")
    }

    /** Empty Scroll warns MT1007. */
    @Test
    fun scrollEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "Scroll"))))
    }

    /** Grid with valid shape has no kind errors. */
    @Test
    fun gridValidShape() {
        val root = node("root", "Grid", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Grid: $found")
        assertFalse("MT1003" in found, "required prop reported for Grid: $found")
        assertFalse("MT1004" in found, "leaf children reported for Grid: $found")
    }

    /** Empty Grid warns MT1007. */
    @Test
    fun gridEmptyWarns() {
        assertTrue("MT1007" in codes(docWith(node("root", "Grid"))))
    }

    /** ComponentInstance with valid shape has no kind errors. */
    @Test
    fun componentInstanceValidShape() {
        val root = node("root", "ComponentInstance", "label" to MtValue.Text("Card"))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for ComponentInstance: $found")
        assertFalse("MT1003" in found, "required prop reported for ComponentInstance: $found")
        assertFalse("MT1004" in found, "leaf children reported for ComponentInstance: $found")
    }

    /** ComponentInstance without its required prop reports MT1003. */
    @Test
    fun componentInstanceMissingRequiredProp() {
        val found = codes(docWith(node("root", "ComponentInstance")))
        assertTrue("MT1003" in found, "expected MT1003 for ComponentInstance, got $found")
    }

    /** ComponentInstance with children reports MT1004. */
    @Test
    fun componentInstanceRejectsChildren() {
        val root =
            node(
                "root",
                "ComponentInstance",
                "label" to MtValue.Text("Card"),
                children = listOf(node("kid", "Text", "text" to MtValue.Text("x"))),
            )
        assertTrue("MT1004" in codes(docWith(root)))
    }

    /** Conditional with valid shape has no kind errors. */
    @Test
    fun conditionalValidShape() {
        val root = node("root", "Conditional", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Conditional: $found")
        assertFalse("MT1003" in found, "required prop reported for Conditional: $found")
        assertFalse("MT1004" in found, "leaf children reported for Conditional: $found")
    }

    /** Conditional over its child bound reports MT1006. */
    @Test
    fun conditionalTooManyChildren() {
        val root =
            node(
                "root",
                "Conditional",
                children =
                    listOf(
                        node(
                            "c0",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                        node("c1", "Text", "text" to MtValue.Text("x")),
                        node(
                            "c2",
                            "Text",
                            "text" to MtValue.Text("x"),
                        ),
                    ),
            )
        assertTrue("MT1006" in codes(docWith(root)))
    }

    /** Repeat with valid shape has no kind errors. */
    @Test
    fun repeatValidShape() {
        val root = node("root", "Repeat", children = listOf(node("c0", "Text", "text" to MtValue.Text("x"))))
        val found = codes(docWith(root))
        assertFalse("MT1001" in found, "unknown kind reported for Repeat: $found")
        assertFalse("MT1003" in found, "required prop reported for Repeat: $found")
        assertFalse("MT1004" in found, "leaf children reported for Repeat: $found")
    }

    /** Repeat over its child bound reports MT1006. */
    @Test
    fun repeatTooManyChildren() {
        val root =
            node(
                "root",
                "Repeat",
                children =
                    listOf(
                        node("c0", "Text", "text" to MtValue.Text("x")),
                        node("c1", "Text", "text" to MtValue.Text("x")),
                    ),
            )
        assertTrue("MT1006" in codes(docWith(root)))
    }

    /** Unknown kind reports MT1001. */
    @Test
    fun unknownKind() {
        assertTrue("MT1001" in codes(docWith(node("root", "Banana"))))
    }

    /** Catalog covers every contract kind. */
    @Test
    fun catalogSize() {
        assertEquals(31, MtKindRules.all.size)
        assertEquals(MtKindRules.all.size, MtKindRules.knownKinds().distinct().size)
    }
}
