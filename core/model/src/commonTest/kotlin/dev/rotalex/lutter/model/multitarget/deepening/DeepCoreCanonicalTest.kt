package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.depth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeepCoreCanonicalTest {
    private fun tree(): MtNode =
        DeepFixtures.node(
            "root",
            "Column",
            children =
                listOf(
                    DeepFixtures.node(
                        "a",
                        "Row",
                        children =
                            listOf(
                                DeepFixtures.node("a1", "Text", "text" to DeepFixtures.text("One")),
                                DeepFixtures.node("a2", "Text", "text" to DeepFixtures.text("Two")),
                            ),
                    ),
                    DeepFixtures.node("b", "Button", "label" to DeepFixtures.text("Go")),
                ),
        )

    @Test
    fun contextsCarryPathAndAncestors() {
        val ctx = DeepTree.findContext(tree(), MtId("a2"))!!
        assertEquals("root/a/a2", ctx.path)
        assertEquals("Column/Row/Text", ctx.kindPath)
        assertEquals(2, ctx.depth)
        assertEquals(1, ctx.indexInParent)
        assertTrue(ctx.hasAncestor("Row"))
        assertEquals(listOf("a1"), ctx.siblings().map { it.id.value })
    }

    @Test
    fun traversalsAgreeOnSize() {
        val root = tree()
        assertEquals(5, DeepTree.size(root))
        assertEquals(5, DeepTree.postorder(root).size)
        assertEquals(5, DeepTree.breadthFirst(root).size)
        assertEquals(
            "root",
            DeepTree
                .breadthFirst(root)
                .first()
                .id.value,
        )
        assertEquals(2, DeepTree.height(root))
        assertEquals(3, DeepTree.leaves(root).size)
        assertEquals(2, DeepTree.internalNodes(root).size)
        assertEquals(2, DeepTree.maxWidth(root))
        assertEquals(3, DeepTree.levels(root).size)
    }

    @Test
    fun lowestCommonAncestorAndDistance() {
        val root = tree()
        assertEquals("a", DeepTree.lowestCommonAncestor(root, MtId("a1"), MtId("a2"))!!.id.value)
        assertEquals("root", DeepTree.lowestCommonAncestor(root, MtId("a1"), MtId("b"))!!.id.value)
        assertEquals(2, DeepTree.distance(root, MtId("a1"), MtId("a2")))
        assertEquals(3, DeepTree.distance(root, MtId("a1"), MtId("b")))
        assertNull(DeepTree.distance(root, MtId("a1"), MtId("nope")))
    }

    @Test
    fun immutableEditingOperations() {
        val root = tree()
        val replaced =
            DeepTree.replace(
                root,
                MtId("b"),
                DeepFixtures.node("b", "Chip", "label" to DeepFixtures.text("Go")),
            )
        assertEquals("Chip", DeepTree.find(replaced, MtId("b"))!!.kind)
        assertEquals("Button", DeepTree.find(root, MtId("b"))!!.kind)
        val removed = DeepTree.remove(root, MtId("a"))!!
        assertEquals(2, DeepTree.size(removed))
        assertNull(DeepTree.remove(root, MtId("root")))
        val inserted =
            DeepTree.insertChild(
                root,
                MtId("root"),
                DeepFixtures.node("c", "Divider"),
                1,
            )
        assertEquals(listOf("a", "c", "b"), inserted.children.map { it.id.value })
    }

    @Test
    fun moveRefusesCycles() {
        val root = tree()
        assertNull(DeepTree.move(root, MtId("a"), MtId("a1")))
        val moved = DeepTree.move(root, MtId("b"), MtId("a"))!!
        assertEquals(
            "a",
            DeepTree
                .findContext(moved, MtId("b"))!!
                .parent!!
                .id.value,
        )
        assertNull(DeepTree.move(root, MtId("missing"), MtId("a")))
    }

    @Test
    fun duplicateSubtreeWithSuffix() {
        val clone = DeepTree.duplicate(tree(), MtId("a"), "-copy")!!
        assertEquals("a-copy", clone.id.value)
        assertEquals(listOf("a1-copy", "a2-copy"), clone.children.map { it.id.value })
        assertNull(DeepTree.duplicate(tree(), MtId("nope"), "-x"))
    }

    @Test
    fun duplicateIdDetection() {
        val root =
            DeepFixtures.node(
                "r",
                "Column",
                children =
                    listOf(
                        DeepFixtures.node("x", "Text"),
                        DeepFixtures.node("x", "Text"),
                    ),
            )
        assertTrue(DeepTree.hasDuplicateIds(root))
        assertFalse(DeepTree.hasDuplicateIds(tree()))
        val doc = DeepFixtures.document(root)
        assertEquals(2, DeepTree.duplicateIds(doc)[MtId("x")])
    }

    @Test
    fun mapBottomUpAndTopDown() {
        val renamed =
            DeepTree.mapBottomUp(tree()) {
                if (it.kind == "Text") it.withProp("text", DeepFixtures.text("Changed")) else it
            }
        assertEquals("Changed", DeepTree.find(renamed, MtId("a1"))!!.textProp("text"))
        val depths = mutableListOf<Int>()
        DeepTree.mapTopDown(tree()) { node, ancestors ->
            depths.add(ancestors.size)
            node
        }
        assertEquals(listOf(0, 1, 2, 2, 1), depths)
    }

    @Test
    fun cursorNavigationAndEdit() {
        var cursor = DeepTree.Cursor(tree(), MtId("root"))
        cursor = cursor.down(0).down(1)
        assertEquals("a2", cursor.focus!!.id.value)
        assertEquals(listOf("Column", "Row", "Text"), cursor.breadcrumb())
        cursor = cursor.previousSibling()
        assertEquals("a1", cursor.focus!!.id.value)
        cursor = cursor.nextSibling().up()
        assertEquals("a", cursor.focus!!.id.value)
        val edited = cursor.edit { it.withProp("gap", DeepFixtures.num(8.0)) }
        assertEquals(8.0, edited.focus!!.numberProp("gap"))
    }

    @Test
    fun foldAndCollect() {
        val total = DeepTree.fold(tree(), { 1 }, { _, children -> 1 + children.sum() })
        assertEquals(5, total)
        val texts =
            DeepTree.collect(tree()) { ctx ->
                if (ctx.node.kind == "Text") ctx.node.textProp("text") else null
            }
        assertEquals(listOf("One", "Two"), texts)
    }

    @Test
    fun sha256KnownVectors() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            DeepCanonical.sha256(""),
        )
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            DeepCanonical.sha256("abc"),
        )
        assertEquals(
            "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb762d02d0bf37c9e592",
            DeepCanonical.sha256("The quick brown fox jumps over the lazy dog"),
        )
        assertEquals(
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1",
            DeepCanonical.sha256("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq"),
        )
    }

    @Test
    fun canonicalJsonSortsKeysAndProps() {
        val node =
            DeepFixtures.node(
                "n",
                "Text",
                "z" to DeepFixtures.num(1.0),
                "a" to DeepFixtures.text("x"),
            )
        val json = DeepCanonical.nodeJson(node)
        assertTrue(json.indexOf("\"a\"") < json.indexOf("\"z\""))
        assertEquals("1", DeepCanonical.numberJson(1.0))
        assertEquals("0", DeepCanonical.numberJson(-0.0))
        assertEquals("1.5", DeepCanonical.numberJson(1.5))
        assertEquals("null", DeepCanonical.numberJson(Double.NaN))
    }

    @Test
    fun canonicalQuotingEscapes() {
        assertEquals("\"a\\\"b\"", DeepCanonical.quote("a\"b"))
        assertEquals("\"a\\nb\"", DeepCanonical.quote("a\nb"))
        assertEquals("\"\\\\\"", DeepCanonical.quote("\\"))
    }

    @Test
    fun fingerprintStableAndSensitive() {
        val doc = DeepFixtures.sampleDocument()
        assertEquals(DeepCanonical.fingerprint(doc), DeepCanonical.fingerprint(doc.copy()))
        val changed =
            DeepTree.mapDocument(doc) {
                if (it.id == MtId("title")) it.withProp("text", DeepFixtures.text("Changed")) else it
            }
        assertNotEquals(DeepCanonical.fingerprint(doc), DeepCanonical.fingerprint(changed))
        assertTrue(DeepCanonical.canonicallyEqual(doc, doc.copy()))
        assertFalse(DeepCanonical.canonicallyEqual(doc, changed))
        assertEquals(64, DeepCanonical.contentHash(doc).length)
    }

    @Test
    fun shapeFingerprintIgnoresIds() {
        val a = DeepFixtures.node("one", "Column", children = listOf(DeepFixtures.node("x", "Text")))
        val b = DeepFixtures.node("two", "Column", children = listOf(DeepFixtures.node("y", "Text")))
        assertEquals(DeepCanonical.shapeFingerprint(a), DeepCanonical.shapeFingerprint(b))
        assertNotEquals(DeepCanonical.subtreeFingerprint(a), DeepCanonical.subtreeFingerprint(b))
    }

    @Test
    fun merkleRootAndChangedNodes() {
        val doc = DeepFixtures.sampleDocument()
        assertEquals(64, DeepCanonical.merkleRoot(doc).length)
        val changed =
            DeepTree.mapDocument(doc) {
                if (it.id == MtId("submit")) it.withProp("label", DeepFixtures.text("Send")) else it
            }
        val changedIds = DeepCanonical.changedNodes(doc, changed)
        assertTrue(MtId("submit") in changedIds)
        assertTrue(changedIds.size >= 1)
        assertTrue(DeepCanonical.changedNodes(doc, doc).isEmpty())
    }

    @Test
    fun prettyJsonIndents() {
        val pretty = DeepCanonical.pretty(DeepFixtures.sampleDocument())
        assertTrue(pretty.contains("\n  \"components\""))
        assertTrue(pretty.startsWith("{"))
    }

    @Test
    fun fnvHashStable() {
        assertEquals(DeepCanonical.fnv1a("hello"), DeepCanonical.fnv1a("hello"))
        assertNotEquals(DeepCanonical.fnv1a("hello"), DeepCanonical.fnv1a("hellp"))
        assertEquals(16, DeepCanonical.fnv1a("x").length)
    }
}

class DeepGraphTest {
    private fun dag(): DeepGraph {
        val graph = DeepGraph()
        graph
            .addEdge("a", "b")
            .addEdge("a", "c")
            .addEdge("b", "d")
            .addEdge("c", "d")
        return graph
    }

    @Test
    fun topologicalOrderRespectsEdges() {
        val order = dag().topologicalOrder()!!
        assertTrue(order.indexOf("a") < order.indexOf("b"))
        assertTrue(order.indexOf("b") < order.indexOf("d"))
        assertTrue(order.indexOf("c") < order.indexOf("d"))
        assertEquals(4, order.size)
    }

    @Test
    fun cycleDetection() {
        val graph = dag()
        assertFalse(graph.hasCycle())
        assertNull(graph.findCycle())
        graph.addEdge("d", "a")
        assertTrue(graph.hasCycle())
        assertNull(graph.topologicalOrder())
        val cycle = graph.findCycle()!!
        assertEquals(cycle.first(), cycle.last())
        assertTrue(cycle.size >= 3)
    }

    @Test
    fun stronglyConnectedComponents() {
        val graph = DeepGraph()
        graph
            .addEdge("a", "b")
            .addEdge("b", "a")
            .addEdge("b", "c")
            .addEdge("c", "d")
            .addEdge("d", "c")
        val components = graph.stronglyConnectedComponents()
        assertEquals(2, components.size)
        assertTrue(components.any { it == setOf("a", "b") })
        assertTrue(components.any { it == setOf("c", "d") })
    }

    @Test
    fun reachabilityAndPaths() {
        val graph = dag()
        assertEquals(setOf("a", "b", "c", "d"), graph.reachableFrom("a"))
        assertEquals(setOf("d"), graph.reachableFrom("d"))
        assertEquals(setOf("a", "b", "c", "d"), graph.canReach("d"))
        val path = graph.shortestPath("a", "d")!!
        assertEquals(3, path.size)
        assertNull(graph.shortestPath("d", "a"))
        assertNull(graph.shortestPath("a", "missing"))
    }

    @Test
    fun dijkstraPrefersCheapRoute() {
        val graph = DeepGraph()
        graph.addEdge("a", "b", 10.0).addEdge("a", "c", 1.0).addEdge("c", "b", 1.0)
        val distances = graph.dijkstra("a")
        assertEquals(2.0, distances["b"])
        assertEquals(0.0, distances["a"])
    }

    @Test
    fun degreesSourcesSinks() {
        val graph = dag()
        assertEquals(setOf("a"), graph.sources())
        assertEquals(setOf("d"), graph.sinks())
        assertEquals(2, graph.inDegrees()["d"])
        assertEquals(2, graph.outDegrees()["a"])
        assertEquals(4, graph.vertexCount)
        assertEquals(4, graph.edgeCount)
    }

    @Test
    fun longestAndCriticalPath() {
        val graph = DeepGraph()
        graph.addEdge("a", "b", 2.0).addEdge("b", "c", 3.0).addEdge("a", "c", 1.0)
        assertEquals(2, graph.longestPathLength())
        assertEquals(listOf("a", "b", "c"), graph.criticalPath())
    }

    @Test
    fun pageRankSumsToOne() {
        val ranks = dag().pageRank()
        assertEquals(4, ranks.size)
        assertTrue(kotlin.math.abs(ranks.values.sum() - 1.0) < 0.01)
        assertTrue(ranks.getValue("d") > ranks.getValue("a"))
    }

    @Test
    fun transitiveReductionDropsImpliedEdges() {
        val graph = DeepGraph()
        graph.addEdge("a", "b").addEdge("b", "c").addEdge("a", "c")
        val reduced = graph.transitiveReduction()
        assertEquals(2, reduced.edgeCount)
        assertFalse("c" in reduced.neighbors("a"))
    }

    @Test
    fun weaklyConnectedAndArticulation() {
        val graph = DeepGraph()
        graph.addEdge("a", "b").addEdge("b", "c").addVertex("z")
        assertEquals(2, graph.weaklyConnectedComponents().size)
        assertTrue("b" in graph.articulationPoints())
    }

    @Test
    fun componentDependencies() {
        val doc =
            MtDocument(
                MtId("d"),
                "D",
                1,
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "S",
                            DeepFixtures.node(
                                "r",
                                "Column",
                                children =
                                    listOf(
                                        DeepFixtures.node(
                                            "i",
                                            "ComponentInstance",
                                            "component" to DeepFixtures.text("Card1"),
                                        ),
                                    ),
                            ),
                            "/s",
                        ),
                    ),
                components =
                    listOf(
                        MtComponent(MtId("c1"), "Card1", DeepFixtures.node("cr", "Card")),
                        MtComponent(MtId("c2"), "Unused", DeepFixtures.node("ur", "Card")),
                    ),
            )
        assertEquals(setOf("Unused"), DeepDependencies.unusedComponents(doc))
        assertTrue(DeepDependencies.missingComponents(doc).isEmpty())
        assertTrue(DeepDependencies.componentCycles(doc).isEmpty())
        assertNotNull(DeepDependencies.componentExpansionOrder(doc))
    }

    @Test
    fun tokenDependencies() {
        val doc = DeepFixtures.sampleDocument()
        assertTrue(DeepDependencies.missingTokens(doc).isEmpty())
        assertTrue(DeepDependencies.tokenCycles(doc).isEmpty())
        val cyclic =
            doc.copy(
                theme =
                    MtTheme(
                        "t",
                        mapOf(
                            "a" to MtValue.TokenRef("b"),
                            "b" to MtValue.TokenRef("a"),
                        ),
                    ),
            )
        assertEquals(1, DeepDependencies.tokenCycles(cyclic).size)
    }

    @Test
    fun routeDependencies() {
        val doc = DeepFixtures.sampleDocument()
        assertEquals(setOf("/recover"), DeepDependencies.danglingRoutes(doc))
        assertTrue(DeepDependencies.unreachableScreens(doc).isEmpty())
    }
}
