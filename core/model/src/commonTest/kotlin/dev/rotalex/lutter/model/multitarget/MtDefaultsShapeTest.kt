package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MtDefaultsShapeTest {
    @Test
    fun defaultColumnValidates() {
        val node = MtNodeDefaults.create("Column", "default-column")
        assertEquals("Column", node.kind)
        val spec = MtKindCatalog.requireSpec("Column")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultRowValidates() {
        val node = MtNodeDefaults.create("Row", "default-row")
        assertEquals("Row", node.kind)
        val spec = MtKindCatalog.requireSpec("Row")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultBoxValidates() {
        val node = MtNodeDefaults.create("Box", "default-box")
        assertEquals("Box", node.kind)
        val spec = MtKindCatalog.requireSpec("Box")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultTextValidates() {
        val node = MtNodeDefaults.create("Text", "default-text")
        assertEquals("Text", node.kind)
        val spec = MtKindCatalog.requireSpec("Text")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultButtonValidates() {
        val node = MtNodeDefaults.create("Button", "default-button")
        assertEquals("Button", node.kind)
        val spec = MtKindCatalog.requireSpec("Button")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultImageValidates() {
        val node = MtNodeDefaults.create("Image", "default-image")
        assertEquals("Image", node.kind)
        val spec = MtKindCatalog.requireSpec("Image")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultIconValidates() {
        val node = MtNodeDefaults.create("Icon", "default-icon")
        assertEquals("Icon", node.kind)
        val spec = MtKindCatalog.requireSpec("Icon")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultTextFieldValidates() {
        val node = MtNodeDefaults.create("TextField", "default-textfield")
        assertEquals("TextField", node.kind)
        val spec = MtKindCatalog.requireSpec("TextField")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultSwitchValidates() {
        val node = MtNodeDefaults.create("Switch", "default-switch")
        assertEquals("Switch", node.kind)
        val spec = MtKindCatalog.requireSpec("Switch")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultCheckboxValidates() {
        val node = MtNodeDefaults.create("Checkbox", "default-checkbox")
        assertEquals("Checkbox", node.kind)
        val spec = MtKindCatalog.requireSpec("Checkbox")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultSliderValidates() {
        val node = MtNodeDefaults.create("Slider", "default-slider")
        assertEquals("Slider", node.kind)
        val spec = MtKindCatalog.requireSpec("Slider")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultCardValidates() {
        val node = MtNodeDefaults.create("Card", "default-card")
        assertEquals("Card", node.kind)
        val spec = MtKindCatalog.requireSpec("Card")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultListValidates() {
        val node = MtNodeDefaults.create("List", "default-list")
        assertEquals("List", node.kind)
        val spec = MtKindCatalog.requireSpec("List")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultListItemValidates() {
        val node = MtNodeDefaults.create("ListItem", "default-listitem")
        assertEquals("ListItem", node.kind)
        val spec = MtKindCatalog.requireSpec("ListItem")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultTopBarValidates() {
        val node = MtNodeDefaults.create("TopBar", "default-topbar")
        assertEquals("TopBar", node.kind)
        val spec = MtKindCatalog.requireSpec("TopBar")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultBottomBarValidates() {
        val node = MtNodeDefaults.create("BottomBar", "default-bottombar")
        assertEquals("BottomBar", node.kind)
        val spec = MtKindCatalog.requireSpec("BottomBar")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultTabsValidates() {
        val node = MtNodeDefaults.create("Tabs", "default-tabs")
        assertEquals("Tabs", node.kind)
        val spec = MtKindCatalog.requireSpec("Tabs")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultChipValidates() {
        val node = MtNodeDefaults.create("Chip", "default-chip")
        assertEquals("Chip", node.kind)
        val spec = MtKindCatalog.requireSpec("Chip")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultFabValidates() {
        val node = MtNodeDefaults.create("Fab", "default-fab")
        assertEquals("Fab", node.kind)
        val spec = MtKindCatalog.requireSpec("Fab")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultDialogValidates() {
        val node = MtNodeDefaults.create("Dialog", "default-dialog")
        assertEquals("Dialog", node.kind)
        val spec = MtKindCatalog.requireSpec("Dialog")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultSpacerValidates() {
        val node = MtNodeDefaults.create("Spacer", "default-spacer")
        assertEquals("Spacer", node.kind)
        val spec = MtKindCatalog.requireSpec("Spacer")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultDividerValidates() {
        val node = MtNodeDefaults.create("Divider", "default-divider")
        assertEquals("Divider", node.kind)
        val spec = MtKindCatalog.requireSpec("Divider")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultProgressValidates() {
        val node = MtNodeDefaults.create("Progress", "default-progress")
        assertEquals("Progress", node.kind)
        val spec = MtKindCatalog.requireSpec("Progress")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultAvatarValidates() {
        val node = MtNodeDefaults.create("Avatar", "default-avatar")
        assertEquals("Avatar", node.kind)
        val spec = MtKindCatalog.requireSpec("Avatar")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultBadgeValidates() {
        val node = MtNodeDefaults.create("Badge", "default-badge")
        assertEquals("Badge", node.kind)
        val spec = MtKindCatalog.requireSpec("Badge")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultScaffoldValidates() {
        val node = MtNodeDefaults.create("Scaffold", "default-scaffold")
        assertEquals("Scaffold", node.kind)
        val spec = MtKindCatalog.requireSpec("Scaffold")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultScrollValidates() {
        val node = MtNodeDefaults.create("Scroll", "default-scroll")
        assertEquals("Scroll", node.kind)
        val spec = MtKindCatalog.requireSpec("Scroll")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultGridValidates() {
        val node = MtNodeDefaults.create("Grid", "default-grid")
        assertEquals("Grid", node.kind)
        val spec = MtKindCatalog.requireSpec("Grid")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultComponentInstanceValidates() {
        val node = MtNodeDefaults.create("ComponentInstance", "default-componentinstance")
        assertEquals("ComponentInstance", node.kind)
        val spec = MtKindCatalog.requireSpec("ComponentInstance")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultConditionalValidates() {
        val node = MtNodeDefaults.create("Conditional", "default-conditional")
        assertEquals("Conditional", node.kind)
        val spec = MtKindCatalog.requireSpec("Conditional")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun defaultRepeatValidates() {
        val node = MtNodeDefaults.create("Repeat", "default-repeat")
        assertEquals("Repeat", node.kind)
        val spec = MtKindCatalog.requireSpec("Repeat")
        assertTrue(spec.missingRequiredProps(node).isEmpty())
        assertTrue(spec.acceptsChildCount(node.children.size))
    }

    @Test
    fun paletteGroupsAllKinds() {
        val palette = MtNodeDefaults.palette()
        val total = palette.values.sumOf { it.size }
        assertEquals(31, total)
        assertTrue(palette.containsKey(MtKindCategory.LAYOUT))
        assertTrue(palette.containsKey(MtKindCategory.INPUT))
    }

    @Test
    fun shapeCheckAcceptsSamples() {
        for ((name, document) in MtSamples.all()) {
            val json = MtJsonCodec.encodeDocument(document)
            val problems = MtJsonShape.checkDocument(json)
            assertTrue(problems.isEmpty(), name + ": " + problems.joinToString { it.path + " " + it.message })
            assertTrue(MtJsonShape.isWellShaped(MtJsonCodec.documentToJson(document)))
        }
    }

    @Test
    fun shapeCheckFindsProblems() {
        val json =
            MtJsonParser.parse(
                "{\"id\":\"x\",\"screens\":[{\"id\":\"h\",\"root\":" +
                    "{\"kind\":\"Banana\",\"props\":[{\"name\":\"text\"}],\"children\":{}}}]}",
            )
        val problems = MtJsonShape.checkDocument(json)
        val paths = problems.map { it.path }
        assertTrue(paths.any { it.endsWith(".name") })
        assertTrue(problems.any { it.message.contains("Unknown kind") })
        assertTrue(problems.any { it.message.contains("Prop missing value") })
        assertTrue(problems.any { it.message.contains("Expected array") })
        assertFalse(MtJsonShape.isWellShaped("not json"))
        assertFalse(MtJsonShape.isWellShaped("[]"))
    }

    @Test
    fun shapeCheckBadColorAndValueType() {
        val node =
            MtJsonParser.parse(
                "{\"id\":\"t\",\"kind\":\"Text\",\"props\":[" +
                    "{\"name\":\"color\",\"value\":{\"type\":\"color\",\"value\":\"banana\"}}," +
                    "{\"name\":\"x\",\"value\":{\"type\":\"wat\",\"value\":1}}]," +
                    "\"children\":[]}",
            )
        val problems = MtJsonShape.checkNode(node)
        assertTrue(problems.any { it.message.contains("Malformed color") })
        assertTrue(problems.any { it.message.contains("Unknown value type") })
    }

    @Test
    fun valueSchemaChecks() {
        assertTrue(MtValueSchema.matchesType(MtValue.Text("a"), "text"))
        assertFalse(MtValueSchema.matchesType(MtValue.Number(1.0), "text"))
        assertTrue(MtValueSchema.matchesType(MtValue.TokenRef("c"), "color"))
        assertFalse(MtValueSchema.matchesType(MtValue.Text("a"), "banana"))
        val component = MtSamples.profile().components[0]
        assertTrue(
            MtValueSchema
                .checkArguments(
                    component,
                    mapOf("value" to MtValue.Text("3"), "label" to MtValue.Text("Posts")),
                ).isEmpty(),
        )
        val problems =
            MtValueSchema.checkArguments(
                component,
                mapOf("value" to MtValue.Number(3.0), "extra" to MtValue.Text("x")),
            )
        assertEquals(3, problems.size)
    }

    @Test
    fun defectInjectionRoundTrip() {
        val document = MtSamples.checkout()
        val json = MtJsonCodec.documentToJson(document)
        val corrupted = json.replace("\"kind\": \"Grid\"", "\"kind\": \"Banana\"")
        assertTrue(corrupted != json)
        val decoded = MtJsonCodec.documentFromJson(corrupted)
        val result = MtValidator.validate(decoded)
        assertFalse(result.isValid)
        assertTrue(result.byCode().containsKey("node.unknown-kind"))
        val repaired = MtIntegrity.repair(decoded).first
        assertNotNull(repaired)
    }

    @Test
    fun defectInjectionDuplicateIds() {
        val document = MtSamples.hello()
        val broken =
            MtDocumentOps.updateNode(document, MtId("body")) {
                it.copy(id = MtId("title"))
            }
        assertFalse(MtValidator.validate(broken).isValid)
        val repaired = MtIntegrity.repair(broken).first
        assertTrue(MtValidator.validate(repaired).isValid)
    }
}
