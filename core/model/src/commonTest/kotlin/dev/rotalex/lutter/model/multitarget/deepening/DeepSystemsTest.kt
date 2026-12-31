package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertNotNull
import kotlin.test.assertNotEquals

class DeepValidationBehaviorTest {
    @Test
    fun sliderRangeRuleTriggers() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "s",
                    "Slider",
                    "value" to DeepFixtures.num(50.0),
                    "min" to DeepFixtures.num(0.0),
                    "max" to DeepFixtures.num(10.0),
                    "contentDescription" to DeepFixtures.text("Volume"),
                ),
            )
        val findings = DeepSliderValueLteMaxRule.check(doc)
        assertEquals(1, findings.size)
        assertTrue(findings.first().isError)
    }

    @Test
    fun imageWithoutDescriptionTriggersA11y() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "img",
                    "Image",
                    "src" to DeepFixtures.text("cat.png"),
                ),
            )
        assertEquals(1, DeepImageAccessibilityLabelRule.check(doc).size)
        val decorative =
            DeepFixtures.document(
                DeepFixtures.node(
                    "img",
                    "Image",
                    "src" to DeepFixtures.text("cat.png"),
                    "decorative" to DeepFixtures.bool(true),
                ),
            )
        assertTrue(DeepImageAccessibilityLabelRule.check(decorative).isEmpty())
    }

    @Test
    fun contrastRuleUsesWcagRatio() {
        assertTrue(DeepCheck.contrastRatio(0xFF000000L, 0xFFFFFFFFL) > 20.0)
        assertEquals(1.0, DeepCheck.contrastRatio(0xFF808080L, 0xFF808080L))
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "t",
                    "Text",
                    "text" to DeepFixtures.text("Faint"),
                    "color" to DeepFixtures.color(0xFFCCCCCCL),
                    "background" to DeepFixtures.color(0xFFFFFFFFL),
                ),
            )
        assertEquals(1, DeepTextContrastRule.check(doc).size)
    }

    @Test
    fun nestedDialogAndScaffoldRules() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "d1",
                    "Dialog",
                    "title" to DeepFixtures.text("Outer"),
                    children =
                        listOf(
                            DeepFixtures.node(
                                "d2",
                                "Dialog",
                                "title" to DeepFixtures.text("Inner"),
                                children = listOf(DeepFixtures.node("t", "Text")),
                            ),
                        ),
                ),
            )
        assertTrue(DeepDialogNoNestedDialogRule.check(doc).isNotEmpty())
    }

    @Test
    fun validatorProfilesAndSuppression() {
        val doc = DeepFixtures.document(DeepFixtures.node("img", "Image"))
        val strict = DeepValidator.strict(doc)
        assertTrue(strict.errors.isNotEmpty())
        assertFalse(strict.passed)
        val suppressed =
            DeepValidator.run(
                doc,
                options =
                    DeepValidationOptions(
                        disabledCodes = strict.errors.map { it.code }.toSet(),
                    ),
            )
        assertTrue(suppressed.errors.isEmpty())
        val a11y = DeepValidator.accessibilityAudit(doc)
        assertTrue(a11y.findings.all { it.category == DeepRuleCategory.ACCESSIBILITY })
        assertTrue(DeepValidator.rule("deep.a11y.image-label") != null)
        assertTrue(DeepValidator.rulesWithPrefix("deep.a11y.").isNotEmpty())
    }

    @Test
    fun reportRenderingAndDiagnostics() {
        val doc = DeepFixtures.document(DeepFixtures.node("img", "Image"))
        val report = DeepValidator.run(doc)
        assertTrue(report.render().contains("validation:"))
        assertEquals(report.findings.size, report.toDiagnostics().size)
        assertTrue(report.byCode().isNotEmpty())
        assertTrue(report.byCategory().isNotEmpty())
        val empty = DeepValidator.run(DeepFixtures.sampleDocument())
        val (added, removed) = DeepValidator.diffReports(empty, report)
        assertTrue(added.isNotEmpty() || removed.isNotEmpty())
    }

    @Test
    fun customRuleSetBuilder() {
        val custom =
            DeepLambdaRule("custom.always", "Always fires") { _ ->
                listOf(
                    DeepFinding(
                        "custom.always",
                        DeepSeverity.INFO,
                        DeepRuleCategory.STRUCTURAL,
                        "fired",
                    ),
                )
            }
        val rules =
            DeepRuleSetBuilder()
                .add(custom)
                .addBuiltIns()
                .disable("custom.always")
                .build()
        assertTrue(rules.none { it.code == "custom.always" })
        assertTrue(rules.size >= 350)
    }

    @Test
    fun conflictAndUniqueRules() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Column",
                    children =
                        listOf(
                            DeepFixtures.node(
                                "b1",
                                "Button",
                                "label" to DeepFixtures.text("Save"),
                                "width" to DeepFixtures.num(100.0),
                                "fillMaxWidth" to DeepFixtures.bool(true),
                            ),
                            DeepFixtures.node("b2", "Button", "label" to DeepFixtures.text("Save")),
                        ),
                ),
            )
        assertTrue(DeepConflictWidthFillMaxWidthRule.check(doc).isNotEmpty())
        assertTrue(DeepButtonUniqueLabelRule.check(doc).isNotEmpty())
    }
}

class DeepConstraintsLayoutTest {
    @Test
    fun intervalAlgebra() {
        val a = DeepInterval(0.0, 10.0)
        val b = DeepInterval(5.0, 20.0)
        assertEquals(DeepInterval(5.0, 10.0), a.intersect(b))
        assertEquals(DeepInterval(0.0, 20.0), a.union(b))
        assertTrue(a.contains(5.0))
        assertFalse(a.contains(11.0))
        assertEquals(10.0, a.clamp(99.0))
        assertTrue(DeepInterval(5.0, 1.0).isEmpty)
    }

    @Test
    fun solverPropagatesBounds() {
        val solver = DeepConstraintSolver()
        solver.variable("width", DeepInterval(0.0, 400.0))
        solver.bound("min-width", "width", DeepCompareOp.GTE, 100.0)
        solver.bound("max-width", "width", DeepCompareOp.LTE, 300.0)
        assertTrue(solver.propagate())
        assertEquals(DeepInterval(100.0, 300.0), solver.domain("width"))
        val solution = solver.solve()!!
        assertTrue(solution.getValue("width") in 100.0..300.0)
    }

    @Test
    fun solverDetectsContradiction() {
        val solver = DeepConstraintSolver()
        solver.bound("a", "x", DeepCompareOp.GTE, 10.0)
        solver.bound("b", "x", DeepCompareOp.LTE, 5.0)
        assertFalse(solver.propagate())
        assertNull(solver.solve())
    }

    @Test
    fun linearConstraintEvaluation() {
        val constraint =
            DeepLinearConstraint(
                "sum",
                mapOf("a" to 1.0, "b" to 2.0),
                DeepCompareOp.LTE,
                10.0,
            )
        assertEquals(8.0, constraint.evaluate(mapOf("a" to 2.0, "b" to 3.0)))
        assertTrue(constraint.isSatisfiedBy(mapOf("a" to 2.0, "b" to 3.0)))
        assertEquals(2.0, constraint.violation(mapOf("a" to 6.0, "b" to 3.0)))
    }

    @Test
    fun distributeWeighted() {
        assertEquals(listOf(100.0, 200.0), DeepLayoutConstraints.distribute(300.0, listOf(1.0, 2.0)))
        assertEquals(listOf(140.0, 140.0), DeepLayoutConstraints.distribute(300.0, listOf(1.0, 1.0), gap = 20.0))
        assertTrue(DeepLayoutConstraints.distribute(100.0, emptyList()).isEmpty())
    }

    @Test
    fun distributeClampedRedistributes() {
        val result =
            DeepLayoutConstraints.distributeClamped(
                300.0,
                listOf(1.0, 1.0, 1.0),
                listOf(50.0, 50.0, 50.0),
                listOf(80.0, 500.0, 500.0),
            )
        assertEquals(80.0, result[0])
        assertEquals(300.0, result.sum())
        val minClamped =
            DeepLayoutConstraints.distributeClamped(
                300.0,
                listOf(1.0, 9.0),
                listOf(100.0, 0.0),
                listOf(500.0, 500.0),
            )
        assertEquals(100.0, minClamped[0])
        assertEquals(200.0, minClamped[1])
    }

    @Test
    fun layoutIssueDetection() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Column",
                    "padding" to DeepFixtures.num(13.0),
                    children =
                        listOf(
                            DeepFixtures.node(
                                "w",
                                "Box",
                                "width" to DeepFixtures.num(500.0),
                                "margin" to DeepFixtures.num(20.0),
                            ),
                        ),
                ),
            )
        assertTrue(DeepLayoutConstraints.offGridSpacing(doc).isNotEmpty())
        assertTrue(DeepLayoutConstraints.overflowingWidths(doc, 360.0).isNotEmpty())
        assertTrue(DeepLayoutConstraints.offGridSpacing(DeepFixtures.sampleDocument()).isEmpty())
    }

    @Test
    fun rowAndColumnOverflow() {
        val row =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Row",
                    "gap" to DeepFixtures.num(10.0),
                    children =
                        listOf(
                            DeepFixtures.node("a", "Box", "width" to DeepFixtures.num(200.0)),
                            DeepFixtures.node("b", "Box", "width" to DeepFixtures.num(200.0)),
                        ),
                ),
            )
        assertTrue(DeepLayoutConstraints.rowOverflow(row, 360.0).isNotEmpty())
        assertTrue(DeepLayoutConstraints.rowOverflow(row, 500.0).isEmpty())
    }

    @Test
    fun aspectRatioAndGridChecks() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "g",
                    "Grid",
                    "columns" to DeepFixtures.num(3.0),
                    children =
                        (1..7).map {
                            DeepFixtures.node(
                                "c" + it,
                                "Card",
                                children = listOf(DeepFixtures.node("t" + it, "Text")),
                            )
                        },
                ),
            )
        assertTrue(DeepLayoutConstraints.gridRaggedRows(doc).isNotEmpty())
        val image =
            DeepFixtures.document(
                DeepFixtures.node(
                    "i",
                    "Image",
                    "width" to DeepFixtures.num(100.0),
                    "height" to DeepFixtures.num(100.0),
                    "aspectRatio" to DeepFixtures.num(2.0),
                ),
            )
        assertTrue(DeepLayoutConstraints.aspectRatioMismatch(image).isNotEmpty())
    }

    @Test
    fun layoutEstimation() {
        val doc = DeepFixtures.sampleDocument()
        val size = DeepLayoutEstimator.estimate(doc.screens.first().root, 360.0)
        assertTrue(size.height > 200.0)
        assertTrue(size.width <= 360.0)
        val text =
            DeepFixtures.node(
                "t",
                "Text",
                "text" to DeepFixtures.text("Hello world this is a longer sentence"),
                "fontSize" to DeepFixtures.num(14.0),
            )
        val textSize = DeepLayoutEstimator.textSize(text, 100.0)
        assertTrue(textSize.height > 14.0)
        assertTrue(DeepLayoutEstimator.screenHeights(doc).isNotEmpty())
        assertTrue(DeepLayoutEstimator.areaByKind(doc).isNotEmpty())
    }
}

class DeepValuesTextTest {
    @Test
    fun coercions() {
        assertEquals("42", DeepValues.toText(DeepFixtures.num(42.0)))
        assertEquals(16.0, DeepValues.toNumber(DeepFixtures.text("16dp")))
        assertEquals(1.0, DeepValues.toNumber(DeepFixtures.bool(true)))
        assertEquals(true, DeepValues.toBool(DeepFixtures.text("yes")))
        assertEquals(false, DeepValues.toBool(DeepFixtures.text("off")))
        assertNull(DeepValues.toBool(DeepFixtures.text("maybe")))
    }

    @Test
    fun colorParsingAndMath() {
        assertEquals(0xFFFF0000L, DeepValues.parseColor("#FF0000")!!.argb)
        assertEquals(0xFFFF0000L, DeepValues.parseColor("#F00")!!.argb)
        assertNull(DeepValues.parseColor("not-a-color"))
        val mid = DeepValues.lerpColor(0xFF000000L, 0xFFFFFFFFL, 0.5)
        assertTrue(mid in 0xFF7F7F7FL..0xFF808080L)
        assertEquals(0x80FF0000L, DeepValues.withAlpha(0xFFFF0000L, 0.5))
        val (hue, saturation, lightness) = DeepValues.toHsl(0xFFFF0000L)
        assertEquals(0.0, hue)
        assertEquals(1.0, saturation)
        assertEquals(0.5, lightness)
        assertEquals(0xFF00FF00L, DeepValues.fromHsl(120.0, 1.0, 0.5))
    }

    @Test
    fun unitConversion() {
        assertEquals(32.0, DeepValues.convertUnit(16.0, "dp", "px", density = 2.0))
        assertEquals(16.0, DeepValues.convertUnit(32.0, "px", "dp", density = 2.0))
        assertEquals(32.0, DeepValues.convertUnit(2.0, "rem", "dp"))
        assertNull(DeepValues.convertUnit(1.0, "furlong", "dp"))
    }

    @Test
    fun arithmeticEvaluation() {
        assertEquals(7.0, DeepValues.evaluateArithmetic("1 + 2 * 3"))
        assertEquals(9.0, DeepValues.evaluateArithmetic("(1 + 2) * 3"))
        assertEquals(4.0, DeepValues.evaluateArithmetic("x * 2", mapOf("x" to 2.0)))
        assertEquals(-3.0, DeepValues.evaluateArithmetic("-(1 + 2)"))
        assertNull(DeepValues.evaluateArithmetic("1 / 0"))
        assertNull(DeepValues.evaluateArithmetic("1 +"))
        assertNull(DeepValues.evaluateArithmetic("unknown + 1"))
    }

    @Test
    fun approxEqualAndFlatten() {
        assertTrue(DeepValues.approxEqual(DeepFixtures.num(1.0), DeepFixtures.num(1.0000001), 0.001))
        assertFalse(DeepValues.approxEqual(DeepFixtures.num(1.0), DeepFixtures.num(2.0)))
        val nested =
            MtValue.MapValue(
                mapOf(
                    "a" to MtValue.MapValue(mapOf("b" to DeepFixtures.num(1.0))),
                    "c" to MtValue.ListValue(listOf(DeepFixtures.text("x"))),
                ),
            )
        val flat = DeepValues.flatten(nested)
        assertEquals(DeepFixtures.num(1.0), flat["a.b"])
        assertEquals(DeepFixtures.text("x"), flat["c[0]"])
    }

    @Test
    fun textMetrics() {
        assertEquals(listOf("Hello", "world"), DeepTextAnalysis.words("Hello, world!"))
        assertEquals(2, DeepTextAnalysis.sentences("One. Two!").size)
        assertTrue(DeepTextAnalysis.syllables("hello") >= 2)
        assertTrue(DeepTextAnalysis.readingEase("The cat sat. The dog ran.") > 50.0)
        assertTrue(DeepTextAnalysis.readingSeconds("word ".repeat(200)) > 50.0)
    }

    @Test
    fun truncationAndPlurals() {
        assertEquals("short", DeepTextAnalysis.truncate("short", 10))
        val truncated = DeepTextAnalysis.truncate("one two three four five", 12)
        assertTrue(truncated.endsWith("…"))
        assertTrue(truncated.length <= 12)
        assertEquals("1 item", DeepTextAnalysis.counted(1, "item"))
        assertEquals("3 items", DeepTextAnalysis.counted(3, "item"))
        assertEquals("one", DeepTextAnalysis.pluralCategory(1))
        assertEquals("other", DeepTextAnalysis.pluralCategory(5))
    }

    @Test
    fun copyQualityChecks() {
        assertTrue(DeepTextAnalysis.looksLikeKey("home.title"))
        assertFalse(DeepTextAnalysis.looksLikeKey("Home title"))
        assertTrue(DeepTextAnalysis.hasHardcodedNumber("You have 5 messages"))
        assertFalse(DeepTextAnalysis.hasHardcodedNumber("You have {count} messages"))
        assertEquals("Sign In to Continue", DeepTextAnalysis.titleCase("sign in to continue"))
        assertEquals("Sign in", DeepTextAnalysis.sentenceCase("SIGN IN"))
        assertEquals("Email address", DeepTextAnalysis.humanize("emailAddress"))
        assertEquals("Email address", DeepTextAnalysis.humanize("email-address"))
    }

    @Test
    fun documentCopyAnalysis() {
        val doc = DeepFixtures.sampleDocument()
        assertTrue(DeepTextAnalysis.visibleStrings(doc).isNotEmpty())
        assertTrue(DeepTextAnalysis.totalWords(doc) > 5)
        assertNotNull(DeepTextAnalysis.longestString(doc))
        assertTrue(DeepTextAnalysis.expansionRisk("OK") > DeepTextAnalysis.expansionRisk("A much longer label here"))
    }

    @Test
    fun searchIndexRanking() {
        val index = DeepSearchIndex(DeepFixtures.sampleDocument())
        assertTrue(index.size > 0)
        assertTrue(index.vocabularySize > 0)
        val results = index.search("sign in")
        assertTrue(results.isNotEmpty())
        assertTrue(index.search("zzzzqqqq").isEmpty())
        assertTrue(index.topTerms(3).size <= 3)
        assertTrue(index.suggest("sig").contains("sign"))
        assertTrue(index.searchAll("sign").isNotEmpty())
    }

    @Test
    fun analytics() {
        val doc = DeepFixtures.sampleDocument()
        assertTrue(DeepAnalytics.kindHistogram(doc).containsKey("Button"))
        assertTrue(DeepAnalytics.depthHistogram(doc).isNotEmpty())
        assertEquals(90.0, DeepAnalytics.percentile((1..100).map { it.toDouble() }, 90.0))
        val (mean, stdDev) = DeepAnalytics.meanAndStdDev(listOf(2.0, 4.0, 6.0))
        assertEquals(4.0, mean)
        assertTrue(stdDev > 1.0)
        assertTrue(DeepAnalytics.complexity(doc) > 0)
        assertTrue(DeepAnalytics.kindEntropy(doc) > 0)
        assertTrue(DeepAnalytics.report(doc).size >= 5)
        assertTrue(DeepAnalytics.largestSubtrees(doc).isNotEmpty())
        assertTrue(DeepAnalytics.propUsage(doc).containsKey("label"))
    }
}

class DeepTokensStateCapabilitiesTest {
    @Test
    fun tokenResolutionChains() {
        val theme =
            MtTheme(
                "t",
                mapOf(
                    "color.base" to DeepFixtures.color(0xFF112233L),
                    "color.primary" to MtValue.TokenRef("color.base"),
                    "color.loop" to MtValue.TokenRef("color.loop2"),
                    "color.loop2" to MtValue.TokenRef("color.loop"),
                ),
            )
        val resolved = DeepTokens.resolve(theme, "color.primary")
        assertTrue(resolved is DeepTokenResult.Resolved)
        assertEquals(listOf("color.primary", "color.base"), (resolved as DeepTokenResult.Resolved).chain)
        assertTrue(DeepTokens.resolve(theme, "color.loop") is DeepTokenResult.Cycle)
        assertTrue(DeepTokens.resolve(theme, "missing") is DeepTokenResult.Missing)
        val flattened = DeepTokens.flatten(theme)
        assertEquals(DeepFixtures.color(0xFF112233L), flattened.token("color.primary"))
        assertNull(flattened.token("color.loop"))
    }

    @Test
    fun tokenScalesAndPalettes() {
        val spacing = DeepTokens.spacingScale()
        assertTrue(spacing.containsKey("spacing.md"))
        val type = DeepTokens.typeScale()
        assertTrue(type.containsKey("type.body"))
        val palette = DeepTokens.tonalPalette(0xFF3366FFL)
        assertEquals(10, palette.size)
        val dark =
            DeepTokens.deriveDark(
                MtTheme(
                    "light",
                    mapOf("bg" to DeepFixtures.color(0xFFFFFFFFL)),
                ),
            )
        assertTrue(dark.dark)
        assertNotEquals(DeepFixtures.color(0xFFFFFFFFL), dark.token("bg"))
    }

    @Test
    fun stateInference() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Column",
                    children =
                        listOf(
                            DeepFixtures.node(
                                "f",
                                "TextField",
                                "label" to DeepFixtures.text("Email"),
                                "value" to MtValue.Binding("form.email"),
                            ),
                            DeepFixtures.node("s", "Switch", "checked" to MtValue.Binding("form.remember")),
                        ),
                ),
            )
        val fields = DeepStateInference.infer(doc)
        assertEquals(2, fields.size)
        assertTrue(fields.any { it.path == "form.remember" && it.inferredType == "boolean" })
        val kotlin = DeepStateInference.kotlinStateClass(doc)
        assertTrue(kotlin.contains("data class AppState"))
        assertTrue(kotlin.contains("val remember: Boolean"))
    }

    @Test
    fun actionsAndNavigation() {
        val doc =
            MtDocument(
                MtId("d"),
                "D",
                1,
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            DeepFixtures.node(
                                "r",
                                "Column",
                                children =
                                    listOf(
                                        DeepFixtures.node(
                                            "b",
                                            "Button",
                                            "label" to DeepFixtures.text("Go"),
                                            "onClick" to DeepFixtures.text("route:/detail"),
                                        ),
                                    ),
                            ),
                            "/home",
                        ),
                        MtScreen(MtId("detail"), "Detail", DeepFixtures.node("r2", "Column"), "/detail"),
                    ),
            )
        assertEquals(listOf("/home", "/detail"), DeepNavigation.path(doc, "/home", "/detail"))
        assertTrue(DeepNavigation.deadEnds(doc).any { it.route == "/detail" })
        assertEquals(
            listOf("/home", "/detail"),
            DeepNavigation.simulate(doc, listOf("route:/detail")),
        )
        assertEquals(
            listOf("/home"),
            DeepNavigation.simulate(doc, listOf("route:/detail", "back")),
        )
        assertEquals(
            listOf("/home"),
            DeepNavigation.simulate(doc, listOf("route:/detail", "back", "route:/detail", "root")),
        )
        assertTrue(DeepStateInference.brokenActions(doc).isEmpty())
        assertTrue(DeepNavigation.centralScreens(doc).isNotEmpty())
    }

    @Test
    fun capabilityMatrix() {
        assertEquals(31 * 7, DeepCapabilities.matrix.size)
        assertEquals(
            DeepSupportLevel.PARTIAL,
            DeepCapabilities.capability("Grid", MtTarget.ANDROID_XML).level,
        )
        assertEquals(
            DeepSupportLevel.FULL,
            DeepCapabilities.capability("Text", MtTarget.FLUTTER).level,
        )
        val doc = DeepFixtures.sampleDocument()
        val ranking = DeepCapabilities.fidelityRanking(doc)
        assertEquals(7, ranking.size)
        assertTrue(ranking.first().second >= ranking.last().second)
        assertTrue(DeepCapabilities.markdownMatrix().contains("| Kind |"))
        assertNotNull(DeepCapabilities.bestTarget(doc))
    }

    @Test
    fun propSchemas() {
        assertTrue(DeepPropSchemas.all.size >= 100)
        val schema = DeepPropSchemas.schema("Text", "fontSize")!!
        assertTrue(schema.accepts(DeepFixtures.num(16.0)))
        assertFalse(schema.accepts(DeepFixtures.num(200.0)))
        assertEquals(DeepFixtures.num(96.0), schema.repair(DeepFixtures.num(200.0)))
        val node = DeepFixtures.node("t", "Text", "fontSize" to DeepFixtures.num(200.0))
        assertTrue(DeepPropSchemas.violations(node).isNotEmpty())
        assertEquals(96.0, DeepPropSchemas.repairNode(node).numberProp("fontSize"))
        assertTrue(DeepPropSchemas.documentation("Text").contains("fontSize"))
        assertTrue(DeepPropSchemas.coverage(DeepFixtures.sampleDocument()) > 0.5)
        assertTrue(DeepPropSchemas.missingRequired(DeepFixtures.node("b", "Button")).isNotEmpty())
    }
}
