package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

public class DpChartDeepTest {
    @Test
    public fun niceTicksCoverRange() {
        val ticks = DpChartGeometry.niceTicks(0.0, 97.0, 5)
        assertEquals(0.0, ticks.first())
        assertTrue(ticks.last() >= 97.0)
        assertTrue(ticks.size in 4..8)
    }

    @Test
    public fun niceTicksStepIsNice() {
        val ticks = DpChartGeometry.niceTicks(3.0, 48.0, 5)
        val step = ticks[1] - ticks[0]
        assertTrue(step == 5.0 || step == 10.0 || step == 20.0)
    }

    @Test
    public fun linearScaleMapInvert() {
        val scale = DpChartGeometry.LinearScale(0.0, 100.0, 200.0, 0.0)
        assertEquals(100.0, scale.map(50.0))
        assertEquals(50.0, scale.invert(100.0))
    }

    @Test
    public fun logScaleDecades() {
        val scale = DpChartGeometry.LogScale(1.0, 1000.0, 0.0, 300.0)
        assertEquals(100.0, scale.map(10.0), 0.001)
        assertEquals(200.0, scale.map(100.0), 0.001)
        assertEquals(listOf(1.0, 10.0, 100.0, 1000.0), scale.ticks())
    }

    @Test
    public fun groupedBarsGeometry() {
        val plot = MtRect(0.0, 0.0, 400.0, 200.0)
        val bars = DpChartGeometry.groupedBars(listOf(listOf(50.0, 100.0), listOf(25.0, 75.0)), plot, 100.0)
        assertEquals(2, bars.size)
        assertEquals(100.0, bars[0][0].height, 0.001)
        assertEquals(200.0, bars[0][1].height, 0.001)
        assertTrue(bars[1][0].left > bars[0][0].left)
    }

    @Test
    public fun stackedBarsStack() {
        val plot = MtRect(0.0, 0.0, 200.0, 200.0)
        val bars = DpChartGeometry.stackedBars(listOf(listOf(50.0), listOf(50.0)), plot, 100.0)
        assertEquals(200.0, bars[0][0].bottom)
        assertEquals(100.0, bars[1][0].bottom, 0.001)
        assertEquals(0.0, bars[1][0].top, 0.001)
    }

    @Test
    public fun linePointsMap() {
        val points = DpChartGeometry.linePoints(listOf(0.0, 50.0, 100.0), MtRect(0.0, 0.0, 200.0, 100.0))
        assertEquals(MtOffset(0.0, 100.0), points[0])
        assertEquals(MtOffset(100.0, 50.0), points[1])
        assertEquals(MtOffset(200.0, 0.0), points[2])
    }

    @Test
    public fun downsampleKeepsPeaks() {
        val values = (0 until 1000).map { if (it == 500) 100.0 else 1.0 }
        val sampled = DpChartGeometry.downsample(values, 50)
        assertTrue(sampled.size <= 60)
        assertTrue(sampled.contains(100.0))
    }

    @Test
    public fun pieSlicesSumToCircle() {
        val slices = DpChartGeometry.pieSlices(listOf(1.0, 1.0, 2.0))
        assertEquals(3, slices.size)
        assertEquals(2.0 * kotlin.math.PI, slices.sumOf { it.second }, 0.001)
        assertEquals(kotlin.math.PI, slices[2].second, 0.001)
    }
}
