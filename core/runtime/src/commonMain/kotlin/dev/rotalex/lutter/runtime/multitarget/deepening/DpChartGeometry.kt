package dev.rotalex.lutter.runtime.multitarget.deepening
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import kotlin.math.pow

/**
 * Chart geometry: nice-number axis ticks, linear/log scales,
 * bar layout with grouping and stacking, and line/area point
 * mapping. Pure geometry; rendering is the host's job.
 */
public object DpChartGeometry {
    /**
     * Nice tick values covering [min]..[max] with roughly
     * [targetCount] ticks, using 1/2/5/10 steps.
     */
    public fun niceTicks(
        min: Double,
        max: Double,
        targetCount: Int = 5,
    ): List<Double> {
        if (max <= min) return listOf(min)
        val rawStep = (max - min) / maxOf(1, targetCount)
        val magnitude =
            (10.0).pow(
                kotlin.math.floor(kotlin.math.log10(rawStep)),
            )
        val normalized = rawStep / magnitude
        val step =
            when {
                normalized <= 1.0 -> 1.0
                normalized <= 2.0 -> 2.0
                normalized <= 5.0 -> 5.0
                else -> 10.0
            } * magnitude
        val start = kotlin.math.floor(min / step) * step
        val ticks = mutableListOf<Double>()
        var value = start
        while (value <= max + step * 0.5 && ticks.size < 100) {
            ticks += kotlin.math.round(value / step) * step
            value += step
        }
        return ticks
    }

    /**
     * Linear scale mapping data values to pixel coordinates.
     */
    public class LinearScale(
        public val domainMin: Double,
        public val domainMax: Double,
        public val rangeMin: Double,
        public val rangeMax: Double,
    ) {
        /**
         * Maps a data value to the range.
         */
        public fun map(value: Double): Double {
            if (domainMax == domainMin) return rangeMin
            val fraction = (value - domainMin) / (domainMax - domainMin)
            return rangeMin + fraction * (rangeMax - rangeMin)
        }

        /**
         * Inverse mapping from range back to data.
         */
        public fun invert(pixel: Double): Double {
            if (rangeMax == rangeMin) return domainMin
            val fraction = (pixel - rangeMin) / (rangeMax - rangeMin)
            return domainMin + fraction * (domainMax - domainMin)
        }

        /**
         * Ticks for this scale's domain.
         */
        public fun ticks(targetCount: Int = 5): List<Double> = niceTicks(domainMin, domainMax, targetCount)
    }

    /**
     * Logarithmic scale (base 10) for wide-range data.
     */
    public class LogScale(
        public val domainMin: Double,
        public val domainMax: Double,
        public val rangeMin: Double,
        public val rangeMax: Double,
    ) {
        /**
         * Maps a positive data value; non-positive clamps to min.
         */
        public fun map(value: Double): Double {
            val clamped = value.coerceIn(domainMin, domainMax)
            val logMin = kotlin.math.log10(maxOf(domainMin, 1.0e-12))
            val logMax = kotlin.math.log10(maxOf(domainMax, 1.0e-12))
            if (logMax == logMin) return rangeMin
            val fraction = (kotlin.math.log10(clamped) - logMin) / (logMax - logMin)
            return rangeMin + fraction * (rangeMax - rangeMin)
        }

        /**
         * Decade ticks within the domain.
         */
        public fun ticks(): List<Double> {
            val result = mutableListOf<Double>()
            var power = kotlin.math.ceil(kotlin.math.log10(maxOf(domainMin, 1.0e-12)))
            while (true) {
                val value = (10.0).pow(power)
                if (value > domainMax) break
                result += value
                power += 1.0
            }
            return result
        }
    }

    /**
     * Bar rects for grouped bars: [series] each with one value per
     * category, laid out inside [plot] with y inverted.
     */
    public fun groupedBars(
        series: List<List<Double>>,
        plot: MtRect,
        maxValue: Double,
        groupGapFraction: Double = 0.3,
        barGap: Double = 2.0,
    ): List<List<MtRect>> {
        if (series.isEmpty() || series.first().isEmpty() || maxValue <= 0.0) {
            return emptyList()
        }
        val categories = series.first().size
        val groupWidth = plot.width / categories
        val barsWidth = groupWidth * (1.0 - groupGapFraction)
        val barWidth = (barsWidth - barGap * (series.size - 1)) / series.size
        return series.mapIndexed { seriesIndex, values ->
            values.mapIndexed { category, value ->
                val groupStart =
                    plot.left + category * groupWidth +
                        groupWidth * groupGapFraction / 2.0
                val x = groupStart + seriesIndex * (barWidth + barGap)
                val height = plot.height * (value / maxValue).coerceIn(0.0, 1.0)
                MtRect(x, plot.bottom - height, x + barWidth, plot.bottom)
            }
        }
    }

    /**
     * Stacked bar segments per category; returns rects per series
     * in stack order (first series at the bottom).
     */
    public fun stackedBars(
        series: List<List<Double>>,
        plot: MtRect,
        maxValue: Double,
        gapFraction: Double = 0.4,
    ): List<List<MtRect>> {
        if (series.isEmpty() || series.first().isEmpty() || maxValue <= 0.0) {
            return emptyList()
        }
        val categories = series.first().size
        val slotWidth = plot.width / categories
        val barWidth = slotWidth * (1.0 - gapFraction)
        val offsets = DoubleArray(categories)
        return series.map { values ->
            values.mapIndexed { category, value ->
                val x = plot.left + category * slotWidth + slotWidth * gapFraction / 2.0
                val height = plot.height * (value / maxValue).coerceIn(0.0, 1.0)
                val bottom = plot.bottom - offsets[category]
                offsets[category] += height
                MtRect(x, bottom - height, x + barWidth, bottom)
            }
        }
    }

    /**
     * Line chart points mapping values into [plot].
     */
    public fun linePoints(
        values: List<Double>,
        plot: MtRect,
        minValue: Double = 0.0,
        maxValue: Double = values.maxOrNull() ?: 1.0,
    ): List<MtOffset> {
        if (values.isEmpty()) return emptyList()
        val xScale =
            LinearScale(
                0.0,
                maxOf(1, values.size - 1).toDouble(),
                plot.left,
                plot.right,
            )
        val yScale = LinearScale(minValue, maxValue, plot.bottom, plot.top)
        return values.mapIndexed { index, value ->
            MtOffset(xScale.map(index.toDouble()), yScale.map(value))
        }
    }

    /**
     * Downsamples a series to at most [maxPoints] by min/max bucket
     * preservation, keeping peaks visible in sparklines.
     */
    public fun downsample(
        values: List<Double>,
        maxPoints: Int,
    ): List<Double> {
        if (values.size <= maxPoints || maxPoints < 2) return values
        val bucketSize = values.size.toDouble() / (maxPoints / 2)
        val result = mutableListOf<Double>()
        var start = 0
        while (start < values.size) {
            val end =
                minOf(
                    values.size,
                    start + kotlin.math.ceil(bucketSize).toInt(),
                )
            val bucket = values.subList(start, end)
            val min = bucket.min()
            val max = bucket.max()
            if (bucket.indexOf(min) <= bucket.indexOf(max)) {
                result += min
                if (max != min) result += max
            } else {
                result += max
                result += min
            }
            start = end
        }
        return result
    }

    /**
     * Pie slice angles (start, sweep) in radians for [values],
     * starting at the top.
     */
    public fun pieSlices(values: List<Double>): List<Pair<Double, Double>> {
        val total = values.sumOf { maxOf(0.0, it) }
        if (total <= 0.0) return emptyList()
        var cursor = -kotlin.math.PI / 2.0
        return values.map { value ->
            val sweep = maxOf(0.0, value) / total * 2.0 * kotlin.math.PI
            val slice = cursor to sweep
            cursor += sweep
            slice
        }
    }
}
