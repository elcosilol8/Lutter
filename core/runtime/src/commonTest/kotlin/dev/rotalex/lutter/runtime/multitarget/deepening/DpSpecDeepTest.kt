package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpSpecDeepTest {
    @Test
    public fun curveQuadIn() {
        val curve = DpCurve.QuadIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveQuadOut() {
        val curve = DpCurve.QuadOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveCubicIn() {
        val curve = DpCurve.CubicIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveCubicOut() {
        val curve = DpCurve.CubicOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveQuartIn() {
        val curve = DpCurve.QuartIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveSineIn() {
        val curve = DpCurve.SineIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveSineOut() {
        val curve = DpCurve.SineOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveSineInOut() {
        val curve = DpCurve.SineInOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveExpoIn() {
        val curve = DpCurve.ExpoIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveExpoOut() {
        val curve = DpCurve.ExpoOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveCircIn() {
        val curve = DpCurve.CircIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveCircOut() {
        val curve = DpCurve.CircOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveBackIn() {
        val curve = DpCurve.BackIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveBackOut() {
        val curve = DpCurve.BackOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveSqrt() {
        val curve = DpCurve.Sqrt
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveSquareRootInverted() {
        val curve = DpCurve.SquareRootInverted
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveLog() {
        val curve = DpCurve.Log
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveSmooth() {
        val curve = DpCurve.Smooth
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveSmoother() {
        val curve = DpCurve.Smoother
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveDecelerate() {
        val curve = DpCurve.Decelerate
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveAccelerateDecelerate() {
        val curve = DpCurve.AccelerateDecelerate
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveAnticipate() {
        val curve = DpCurve.Anticipate
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveOvershoot() {
        val curve = DpCurve.Overshoot
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveBounceOut() {
        val curve = DpCurve.BounceOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveElasticOut() {
        val curve = DpCurve.ElasticOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveElasticIn() {
        val curve = DpCurve.ElasticIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveQuintIn() {
        val curve = DpCurve.QuintIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveQuintOut() {
        val curve = DpCurve.QuintOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveQuadInOut() {
        val curve = DpCurve.QuadInOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveCubicInOut() {
        val curve = DpCurve.CubicInOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveQuartInOut() {
        val curve = DpCurve.QuartInOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveExpoInOut() {
        val curve = DpCurve.ExpoInOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveCircInOut() {
        val curve = DpCurve.CircInOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveBackInOut() {
        val curve = DpCurve.BackInOut
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveFastOutSlowIn() {
        val curve = DpCurve.FastOutSlowIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveLinearOutSlowIn() {
        val curve = DpCurve.LinearOutSlowIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveFastOutLinearIn() {
        val curve = DpCurve.FastOutLinearIn
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveEmphasized() {
        val curve = DpCurve.Emphasized
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveStandard() {
        val curve = DpCurve.Standard
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveDecelerated() {
        val curve = DpCurve.Decelerated
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun curveAccelerated() {
        val curve = DpCurve.Accelerated
        assertEquals(0.0, curve.transform(0.0))
        assertEquals(1.0, curve.transform(1.0))
        val mid = curve.transform(0.5)
        assertTrue(mid > -0.6 && mid < 1.6, curve.name + " mid=" + mid)
        assertTrue(curve.peak() >= 0.99)
        assertTrue(curve.trough() <= 0.01)
    }

    @Test
    public fun springPresetGentle() {
        val spring = DpSpringPresets.gentle
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetWobbly() {
        val spring = DpSpringPresets.wobbly
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetStiff() {
        val spring = DpSpringPresets.stiff
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetSlow() {
        val spring = DpSpringPresets.slow
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetMolasses() {
        val spring = DpSpringPresets.molasses
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetSnappy() {
        val spring = DpSpringPresets.snappy
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetBouncy() {
        val spring = DpSpringPresets.bouncy
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetNoBounce() {
        val spring = DpSpringPresets.noBounce
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetLowBounce() {
        val spring = DpSpringPresets.lowBounce
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetMediumBounce() {
        val spring = DpSpringPresets.mediumBounce
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetHighBounce() {
        val spring = DpSpringPresets.highBounce
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetMaterialStandard() {
        val spring = DpSpringPresets.materialStandard
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetMaterialEmphasized() {
        val spring = DpSpringPresets.materialEmphasized
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetIosDefault() {
        val spring = DpSpringPresets.iosDefault
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetIosSnappy() {
        val spring = DpSpringPresets.iosSnappy
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetDrawerSpring() {
        val spring = DpSpringPresets.drawerSpring
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetSheetSpring() {
        val spring = DpSpringPresets.sheetSpring
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetToggleSpring() {
        val spring = DpSpringPresets.toggleSpring
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetScrollSpring() {
        val spring = DpSpringPresets.scrollSpring
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun springPresetOvershootSoft() {
        val spring = DpSpringPresets.overshootSoft
        assertEquals(0.0, spring.positionAt(0.0, 100.0, 0.0, 0.0))
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 5.0), 0.5)
        assertTrue(spring.settleTime(0.0, 100.0) < 10.0)
    }

    @Test
    public fun transitionPresetPush() {
        val spec = DpNavTransitions.push
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetPop() {
        val spec = DpNavTransitions.pop
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetFade() {
        val spec = DpNavTransitions.fade
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetFadeThrough() {
        val spec = DpNavTransitions.fadeThrough
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetSharedAxisX() {
        val spec = DpNavTransitions.sharedAxisX
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetSharedAxisY() {
        val spec = DpNavTransitions.sharedAxisY
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetSharedAxisZ() {
        val spec = DpNavTransitions.sharedAxisZ
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetModal() {
        val spec = DpNavTransitions.modal
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetModalDismiss() {
        val spec = DpNavTransitions.modalDismiss
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetTabSwitch() {
        val spec = DpNavTransitions.tabSwitch
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetSlideUp() {
        val spec = DpNavTransitions.slideUp
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetSlideDown() {
        val spec = DpNavTransitions.slideDown
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetZoomIn() {
        val spec = DpNavTransitions.zoomIn
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetZoomOut() {
        val spec = DpNavTransitions.zoomOut
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetDrawer() {
        val spec = DpNavTransitions.drawer
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetBottomSheet() {
        val spec = DpNavTransitions.bottomSheet
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetSnackbar() {
        val spec = DpNavTransitions.snackbar
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetDialog() {
        val spec = DpNavTransitions.dialog
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetHeroExpand() {
        val spec = DpNavTransitions.heroExpand
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun transitionPresetCardFlip() {
        val spec = DpNavTransitions.cardFlip
        assertTrue(spec.durationMs > 0L)
        val start = DpTransitionSampler.enterFrame(spec, 0L)
        val end = DpTransitionSampler.enterFrame(spec, spec.durationMs)
        assertEquals(0.0, end.offsetXFraction, 0.001)
        assertEquals(1.0, end.alpha, 0.001)
        assertEquals(1.0, end.scale, 0.001)
        assertTrue(start.progress == 0.0)
    }

    @Test
    public fun validatorRequiredText() {
        assertTrue(DpValidators.requiredText.validate("") != null)
        assertNull(DpValidators.requiredText.validate("x"))
    }

    @Test
    public fun validatorMinLength3() {
        assertTrue(DpValidators.minLength3.validate("ab") != null)
        assertNull(DpValidators.minLength3.validate("abc"))
    }

    @Test
    public fun validatorMaxLength50() {
        assertTrue(DpValidators.maxLength50.validate("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx") != null)
        assertNull(DpValidators.maxLength50.validate("short"))
    }

    @Test
    public fun validatorEmailLike() {
        assertTrue(DpValidators.emailLike.validate("nope") != null)
        assertNull(DpValidators.emailLike.validate("a@b.co"))
    }

    @Test
    public fun validatorUrlLike() {
        assertTrue(DpValidators.urlLike.validate("example.com") != null)
        assertNull(DpValidators.urlLike.validate("https://example.com"))
    }

    @Test
    public fun validatorAlphaNumeric() {
        assertTrue(DpValidators.alphaNumeric.validate("a b") != null)
        assertNull(DpValidators.alphaNumeric.validate("abc123"))
    }

    @Test
    public fun validatorNoSpaces() {
        assertTrue(DpValidators.noSpaces.validate("a b") != null)
        assertNull(DpValidators.noSpaces.validate("ab"))
    }

    @Test
    public fun validatorSlugLike() {
        assertTrue(DpValidators.slugLike.validate("Hello") != null)
        assertNull(DpValidators.slugLike.validate("hello-1"))
    }

    @Test
    public fun validatorHexColorLike() {
        assertTrue(DpValidators.hexColorLike.validate("red") != null)
        assertNull(DpValidators.hexColorLike.validate("#FF0000"))
    }

    @Test
    public fun validatorPositiveNumber() {
        assertTrue(DpValidators.positiveNumber.validate(-1.0) != null)
        assertNull(DpValidators.positiveNumber.validate(1.0))
    }

    @Test
    public fun validatorNonNegative() {
        assertTrue(DpValidators.nonNegative.validate(-0.5) != null)
        assertNull(DpValidators.nonNegative.validate(0.0))
    }

    @Test
    public fun validatorUnitInterval() {
        assertTrue(DpValidators.unitInterval.validate(1.5) != null)
        assertNull(DpValidators.unitInterval.validate(0.5))
    }

    @Test
    public fun validatorPercentRange() {
        assertTrue(DpValidators.percentRange.validate(101.0) != null)
        assertNull(DpValidators.percentRange.validate(50.0))
    }

    @Test
    public fun validatorWholeNumber() {
        assertTrue(DpValidators.wholeNumber.validate(1.5) != null)
        assertNull(DpValidators.wholeNumber.validate(2.0))
    }

    @Test
    public fun blendModeNormal() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Normal)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeMultiply() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Multiply)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeScreen() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Screen)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeOverlay() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Overlay)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeDarken() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Darken)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeLighten() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Lighten)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeDifference() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Difference)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeExclusion() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.Exclusion)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeColorDodge() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.ColorDodge)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeColorBurn() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.ColorBurn)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeHardLight() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.HardLight)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun blendModeSoftLight() {
        val fg = MtColor(255, 200, 100, 50)
        val bg = MtColor(255, 50, 100, 200)
        val result = DpBlending.blend(fg, bg, DpBlendMode.SoftLight)
        assertTrue(result.red in 0..255)
        assertTrue(result.green in 0..255)
        assertTrue(result.blue in 0..255)
    }

    @Test
    public fun tableSolverContentWidths() {
        val cells =
            listOf(
                DpTableSolver.Cell("a", 0, 0, minWidth = 40.0, maxWidth = 80.0, maxHeight = 20.0),
                DpTableSolver.Cell("b", 0, 1, minWidth = 30.0, maxWidth = 60.0, maxHeight = 20.0),
                DpTableSolver.Cell("c", 1, 0, columnSpan = 2, minWidth = 100.0, maxWidth = 160.0, maxHeight = 20.0),
            )
        val result = DpTableSolver.solve(cells)
        assertEquals(90.0, result.columnWidths[0])
        assertEquals(70.0, result.columnWidths[1])
        assertEquals(160.0, result.rects["c"]!!.width)
    }

    @Test
    public fun tableSolverShrinksToFit() {
        val cells =
            listOf(
                DpTableSolver.Cell("a", 0, 0, minWidth = 40.0, maxWidth = 100.0, maxHeight = 20.0),
                DpTableSolver.Cell("b", 0, 1, minWidth = 40.0, maxWidth = 100.0, maxHeight = 20.0),
            )
        val result = DpTableSolver.solve(cells, availableWidth = 120.0)
        assertEquals(120.0, result.columnWidths.sum(), 0.001)
    }

    @Test
    public fun masonryShortestColumn() {
        val items =
            listOf(
                DpMasonrySolver.Item("a", 100.0),
                DpMasonrySolver.Item("b", 50.0),
                DpMasonrySolver.Item("c", 80.0),
                DpMasonrySolver.Item("d", 30.0),
            )
        val placements = DpMasonrySolver.solve(items, columnCount = 2, width = 208.0, gap = 8.0)
        assertEquals(0, placements[0].column)
        assertEquals(1, placements[1].column)
        assertEquals(1, placements[2].column)
        assertEquals(0, placements[3].column)
    }

    @Test
    public fun radialCircleCenters() {
        val centers =
            DpRadialSolver.circleCenters(
                4,
                dev.rotalex.lutter.runtime.multitarget.MtOffset(
                    100.0,
                    100.0,
                ),
                50.0,
            )
        assertEquals(4, centers.size)
        assertEquals(100.0, centers[0].x, 0.001)
        assertEquals(50.0, centers[0].y, 0.001)
        assertEquals(150.0, centers[1].x, 0.001)
    }

    @Test
    public fun cubicSegmentEndpointsAndSplit() {
        val segment =
            DpCubicSegment(
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(0.0, 0.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(0.0, 100.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(100.0, 100.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(100.0, 0.0),
            )
        assertEquals(segment.from, segment.pointAt(0.0))
        assertEquals(segment.to, segment.pointAt(1.0))
        val (first, second) = segment.split(0.5)
        assertEquals(first.to, second.from)
        assertTrue(segment.length() > 100.0)
    }

    @Test
    public fun pathMotionConstantSpeed() {
        val path =
            DpPathMotion.throughPoints(
                listOf(
                    dev.rotalex.lutter.runtime.multitarget
                        .MtOffset(0.0, 0.0),
                    dev.rotalex.lutter.runtime.multitarget
                        .MtOffset(100.0, 0.0),
                    dev.rotalex.lutter.runtime.multitarget
                        .MtOffset(200.0, 0.0),
                ),
            )
        assertEquals(200.0, path.totalLength, 1.0)
        assertEquals(100.0, path.pointAtFraction(0.5).x, 2.0)
    }

    @Test
    public fun polygonAreaCentroidContains() {
        val square =
            listOf(
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(0.0, 0.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(10.0, 0.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(10.0, 10.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(0.0, 10.0),
            )
        assertEquals(100.0, DpPolygon.area(square))
        assertEquals(
            dev.rotalex.lutter.runtime.multitarget
                .MtOffset(5.0, 5.0),
            DpPolygon.centroid(square),
        )
        assertTrue(
            DpPolygon.contains(
                square,
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(5.0, 5.0),
            ),
        )
        assertFalse(
            DpPolygon.contains(
                square,
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(15.0, 5.0),
            ),
        )
    }

    @Test
    public fun polygonClipToRect() {
        val square =
            listOf(
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(0.0, 0.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(20.0, 0.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(20.0, 20.0),
                dev.rotalex.lutter.runtime.multitarget
                    .MtOffset(0.0, 20.0),
            )
        val clipped =
            DpPolygon.clipToRect(
                square,
                dev.rotalex.lutter.runtime.multitarget
                    .MtRect(0.0, 0.0, 10.0, 10.0),
            )
        assertEquals(100.0, DpPolygon.area(clipped), 0.001)
    }

    @Test
    public fun stateMachineTransitionsAndGuards() {
        var allowed = false
        val machine = DpStateMachine("door", "closed")
        machine.on("closed", "open", "open", guard = { allowed })
        machine.on("open", "close", "closed")
        assertNull(machine.fire("open"))
        assertEquals("closed", machine.state)
        allowed = true
        assertEquals("open", machine.fire("open"))
        assertEquals("closed", machine.fire("close"))
        assertEquals(2, machine.history().size)
    }

    @Test
    public fun stateMachineReachability() {
        val machine = DpStateMachine("m", "a")
        machine.on("a", "go", "b")
        machine.on("b", "go", "c")
        assertEquals(setOf("a", "b", "c"), machine.reachableStates())
        assertEquals(setOf("c"), machine.terminalStates())
    }

    @Test
    public fun lruCacheEvictionOrder() {
        val cache = DpLruCache<String, Int>(capacity = 2)
        cache.put("a", 1)
        cache.put("b", 2)
        assertEquals(1, cache.get("a"))
        cache.put("c", 3)
        assertNull(cache.get("b"))
        assertEquals(1, cache.get("a"))
        assertEquals(1, cache.evictions)
    }

    @Test
    public fun lruCacheTtlExpiry() {
        val cache = DpLruCache<String, Int>(capacity = 4, ttlMs = 1000L)
        cache.put("a", 1, nowMs = 0L)
        assertEquals(1, cache.get("a", nowMs = 500L))
        assertNull(cache.get("a", nowMs = 2000L))
    }

    @Test
    public fun rateLimiterTokenBucket() {
        val limiter = DpRateLimiter(capacity = 2.0, refillPerSecond = 1.0)
        assertTrue(limiter.tryAcquire(0L))
        assertTrue(limiter.tryAcquire(0L))
        assertFalse(limiter.tryAcquire(0L))
        assertTrue(limiter.tryAcquire(1000L))
    }

    @Test
    public fun debouncerDueAfterDelay() {
        val debouncer = DpDebouncer(delayMs = 300L)
        debouncer.call(0L)
        assertFalse(debouncer.isDue(200L))
        debouncer.call(200L)
        assertFalse(debouncer.isDue(400L))
        assertTrue(debouncer.consumeIfDue(500L))
        assertFalse(debouncer.isDue(1000L))
    }
}
