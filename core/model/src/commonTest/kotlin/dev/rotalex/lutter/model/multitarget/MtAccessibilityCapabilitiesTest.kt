package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MtAccessibilityCapabilitiesTest {
    @Test
    fun labelsAndRoles() {
        val button = MtBuilders.button("b", "Save")
        assertEquals("Save", MtAccessibility.labelOf(button))
        assertEquals("button", MtAccessibility.roleOf(button))
        val icon = MtBuilders.icon("i", "add", contentDescription = "Add item")
        assertEquals("Add item", MtAccessibility.labelOf(icon))
        val custom =
            MtBuilders.text(
                "t",
                "Hi",
                extraProps = listOf(MtProp("role", MtValue.Text("heading"))),
            )
        assertEquals("heading", MtAccessibility.roleOf(custom))
    }

    @Test
    fun focusOrderSkipsDisabled() {
        val root =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtBuilders.button("a", "A", onClick = "submit"),
                        MtBuilders.button("b", "B", onClick = "submit", enabled = false),
                        MtBuilders.text("t", "Text"),
                        MtBuilders.textField("f", label = "Field"),
                    ),
            )
        assertEquals(
            listOf("a", "f"),
            MtAccessibility.focusOrder(root).map { it.id.value },
        )
    }

    @Test
    fun auditFindsMissingLabels() {
        val root =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtBuilders.button("b", "", onClick = "submit"),
                        MtBuilders.image("img", "a.png"),
                    ),
            )
        val findings = MtAccessibility.audit(root)
        assertTrue(findings.any { it.code == "a11y.missing-label" })
        assertTrue(findings.any { it.code == "a11y.image-unlabeled" })
        assertTrue(MtAccessibility.score(findings) < 100)
    }

    @Test
    fun auditCleanSampleScoresHigh() {
        val findings = MtAccessibility.auditDocument(MtSamples.login())
        assertTrue(findings.none { it.severity == MtDiagnostic.SEVERITY_ERROR })
        assertTrue(MtAccessibility.score(findings) >= 80)
    }

    @Test
    fun auditContrastAndSmallText() {
        val root =
            MtBuilders.text(
                "t",
                "Faint",
                fontSize = 9.0,
                extraProps =
                    listOf(
                        MtProp("color", MtValue.Color(0xFFEEEEEE)),
                        MtProp("background", MtValue.Color(MtColors.WHITE)),
                    ),
            )
        val findings = MtAccessibility.audit(root)
        assertTrue(findings.any { it.code == "a11y.low-contrast" })
        assertTrue(findings.any { it.code == "a11y.small-text" })
    }

    @Test
    fun layoutEstimation() {
        val column =
            MtBuilders.column(
                "root",
                gap = 10.0,
                padding = 16.0,
                children =
                    listOf(
                        MtBuilders.text("a", "Hello", fontSize = 20.0),
                        MtBuilders.button("b", "Save"),
                    ),
            )
        val size = MtLayoutHints.estimate(column)
        assertTrue(size.height > 80.0)
        assertTrue(size.width > 32.0)
        assertTrue(MtLayoutHints.fits(column, 1000.0, 1000.0))
        assertFalse(MtLayoutHints.fits(column, 10.0, 10.0))
        val explicit = MtBuilders.spacer("s", width = 40.0, height = 24.0)
        assertEquals(40.0, MtLayoutHints.estimate(explicit).width)
        assertTrue(MtLayoutHints.overflowing(column, 10.0).isNotEmpty())
    }

    @Test
    fun capabilityMatrixComplete() {
        assertEquals(7 * 31, MtCapabilities.entries.size)
        for (target in MtTarget.entries) {
            assertEquals(31, MtCapabilities.forTarget(target).size)
            assertTrue(MtCapabilities.coverage(target) > 0.8)
            assertTrue(MtCapabilities.nativeKinds(target).contains("Text"))
        }
        assertEquals(7, MtCapabilities.forKind("Button").size)
        assertEquals(
            MtSupportLevel.PARTIAL,
            MtCapabilities.level(MtTarget.HTML_CSS, "Conditional"),
        )
        assertEquals(
            MtSupportLevel.UNSUPPORTED,
            MtCapabilities.level(MtTarget.FLUTTER, "Banana"),
        )
        assertEquals(
            "VStack",
            MtCapabilities.support(MtTarget.SWIFTUI, "Column")?.nativeName,
        )
        assertEquals(7, MtCapabilities.rankedTargets().size)
    }

    @Test
    fun lossAnalysis() {
        val document = MtSamples.checkout()
        val htmlLosses = MtLosses.analyze(document, MtTarget.HTML_CSS)
        assertTrue(htmlLosses.isNotEmpty())
        assertTrue(htmlLosses.any { it.kind == "Conditional" })
        assertFalse(MtLosses.isLossless(document, MtTarget.HTML_CSS))
        val hello = MtSamples.hello()
        assertTrue(MtLosses.isLossless(hello, MtTarget.COMPOSE_MP))
        val summary = MtLosses.summary(document)
        assertEquals(7, summary.size)
        assertTrue(MtLosses.messages(document, MtTarget.HTML_CSS).isNotEmpty())
    }
}
