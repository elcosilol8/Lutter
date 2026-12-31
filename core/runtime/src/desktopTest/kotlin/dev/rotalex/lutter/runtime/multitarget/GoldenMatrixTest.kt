package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Golden and matrix tests across viewports, themes and defect inputs.
 */
public class GoldenMatrixTest {
    @Test
    public fun sampleRendersAt320x568() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(320.0, 568.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 320.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt360x640() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(360.0, 640.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 360.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt390x844() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(390.0, 844.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 390.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt412x915() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(412.0, 915.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 412.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt600x960() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(600.0, 960.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 600.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt768x1024() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(768.0, 1024.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 768.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt834x1194() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(834.0, 1194.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 834.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt1024x768() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(1024.0, 768.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 1024.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt1280x800() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(1280.0, 800.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 1280.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun sampleRendersAt1920x1080() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(2.0),
                    ),
                initialViewport = MtSize(1920.0, 1080.0),
            )
        val frame = runtime.frame()
        assertEquals("home", frame.screenId)
        assertTrue(frame.displayList.commands.size > 5)
        assertTrue(frame.accessibility.focusOrder().isNotEmpty())
        assertTrue(frame.layout.root.rect.width <= 1920.0 + 0.01)
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.contains("</svg>"))
    }

    @Test
    public fun seedTheme0ContrastLightAndDark() {
        val seed = MtColor.parse("#6750A4")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme1ContrastLightAndDark() {
        val seed = MtColor.parse("#2E7D32")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme2ContrastLightAndDark() {
        val seed = MtColor.parse("#1565C0")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme3ContrastLightAndDark() {
        val seed = MtColor.parse("#C62828")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme4ContrastLightAndDark() {
        val seed = MtColor.parse("#EF6C00")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme5ContrastLightAndDark() {
        val seed = MtColor.parse("#00838F")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme6ContrastLightAndDark() {
        val seed = MtColor.parse("#6A1B9A")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme7ContrastLightAndDark() {
        val seed = MtColor.parse("#37474F")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme8ContrastLightAndDark() {
        val seed = MtColor.parse("#AD1457")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

    @Test
    public fun seedTheme9ContrastLightAndDark() {
        val seed = MtColor.parse("#4527A0")!!
        val light = MtThemeFactory.fromSeed("s", seed, dark = false)
        val dark = MtThemeFactory.fromSeed("s", seed, dark = true)
        assertTrue(
            MtThemeResolver(light).contrastProblems().isEmpty(),
            MtThemeResolver(light).contrastProblems().toString(),
        )
        assertTrue(
            MtThemeResolver(dark).contrastProblems().isEmpty(),
            MtThemeResolver(dark).contrastProblems().toString(),
        )
    }

/**
     * Evaluates an expression expected to degrade gracefully.
     */
    private fun evalDefect(source: String): MtValue {
        val expr = MtExpressionParser.parse(source)
        return expr.evaluate(MtEvalEnv({ MtValue.Null }))
    }

    @Test
    public fun defectDivisionByZeroIsNull() {
        assertTrue(evalDefect("1 / 0") == MtValue.Null)
    }

    @Test
    public fun defectModuloByZeroIsNull() {
        assertTrue(evalDefect("1 % 0") == MtValue.Null)
    }

    @Test
    public fun defectUnknownPathIsNull() {
        assertTrue(evalDefect("nope.nothing") == MtValue.Null)
    }

    @Test
    public fun defectUnknownFunctionIsNull() {
        assertTrue(evalDefect("wat(1)") == MtValue.Null)
    }

    @Test
    public fun defectBadArityIsNull() {
        assertTrue(evalDefect("clamp(1)") == MtValue.Null)
    }

    @Test
    public fun defectSqrtNegativeIsNull() {
        assertTrue(evalDefect("sqrt(-1)") == MtValue.Null)
    }

    @Test
    public fun defectIndexOutOfRangeIsNull() {
        assertTrue(evalDefect("[1,2][9]") == MtValue.Null)
    }

    @Test
    public fun goldenLayoutDump() {
        val root =
            resolved(
                "root",
                "Column",
                mapOf("padding" to num(10.0), "gap" to num(5.0)),
                listOf(
                    resolved("a", "Box", mapOf("width" to num(50.0), "height" to num(20.0))),
                    resolved("b", "Box", mapOf("width" to num(30.0), "height" to num(10.0))),
                ),
            )
        val dump = MtLayoutEngine().layoutIn(root, MtSize(200.0, 200.0)).root.dump()
        val expected =
            listOf(
                "Column #root [0,0 70x55]",
                "  Box #a [10,10 50x20]",
                "  Box #b [10,35 30x10]",
            ).joinToString("\n")
        assertEquals(expected, dump)
    }

    @Test
    public fun goldenA11yDumpContainsButton() {
        val runtime = MtRuntime(sampleDocument())
        val dump = runtime.frame().accessibility.dump()
        assertTrue(dump.contains("Button \"Increment\""))
        assertTrue(dump.contains("Switch \"Notifications\""))
    }

    @Test
    public fun goldenDisplayDumpContainsText() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                    ),
            )
        val dump = runtime.frame().displayList.dump()
        assertTrue(dump.contains("Hello Ana"))
        assertTrue(dump.contains("Increment"))
    }

    @Test
    public fun repeatWithEmptyAndMissingItems() {
        val node =
            mtNode(
                "r",
                "Repeat",
                "items" to bind("items"),
                children = listOf(mtNode("row", "Text", "text" to txt("x"))),
            )
        val empty = MtStateStore(mapOf("items" to MtValue.ListValue(emptyList())))
        assertTrue(MtExpander.expand(node, MtExpansionContext(empty)).isEmpty())
        val missing = MtStateStore()
        assertTrue(MtExpander.expand(node, MtExpansionContext(missing)).isEmpty())
        val wrongType = MtStateStore(mapOf("items" to num(3.0)))
        val context = MtExpansionContext(wrongType)
        assertTrue(MtExpander.expand(node, context).isEmpty())
        assertTrue(context.diagnostics.isNotEmpty())
    }

    @Test
    public fun deepComponentNestingStops() {
        val doc = sampleDocument()
        var node = mtNode("leaf", "Text", "text" to txt("deep"))
        repeat(80) { index ->
            node =
                mtNode(
                    "level" + index,
                    "Column",
                    children = listOf(node),
                )
        }
        val context = MtExpansionContext.of(doc, MtStateStore())
        val expanded = MtExpander.expand(node, context)
        assertTrue(expanded.isNotEmpty())
    }

    @Test
    public fun invalidationAnalyzerLevels() {
        assertEquals(
            MtInvalidation.None,
            MtInvalidationAnalyzer.analyze(emptyList(), setOf("a"), setOf("b")),
        )
        assertEquals(
            MtInvalidation.Relayout,
            MtInvalidationAnalyzer.analyze(listOf("user.name"), setOf("user"), emptySet()),
        )
        assertEquals(
            MtInvalidation.Repaint,
            MtInvalidationAnalyzer.analyze(listOf("theme"), emptySet(), setOf("theme")),
        )
        assertEquals(
            MtInvalidation.None,
            MtInvalidationAnalyzer.analyze(listOf("other"), setOf("user"), setOf("theme")),
        )
    }

    @Test
    public fun snapshotRejectsBadHeader() {
        val runtime = MtRuntime(sampleDocument())
        assertFalse(MtSnapshotCodec.decode("garbage", runtime))
        assertFalse(MtSnapshotCodec.decode("mt-snapshot 99", runtime))
        assertFalse(MtSnapshotCodec.decode("", runtime))
    }

    @Test
    public fun everyVerbDocumented() {
        for (verb in MtActionExecutor.BUILTIN_VERBS) {
            assertTrue(MtActionExecutor.VERB_DOCS.containsKey(verb), verb)
        }
        for (name in MtExpressionFunctions.names) {
            assertTrue(MtExpressionFunctions.descriptions.containsKey(name), name)
            assertTrue(MtExpressionFunctions.minArity.containsKey(name), name)
        }
    }

    @Test
    public fun sliderValueSnapping() {
        val doc = sampleDocument()
        val runtime = MtRuntime(doc)
        runtime.frame()
        assertEquals(null, runtime.sliderValueAt("missing", 10.0))
    }
}
