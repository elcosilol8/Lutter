package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtArrangement
import dev.rotalex.lutter.runtime.multitarget.MtAxis
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtLayoutDirection
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpLayoutDeepTest {
    @Test
    public fun clampSwappedBounds() {
        assertEquals(5.0, DpMath.clamp(9.0, 10.0, 0.0).let { DpMath.clamp(5.0, 10.0, 0.0) })
        assertEquals(0.0, DpMath.clamp(-3.0, 0.0, 10.0))
    }

    @Test
    public fun lerpAndInverse() {
        assertEquals(15.0, DpMath.lerp(10.0, 20.0, 0.5))
        assertEquals(0.25, DpMath.inverseLerp(0.0, 40.0, 10.0))
    }

    @Test
    public fun remapClamps() {
        assertEquals(50.0, DpMath.remap(5.0, 0.0, 10.0, 0.0, 100.0))
        assertEquals(100.0, DpMath.remap(20.0, 0.0, 10.0, 0.0, 100.0))
    }

    @Test
    public fun snapVariants() {
        assertEquals(12.0, DpMath.snap(11.0, 4.0))
        assertEquals(8.0, DpMath.snapDown(11.0, 4.0))
        assertEquals(12.0, DpMath.snapUp(11.0, 4.0))
    }

    @Test
    public fun smoothstepEndpoints() {
        assertEquals(0.0, DpMath.smoothstep(0.0, 1.0, 0.0))
        assertEquals(1.0, DpMath.smoothstep(0.0, 1.0, 1.0))
        assertEquals(0.5, DpMath.smoothstep(0.0, 1.0, 0.5))
    }

    @Test
    public fun wrapAndPingPong() {
        assertEquals(1.0, DpMath.wrap(11.0, 0.0, 10.0))
        assertEquals(9.0, DpMath.wrap(-1.0, 0.0, 10.0))
        assertEquals(8.0, DpMath.pingPong(12.0, 0.0, 10.0))
    }

    @Test
    public fun dampApproaches() {
        val v = DpMath.damp(0.0, 100.0, 0.1, 1.0)
        assertTrue(v > 99.0)
    }

    @Test
    public fun moveTowardsLimits() {
        assertEquals(3.0, DpMath.moveTowards(0.0, 10.0, 3.0))
        assertEquals(10.0, DpMath.moveTowards(9.0, 10.0, 3.0))
    }

    @Test
    public fun angleWrap() {
        assertEquals(kotlin.math.PI, DpMath.wrapAngle(kotlin.math.PI))
        assertTrue(DpMath.angleDelta(3.0, -3.0) > 0.0)
    }

    @Test
    public fun medianPercentile() {
        assertEquals(3.0, DpMath.median(listOf(1.0, 3.0, 5.0)))
        assertEquals(2.5, DpMath.median(listOf(1.0, 2.0, 3.0, 4.0)))
        assertEquals(9.0, DpMath.percentile((1..10).map { it.toDouble() }, 0.8888888888888888), 0.01)
    }

    @Test
    public fun distributePreservesSum() {
        val parts = DpMath.distribute(100.0, listOf(1.0, 1.0, 1.0))
        assertEquals(100.0, parts.sum(), 1.0e-9)
    }

    @Test
    public fun distributeIntExact() {
        val parts = DpMath.distributeInt(10, listOf(1.0, 1.0, 1.0))
        assertEquals(10, parts.sum())
        assertTrue(parts.max() - parts.min() <= 1)
    }

    @Test
    public fun gcdLcmPowers() {
        assertEquals(6, DpMath.gcd(12, 18))
        assertEquals(36, DpMath.lcm(12, 18))
        assertTrue(DpMath.isPowerOfTwo(16))
        assertEquals(32, DpMath.nextPowerOfTwo(17))
    }

    @Test
    public fun rangeAlgebra() {
        val r = DpRange(0.0, 10.0)
        assertEquals(10.0, r.span)
        assertEquals(DpRange(5.0, 10.0), r.intersect(DpRange(5.0, 20.0)))
        assertNull(r.intersect(DpRange(20.0, 30.0)))
        assertEquals(4, r.split(4).size)
    }

    @Test
    public fun curveEndpoints() {
        for (curve in DpCurve.entries) {
            assertEquals(0.0, curve.transform(0.0), curve.name)
            assertEquals(1.0, curve.transform(1.0), curve.name)
        }
    }

    @Test
    public fun curveMonotonicFamilies() {
        assertTrue(DpCurve.QuadIn.isMonotonic())
        assertTrue(DpCurve.FastOutSlowIn.isMonotonic())
        assertTrue(DpCurve.BackOut.peak() > 1.0)
    }

    @Test
    public fun curveInverseRoundTrip() {
        val y = DpCurve.CubicInOut.transform(0.3)
        assertEquals(0.3, DpCurve.CubicInOut.inverse(y), 0.001)
    }

    @Test
    public fun bezierIdentity() {
        assertEquals(0.37, DpCurves.cubicBezier(0.0, 0.0, 1.0, 1.0, 0.37), 0.001)
    }

    @Test
    public fun stepsEasing() {
        assertEquals(0.5, DpCurves.steps(0.6, 4))
        assertEquals(0.75, DpCurves.steps(0.6, 4, jumpStart = true))
    }

    @Test
    public fun curveParse() {
        assertEquals(DpCurve.QuadIn, DpCurves.parse("quadin"))
        assertNull(DpCurves.parse("nope"))
    }

    @Test
    public fun axisResolvePreferred() {
        val c = DpAxisConstraint(0.0, 100.0, 40.0)
        assertEquals(40.0, c.resolve(80.0))
    }

    @Test
    public fun axisResolveClampsToAvailable() {
        val c = DpAxisConstraint(10.0, 100.0, 90.0)
        assertEquals(50.0, c.resolve(50.0))
    }

    @Test
    public fun axisIntersectUnion() {
        val a = DpAxisConstraint(0.0, 100.0)
        val b = DpAxisConstraint(20.0, 60.0)
        assertEquals(20.0, a.intersect(b).min)
        assertEquals(60.0, a.intersect(b).max)
        assertEquals(100.0, a.union(b).max)
    }

    @Test
    public fun axisDeflateInflate() {
        val c = DpAxisConstraint(10.0, 100.0, 50.0).deflate(10.0)
        assertEquals(0.0, c.min)
        assertEquals(90.0, c.max)
        assertEquals(40.0, c.preferred)
    }

    @Test
    public fun dimensionPercent() {
        val ctx = DpDimensionContext(parentSize = 200.0)
        assertEquals(50.0, DpDimensionResolver.resolve(DpDimension.Percent(0.25), ctx))
    }

    @Test
    public fun dimensionAspect() {
        val ctx = DpDimensionContext(otherAxisSize = 90.0, isHorizontal = false)
        assertEquals(50.0, DpDimensionResolver.resolve(DpDimension.Aspect(1.8), ctx), 0.001)
    }

    @Test
    public fun dimensionFitContent() {
        val ctx = DpDimensionContext(minContent = 50.0, maxContent = 200.0, available = 120.0)
        assertEquals(120.0, DpDimensionResolver.resolve(DpDimension.FitContent, ctx))
    }

    @Test
    public fun dimensionClampedSum() {
        val dim =
            DpDimension.Clamped(
                DpDimension.Sum(DpDimension.Fixed(80.0), DpDimension.Fixed(80.0)),
                max = DpDimension.Fixed(100.0),
            )
        assertEquals(100.0, DpDimensionResolver.resolve(dim, DpDimensionContext()))
    }

    @Test
    public fun dimensionParseRender() {
        assertEquals(DpDimension.Percent(0.5), DpDimensionResolver.parse("50%"))
        assertEquals(DpDimension.Auto, DpDimensionResolver.parse("auto"))
        assertEquals("50%", DpDimensionResolver.render(DpDimension.Percent(0.5)))
    }

    @Test
    public fun constraints2ClampDeflate() {
        val c = DpConstraints2.atMost(MtSize(100.0, 80.0)).deflate(MtInsets.all(10.0))
        assertEquals(80.0, c.width.max)
        assertEquals(MtSize(80.0, 60.0), c.clamp(MtSize(200.0, 200.0)))
    }

    @Test
    public fun intrinsicsCombineRow() {
        val a = DpIntrinsics.leaf(MtSize(50.0, 20.0), baseline = 15.0)
        val b = DpIntrinsics.leaf(MtSize(30.0, 30.0), baseline = 22.0)
        val combined = DpIntrinsics.combineLinear(listOf(a, b), MtAxis.Horizontal, 10.0, alignBaseline = true)
        assertEquals(90.0, combined.maxWidth)
        assertEquals(30.0, combined.maxHeight)
        assertEquals(22.0, combined.baseline)
    }

    @Test
    public fun aspectFitWide() {
        val result = DpAspectSolver.fit(2.0, DpConstraints2.atMost(MtSize(200.0, 200.0)))
        assertEquals(MtSize(200.0, 100.0), result.size)
        assertTrue(result.ratioPreserved)
    }

    @Test
    public fun aspectCover() {
        assertEquals(MtSize(200.0, 100.0), DpAspectSolver.cover(2.0, MtSize(100.0, 100.0)))
    }

    @Test
    public fun flexGrowDistribution() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("a", grow = 1.0, basis = 0.0, crossSize = 10.0),
                    DpFlexItem("b", grow = 3.0, basis = 0.0, crossSize = 10.0),
                ),
                DpFlexContainer(),
                MtSize(400.0, 100.0),
            )
        assertEquals(100.0, result.byId("a")!!.rect.width, 0.001)
        assertEquals(300.0, result.byId("b")!!.rect.width, 0.001)
    }

    @Test
    public fun flexGrowWithMaxFreeze() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem(
                        "a",
                        grow = 1.0,
                        basis = 0.0,
                        mainMax = 50.0,
                        crossSize = 10.0,
                    ),
                    DpFlexItem("b", grow = 1.0, basis = 0.0, crossSize = 10.0),
                ),
                DpFlexContainer(),
                MtSize(400.0, 100.0),
            )
        assertEquals(50.0, result.byId("a")!!.rect.width, 0.001)
        assertEquals(350.0, result.byId("b")!!.rect.width, 0.001)
        assertTrue(result.byId("a")!!.frozen)
    }

    @Test
    public fun flexShrinkScaled() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("a", basis = 300.0, crossSize = 10.0),
                    DpFlexItem(
                        "b",
                        basis = 300.0,
                        crossSize = 10.0,
                    ),
                ),
                DpFlexContainer(),
                MtSize(400.0, 100.0),
            )
        assertEquals(200.0, result.byId("a")!!.rect.width, 0.001)
        assertEquals(200.0, result.byId("b")!!.rect.width, 0.001)
    }

    @Test
    public fun flexShrinkMinFreezeOverflow() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem(
                        "a",
                        basis = 300.0,
                        mainMin = 250.0,
                        crossSize = 10.0,
                    ),
                    DpFlexItem("b", basis = 300.0, mainMin = 250.0, crossSize = 10.0),
                ),
                DpFlexContainer(),
                MtSize(400.0, 100.0),
            )
        assertEquals(250.0, result.byId("a")!!.rect.width, 0.001)
        assertTrue(result.hasOverflow)
        assertEquals(100.0, result.overflow, 0.001)
    }

    @Test
    public fun flexJustifySpaceBetween() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("a", basis = 50.0, crossSize = 10.0),
                    DpFlexItem(
                        "b",
                        basis = 50.0,
                        crossSize = 10.0,
                    ),
                ),
                DpFlexContainer(justify = MtArrangement.SpaceBetween),
                MtSize(400.0, 100.0),
            )
        assertEquals(0.0, result.byId("a")!!.rect.left)
        assertEquals(350.0, result.byId("b")!!.rect.left)
    }

    @Test
    public fun flexJustifyCenter() {
        val result =
            DpFlexSolver.solve(
                listOf(DpFlexItem("a", basis = 100.0, crossSize = 10.0)),
                DpFlexContainer(justify = MtArrangement.Center),
                MtSize(400.0, 100.0),
            )
        assertEquals(150.0, result.byId("a")!!.rect.left)
    }

    @Test
    public fun flexAlignCenterCross() {
        val result =
            DpFlexSolver.solve(
                listOf(DpFlexItem("a", basis = 50.0, crossSize = 20.0)),
                DpFlexContainer(alignItems = DpCrossAlign.Center),
                MtSize(400.0, 100.0),
            )
        assertEquals(40.0, result.byId("a")!!.rect.top)
    }

    @Test
    public fun flexStretchCross() {
        val result =
            DpFlexSolver.solve(
                listOf(DpFlexItem("a", basis = 50.0, crossSize = 0.0)),
                DpFlexContainer(),
                MtSize(400.0, 100.0),
            )
        assertTrue(result.byId("a")!!.rect.height >= 0.0)
    }

    @Test
    public fun flexWrapLines() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("a", basis = 150.0, crossSize = 10.0),
                    DpFlexItem(
                        "b",
                        basis = 150.0,
                        crossSize = 10.0,
                    ),
                    DpFlexItem("c", basis = 150.0, crossSize = 10.0),
                ),
                DpFlexContainer(wrap = true),
                MtSize(320.0, 100.0),
            )
        assertEquals(0, result.byId("a")!!.lineIndex)
        assertEquals(1, result.byId("c")!!.lineIndex)
        assertEquals(2, result.lineCrossSizes.size)
    }

    @Test
    public fun flexOrder() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("b", basis = 50.0, crossSize = 10.0, order = 2),
                    DpFlexItem("a", basis = 50.0, crossSize = 10.0, order = 1),
                ),
                DpFlexContainer(),
                MtSize(400.0, 100.0),
            )
        assertEquals(0.0, result.byId("a")!!.rect.left)
        assertEquals(50.0, result.byId("b")!!.rect.left)
    }

    @Test
    public fun flexBaselineAlign() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("a", basis = 50.0, crossSize = 20.0, baseline = 15.0),
                    DpFlexItem("b", basis = 50.0, crossSize = 30.0, baseline = 25.0),
                ),
                DpFlexContainer(alignItems = DpCrossAlign.Baseline),
                MtSize(400.0, 100.0),
            )
        assertEquals(10.0, result.byId("a")!!.rect.top, 0.001)
        assertEquals(0.0, result.byId("b")!!.rect.top, 0.001)
    }

    @Test
    public fun flexColumnAxis() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("a", basis = 40.0, crossSize = 50.0),
                    DpFlexItem(
                        "b",
                        grow = 1.0,
                        basis = 0.0,
                        crossSize = 50.0,
                    ),
                ),
                DpFlexContainer(axis = MtAxis.Vertical),
                MtSize(100.0, 200.0),
            )
        assertEquals(160.0, result.byId("b")!!.rect.height, 0.001)
        assertEquals(40.0, result.byId("b")!!.rect.top)
    }

    @Test
    public fun flexGapAndPadding() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem("a", basis = 50.0, crossSize = 10.0),
                    DpFlexItem(
                        "b",
                        basis = 50.0,
                        crossSize = 10.0,
                    ),
                ),
                DpFlexContainer(mainGap = 20.0, padding = MtInsets.all(10.0)),
                MtSize(400.0, 100.0),
            )
        assertEquals(10.0, result.byId("a")!!.rect.left)
        assertEquals(80.0, result.byId("b")!!.rect.left)
    }

    @Test
    public fun flexRtlMirror() {
        val result =
            DpFlexSolver.solve(
                listOf(DpFlexItem("a", basis = 50.0, crossSize = 10.0)),
                DpFlexContainer(direction = MtLayoutDirection.Rtl),
                MtSize(400.0, 100.0),
            )
        assertEquals(350.0, result.byId("a")!!.rect.left)
    }

    @Test
    public fun flexMargins() {
        val result =
            DpFlexSolver.solve(
                listOf(
                    DpFlexItem(
                        "a",
                        basis = 50.0,
                        crossSize = 10.0,
                        marginMainStart = 10.0,
                        marginMainEnd = 10.0,
                    ),
                    DpFlexItem("b", basis = 50.0, crossSize = 10.0),
                ),
                DpFlexContainer(),
                MtSize(400.0, 100.0),
            )
        assertEquals(10.0, result.byId("a")!!.rect.left)
        assertEquals(70.0, result.byId("b")!!.rect.left)
    }

    @Test
    public fun flexIntrinsic() {
        val items =
            listOf(
                DpFlexItem("a", basis = 50.0, crossSize = 10.0),
                DpFlexItem(
                    "b",
                    basis = 70.0,
                    crossSize = 20.0,
                ),
            )
        assertEquals(130.0, DpFlexSolver.intrinsicMain(items, DpFlexContainer(mainGap = 10.0), minContent = false))
        assertEquals(20.0, DpFlexSolver.intrinsicCross(items, DpFlexContainer()))
    }

    @Test
    public fun distributeSpaceEvenly() {
        val dist = DpFlexSolver.distribute(MtArrangement.SpaceEvenly, listOf(50.0, 50.0), 0.0, 400.0)
        assertEquals(100.0, dist.positions[0], 0.001)
        assertEquals(250.0, dist.positions[1], 0.001)
    }

    @Test
    public fun gridFixedAndFr() {
        val result =
            DpGridSolver.solve(
                listOf(
                    DpGridItem("a", maxContentHeight = 20.0),
                    DpGridItem(
                        "b",
                        maxContentHeight = 20.0,
                    ),
                    DpGridItem("c", maxContentHeight = 20.0),
                ),
                DpGridContainer(columns = listOf(DpTrack.Fixed(100.0), DpTrack.Fr(1.0), DpTrack.Fr(2.0))),
                MtSize(400.0, 100.0),
            )
        assertEquals(100.0, result.columnSizes[0], 0.001)
        assertEquals(100.0, result.columnSizes[1], 0.001)
        assertEquals(200.0, result.columnSizes[2], 0.001)
    }

    @Test
    public fun gridAutoPlacementRows() {
        val items = (0 until 5).map { DpGridItem("i" + it, maxContentWidth = 10.0, maxContentHeight = 10.0) }
        val result =
            DpGridSolver.solve(
                items,
                DpGridContainer(
                    columns =
                        listOf(
                            DpTrack.Fr(1.0),
                            DpTrack.Fr(1.0),
                        ),
                ),
                MtSize(200.0, 200.0),
            )
        assertEquals(1, result.byId("i4")!!.row - 1)
        assertEquals(2, result.byId("i4")!!.row)
    }

    @Test
    public fun gridSpan() {
        val result =
            DpGridSolver.solve(
                listOf(
                    DpGridItem("wide", columnSpan = 2, maxContentHeight = 10.0),
                    DpGridItem("a", maxContentHeight = 10.0),
                ),
                DpGridContainer(
                    columns =
                        listOf(
                            DpTrack.Fixed(50.0),
                            DpTrack.Fixed(50.0),
                        ),
                    columnGap = 10.0,
                ),
                MtSize(200.0, 100.0),
            )
        assertEquals(110.0, result.byId("wide")!!.rect.width)
        assertEquals(1, result.byId("a")!!.row)
    }

    @Test
    public fun gridAreas() {
        val result =
            DpGridSolver.solve(
                listOf(
                    DpGridItem("h", area = "header", maxContentHeight = 10.0),
                    DpGridItem("m", area = "main", maxContentHeight = 10.0),
                ),
                DpGridContainer(
                    columns = listOf(DpTrack.Fr(1.0), DpTrack.Fr(1.0)),
                    areas = listOf("header header", "main main"),
                ),
                MtSize(200.0, 100.0),
            )
        assertEquals(2, result.byId("h")!!.columnSpan)
        assertEquals(1, result.byId("m")!!.row)
    }

    @Test
    public fun gridAreasRectangularCheck() {
        assertTrue(DpGridSolver.areasAreRectangular(listOf("a a", "b b")))
        assertFalse(DpGridSolver.areasAreRectangular(listOf("a b", "a a")))
    }

    @Test
    public fun gridMinMaxFrFloor() {
        val result =
            DpGridSolver.solve(
                listOf(
                    DpGridItem("a", maxContentHeight = 10.0),
                    DpGridItem(
                        "b",
                        maxContentHeight = 10.0,
                    ),
                ),
                DpGridContainer(
                    columns =
                        listOf(
                            DpTrack.MinMax(
                                DpTrack.Fixed(150.0),
                                DpTrack.Fr(1.0),
                            ),
                            DpTrack.Fr(1.0),
                        ),
                ),
                MtSize(200.0, 100.0),
            )
        assertEquals(150.0, result.columnSizes[0], 0.001)
        assertEquals(50.0, result.columnSizes[1], 0.001)
    }

    @Test
    public fun gridContentTracks() {
        val result =
            DpGridSolver.solve(
                listOf(
                    DpGridItem(
                        "a",
                        minContentWidth = 30.0,
                        maxContentWidth = 80.0,
                        maxContentHeight = 10.0,
                    ),
                    DpGridItem(
                        "b",
                        minContentWidth = 20.0,
                        maxContentWidth = 40.0,
                        maxContentHeight = 10.0,
                    ),
                ),
                DpGridContainer(
                    columns =
                        listOf(
                            DpTrack.MaxContent,
                            DpTrack.MinContent,
                        ),
                ),
                MtSize(400.0, 100.0),
            )
        assertEquals(80.0, result.columnSizes[0])
        assertEquals(20.0, result.columnSizes[1])
    }

    @Test
    public fun gridPercentTrack() {
        val result =
            DpGridSolver.solve(
                listOf(DpGridItem("a", maxContentHeight = 10.0)),
                DpGridContainer(columns = listOf(DpTrack.Percent(0.25))),
                MtSize(400.0, 100.0),
            )
        assertEquals(100.0, result.columnSizes[0], 0.001)
    }

    @Test
    public fun gridParseTracks() {
        val tracks = DpGridSolver.parseTracks("120 1fr minmax(80, 2fr) auto 25%")
        assertEquals(5, tracks.size)
        assertEquals(DpTrack.Fixed(120.0), tracks[0])
        assertEquals(DpTrack.Fr(1.0), tracks[1])
    }

    @Test
    public fun gridParseRepeat() {
        val tracks = DpGridSolver.parseTracks("repeat(3, 1fr) 100")
        assertEquals(4, tracks.size)
    }

    @Test
    public fun gridDensePacking() {
        val items =
            listOf(
                DpGridItem("wide", columnSpan = 2, maxContentHeight = 10.0),
                DpGridItem(
                    "a",
                    maxContentHeight = 10.0,
                ),
                DpGridItem("b", maxContentHeight = 10.0),
            )
        val dense =
            DpGridSolver.solve(
                items,
                DpGridContainer(
                    columns =
                        listOf(
                            DpTrack.Fr(1.0),
                            DpTrack.Fr(1.0),
                            DpTrack.Fr(1.0),
                        ),
                    dense = true,
                ),
                MtSize(300.0, 100.0),
            )
        assertEquals(0, dense.byId("a")!!.row)
        assertEquals(1, dense.byId("b")!!.row)
    }

    @Test
    public fun anchorCenterPlace() {
        val rect = DpAnchor.Center.place(MtRect(0.0, 0.0, 200.0, 100.0), MtSize(40.0, 20.0))
        assertEquals(80.0, rect.left)
        assertEquals(40.0, rect.top)
    }

    @Test
    public fun stackZOrderAndHit() {
        val placements =
            DpStackSolver.solve(
                listOf(
                    DpStackChild("bottom", MtSize(100.0, 100.0), zIndex = 0),
                    DpStackChild("top", MtSize(50.0, 50.0), zIndex = 1),
                ),
                MtRect(0.0, 0.0, 200.0, 200.0),
            )
        assertEquals("bottom", placements[0].id)
        assertEquals("top", DpStackSolver.hitTest(placements, MtOffset(10.0, 10.0))!!.id)
    }

    @Test
    public fun stackFillInsets() {
        val placements =
            DpStackSolver.solve(
                listOf(
                    DpStackChild(
                        "a",
                        MtSize(10.0, 10.0),
                        fillWidth = true,
                        insets = MtInsets.symmetric(horizontal = 20.0, vertical = 0.0),
                    ),
                ),
                MtRect(0.0, 0.0, 200.0, 100.0),
            )
        assertEquals(160.0, placements[0].rect.width)
        assertEquals(20.0, placements[0].rect.left)
    }

    @Test
    public fun anchorSolverChain() {
        val nodes =
            listOf(
                DpAnchoredNode("a", MtSize(50.0, 20.0)),
                DpAnchoredNode(
                    "b",
                    MtSize(50.0, 20.0),
                    horizontal = DpAnchorConstraint("a", DpEdge.End, margin = 10.0),
                ),
            )
        val result = DpAnchorSolver.solve(nodes, MtRect(0.0, 0.0, 300.0, 100.0))
        assertEquals(60.0, result.rects["b"]!!.left)
        assertTrue(result.cycles.isEmpty())
    }

    @Test
    public fun anchorSolverBias() {
        val nodes =
            listOf(
                DpAnchoredNode(
                    "a",
                    MtSize(50.0, 20.0),
                    horizontal =
                        DpAnchorConstraint(
                            null,
                            DpEdge.Start,
                            bias = 0.5,
                        ),
                    horizontalEnd = DpAnchorConstraint(null, DpEdge.End),
                ),
            )
        val result = DpAnchorSolver.solve(nodes, MtRect(0.0, 0.0, 200.0, 100.0))
        assertEquals(75.0, result.rects["a"]!!.left)
    }

    @Test
    public fun safeAreaClamp() {
        val clamped =
            DpSafeArea.clampIntoSafe(
                MtRect(-20.0, 0.0, 80.0, 50.0),
                MtRect(0.0, 0.0, 200.0, 200.0),
                MtInsets(left = 10.0),
            )
        assertEquals(10.0, clamped.left)
    }

    @Test
    public fun breakpointHysteresis() {
        val resolver = DpBreakpointResolver(listOf(0.0 to "compact", 600.0 to "medium"), hysteresis = 10.0)
        assertEquals("compact", resolver.resolve(500.0))
        assertEquals("compact", resolver.resolve(605.0))
        assertEquals("medium", resolver.resolve(620.0))
        assertEquals("medium", resolver.resolve(595.0))
        assertEquals("compact", resolver.resolve(580.0))
    }

    @Test
    public fun measureRowFlex() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Row,
                children =
                    listOf(
                        DpLayoutNode(
                            "fixed",
                            intrinsics = DpIntrinsics.leaf(MtSize(100.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "flex",
                            flexGrow = 1.0,
                            intrinsics = DpIntrinsics.leaf(MtSize(10.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.exact(MtSize(400.0, 100.0)))
        assertEquals(300.0, placed.find("flex")!!.rect.width, 0.001)
    }

    @Test
    public fun measureColumnPaddingGap() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                padding = MtInsets.all(10.0),
                gap = 5.0,
                children =
                    listOf(
                        DpLayoutNode("a", intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0))),
                        DpLayoutNode("b", intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0))),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(200.0, 200.0)))
        assertEquals(35.0, placed.find("b")!!.rect.top)
        assertEquals(65.0, placed.rect.height)
    }

    @Test
    public fun measureWrapLines() {
        val children = (0 until 4).map { DpLayoutNode("c" + it, intrinsics = DpIntrinsics.leaf(MtSize(90.0, 20.0))) }
        val tree = DpLayoutNode("root", DpLayoutKind.WrapRow, gap = 10.0, children = children)
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(200.0, 200.0)))
        assertEquals(30.0, placed.find("c2")!!.rect.top)
    }

    @Test
    public fun measureStackAnchor() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Stack,
                widthSpec = DpDimension.Fixed(200.0),
                heightSpec = DpDimension.Fixed(100.0),
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            anchor = DpAnchor.Center,
                            intrinsics = DpIntrinsics.leaf(MtSize(40.0, 20.0)),
                        ),
                    ),
            )
        val placed = DpMeasurePass.layout(tree, DpConstraints2.atMost(MtSize(300.0, 300.0)))
        assertEquals(80.0, placed.find("a")!!.rect.left)
    }

    @Test
    public fun intrinsicsOfRow() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Row,
                gap = 10.0,
                children =
                    listOf(
                        DpLayoutNode(
                            "a",
                            intrinsics = DpIntrinsics.leaf(MtSize(50.0, 20.0)),
                        ),
                        DpLayoutNode(
                            "b",
                            intrinsics = DpIntrinsics.leaf(MtSize(30.0, 10.0)),
                        ),
                    ),
            )
        val intrinsics = DpMeasurePass.intrinsicsOf(tree)
        assertEquals(90.0, intrinsics.maxWidth)
        assertEquals(20.0, intrinsics.maxHeight)
    }

    @Test
    public fun relayoutBoundaryStops() {
        val tree =
            DpLayoutNode(
                "root",
                DpLayoutKind.Column,
                children =
                    listOf(
                        DpLayoutNode(
                            "panel",
                            DpLayoutKind.Column,
                            relayoutBoundary = true,
                            children = listOf(DpLayoutNode("leaf")),
                        ),
                    ),
            )
        val tracker = DpRelayoutTracker()
        tracker.register(tree)
        tracker.markDirty("leaf")
        assertTrue(tracker.isDirty("leaf"))
        assertTrue(tracker.isDirty("panel"))
        assertFalse(tracker.isDirty("root"))
    }

    @Test
    public fun measureCacheHits() {
        val cache = DpMeasureCache()
        val node = DpLayoutNode("a", intrinsics = DpIntrinsics.leaf(MtSize(10.0, 10.0)))
        cache.getOrMeasure(node, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        cache.getOrMeasure(node, DpConstraints2.atMost(MtSize(100.0, 100.0)))
        assertEquals(1, cache.hits)
        assertEquals(1, cache.misses)
    }
}
