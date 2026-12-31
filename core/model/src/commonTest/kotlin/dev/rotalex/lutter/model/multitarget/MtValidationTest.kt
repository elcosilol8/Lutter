package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MtValidationTest {
    @Test
    fun samplesValidateWithoutErrors() {
        for ((name, document) in MtSamples.all()) {
            val result = MtValidator.validate(document)
            assertTrue(result.isValid, name + ": " + result.errors.joinToString { it.code + " " + it.message })
        }
    }

    @Test
    fun unknownKindAndMissingProps() {
        val root =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtNode(MtId("x"), "Banana"),
                        MtNode(MtId("t"), "Text"),
                    ),
            )
        val result = MtValidator.validateTree(root)
        assertFalse(result.isValid)
        assertTrue(result.byCode().containsKey("node.unknown-kind"))
        assertTrue(result.byCode().containsKey("node.missing-prop"))
        assertEquals(1, result.forNode(MtId("t")).count { it.code == "node.missing-prop" })
    }

    @Test
    fun duplicateIdsAndProps() {
        val root =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtNode(
                            MtId("dup"),
                            "Text",
                            listOf(
                                MtProp("text", MtValue.Text("a")),
                                MtProp("text", MtValue.Text("b")),
                            ),
                        ),
                        MtBuilders.text("dup", "c"),
                    ),
            )
        val result = MtValidator.validateTree(root)
        assertTrue(result.byCode().containsKey("node.duplicate-id"))
        assertTrue(result.byCode().containsKey("prop.duplicate"))
    }

    @Test
    fun badPropValues() {
        val root =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtBuilders.text("t", "Hi", fontSize = 500.0),
                        MtNode(
                            MtId("b"),
                            "Button",
                            listOf(
                                MtProp("label", MtValue.Number(3.0)),
                                MtProp("alignment", MtValue.Text("diagonal")),
                            ),
                        ),
                    ),
            )
        val result = MtValidator.validateTree(root)
        assertEquals(3, result.byCode()["prop.bad-value"]?.size)
    }

    @Test
    fun childCountAndSlots() {
        val scroll = MtBuilders.scroll("s", children = emptyList())
        val result = MtValidator.validateTree(scroll)
        assertTrue(result.byCode().containsKey("node.child-count"))
        val scaffold =
            MtBuilders.scaffold(
                "sc",
                children = listOf(MtBuilders.text("t", "Hi", slot = "banana")),
            )
        val slotResult = MtValidator.validateTree(scaffold)
        assertTrue(slotResult.byCode().containsKey("node.bad-slot"))
        val leaf =
            MtNode(
                MtId("t"),
                "Text",
                listOf(MtProp("text", MtValue.Text("x"))),
                listOf(MtBuilders.text("c", "child")),
            )
        assertTrue(MtValidator.validateTree(leaf).byCode().containsKey("node.child-count"))
    }

    @Test
    fun rangeAndConditionRules() {
        val root =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtBuilders.slider("s", value = MtValue.Number(50.0), min = 10.0, max = 5.0),
                        MtBuilders.conditional(
                            "c",
                            condition = "a +",
                            children = listOf(MtBuilders.text("t", "x", slot = "then")),
                        ),
                        MtBuilders.repeat(
                            "r",
                            items = "not a path!!",
                            children = listOf(MtBuilders.text("i", "item", slot = "item")),
                        ),
                        MtBuilders.grid("g", columns = 0.0),
                    ),
            )
        val codes = MtValidator.validateTree(root).byCode().keys
        assertTrue("range.inverted" in codes)
        assertTrue("condition.unparseable" in codes)
        assertTrue("repeat.bad-items" in codes)
        assertTrue("grid.bad-columns" in codes)
    }

    @Test
    fun documentShapeRules() {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "",
                schemaVersion = 99,
                screens =
                    listOf(
                        MtScreen(MtId("a"), "A", MtBuilders.text("t1", "x"), route = "home"),
                        MtScreen(MtId("a"), "", MtBuilders.text("t2", "y"), route = "home"),
                    ),
            )
        val codes = MtValidator.validate(document).byCode().keys
        assertTrue("document.blank-name" in codes)
        assertTrue("document.bad-schema" in codes)
        assertTrue("screen.duplicate-id" in codes)
        assertTrue("screen.duplicate-route" in codes)
        assertTrue("screen.blank-name" in codes)
    }

    @Test
    fun referenceRules() {
        val document =
            MtBuilders.document(
                id = "doc",
                name = "Doc",
                screens =
                    listOf(
                        MtBuilders.screen(
                            "home",
                            "Home",
                            "/",
                            MtBuilders.column(
                                "root",
                                children =
                                    listOf(
                                        MtBuilders.instance("i", "Missing"),
                                        MtBuilders.button("b", "Go", onClick = "navigate:/nowhere"),
                                        MtBuilders.text(
                                            "t",
                                            "Hi",
                                            extraProps =
                                                listOf(
                                                    MtProp("color", MtValue.TokenRef("color.nope")),
                                                ),
                                        ),
                                    ),
                            ),
                        ),
                    ),
                theme = MtTokens.defaultLight(),
            )
        val codes = MtValidator.validate(document).byCode().keys
        assertTrue("component.unknown-instance" in codes)
        assertTrue("navigation.unknown-route" in codes)
        assertTrue("theme.unknown-token" in codes)
    }

    @Test
    fun componentArgumentRules() {
        val profile = MtSamples.profile()
        val broken =
            MtDocumentOps.updateNode(profile, MtId("stat-posts")) { node ->
                node.withoutProp("value").withProp("banana", MtValue.Text("x"))
            }
        val codes = MtValidator.validate(broken).byCode().keys
        assertTrue("component.missing-argument" in codes)
        assertTrue("component.unknown-argument" in codes)
    }

    @Test
    fun strictUnknownProps() {
        val root =
            MtBuilders.text(
                "t",
                "Hi",
                extraProps = listOf(MtProp("fontSiz", MtValue.Number(20.0))),
            )
        val relaxed = MtValidator.validateTree(root)
        assertFalse(relaxed.byCode().containsKey("prop.unknown"))
        val strict =
            MtValidator.validateTree(
                root,
                options = MtValidationOptions(strictUnknownProps = true),
            )
        assertTrue(strict.byCode().containsKey("prop.unknown"))
        assertTrue(
            strict
                .byCode()["prop.unknown"]!!
                .first()
                .message
                .contains("fontSize"),
        )
    }

    @Test
    fun summaryAndGrouping() {
        val result = MtValidator.validate(MtSamples.hello())
        assertTrue(result.summary().contains("errors"))
        assertTrue(result.errors.isEmpty())
    }
}
