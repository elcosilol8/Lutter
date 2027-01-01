package dev.rotalex.lutter.runtime.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

public class GeometryTest {
    @Test
    public fun sizeOps() {
        val a = MtSize(10.0, 4.0)
        assertEquals(40.0, a.area)
        assertNear(2.5, a.aspectRatio)
        assertEquals(MtSize(13.0, 9.0), a + MtSize(3.0, 5.0))
        assertEquals(MtSize(7.0, 0.0), a - MtSize(3.0, 9.0))
        assertEquals(MtSize(20.0, 8.0), a * 2.0)
        assertTrue(a.fitsIn(MtSize(10.0, 4.0)))
        assertFalse(a.fitsIn(MtSize(9.0, 4.0)))
    }

    @Test
    public fun sizeFitCover() {
        val size = MtSize(200.0, 100.0)
        assertEquals(MtSize(100.0, 50.0), size.fitInside(MtSize(100.0, 100.0)))
        assertEquals(MtSize(200.0, 100.0), size.cover(MtSize(100.0, 100.0)))
        assertEquals(MtSize.Zero, MtSize.Zero.fitInside(MtSize(10.0, 10.0)))
    }

    @Test
    public fun rectOps() {
        val rect = MtRect(10.0, 10.0, 110.0, 60.0)
        assertEquals(100.0, rect.width)
        assertEquals(50.0, rect.height)
        assertTrue(rect.contains(MtOffset(10.0, 10.0)))
        assertFalse(rect.contains(MtOffset(110.0, 60.0)))
        assertEquals(MtRect(60.0, 30.0, 110.0, 60.0), rect.intersect(MtRect(60.0, 30.0, 200.0, 90.0)))
        assertEquals(MtRect.Zero, rect.intersect(MtRect(500.0, 500.0, 600.0, 600.0)))
        assertEquals(MtRect(0.0, 0.0, 200.0, 90.0), rect.union(MtRect(0.0, 0.0, 200.0, 90.0)))
    }

    @Test
    public fun rectAlign() {
        val bounds = MtRect(0.0, 0.0, 100.0, 100.0)
        assertEquals(MtRect(40.0, 40.0, 60.0, 60.0), bounds.centered(MtSize(20.0, 20.0)))
        assertEquals(MtRect(0.0, 80.0, 20.0, 100.0), bounds.aligned(MtSize(20.0, 20.0), -1.0, 1.0))
        assertNear(0.25, MtRect(0.0, 0.0, 100.0, 100.0).visibleFractionWithin(MtRect(0.0, 0.0, 50.0, 50.0)))
    }

    @Test
    public fun insets() {
        val insets = MtInsets(1.0, 2.0, 3.0, 4.0)
        assertEquals(4.0, insets.horizontal)
        assertEquals(6.0, insets.vertical)
        assertEquals(MtInsets(3.0, 2.0, 1.0, 4.0), insets.mirrored())
        assertEquals(MtInsets.all(8.0), MtInsets.symmetric(8.0, 8.0))
    }

    @Test
    public fun constraints() {
        val c = MtConstraints(0.0, 100.0, 0.0, 50.0)
        assertEquals(MtSize(100.0, 0.0), c.constrain(MtSize(200.0, -5.0)))
        assertTrue(c.hasBoundedWidth)
        assertFalse(MtConstraints.Unbounded.hasBoundedHeight)
        assertEquals(MtConstraints(50.0, 50.0, 0.0, 50.0), c.tightenWidth(50.0))
        val deflated = c.deflate(MtInsets.all(10.0))
        assertEquals(80.0, deflated.maxWidth)
        assertEquals(30.0, deflated.maxHeight)
        assertTrue(c.satisfiedBy(MtSize(50.0, 25.0)))
        assertFalse(c.satisfiedBy(MtSize(150.0, 25.0)))
    }

    @Test
    public fun alignmentParse() {
        assertEquals(MtAlignment.Center, MtAlignment.parse("center"))
        assertEquals(MtAlignment.BottomEnd, MtAlignment.parse("bottom-end"))
        assertEquals(MtAlignment.TopStart, MtAlignment.parse("topStart"))
        assertEquals(MtAlignment.Center, MtAlignment.parse("nonsense"))
        assertEquals(MtAlignment.Center, MtAlignment.parse(null))
    }

    @Test
    public fun enumParse() {
        assertEquals(MtArrangement.SpaceBetween, MtArrangement.parse("spaceBetween", MtArrangement.Start))
        assertEquals(MtArrangement.Start, MtArrangement.parse("bogus", MtArrangement.Start))
        assertEquals(MtTextAlign.Center, MtTextAlign.parse("CENTER", MtTextAlign.Start))
    }

    @Test
    public fun density() {
        val density = MtDensity(2.0, 1.5)
        assertEquals(20.0, density.dpToPx(10.0))
        assertEquals(10.0, density.pxToDp(20.0))
        assertEquals(30.0, density.spToPx(10.0))
        assertNear(10.0, density.pxToSp(30.0))
    }

    @Test
    public fun windowClasses() {
        assertEquals(MtWindowWidthClass.Compact, MtWindowClasses.widthClass(390.0))
        assertEquals(MtWindowWidthClass.Medium, MtWindowClasses.widthClass(700.0))
        assertEquals(MtWindowWidthClass.Expanded, MtWindowClasses.widthClass(1000.0))
        assertEquals(MtWindowWidthClass.ExtraLarge, MtWindowClasses.widthClass(2000.0))
        assertEquals(2, MtWindowClasses.suggestedColumns(390.0))
        assertTrue(MtWindowClasses.prefersTwoPane(900.0))
        assertFalse(MtWindowClasses.prefersRail(390.0))
    }

    @Test
    public fun offsetMath() {
        val a = MtOffset(0.0, 0.0)
        val b = MtOffset(3.0, 4.0)
        assertEquals(5.0, a.distanceTo(b))
        assertEquals(7.0, a.manhattanTo(b))
        assertEquals(MtOffset(1.5, 2.0), a.lerpTo(b, 0.5))
        assertEquals(MtOffset(3.0, 4.0), b.coerceIn(MtRect(0.0, 0.0, 10.0, 10.0)))
    }
}
