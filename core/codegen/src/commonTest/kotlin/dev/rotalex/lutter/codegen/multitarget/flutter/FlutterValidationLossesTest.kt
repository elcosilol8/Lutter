package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Validation, declared losses and defect injection tests: each test
 * breaks one thing in a known good document and asserts the backend
 * reports exactly that breakage while still generating a project.
 */
class FlutterValidationLossesTest {
    private fun codes(
        document: MtDocument,
        options: FlutterOptions = FlutterOptions(),
    ) = FlutterBackend(options).generate(document).diagnostics.map { it.code }

    @Test
    fun emptyDocumentStillGenerates() {
        val document = MtDocument(id = MtId("empty"), name = "Empty")
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.NO_SCREENS &&
                    it.severity == FlutterSeverity.ERROR
            },
        )
        assertTrue(result.paths().contains("pubspec.yaml"))
        assertTrue(result.paths().contains("lib/app.dart"))
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("Scaffold(body: SizedBox.shrink())"))
    }

    @Test
    fun invalidOptionsReported() {
        val result =
            FlutterBackend(FlutterOptions(packageName = "Bad Name"))
                .generate(FlutterFixtures.helloDocument())
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.INVALID_OPTIONS
            },
        )
    }

    @Test
    fun duplicateRoutesReportedAndRenamed() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "a",
                            "First",
                            FlutterFixtures.node("ra", "Text", "text" to FlutterFixtures.text("A")),
                            route = "/home",
                        ),
                        FlutterFixtures.screen(
                            "b",
                            "Second",
                            FlutterFixtures.node("rb", "Text", "text" to FlutterFixtures.text("B")),
                            route = "/home",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.DUPLICATE_ROUTE
            },
        )
        val routes = result.fileContent("lib/navigation/app_routes.dart")
        assertTrue(routes.contains("'/home'"))
        assertTrue(routes.contains("'/home2'"))
    }

    @Test
    fun duplicateNodeIdsReported() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Column",
                                children =
                                    listOf(
                                        FlutterFixtures.node(
                                            "same",
                                            "Text",
                                            "text" to FlutterFixtures.text("A"),
                                        ),
                                        FlutterFixtures.node(
                                            "same",
                                            "Text",
                                            "text" to FlutterFixtures.text("B"),
                                        ),
                                    ),
                            ),
                            route = "/",
                        ),
                    ),
            )
        assertTrue(
            FlutterDiagnosticCode.DUPLICATE_NODE_ID in codes(document),
        )
    }

    @Test
    fun unknownPropReported() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Text",
                                "text" to FlutterFixtures.text("Hi"),
                                "sparkleLevel" to FlutterFixtures.number(3.0),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.UNKNOWN_PROP &&
                    it.message.contains("sparkleLevel")
            },
        )
    }

    @Test
    fun invalidBindingReported() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Text",
                                "text" to FlutterFixtures.binding("not a path"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        assertTrue(FlutterDiagnosticCode.INVALID_BINDING in codes(document))
    }

    @Test
    fun sliderRangeDefectRepaired() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Slider",
                                "value" to FlutterFixtures.number(50.0),
                                "min" to FlutterFixtures.number(100.0),
                                "max" to FlutterFixtures.number(0.0),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.SLIDER_RANGE
            },
        )
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("min: 0.0"))
        assertTrue(screen.contains("max: 100.0"))
        assertEquals(0.0 to 100.0, FlutterControls.repairSliderRange(100.0, 0.0))
        assertEquals(5.0 to 6.0, FlutterControls.repairSliderRange(5.0, 5.0))
        assertEquals(0.0 to 1.0, FlutterControls.repairSliderRange(0.0, 1.0))
    }

    @Test
    fun tabMismatchReported() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Tabs",
                                "labels" to
                                    MtValue.ListValue(
                                        listOf(
                                            FlutterFixtures.text("One"),
                                            FlutterFixtures.text("Two"),
                                            FlutterFixtures.text("Three"),
                                        ),
                                    ),
                                children =
                                    listOf(
                                        FlutterFixtures.node(
                                            "only",
                                            "Text",
                                            "text" to FlutterFixtures.text("Only"),
                                        ),
                                    ),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.TAB_MISMATCH
            },
        )
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("length: 3"))
    }

    @Test
    fun unknownRouteNavigationReported() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Button",
                                "text" to FlutterFixtures.text("Go"),
                                "route" to FlutterFixtures.text("/nowhere"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        assertTrue(FlutterDiagnosticCode.UNKNOWN_ROUTE in codes(document))
    }

    @Test
    fun missingImageResourceReported() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Image",
                                "src" to FlutterFixtures.text("missingHero"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        assertTrue(FlutterDiagnosticCode.MISSING_RESOURCE in codes(document))
    }

    @Test
    fun opacityAndFontSizeRangeReported() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Text",
                                "text" to FlutterFixtures.text("Hi"),
                                "opacity" to FlutterFixtures.number(1.5),
                                "fontSize" to FlutterFixtures.number(-4.0),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.count {
                it.code == FlutterDiagnosticCode.PROP_OUT_OF_RANGE
            } >= 2,
        )
    }

    @Test
    fun lossCatalogueCoversLossyProps() {
        val catalogue = FlutterLosses.catalogue()
        assertTrue(catalogue.any { it.startsWith("gradient:") })
        assertTrue(catalogue.any { it.startsWith("blur:") })
        assertTrue(catalogue.any { it.startsWith("animation:") })
        assertEquals(catalogue.sorted(), catalogue)
    }

    @Test
    fun lossesDeduplicated() {
        val box = { id: String ->
            FlutterFixtures.node(
                id,
                "Box",
                "gradient" to FlutterFixtures.text("linear"),
                children =
                    listOf(
                        FlutterFixtures.node(
                            "$id-text",
                            "Text",
                            "text" to FlutterFixtures.text("x"),
                        ),
                    ),
            )
        }
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Column",
                                children = listOf(box("a"), box("b"), box("c")),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        val gradientLosses = result.losses.filter { it.contains("gradient") }
        assertEquals(3, gradientLosses.size)
        assertEquals(gradientLosses.distinct(), gradientLosses)
    }

    @Test
    fun svgImageLoss() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Image",
                                "src" to FlutterFixtures.text("assets/images/logo.svg"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(result.losses.any { it.contains("SVG") })
    }

    @Test
    fun unbundledFontLoss() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Text",
                                "text" to FlutterFixtures.text("Hi"),
                                "fontFamily" to FlutterFixtures.text("Comic Sans"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(result.losses.any { it.contains("Comic Sans") })
    }

    @Test
    fun strictLossesPromoteToErrors() {
        val result =
            FlutterBackend(FlutterOptions(strictLosses = true))
                .generate(FlutterFixtures.lossyDocument())
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.DECLARED_LOSS &&
                    it.severity == FlutterSeverity.ERROR &&
                    it.message.startsWith("strict losses:")
            },
        )
    }

    @Test
    fun unknownResourceKindReported() {
        val document =
            FlutterFixtures.document(
                resources =
                    listOf(
                        MtResource(MtId("r1"), "video", "intro", "intro.mp4"),
                    ),
                screens = FlutterFixtures.helloDocument().screens,
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.message.contains("unknown kind 'video'")
            },
        )
    }

    @Test
    fun duplicateResourceNamesReported() {
        val document =
            FlutterFixtures.document(
                resources =
                    listOf(
                        MtResource(MtId("r1"), "string", "title", "A"),
                        MtResource(MtId("r2"), "string", "title", "B"),
                    ),
                screens = FlutterFixtures.helloDocument().screens,
            )
        assertTrue(FlutterDiagnosticCode.DUPLICATE_NAME in codes(document))
    }

    @Test
    fun screenNamedLikeFrameworkWidgetRenamed() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "card",
                            "Card",
                            FlutterFixtures.node(
                                "root",
                                "Text",
                                "text" to FlutterFixtures.text("Hi"),
                            ),
                            route = "/card",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        val screen = result.fileContent("lib/screens/card_screen.dart")
        assertTrue(screen.contains("class CardScreen extends StatelessWidget"))
        assertFalse(screen.contains("class Card extends"))
    }

    @Test
    fun reportCollectsAndDeduplicates() {
        val report = FlutterReport()
        report.loss("same loss")
        report.loss("same loss")
        report.loss("other loss")
        assertEquals(listOf("same loss", "other loss"), report.losses())
        report.error("code.a", "boom")
        report.warning("code.b", "careful")
        assertTrue(report.hasErrors())
        assertEquals(1, report.byCode("code.a").size)
        val other = FlutterReport()
        other.info("code.c", "note")
        other.loss("third loss")
        report.absorb(other)
        assertEquals(3, report.diagnostics().size)
        assertEquals(3, report.losses().size)
    }

    @Test
    fun sourceCheckCatchesDefects() {
        assertTrue(DartSourceCheck.isClean("void main() {}\n"))
        assertFalse(DartSourceCheck.isClean("void main() {\n"))
        assertFalse(DartSourceCheck.isClean("void main() {}\n}\n"))
        assertFalse(DartSourceCheck.isClean("class A {}\nclass A {}\n"))
        assertFalse(DartSourceCheck.isClean("final x = 'unterminated\n"))
        assertFalse(DartSourceCheck.isClean("// TODO fix\n"))
        val problems = DartSourceCheck.check("void main( {\n")
        assertTrue(problems.isNotEmpty())
        assertTrue(
            DartSourceCheck.check("final s = '(not a paren';\n").isEmpty(),
        )
        assertTrue(
            DartSourceCheck.check("final s = '\${x}';\n").isEmpty(),
        )
    }

    @Test
    fun keyboardTypes() {
        assertEquals("TextInputType.emailAddress", FlutterControls.keyboardType("email"))
        assertEquals("TextInputType.number", FlutterControls.keyboardType("number"))
        assertEquals("TextInputType.phone", FlutterControls.keyboardType("phone"))
        assertEquals(null, FlutterControls.keyboardType("text"))
        assertEquals(null, FlutterControls.keyboardType(null))
    }
}
