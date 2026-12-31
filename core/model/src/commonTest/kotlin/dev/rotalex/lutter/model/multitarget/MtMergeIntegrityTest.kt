package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtMergeIntegrityTest {
    @Test
    fun cleanMergeCombinesBothSides() {
        val base = MtSamples.hello()
        val ours =
            MtDocumentOps.updateNode(base, MtId("title")) {
                it.withProp("text", MtValue.Text("Ours title"))
            }
        val theirs =
            MtDocumentOps.updateNode(base, MtId("body")) {
                it.withProp("text", MtValue.Text("Theirs body"))
            }
        val result = MtMerger.merge(base, ours, theirs)
        assertTrue(result.clean)
        assertEquals(
            "Ours title",
            MtDocumentOps.findNode(result.document, MtId("title"))!!.textProp("text"),
        )
        assertEquals(
            "Theirs body",
            MtDocumentOps.findNode(result.document, MtId("body"))!!.textProp("text"),
        )
    }

    @Test
    fun conflictingPropIsReported() {
        val base = MtSamples.hello()
        val ours =
            MtDocumentOps.updateNode(base, MtId("title")) {
                it.withProp("text", MtValue.Text("Ours"))
            }
        val theirs =
            MtDocumentOps.updateNode(base, MtId("title")) {
                it.withProp("text", MtValue.Text("Theirs"))
            }
        val result = MtMerger.merge(base, ours, theirs)
        assertFalse(result.clean)
        assertEquals(1, result.conflicts.size)
        assertEquals("prop.text", result.conflicts[0].field)
        assertEquals(
            "Ours",
            MtDocumentOps.findNode(result.document, MtId("title"))!!.textProp("text"),
        )
    }

    @Test
    fun mergeAddedScreenAndToken() {
        val base = MtSamples.hello()
        val ours =
            MtDocumentOps.upsertScreen(
                base,
                MtBuilders.screen("about", "About", "/about", MtBuilders.text("a", "About")),
            )
        val theirs =
            base.copy(
                theme = base.theme.withToken("color.brand", MtValue.Color(0xFF123456L)),
            )
        val result = MtMerger.merge(base, ours, theirs)
        assertTrue(result.clean)
        assertEquals(2, result.document.screens.size)
        assertNotNull(result.document.theme.token("color.brand"))
    }

    @Test
    fun mergeDeletedNode() {
        val base = MtSamples.hello()
        val ours = base
        val theirs = MtDocumentOps.removeNode(base, MtId("body"))
        val result = MtMerger.merge(base, ours, theirs)
        assertNull(MtDocumentOps.findNode(result.document, MtId("body")))
        assertNotNull(MtDocumentOps.findNode(result.document, MtId("title")))
    }

    @Test
    fun integrityRepairFixesDocument() {
        val broken =
            MtDocument(
                id = MtId("doc"),
                name = "Doc",
                schemaVersion = MtSchema.CURRENT_VERSION,
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            MtBuilders.column(
                                "root",
                                children =
                                    listOf(
                                        MtNode(MtId("dup"), "Text", emptyList()),
                                        MtBuilders.text("dup", "Second", fontSize = 500.0),
                                        MtBuilders.text(
                                            "t",
                                            "Hi",
                                            slot = "banana",
                                            extraProps =
                                                listOf(
                                                    MtProp("color", MtValue.TokenRef("color.missing")),
                                                ),
                                        ),
                                    ),
                            ),
                            route = "home",
                        ),
                    ),
                theme = MtTokens.defaultLight(),
            )
        val (repaired, repairs) = MtIntegrity.repair(broken)
        assertTrue(repairs.isNotEmpty())
        assertTrue(MtDocumentOps.duplicateNodeIds(repaired).isEmpty())
        assertEquals("/home", repaired.screens[0].route)
        assertNotNull(repaired.theme.token("color.missing"))
        val second =
            MtTree
                .preorder(repaired.screens[0].root)
                .first { it.textProp("text") == "Second" }
        assertEquals(96.0, second.numberProp("fontSize"))
        assertTrue(MtValidator.validate(repaired).isValid)
    }

    @Test
    fun intactCheck() {
        assertTrue(MtIntegrity.isIntact(MtSamples.login()))
        val broken =
            MtDocumentOps.updateNode(MtSamples.hello(), MtId("title")) {
                it.copy(kind = "Banana")
            }
        assertFalse(MtIntegrity.isIntact(broken))
    }
}
