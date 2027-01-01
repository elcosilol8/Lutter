package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtCatalogTest {
    @Test
    fun kindSpecColumn() {
        val spec = MtKindCatalog.spec("Column")
        assertNotNull(spec)
        assertEquals("Column", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecRow() {
        val spec = MtKindCatalog.spec("Row")
        assertNotNull(spec)
        assertEquals("Row", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecBox() {
        val spec = MtKindCatalog.spec("Box")
        assertNotNull(spec)
        assertEquals("Box", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecText() {
        val spec = MtKindCatalog.spec("Text")
        assertNotNull(spec)
        assertEquals("Text", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecButton() {
        val spec = MtKindCatalog.spec("Button")
        assertNotNull(spec)
        assertEquals("Button", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecImage() {
        val spec = MtKindCatalog.spec("Image")
        assertNotNull(spec)
        assertEquals("Image", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecIcon() {
        val spec = MtKindCatalog.spec("Icon")
        assertNotNull(spec)
        assertEquals("Icon", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecTextField() {
        val spec = MtKindCatalog.spec("TextField")
        assertNotNull(spec)
        assertEquals("TextField", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecSwitch() {
        val spec = MtKindCatalog.spec("Switch")
        assertNotNull(spec)
        assertEquals("Switch", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecCheckbox() {
        val spec = MtKindCatalog.spec("Checkbox")
        assertNotNull(spec)
        assertEquals("Checkbox", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecSlider() {
        val spec = MtKindCatalog.spec("Slider")
        assertNotNull(spec)
        assertEquals("Slider", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecCard() {
        val spec = MtKindCatalog.spec("Card")
        assertNotNull(spec)
        assertEquals("Card", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecList() {
        val spec = MtKindCatalog.spec("List")
        assertNotNull(spec)
        assertEquals("List", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecListItem() {
        val spec = MtKindCatalog.spec("ListItem")
        assertNotNull(spec)
        assertEquals("ListItem", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecTopBar() {
        val spec = MtKindCatalog.spec("TopBar")
        assertNotNull(spec)
        assertEquals("TopBar", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecBottomBar() {
        val spec = MtKindCatalog.spec("BottomBar")
        assertNotNull(spec)
        assertEquals("BottomBar", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecTabs() {
        val spec = MtKindCatalog.spec("Tabs")
        assertNotNull(spec)
        assertEquals("Tabs", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecChip() {
        val spec = MtKindCatalog.spec("Chip")
        assertNotNull(spec)
        assertEquals("Chip", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecFab() {
        val spec = MtKindCatalog.spec("Fab")
        assertNotNull(spec)
        assertEquals("Fab", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecDialog() {
        val spec = MtKindCatalog.spec("Dialog")
        assertNotNull(spec)
        assertEquals("Dialog", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecSpacer() {
        val spec = MtKindCatalog.spec("Spacer")
        assertNotNull(spec)
        assertEquals("Spacer", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecDivider() {
        val spec = MtKindCatalog.spec("Divider")
        assertNotNull(spec)
        assertEquals("Divider", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecProgress() {
        val spec = MtKindCatalog.spec("Progress")
        assertNotNull(spec)
        assertEquals("Progress", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecAvatar() {
        val spec = MtKindCatalog.spec("Avatar")
        assertNotNull(spec)
        assertEquals("Avatar", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecBadge() {
        val spec = MtKindCatalog.spec("Badge")
        assertNotNull(spec)
        assertEquals("Badge", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecScaffold() {
        val spec = MtKindCatalog.spec("Scaffold")
        assertNotNull(spec)
        assertEquals("Scaffold", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecScroll() {
        val spec = MtKindCatalog.spec("Scroll")
        assertNotNull(spec)
        assertEquals("Scroll", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecGrid() {
        val spec = MtKindCatalog.spec("Grid")
        assertNotNull(spec)
        assertEquals("Grid", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecComponentInstance() {
        val spec = MtKindCatalog.spec("ComponentInstance")
        assertNotNull(spec)
        assertEquals("ComponentInstance", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecConditional() {
        val spec = MtKindCatalog.spec("Conditional")
        assertNotNull(spec)
        assertEquals("Conditional", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun kindSpecRepeat() {
        val spec = MtKindCatalog.spec("Repeat")
        assertNotNull(spec)
        assertEquals("Repeat", spec.kind)
        assertTrue(spec.description.isNotBlank())
        assertTrue(spec.accessibilityRole.isNotBlank())
        assertEquals(spec.isContainer, spec.maxChildren != 0)
    }

    @Test
    fun catalogGroupings() {
        assertEquals(31, MtKindCatalog.specs.size)
        assertTrue(MtKindCatalog.containers().isNotEmpty())
        assertTrue(MtKindCatalog.leaves().isNotEmpty())
        assertEquals(31, MtKindCatalog.containers().size + MtKindCatalog.leaves().size)
        assertTrue(MtKindCatalog.interactiveKinds().any { it.kind == "Button" })
        assertTrue(MtKindCatalog.slottedKinds().any { it.kind == "Scaffold" })
        assertTrue("topBar" in MtKindCatalog.allSlots())
        assertTrue("text" in MtKindCatalog.allRequiredProps())
        assertTrue(MtKindCatalog.byCategory(MtKindCategory.LAYOUT).any { it.kind == "Column" })
        assertTrue(MtKindCatalog.search("button").any { it.kind == "Button" })
        assertEquals(31, MtKindCatalog.search("").size)
        assertNull(MtKindCatalog.spec("Banana"))
        assertFailsWith<IllegalArgumentException> { MtKindCatalog.requireSpec("Banana") }
    }

    @Test
    fun arityAndSlots() {
        val scroll = MtKindCatalog.requireSpec("Scroll")
        assertTrue(scroll.acceptsChildCount(1))
        assertFalse(scroll.acceptsChildCount(0))
        assertFalse(scroll.acceptsChildCount(2))
        val column = MtKindCatalog.requireSpec("Column")
        assertTrue(column.unboundedChildren)
        assertTrue(column.acceptsChildCount(100))
        val scaffold = MtKindCatalog.requireSpec("Scaffold")
        assertTrue(scaffold.acceptsSlot("content"))
        assertTrue(scaffold.acceptsSlot(null))
        assertFalse(scaffold.acceptsSlot("banana"))
        val text = MtNode(MtId("t"), "Text")
        assertEquals(listOf("text"), MtKindCatalog.requireSpec("Text").missingRequiredProps(text))
    }

    @Test
    fun containmentRules() {
        assertTrue(MtKindCatalog.mayContain("Column", "Text"))
        assertFalse(MtKindCatalog.mayContain("Text", "Text"))
        assertTrue(MtKindCatalog.mayContain("List", "ListItem"))
        assertFalse(MtKindCatalog.mayContain("List", "Button"))
        assertFalse(MtKindCatalog.mayContain("Scaffold", "Dialog"))
        assertEquals("List", MtKindCatalog.suggestedParents("ListItem").first())
    }

    @Test
    fun propCatalogBasics() {
        assertTrue(MtPropCatalog.specs.size >= 40)
        assertNotNull(MtPropCatalog.spec("text"))
        assertNull(MtPropCatalog.spec("bananaProp"))
        assertEquals(MtValue.Number(16.0), MtPropCatalog.defaultOf("fontSize"))
        assertTrue(MtPropCatalog.inheritableProps().any { it.name == "color" })
        assertTrue(MtPropCatalog.enumProps().any { it.name == "alignment" })
        assertTrue(MtPropCatalog.byType("bool").any { it.name == "checked" })
        val relevant = MtPropCatalog.relevantFor("Button").map { it.name }
        assertTrue("label" in relevant)
        assertTrue("padding" in relevant)
    }

    @Test
    fun propAcceptance() {
        val fontSize = MtPropCatalog.spec("fontSize")!!
        assertTrue(fontSize.accepts(MtValue.Number(16.0)))
        assertFalse(fontSize.accepts(MtValue.Number(200.0)))
        assertFalse(fontSize.accepts(MtValue.Text("big")))
        assertTrue(fontSize.accepts(MtValue.TokenRef("font.size.body")))
        assertTrue(fontSize.accepts(MtValue.Binding("settings.fontSize")))
        val alignment = MtPropCatalog.spec("alignment")!!
        assertTrue(alignment.accepts(MtValue.Text("center")))
        assertFalse(alignment.accepts(MtValue.Text("diagonal")))
        val color = MtPropCatalog.spec("color")!!
        assertTrue(color.accepts(MtValue.Color(MtColors.BLACK)))
        assertTrue(color.accepts(MtValue.Text("#FF0000")))
        assertFalse(color.accepts(MtValue.Text("banana")))
        assertEquals(MtValue.Number(96.0), fontSize.clamped(MtValue.Number(500.0)))
        assertTrue(fontSize.expectation().contains("number"))
    }

    @Test
    fun propSuggestions() {
        assertEquals("fontSize", MtPropCatalog.suggest("fontSiz"))
        assertEquals("padding", MtPropCatalog.suggest("paddng"))
        assertNull(MtPropCatalog.suggest("zzzzzzzzzz"))
        assertEquals(0, MtPropCatalog.editDistance("abc", "abc"))
        assertEquals(1, MtPropCatalog.editDistance("abc", "abd"))
        assertEquals(3, MtPropCatalog.editDistance("", "abc"))
    }
}
