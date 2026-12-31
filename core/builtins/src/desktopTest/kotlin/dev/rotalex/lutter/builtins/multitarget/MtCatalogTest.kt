package dev.rotalex.lutter.builtins.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtCatalogTest {
    private val contractKinds =
        listOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Fab",
            "Dialog",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Scaffold",
            "Scroll",
            "Grid",
            "ComponentInstance",
            "Conditional",
            "Repeat",
        )

    private fun document(): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Sample",
            screens =
                listOf(
                    MtScreen(
                        MtId("s1"),
                        "Home",
                        MtNode(
                            MtId("root"),
                            "Scaffold",
                            children =
                                listOf(
                                    MtNode(
                                        MtId("col"),
                                        "Column",
                                        children =
                                            listOf(
                                                MtNode(
                                                    MtId("title"),
                                                    "Text",
                                                    props = listOf(MtProp("text", MtValue.Text("Hello"))),
                                                ),
                                                MtNode(
                                                    MtId("fab"),
                                                    "Fab",
                                                    props = listOf(MtProp("icon", MtValue.Text("add"))),
                                                ),
                                                MtNode(
                                                    MtId("cond"),
                                                    "Conditional",
                                                    props = listOf(MtProp("value", MtValue.Text("showBanner"))),
                                                    children =
                                                        listOf(
                                                            MtNode(
                                                                MtId("banner"),
                                                                "Text",
                                                                props =
                                                                    listOf(
                                                                        MtProp("text", MtValue.Text("Banner")),
                                                                    ),
                                                            ),
                                                        ),
                                                ),
                                            ),
                                    ),
                                ),
                        ),
                    ),
                ),
            components =
                listOf(
                    MtComponent(MtId("c1"), "Header", MtNode(MtId("h"), "Row")),
                ),
        )

    @Test
    fun catalogCoversEveryContractKind() {
        for (kind in contractKinds) {
            assertNotNull(MtCatalog.byKind(kind), kind)
        }
        assertEquals(contractKinds.size, MtCatalog.entries.size)
        assertEquals(contractKinds.sorted(), MtCatalog.kinds())
    }

    @Test
    fun catalogAuditIsClean() {
        val issues = MtCatalog.audit()
        assertTrue(issues.isEmpty(), issues.joinToString("\n"))
    }

    @Test
    fun everyEntryHasAllTargetRows() {
        for (entry in MtCatalog.entries) {
            assertEquals(MtTarget.values().size, entry.supports.size, entry.kind)
            for (target in MtTarget.values()) {
                assertNotNull(entry.support(target), entry.kind + " " + target)
                assertTrue(entry.support(target)!!.nativeName.isNotBlank())
            }
        }
    }

    @Test
    fun categoriesPartitionCatalog() {
        val counts = MtCatalog.categoryCounts()
        assertEquals(MtCatalog.entries.size, counts.values.sum())
        assertTrue(counts.getValue(CatalogCategory.LAYOUT) >= 5)
        assertTrue(counts.getValue(CatalogCategory.LOGIC) == 2)
        for (category in CatalogCategory.values()) {
            assertEquals(counts.getValue(category), MtCatalog.byCategory(category).size)
        }
    }

    @Test
    fun knownSupportLevels() {
        assertEquals(
            SupportLevel.FULL,
            MtCatalog.byKind("Column")!!.level(MtTarget.COMPOSE_MP),
        )
        assertEquals(
            SupportLevel.UNSUPPORTED,
            MtCatalog.byKind("Conditional")!!.level(MtTarget.HTML_CSS),
        )
        assertEquals(
            SupportLevel.EMULATED,
            MtCatalog.byKind("Fab")!!.level(MtTarget.HTML_CSS),
        )
        assertEquals(
            SupportLevel.PARTIAL,
            MtCatalog.byKind("Tabs")!!.level(MtTarget.SWIFTUI),
        )
    }

    @Test
    fun lossesDeclaredForNonFullSupport() {
        assertTrue(MtCatalog.lossFor("Fab", MtTarget.HTML_CSS).isNotBlank())
        assertEquals("", MtCatalog.lossFor("Fab", MtTarget.COMPOSE_MP))
        assertEquals("FloatingActionButton", MtCatalog.nativeName("Fab", MtTarget.FLUTTER))
    }

    @Test
    fun fallbackForUnsupported() {
        assertEquals("Box", MtCatalog.fallbackFor("Conditional", MtTarget.HTML_CSS))
        assertNull(MtCatalog.fallbackFor("Conditional", MtTarget.COMPOSE_MP))
        assertNull(MtCatalog.fallbackFor("NoSuchKind", MtTarget.HTML_CSS))
    }

    @Test
    fun coverageReports() {
        val compose = MtCatalog.coverage(MtTarget.COMPOSE_MP)
        assertEquals(MtCatalog.entries.size, compose.total)
        assertEquals(0, compose.unsupported)
        val html = MtCatalog.coverage(MtTarget.HTML_CSS)
        assertTrue(html.unsupported >= 2)
        assertTrue(html.generatablePercent() < 100)
        assertTrue(compose.weightedScore() > html.weightedScore())
        val ranking = MtCatalog.coverageRanking()
        assertEquals(MtTarget.values().size, ranking.size)
        assertTrue(ranking.first().weightedScore() >= ranking.last().weightedScore())
    }

    @Test
    fun supportMatrixShape() {
        val matrix = MtCatalog.supportMatrix()
        assertEquals(MtCatalog.entries.size, matrix.size)
        assertEquals(
            SupportLevel.FULL,
            matrix.getValue("Text").getValue(MtTarget.FLUTTER),
        )
    }

    @Test
    fun forTargetFiltersUnsupported() {
        val htmlKinds = MtCatalog.forTarget(MtTarget.HTML_CSS).map { it.kind }
        assertFalse("Conditional" in htmlKinds)
        assertFalse("Repeat" in htmlKinds)
        assertTrue("Column" in htmlKinds)
        val lossless = MtCatalog.forTarget(MtTarget.HTML_CSS, SupportLevel.FULL)
        assertTrue(lossless.all { it.level(MtTarget.HTML_CSS) == SupportLevel.FULL })
    }

    @Test
    fun losslessOnAllTargets() {
        val entries = MtCatalog.losslessOnAll(MtTarget.values().toList())
        assertTrue(entries.any { it.kind == "Column" })
        assertFalse(entries.any { it.kind == "Fab" })
        for (entry in entries) {
            assertEquals(MtTarget.values().size, entry.losslessTargets().size)
            assertTrue(entry.blockedTargets().isEmpty())
        }
    }

    @Test
    fun portabilityRanking() {
        val most = MtCatalog.mostPortable(3)
        assertEquals(3, most.size)
        assertTrue(most.first().portabilityScore() >= most.last().portabilityScore())
        val least = MtCatalog.leastPortable(3)
        assertTrue(least.first().portabilityScore() <= least.last().portabilityScore())
        assertEquals(100, MtCatalog.byKind("Column")!!.portabilityScore())
    }

    @Test
    fun searchExactKindFirst() {
        val results = MtCatalog.search("button")
        assertTrue(results.isNotEmpty())
        assertEquals("Button", results.first().entry.kind)
        assertTrue(results.first().reasons.contains("exact kind"))
    }

    @Test
    fun searchByKeywordAndCategory() {
        val toggle = MtCatalog.search("toggle")
        assertTrue(toggle.any { it.entry.kind == "Switch" })
        val inputs = MtCatalog.search("input")
        assertTrue(inputs.any { it.entry.category == CatalogCategory.INPUT })
        val multi = MtCatalog.search("floating action")
        assertEquals("Fab", multi.first().entry.kind)
    }

    @Test
    fun searchRespectsTarget() {
        val html = MtCatalog.search("conditional", target = MtTarget.HTML_CSS)
        assertTrue(html.none { it.entry.kind == "Conditional" })
        val compose = MtCatalog.search("conditional", target = MtTarget.COMPOSE_MP)
        assertTrue(compose.any { it.entry.kind == "Conditional" })
    }

    @Test
    fun searchEmptyReturnsCatalog() {
        val results = MtCatalog.search("", limit = 5)
        assertEquals(5, results.size)
        assertTrue(MtCatalog.search("zzzznope").isEmpty())
    }

    @Test
    fun createNodeAppliesDefaultsAndOverrides() {
        val node =
            MtCatalog.createNode(
                "Button",
                MtId("b1"),
                overrides = listOf(MtProp("label", MtValue.Text("Save"))),
            )
        assertEquals("Button", node.kind)
        assertEquals("Save", node.textProp("label"))
        assertEquals(MtValue.Bool(true), node.prop("enabled"))
        assertNotNull(node.prop("cornerRadius"))
    }

    @Test
    fun createContainerWrapsChildren() {
        val child = MtCatalog.createNode("Text", MtId("t1"))
        val column = MtCatalog.createContainer("Column", MtId("col"), listOf(child))
        assertEquals(1, column.children.size)
        assertEquals("Text", column.children.first().kind)
    }

    @Test
    fun defaultPropsMatchDefinitions() {
        for (entry in MtCatalog.entries) {
            val defaults = MtCatalog.defaultProps(entry.kind)
            for (prop in defaults) {
                val def = entry.prop(prop.name)
                assertNotNull(def, entry.kind + "." + prop.name)
                assertTrue(def.accepts(prop.value), entry.kind + "." + prop.name)
            }
        }
        assertTrue(MtCatalog.defaultProps("NoSuchKind").isEmpty())
    }

    @Test
    fun validateCleanNode() {
        val node =
            MtCatalog.createContainer(
                "Column",
                MtId("col"),
                listOf(MtCatalog.createNode("Text", MtId("t1"))),
            )
        val diagnostics = MtCatalog.validateNode(node, MtTarget.COMPOSE_MP)
        assertTrue(diagnostics.isEmpty(), diagnostics.toString())
    }

    @Test
    fun validateUnknownKindAndProp() {
        val unknown = MtNode(MtId("x"), "Banana")
        val diagnostics = MtCatalog.validateNode(unknown)
        assertEquals("catalog.unknownKind", diagnostics.first().code)
        val badProp =
            MtNode(
                MtId("t"),
                "Text",
                props =
                    listOf(
                        MtProp("text", MtValue.Text("hi")),
                        MtProp("sparkle", MtValue.Bool(true)),
                    ),
            )
        assertTrue(
            MtCatalog.validateNode(badProp).any { it.code == "catalog.unknownProp" },
        )
    }

    @Test
    fun validatePropTypeMismatch() {
        val node =
            MtNode(
                MtId("t"),
                "Text",
                props =
                    listOf(
                        MtProp("text", MtValue.Text("hi")),
                        MtProp("fontSize", MtValue.Text("big")),
                    ),
            )
        val diagnostics = MtCatalog.validateNode(node)
        assertTrue(diagnostics.any { it.code == "catalog.propType" })
    }

    @Test
    fun validateMissingRequiredProp() {
        val node = MtNode(MtId("img"), "Image")
        val diagnostics = MtCatalog.validateNode(node)
        assertTrue(diagnostics.any { it.code == "catalog.missingProp" })
    }

    @Test
    fun validateChildrenPolicy() {
        val leafWithChildren =
            MtNode(
                MtId("t"),
                "Text",
                props = listOf(MtProp("text", MtValue.Text("hi"))),
                children = listOf(MtNode(MtId("c"), "Text")),
            )
        assertTrue(
            MtCatalog
                .validateNode(leafWithChildren)
                .any { it.code == "catalog.unexpectedChildren" },
        )
        val scrollWithTwo =
            MtNode(
                MtId("s"),
                "Scroll",
                children = listOf(MtNode(MtId("a"), "Column"), MtNode(MtId("b"), "Column")),
            )
        assertTrue(
            MtCatalog
                .validateNode(scrollWithTwo)
                .any { it.code == "catalog.tooManyChildren" },
        )
    }

    @Test
    fun validateDuplicateProp() {
        val node =
            MtNode(
                MtId("t"),
                "Text",
                props =
                    listOf(
                        MtProp("text", MtValue.Text("a")),
                        MtProp("text", MtValue.Text("b")),
                    ),
            )
        assertTrue(
            MtCatalog.validateNode(node).any { it.code == "catalog.duplicateProp" },
        )
    }

    @Test
    fun validateTargetLossAndUnsupported() {
        val fab = MtCatalog.createNode("Fab", MtId("fab"))
        val htmlDiagnostics = MtCatalog.validateNode(fab, MtTarget.HTML_CSS)
        assertTrue(htmlDiagnostics.any { it.code == "catalog.loss" })
        val conditional = MtCatalog.createNode("Conditional", MtId("cond"))
        val blocked = MtCatalog.validateNode(conditional, MtTarget.HTML_CSS)
        assertTrue(blocked.any { it.code == "catalog.unsupported" })
        assertTrue(
            MtCatalog
                .validateNode(fab, MtTarget.COMPOSE_MP)
                .none { it.code == "catalog.loss" },
        )
    }

    @Test
    fun validateDocumentAggregates() {
        val diagnostics = MtCatalog.validateDocument(document(), MtTarget.HTML_CSS)
        assertTrue(diagnostics.any { it.code == "catalog.unsupported" })
        val composeDiagnostics = MtCatalog.validateDocument(document(), MtTarget.COMPOSE_MP)
        assertTrue(
            composeDiagnostics.none { it.severity == "error" },
            composeDiagnostics.toString(),
        )
    }

    @Test
    fun kindHistogramAndFlatten() {
        val doc = document()
        val histogram = MtCatalog.kindHistogram(doc)
        assertEquals(2, histogram["Text"])
        assertEquals(1, histogram["Scaffold"])
        assertEquals(1, histogram["Row"])
        val flat = MtCatalog.flatten(doc.screens.first().root)
        assertEquals("Scaffold", flat.first().kind)
        assertEquals(6, flat.size)
    }

    @Test
    fun documentScoreAndBestTarget() {
        val doc = document()
        val composeScore = MtCatalog.documentScore(doc, MtTarget.COMPOSE_MP)
        val htmlScore = MtCatalog.documentScore(doc, MtTarget.HTML_CSS)
        assertEquals(100, composeScore)
        assertTrue(htmlScore < composeScore)
        assertEquals(MtTarget.COMPOSE_MP, MtCatalog.bestTargetFor(doc))
        val ranking = MtCatalog.rankTargetsFor(doc)
        assertEquals(MtTarget.values().size, ranking.size)
        assertTrue(ranking.first().second >= ranking.last().second)
    }

    @Test
    fun documentLossesListKinds() {
        val losses = MtCatalog.documentLosses(document(), MtTarget.HTML_CSS)
        assertTrue(losses.any { it.startsWith("Conditional") })
        assertTrue(losses.any { it.startsWith("Fab") })
        assertTrue(MtCatalog.documentLosses(document(), MtTarget.COMPOSE_MP).isEmpty())
    }

    @Test
    fun compareTargetsWinner() {
        val comparison =
            MtCatalog.compareTargets(
                document(),
                MtTarget.COMPOSE_MP,
                MtTarget.HTML_CSS,
            )
        assertEquals(MtTarget.COMPOSE_MP, comparison.winner())
        assertTrue(comparison.firstScore > comparison.secondScore)
        assertTrue(comparison.secondLosses.isNotEmpty())
    }

    @Test
    fun emulationPlanAndBlockingNodes() {
        val root = document().screens.first().root
        val plan = MtCatalog.emulationPlan(root, MtTarget.HTML_CSS)
        assertTrue(plan.any { it.kind == "Conditional" && it.level == SupportLevel.UNSUPPORTED })
        assertTrue(plan.any { it.kind == "Fab" && it.level == SupportLevel.EMULATED })
        assertTrue(plan.none { it.kind == "Text" })
        val blocking = MtCatalog.blockingNodes(root, MtTarget.HTML_CSS)
        assertEquals(listOf("cond"), blocking.map { it.id.value })
        assertTrue(MtCatalog.blockingNodes(root, MtTarget.COMPOSE_MP).isEmpty())
    }

    @Test
    fun markdownMatrixAndSummary() {
        val matrix = MtCatalog.markdownMatrix()
        assertTrue(matrix.contains("| Kind | Category |"))
        assertTrue(matrix.contains("| Button | action |"))
        assertEquals(MtCatalog.entries.size + 2, matrix.trim().lines().size)
        val summary = MtCatalog.summary()
        assertTrue(summary.contains("layout"))
        assertTrue(summary.contains("Column"))
    }

    @Test
    fun propDefAcceptsBindingsAndTokens() {
        val def = MtCatalog.byKind("Text")!!.prop("fontSize")!!
        assertTrue(def.accepts(MtValue.Number(18.0)))
        assertFalse(def.accepts(MtValue.Text("18")))
        assertTrue(def.accepts(MtValue.Binding("sizes.title")))
        val color = MtCatalog.byKind("Text")!!.prop("color")!!
        assertTrue(color.accepts(MtValue.Color(0xFF112233L)))
        assertTrue(color.accepts(MtValue.TokenRef("primary")))
    }

    @Test
    fun relatedToFindsKinds() {
        val related = MtCatalog.relatedTo("toggle")
        assertTrue(related.any { it.kind == "Switch" })
    }
}

class MtCatalogExtensionTest {
    @Test
    fun inspectorRowsForButton() {
        val node = MtCatalog.createNode("Button", MtId("b"))
        val rows = CatalogInspector.rowsFor(node)
        assertTrue(rows.isNotEmpty())
        val label = rows.first { it.propName == "label" }
        assertEquals(PropEditorKind.TEXT_FIELD, label.editor)
        assertEquals("Content", label.section)
        val enabled = rows.first { it.propName == "enabled" }
        assertEquals(PropEditorKind.TOGGLE, enabled.editor)
        val grouped = CatalogInspector.groupedRows(node)
        assertTrue(grouped.containsKey("Content"))
    }

    @Test
    fun inspectorLabelsAndSections() {
        assertEquals("Fill max width", CatalogInspector.labelFor("fillMaxWidth"))
        assertEquals("Layout", CatalogInspector.sectionFor("padding"))
        assertEquals("Appearance", CatalogInspector.sectionFor("color"))
        assertEquals("Behavior", CatalogInspector.sectionFor("onClick"))
    }

    @Test
    fun inspectorFormatAndParseValues() {
        assertEquals("Hello", CatalogInspector.formatValue(MtValue.Text("Hello")))
        assertEquals("18", CatalogInspector.formatValue(MtValue.Number(18.0)))
        assertEquals("{user.name}", CatalogInspector.formatValue(MtValue.Binding("user.name")))
        val numberDef = MtCatalog.byKind("Text")!!.prop("fontSize")!!
        assertEquals(MtValue.Number(20.0), CatalogInspector.parseValue(numberDef, "20"))
        assertNull(CatalogInspector.parseValue(numberDef, "big"))
        val colorDef = MtCatalog.byKind("Text")!!.prop("color")!!
        val parsed = CatalogInspector.parseValue(colorDef, "#112233")
        assertEquals(MtValue.Color(0xFF112233L), parsed)
        assertEquals("#FF112233", CatalogInspector.formatValue(parsed))
    }

    @Test
    fun readinessReport() {
        val document =
            MtDocument(
                id = MtId("d"),
                name = "Simple",
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "Home",
                            MtNode(
                                MtId("col"),
                                "Column",
                                children =
                                    listOf(
                                        MtNode(
                                            MtId("t"),
                                            "Text",
                                            props = listOf(MtProp("text", MtValue.Text("Hi"))),
                                        ),
                                    ),
                            ),
                        ),
                    ),
            )
        val readiness = CatalogReadiness.forTarget(document, MtTarget.HTML_CSS)
        assertTrue(readiness.ready)
        assertEquals(0, readiness.blocking)
        assertTrue(CatalogReadiness.shippableTargets(document).isNotEmpty())
        assertTrue(CatalogReadiness.summary(document).contains("ready"))
    }

    @Test
    fun readinessBlockedByConditionalOnHtml() {
        val document =
            MtDocument(
                id = MtId("d"),
                name = "Blocked",
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "Home",
                            MtCatalog.createNode("Conditional", MtId("cond")),
                        ),
                    ),
            )
        val html = CatalogReadiness.forTarget(document, MtTarget.HTML_CSS)
        assertFalse(html.ready)
        assertEquals(1, html.blocking)
        assertTrue(CatalogReadiness.forTarget(document, MtTarget.COMPOSE_MP).ready)
    }

    @Test
    fun paletteSectionsAndRecents() {
        val sections = CatalogPalette.sections(MtTarget.HTML_CSS)
        assertTrue(sections.containsKey(CatalogCategory.LAYOUT))
        val logic = sections[CatalogCategory.LOGIC].orEmpty()
        assertTrue(logic.none { it.kind == "Conditional" })
        val frequent = CatalogPalette.frequent(MtTarget.COMPOSE_MP)
        assertEquals("Text", frequent.first().kind)
        val withRecents = CatalogPalette.withRecents(listOf("Fab", "Text"))
        assertEquals("Fab", withRecents.first().kind)
        assertEquals(MtCatalog.entries.size, withRecents.size)
    }
}
