package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtColor
import dev.rotalex.lutter.runtime.multitarget.MtInsets
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpConvertersDeepTest {
    @Test
    public fun converterRoundTripDoubleToText() {
        val converter = DpConverters.doubleToText
        val forward = converter.forward(3.5).valueOrNull()!!
        assertEquals(3.5, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterRoundTripIntToText() {
        val converter = DpConverters.intToText
        val forward = converter.forward(42).valueOrNull()!!
        assertEquals(42, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterRoundTripBoolToText() {
        val converter = DpConverters.boolToText
        val forward = converter.forward(true).valueOrNull()!!
        assertEquals(true, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterRoundTripPercentToText() {
        val converter = DpConverters.percentToText
        val forward = converter.forward(0.25).valueOrNull()!!
        assertEquals(0.25, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterRoundTripDegreesToRadians() {
        val converter = DpConverters.degreesToRadians
        val forward = converter.forward(90.0).valueOrNull()!!
        assertEquals(90.0, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterRoundTripCelsiusToFahrenheit() {
        val converter = DpConverters.celsiusToFahrenheit
        val forward = converter.forward(37.0).valueOrNull()!!
        assertEquals(37.0, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterRoundTripBytesToKilobytes() {
        val converter = DpConverters.bytesToKilobytes
        val forward = converter.forward(2048.0).valueOrNull()!!
        assertEquals(2048.0, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterRoundTripMillisToSeconds() {
        val converter = DpConverters.millisToSeconds
        val forward = converter.forward(1500L).valueOrNull()!!
        assertEquals(1500L, converter.backward(forward).valueOrNull())
    }

    @Test
    public fun converterTrimmedText() {
        assertEquals("hi", DpConverters.trimmedText.backward("  hi  ").valueOrNull())
    }

    @Test
    public fun converterUpperCase() {
        assertEquals("ABC", DpConverters.upperCaseText.forward("abc").valueOrNull())
        assertEquals("abc", DpConverters.upperCaseText.backward("ABC").valueOrNull())
    }

    @Test
    public fun converterNegatedBool() {
        assertEquals(false, DpConverters.negatedBool.forward(true).valueOrNull())
    }

    @Test
    public fun converterReciprocalError() {
        assertTrue(DpConverters.reciprocal.forward(0.0) is DpConversion.Error)
        assertEquals(0.25, DpConverters.reciprocal.forward(4.0).valueOrNull())
    }

    @Test
    public fun converterSquareRoot() {
        assertEquals(4.0, DpConverters.squareRoot.forward(16.0).valueOrNull())
        assertTrue(DpConverters.squareRoot.forward(-1.0) is DpConversion.Error)
    }

    @Test
    public fun converterLogScale() {
        val logged = DpConverters.logScale.forward(kotlin.math.E).valueOrNull()!!
        assertEquals(1.0, logged, 0.001)
    }

    @Test
    public fun converterSpaceList() {
        assertEquals(listOf("a", "b"), DpConverters.spaceList.backward("a  b").valueOrNull())
    }

    @Test
    public fun converterAlphaPercent() {
        assertEquals(1.0, DpConverters.alphaPercent.forward(MtColor(255, 0, 0, 0)).valueOrNull())
    }

    @Test
    public fun converterOpacityVisibility() {
        assertEquals(true, DpConverters.opacityToVisibility.forward(0.5).valueOrNull())
        assertEquals(0.0, DpConverters.opacityToVisibility.backward(false).valueOrNull())
    }

    @Test
    public fun converterCountLabel() {
        assertEquals("None", DpConverters.countToLabel.forward(0).valueOrNull())
        assertEquals("2.5k", DpConverters.countToLabel.forward(2500).valueOrNull())
    }

    @Test
    public fun converterAspectText() {
        assertEquals(1.5, DpConverters.ratioToAspectText.backward("3:2").valueOrNull())
    }

    @Test
    public fun converterSlug() {
        assertEquals("hello-world", DpConverters.slugText.forward("Hello, World!").valueOrNull())
    }

    @Test
    public fun interpolatorOffsetEndpoints() {
        val interpolator = DpInterpolators.offset
        assertEquals(MtOffset.Zero, interpolator.interpolate(MtOffset.Zero, MtOffset(10.0, 20.0), 0.0))
        assertEquals(MtOffset(10.0, 20.0), interpolator.interpolate(MtOffset.Zero, MtOffset(10.0, 20.0), 1.0))
    }

    @Test
    public fun interpolatorSizeEndpoints() {
        val interpolator = DpInterpolators.size
        assertEquals(MtSize.Zero, interpolator.interpolate(MtSize.Zero, MtSize(10.0, 20.0), 0.0))
        assertEquals(MtSize(10.0, 20.0), interpolator.interpolate(MtSize.Zero, MtSize(10.0, 20.0), 1.0))
    }

    @Test
    public fun interpolatorRectEndpoints() {
        val interpolator = DpInterpolators.rect
        assertEquals(MtRect.Zero, interpolator.interpolate(MtRect.Zero, MtRect(0.0, 0.0, 10.0, 20.0), 0.0))
        assertEquals(
            MtRect(0.0, 0.0, 10.0, 20.0),
            interpolator.interpolate(
                MtRect.Zero,
                MtRect(
                    0.0,
                    0.0,
                    10.0,
                    20.0,
                ),
                1.0,
            ),
        )
    }

    @Test
    public fun interpolatorInsetsEndpoints() {
        val interpolator = DpInterpolators.insets
        assertEquals(MtInsets.Zero, interpolator.interpolate(MtInsets.Zero, MtInsets.all(10.0), 0.0))
        assertEquals(MtInsets.all(10.0), interpolator.interpolate(MtInsets.Zero, MtInsets.all(10.0), 1.0))
    }

    @Test
    public fun interpolatorColorMidpoint() {
        val mid = DpInterpolators.color.interpolate(MtColor(255, 0, 0, 0), MtColor(255, 255, 255, 255), 0.5)
        assertTrue(mid.red in 126..129)
    }

    @Test
    public fun interpolatorAngleShortestArc() {
        val mid = DpInterpolators.angle.interpolate(3.0, -3.0, 0.5)
        assertTrue(kotlin.math.abs(mid) > 3.0)
    }

    @Test
    public fun interpolatorDoubleList() {
        assertEquals(
            listOf(5.0, 10.0),
            DpInterpolators.doubleList.interpolate(
                listOf(0.0, 0.0),
                listOf(
                    10.0,
                    20.0,
                ),
                0.5,
            ),
        )
    }

    @Test
    public fun interpolatorDiscrete() {
        val interpolator = DpInterpolators.discrete<String>(0.5)
        assertEquals("a", interpolator.interpolate("a", "b", 0.4))
        assertEquals("b", interpolator.interpolate("a", "b", 0.6))
    }

    @Test
    public fun validatorIntPositiveInt() {
        assertTrue(DpValidators.positiveInt.validate(0) != null)
        assertNull(DpValidators.positiveInt.validate(3))
    }

    @Test
    public fun validatorIntAgeRange() {
        assertTrue(DpValidators.ageRange.validate(200) != null)
        assertNull(DpValidators.ageRange.validate(30))
    }

    @Test
    public fun validatorIntPortRange() {
        assertTrue(DpValidators.portRange.validate(70000) != null)
        assertNull(DpValidators.portRange.validate(8080))
    }

    @Test
    public fun validatorMustBeTrue() {
        assertTrue(DpValidators.mustBeTrue.validate(false) != null)
        assertNull(DpValidators.mustBeTrue.validate(true))
    }

    @Test
    public fun validatorLists() {
        assertTrue(DpValidators.nonEmptyList.validate(emptyList()) != null)
        assertTrue(DpValidators.uniqueItems.validate(listOf("a", "a")) != null)
        assertNull(DpValidators.uniqueItems.validate(listOf("a", "b")))
    }

    @Test
    public fun validatorAllOf() {
        val validator = DpValidators.allOf(listOf(DpValidators.requiredText, DpValidators.minLength3))
        assertTrue(validator.validate("") != null)
        assertTrue(validator.validate("ab") != null)
        assertNull(validator.validate("abc"))
    }
}
