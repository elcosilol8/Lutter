package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtTreeTest {
    private fun sampleTree(): MtNode =
        MtBuilders.column(
            id = "root",
            children =
                listOf(
                    MtBuilders.text("title", "Title"),
                    MtBuilders.row(
                        id = "row",
                        children =
                            listOf(
                                MtBuilders.button("ok", "OK", onClick = "submit"),
                                MtBuilders.button("cancel", "Cancel", onClick = "back"),
                            ),
                    ),
                    MtBuilders.text("footer", "Footer"),
                ),
        )

    @Test
    fun traversals() {
        val root = sampleTree()
        assertEquals(
            listOf("root", "title", "row", "ok", "cancel", "footer"),
            MtTree.preorder(root).map { it.id.value },
        )
        assertEquals(
            "root",
            MtTree
                .postorder(root)
                .last()
                .id.value,
        )
        assertEquals(
            listOf("root", "title", "row", "footer", "ok", "cancel"),
            MtTree.breadthFirst(root).map { it.id.value },
        )
        val visits = MtTree.visits(root)
        assertEquals(2, visits.first { it.node.id.value == "ok" }.depth)
        assertEquals(MtId("row"), visits.first { it.node.id.value == "ok" }.parentId)
    }

    @Test
    fun countsAndSearch() {
        val root = sampleTree()
        assertEquals(6, MtTree.count(root))
        assertEquals(2, MtTree.maxDepth(root))
        assertEquals(4, MtTree.leafCount(root))
        assertNotNull(MtTree.find(root, MtId("ok")))
        assertNull(MtTree.find(root, MtId("nope")))
        assertTrue(MtTree.contains(root, MtId("footer")))
        assertEquals(2, MtTree.findByKind(root, "Button").size)
        assertEquals(2, MtTree.filter(root) { it.kind == "Text" }.size)
        assertEquals(
            mapOf("Column" to 1, "Text" to 2, "Row" to 1, "Button" to 2),
            MtTree.kindCounts(root),
        )
    }

    @Test
    fun pathsAndRelatives() {
        val root = sampleTree()
        assertEquals(
            listOf("root", "row", "ok"),
            MtTree.pathTo(root, MtId("ok")).map { it.id.value },
        )
        assertTrue(MtTree.pathTo(root, MtId("nope")).isEmpty())
        assertEquals(MtId("row"), MtTree.parentOf(root, MtId("ok"))?.id)
        assertNull(MtTree.parentOf(root, MtId("root")))
        assertEquals(
            listOf("root", "row"),
            MtTree.ancestorsOf(root, MtId("ok")).map { it.id.value },
        )
        assertEquals(
            listOf("cancel"),
            MtTree.siblingsOf(root, MtId("ok")).map { it.id.value },
        )
        assertEquals(2, MtTree.depthOf(root, MtId("ok")))
        assertEquals(-1, MtTree.depthOf(root, MtId("nope")))
        assertEquals(MtId("row"), MtTree.parentMap(root)[MtId("cancel")])
        assertEquals(6, MtTree.indexById(root).size)
    }

    @Test
    fun duplicateDetection() {
        val root =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtBuilders.text("dup", "A"),
                        MtBuilders.text("dup", "B"),
                    ),
            )
        assertEquals(setOf(MtId("dup")), MtTree.duplicateIds(root))
        assertTrue(MtTree.duplicateIds(sampleTree()).isEmpty())
    }

    @Test
    fun immutableEditing() {
        val root = sampleTree()
        val replaced = MtTree.replace(root, MtId("title"), MtBuilders.text("title", "New"))
        assertEquals("New", MtTree.find(replaced, MtId("title"))!!.textProp("text"))
        assertEquals("Title", MtTree.find(root, MtId("title"))!!.textProp("text"))
        val updated = MtTree.setProp(root, MtId("title"), "fontSize", MtValue.Number(30.0))
        assertEquals(30.0, MtTree.find(updated, MtId("title"))!!.numberProp("fontSize"))
        val removed = MtTree.remove(root, MtId("footer"))!!
        assertNull(MtTree.find(removed, MtId("footer")))
        assertNull(MtTree.remove(root, MtId("root")))
        val inserted = MtTree.insert(root, MtId("row"), MtBuilders.chip("chip", "Chip"), 0)
        assertEquals(
            "chip",
            MtTree
                .find(inserted, MtId("row"))!!
                .children[0]
                .id.value,
        )
    }

    @Test
    fun moveAndDuplicate() {
        val root = sampleTree()
        val moved = MtTree.move(root, MtId("footer"), MtId("row"), 0)
        assertEquals(
            "footer",
            MtTree
                .find(moved, MtId("row"))!!
                .children[0]
                .id.value,
        )
        assertEquals(root, MtTree.move(root, MtId("row"), MtId("ok")))
        assertEquals(root, MtTree.move(root, MtId("root"), MtId("row")))
        val duplicated = MtTree.duplicate(root, MtId("row"), "copy")
        assertTrue(MtTree.count(duplicated) > MtTree.count(root))
        assertTrue(MtTree.duplicateIds(duplicated).isEmpty())
    }

    @Test
    fun wrapUnwrapAndPrune() {
        val root = sampleTree()
        val wrapped = MtTree.wrap(root, MtId("title"), "Card", MtId("card"))
        assertEquals(MtId("card"), MtTree.parentOf(wrapped, MtId("title"))?.id)
        val unwrapped = MtTree.unwrap(wrapped, MtId("card"))
        assertEquals(MtId("root"), MtTree.parentOf(unwrapped, MtId("title"))?.id)
        val hidden = MtTree.setProp(root, MtId("footer"), "visible", MtValue.Bool(false))
        val pruned = MtTree.pruneInvisible(hidden)
        assertNull(MtTree.find(pruned, MtId("footer")))
        val sorted = MtTree.sortChildren(root)
        assertEquals("row", sorted.children[0].id.value)
    }

    @Test
    fun mappingAndCloning() {
        val root = sampleTree()
        val upper =
            MtTree.map(root) { node ->
                if (node.kind == "Text") {
                    node.withProp("text", MtValue.Text(node.textProp("text").uppercase()))
                } else {
                    node
                }
            }
        assertEquals("TITLE", MtTree.find(upper, MtId("title"))!!.textProp("text"))
        val cloned = MtTree.cloneWithFreshIds(root, "fresh")
        assertEquals(6, MtTree.count(cloned))
        assertTrue(MtTree.preorder(cloned).all { it.id.value.startsWith("fresh-") })
        val remapped = MtTree.remapIds(root, mapOf(MtId("title") to MtId("heading")))
        assertNotNull(MtTree.find(remapped, MtId("heading")))
        val outline = MtTree.outline(root)
        assertTrue(outline.contains("Column #root"))
        assertTrue(outline.contains("Button #ok"))
    }

    @Test
    fun documentOperations() {
        val document = MtSamples.feed()
        val stats = MtDocumentOps.stats(document)
        assertEquals(1, stats.screenCount)
        assertTrue(stats.totalNodes > 10)
        assertTrue(stats.kindCounts.containsKey("Card"))
        assertTrue(stats.actionCount > 0)
        assertNotNull(MtDocumentOps.findNode(document, MtId("compose")))
        assertEquals(MtId("feed"), MtDocumentOps.screenOfNode(document, MtId("compose"))?.id)
        assertTrue(MtDocumentOps.routes(document).contains("/feed"))
        assertTrue(MtDocumentOps.actions(document).any { it.startsWith("navigate:") })
        val renamed = MtDocumentOps.renameScreen(document, MtId("feed"), "Home feed")
        assertEquals("Home feed", renamed.screens[0].name)
        val removed = MtDocumentOps.removeNode(document, MtId("compose"))
        assertNull(MtDocumentOps.findNode(removed, MtId("compose")))
    }

    @Test
    fun documentCollections() {
        val profile = MtSamples.profile()
        assertEquals(setOf("StatBlock"), MtDocumentOps.instantiatedComponents(profile))
        assertTrue(MtDocumentOps.unusedComponents(profile).isEmpty())
        val checkout = MtSamples.checkout()
        assertTrue(MtDocumentOps.referencedResources(checkout).contains("keyboard.png"))
        assertTrue(MtDocumentOps.unusedResources(checkout).isEmpty())
        assertTrue(MtDocumentOps.bindings(MtSamples.login()).contains("form.email"))
        val moved = MtDocumentOps.moveScreen(MtSamples.login(), MtId("recover"), 0)
        assertEquals("recover", moved.screens[0].id.value)
        val upserted =
            MtDocumentOps.upsertResource(
                checkout,
                MtResource(MtId("r1"), "string", "app_name", "Lutter"),
            )
        assertEquals(3, upserted.resources.size)
        assertEquals(2, MtDocumentOps.removeResource(upserted, MtId("r1")).resources.size)
    }

    @Test
    fun idGenerationAndRepair() {
        val existing = setOf(MtId("text-1"), MtId("text-2"))
        assertEquals("text-3", MtIds.next("text", existing).value)
        assertEquals("button-1", MtIds.forKind("Button", emptySet()).value)
        assertEquals("title-2", MtIds.unique("title", setOf(MtId("title"))).value)
        val broken =
            MtBuilders.column(
                "root",
                children = listOf(MtBuilders.text("dup", "A"), MtBuilders.text("dup", "B")),
            )
        val repaired = MtIds.repairTree(broken)
        assertTrue(MtTree.duplicateIds(repaired).isEmpty())
        assertEquals("HelloWorld", MtIds.pascalCase("hello world"))
        assertEquals("helloWorld", MtIds.camelCase("hello world"))
        assertEquals("hello_world", MtIds.snakeCase("helloWorld"))
        assertEquals("hello-world", MtIds.kebabCase("helloWorld"))
        val generator = MtIdGenerator("node")
        assertEquals("node-1", generator.next().value)
        assertEquals("title", generator.next("Title").value)
        assertEquals("title-2", generator.next("Title").value)
        assertEquals(3, generator.issuedCount())
    }
}
