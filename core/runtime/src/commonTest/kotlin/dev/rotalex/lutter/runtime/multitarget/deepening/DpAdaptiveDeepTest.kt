package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

public class DpAdaptiveDeepTest {
    @Test
    public fun widthClass320() {
        assertEquals(DpWidthClass.Compact, DpAdaptiveLayout.widthClass(320.0))
    }

    @Test
    public fun widthClass599() {
        assertEquals(DpWidthClass.Compact, DpAdaptiveLayout.widthClass(599.0))
    }

    @Test
    public fun widthClass600() {
        assertEquals(DpWidthClass.Medium, DpAdaptiveLayout.widthClass(600.0))
    }

    @Test
    public fun widthClass839() {
        assertEquals(DpWidthClass.Medium, DpAdaptiveLayout.widthClass(839.0))
    }

    @Test
    public fun widthClass840() {
        assertEquals(DpWidthClass.Expanded, DpAdaptiveLayout.widthClass(840.0))
    }

    @Test
    public fun widthClass1199() {
        assertEquals(DpWidthClass.Expanded, DpAdaptiveLayout.widthClass(1199.0))
    }

    @Test
    public fun widthClass1200() {
        assertEquals(DpWidthClass.Large, DpAdaptiveLayout.widthClass(1200.0))
    }

    @Test
    public fun widthClass1600() {
        assertEquals(DpWidthClass.ExtraLarge, DpAdaptiveLayout.widthClass(1600.0))
    }

    @Test
    public fun adaptiveSpecCompactPhone() {
        val spec = DpAdaptiveLayout.spec(MtSize(390.0, 844.0))
        assertEquals(1, spec.paneCount)
        assertEquals("bottomBar", spec.navigationPattern)
    }

    @Test
    public fun adaptiveSpecTablet() {
        val spec = DpAdaptiveLayout.spec(MtSize(1024.0, 768.0))
        assertEquals(2, spec.paneCount)
        assertEquals("drawer", spec.navigationPattern)
    }

    @Test
    public fun adaptiveBookPostureTwoPanes() {
        val spec = DpAdaptiveLayout.spec(MtSize(700.0, 900.0), DpPosture.Book)
        assertEquals(2, spec.paneCount)
    }

    @Test
    public fun listDetailExpanded() {
        val (list, detail) = DpAdaptiveLayout.listDetailPanes(MtSize(1200.0, 800.0))
        assertEquals(360.0, list.width)
        assertEquals(840.0, detail!!.width)
    }

    @Test
    public fun listDetailCompactOverlay() {
        val (list, detail) = DpAdaptiveLayout.listDetailPanes(MtSize(390.0, 844.0), detailVisible = true)
        assertEquals(390.0, list.width)
        assertEquals(390.0, detail!!.width)
    }

    @Test
    public fun supportingPanesSideBySide() {
        val (main, support) = DpAdaptiveLayout.supportingPanes(MtSize(1000.0, 800.0), 0.3)
        assertEquals(700.0, main.width, 0.001)
        assertEquals(300.0, support.width, 0.001)
    }

    @Test
    public fun contentRectCenters() {
        val rect = DpAdaptiveLayout.contentRect(MtSize(1600.0, 900.0))
        assertTrue(rect.width <= 1440.0)
        assertEquals((1600.0 - rect.width) / 2.0, rect.left, 0.001)
    }

    @Test
    public fun gridColumnsResponsive() {
        assertEquals(1, DpAdaptiveLayout.gridColumns(MtSize(360.0, 800.0)))
        assertTrue(DpAdaptiveLayout.gridColumns(MtSize(1280.0, 800.0)) >= 4)
    }

    @Test
    public fun densityConversions() {
        val density = DpDensity.fromDpi(320)
        assertEquals(2.0, density.density)
        assertEquals(100, density.dpToPx(50.0))
        assertEquals(50.0, density.pxToDp(100))
        assertEquals(0.5, density.hairlineDp)
    }

    @Test
    public fun motionPreferencesReduced() {
        assertEquals(80L, DpMotionPreferences.effectiveDuration(300L, reducedMotion = true))
        assertEquals(0L, DpMotionPreferences.effectiveDuration(300L, reducedMotion = true, allowFade = false))
        assertEquals(150L, DpMotionPreferences.effectiveDuration(300L, reducedMotion = false, batterySaver = true))
    }

    @Test
    public fun tokenDefault_space_md() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.resolve("space.md", DpThemeVariant()) != null)
    }

    @Test
    public fun tokenDefault_space_lg() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.resolve("space.lg", DpThemeVariant()) != null)
    }

    @Test
    public fun tokenDefault_radius_md() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.resolve("radius.md", DpThemeVariant()) != null)
    }

    @Test
    public fun tokenDefault_radius_pill() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.resolve("radius.pill", DpThemeVariant()) != null)
    }

    @Test
    public fun tokenDefault_duration_fast() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.resolve("duration.fast", DpThemeVariant()) != null)
    }

    @Test
    public fun tokenDefault_opacity_scrim() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.resolve("opacity.scrim", DpThemeVariant()) != null)
    }

    @Test
    public fun tokenDefault_elevation_level3() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.resolve("elevation.level3", DpThemeVariant()) != null)
    }

    @Test
    public fun semanticsRoleButton() {
        val role = DpSemanticsRole.Button
        assertTrue(role.name.isNotEmpty())
        assertEquals(
            role.isInteractive,
            role.isFocusableByDefault ||
                role == DpSemanticsRole.Heading ||
                role == DpSemanticsRole.Dialog ||
                role == DpSemanticsRole.Tab,
        )
    }

    @Test
    public fun semanticsRoleCheckbox() {
        val role = DpSemanticsRole.Checkbox
        assertTrue(role.name.isNotEmpty())
        assertEquals(
            role.isInteractive,
            role.isFocusableByDefault ||
                role == DpSemanticsRole.Heading ||
                role == DpSemanticsRole.Dialog ||
                role == DpSemanticsRole.Tab,
        )
    }

    @Test
    public fun semanticsRoleSlider() {
        val role = DpSemanticsRole.Slider
        assertTrue(role.name.isNotEmpty())
        assertEquals(
            role.isInteractive,
            role.isFocusableByDefault ||
                role == DpSemanticsRole.Heading ||
                role == DpSemanticsRole.Dialog ||
                role == DpSemanticsRole.Tab,
        )
    }

    @Test
    public fun semanticsRoleHeading() {
        val role = DpSemanticsRole.Heading
        assertTrue(role.name.isNotEmpty())
        assertEquals(false, role.isInteractive)
    }

    @Test
    public fun semanticsRoleDialog() {
        val role = DpSemanticsRole.Dialog
        assertTrue(role.name.isNotEmpty())
        assertEquals(false, role.isInteractive)
    }

    @Test
    public fun semanticsRoleTab() {
        val role = DpSemanticsRole.Tab
        assertTrue(role.name.isNotEmpty())
        assertEquals(
            role.isInteractive,
            role.isFocusableByDefault ||
                role == DpSemanticsRole.Heading ||
                role == DpSemanticsRole.Dialog ||
                role == DpSemanticsRole.Tab,
        )
    }

    @Test
    public fun semanticsActionClick() {
        assertEquals("Click", DpSemanticsAction.Click.name)
    }

    @Test
    public fun semanticsActionIncrement() {
        assertEquals("Increment", DpSemanticsAction.Increment.name)
    }

    @Test
    public fun semanticsActionExpand() {
        assertEquals("Expand", DpSemanticsAction.Expand.name)
    }

    @Test
    public fun semanticsActionDismiss() {
        assertEquals("Dismiss", DpSemanticsAction.Dismiss.name)
    }

    @Test
    public fun semanticsActionSetText() {
        assertEquals("SetText", DpSemanticsAction.SetText.name)
    }
}
