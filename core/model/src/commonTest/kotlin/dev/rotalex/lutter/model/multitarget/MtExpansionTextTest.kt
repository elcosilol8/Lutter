package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtExpansionTextTest {
    @Test
    fun expandProfileInstances() {
        val document = MtSamples.profile()
        val expanded = MtExpansion.expandDocument(document)
        assertTrue(expanded.components.isEmpty())
        val nodes = MtDocumentOps.allNodes(expanded)
        assertTrue(nodes.none { it.kind == "ComponentInstance" })
        val texts = nodes.filter { it.kind == "Text" }.map { it.textProp("text") }
        assertTrue("128" in texts)
        assertTrue("Posts" in texts)
        assertTrue("Followers" in texts)
        assertTrue(MtDocumentOps.duplicateNodeIds(expanded).isEmpty())
    }

    @Test
    fun expandUnknownAndRecursive() {
        val unknown =
            MtBuilders.document(
                "d",
                "D",
                screens =
                    listOf(
                        MtBuilders.screen("h", "H", "/", MtBuilders.instance("i", "Nope")),
                    ),
            )
        assertFailsWith<MtExpansionException> { MtExpansion.expandDocument(unknown) }
        val recursive =
            MtBuilders.document(
                "d",
                "D",
                screens =
                    listOf(
                        MtBuilders.screen("h", "H", "/", MtBuilders.instance("i", "Loop")),
                    ),
                components =
                    listOf(
                        MtBuilders.component(
                            "loop",
                            "Loop",
                            MtBuilders.instance("inner", "Loop"),
                        ),
                    ),
            )
        assertFailsWith<MtExpansionException> { MtExpansion.expandDocument(recursive) }
        assertEquals(setOf("Loop"), MtExpansion.cyclicComponents(recursive))
    }

    @Test
    fun dependencyGraphAndOrder() {
        val document = MtSamples.profile()
        val graph = MtExpansion.dependencyGraph(document)
        assertEquals(emptySet(), graph["StatBlock"])
        assertEquals(listOf("StatBlock"), MtExpansion.topologicalOrder(document))
        assertTrue(MtExpansion.cyclicComponents(document).isEmpty())
    }

    @Test
    fun missingRequiredArgumentFails() {
        val document = MtSamples.profile()
        val broken =
            MtDocumentOps.updateNode(document, MtId("stat-posts")) {
                it.withoutProp("value")
            }
        assertFailsWith<MtExpansionException> { MtExpansion.expandDocument(broken) }
    }

    @Test
    fun inheritanceResolution() {
        val root =
            MtBuilders.column(
                "root",
                extraProps = listOf(MtProp("color", MtValue.Color(0xFF111111L))),
                children =
                    listOf(
                        MtBuilders.text("a", "A"),
                        MtBuilders.text(
                            "b",
                            "B",
                            extraProps = listOf(MtProp("color", MtValue.Color(0xFF222222L))),
                        ),
                    ),
            )
        assertEquals(
            MtValue.Color(0xFF111111L),
            MtInheritance.effectiveProp(root, MtId("a"), "color"),
        )
        assertEquals(
            MtValue.Color(0xFF222222L),
            MtInheritance.effectiveProp(root, MtId("b"), "color"),
        )
        val materialized = MtInheritance.materialize(root)
        assertNotNull(MtTree.find(materialized, MtId("a"))!!.prop("color"))
        val stripped = MtInheritance.stripRedundant(materialized)
        assertNull(MtTree.find(stripped, MtId("a"))!!.prop("color"))
        assertNotNull(MtTree.find(stripped, MtId("b"))!!.prop("color"))
        assertTrue(MtInheritance.effectiveProps(root, MtId("a")).isNotEmpty())
    }

    @Test
    fun textExtractionAndTranslation() {
        val document = MtSamples.login()
        val entries = MtTextCatalog.extract(document)
        assertTrue(entries.any { it.value == "Sign in" })
        assertTrue(MtTextCatalog.frequencies(document).isNotEmpty())
        val translations = entries.associate { it.key to ("[" + it.value + "]") }
        assertEquals(1.0, MtTextCatalog.coverage(document, translations), 0.001)
        assertTrue(MtTextCatalog.missingKeys(document, translations).isEmpty())
        val translated = MtTextCatalog.applyTranslations(document, translations)
        val texts = MtTextCatalog.extract(translated).map { it.value }
        assertTrue(texts.all { it.startsWith("[") })
        val bySource =
            MtTextCatalog.applyBySourceText(
                document,
                mapOf("Sign in" to "Iniciar sesión"),
            )
        assertTrue(
            MtTextCatalog.extract(bySource).any { it.value == "Iniciar sesión" },
        )
        assertTrue(MtTextCatalog.longest(document, 3).size == 3)
    }

    @Test
    fun pseudoLocalization() {
        val pseudo = MtTextCatalog.pseudoLocalizeText("Hello")
        assertTrue(pseudo.startsWith("["))
        assertTrue(pseudo.endsWith("]"))
        assertTrue(pseudo.length > "Hello".length)
        val document = MtTextCatalog.pseudoLocalize(MtSamples.hello())
        assertTrue(
            MtTextCatalog.extract(document).all { it.value.startsWith("[") },
        )
    }

    @Test
    fun searchAndReplace() {
        val document = MtSamples.login()
        val matches = MtSearchReplace.find(document, "sign in")
        assertTrue(matches.isNotEmpty())
        val (replaced, count) =
            MtSearchReplace.replace(
                document,
                "Sign in",
                "Log in",
            )
        assertTrue(count > 0)
        assertTrue(MtSearchReplace.find(replaced, "Log in").isNotEmpty())
        val renamed = MtSearchReplace.renameProp(document, "placeholder", "hint")
        assertTrue(
            MtDocumentOps.allNodes(renamed).any { it.hasProp("hint") },
        )
        val kindChanged = MtSearchReplace.changeKind(document, "Button", "Chip")
        assertTrue(
            MtDocumentOps.allNodes(kindChanged).none { it.kind == "Button" },
        )
    }

    @Test
    fun reportAndClipboard() {
        val document = MtSamples.feed()
        val report = MtReport.markdown(document)
        assertTrue(report.contains("# Feed"))
        assertTrue(report.contains("## Validation"))
        assertTrue(report.contains("## Target losses"))
        assertTrue(report.contains("Flutter"))
        assertTrue(MtReport.summaryLine(document).contains("screens"))
        assertTrue(MtReport.outlines(document).contains("Scaffold"))
        val node = MtSamples.hello().screens[0].root
        val payload = MtClipboard.copy(node)
        assertTrue(MtClipboard.isPayload(payload))
        assertEquals(node, MtClipboard.paste(payload))
        assertFalse(MtClipboard.isPayload("plain text"))
        assertNull(MtClipboard.paste("plain text"))
        val fresh = MtClipboard.pasteWithFreshIds(payload, "paste")
        assertNotNull(fresh)
        assertTrue(fresh.id.value.startsWith("paste-"))
    }
}
