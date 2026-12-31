package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * One keyframe: value at a fraction of the track, with the curve
 * used to arrive from the previous keyframe.
 */
public data class DpKeyframe<T>(
    public val fraction: Double,
    public val value: T,
    public val curve: DpCurve = DpCurve.SineInOut,
)

/**
 * Keyframe track: sorted keyframes sampled by fraction, with
 * per-segment curves and optional hold (step) segments.
 */
public class DpKeyframeTrack<T>(
    keyframes: List<DpKeyframe<T>>,
    public val interpolator: DpInterpolator<T>,
) {
    private val frames: List<DpKeyframe<T>> =
        keyframes.sortedBy { it.fraction }

    /**
     * Keyframe count.
     */
    public val size: Int get() = frames.size

    /**
     * Value at [fraction] clamped to the track range.
     */
    public fun valueAt(fraction: Double): T {
        require(frames.isNotEmpty()) { "Keyframe track must not be empty" }
        val t = DpMath.clamp01(fraction)
        if (t <= frames.first().fraction) return frames.first().value
        if (t >= frames.last().fraction) return frames.last().value
        var index = 0
        while (index < frames.size - 1 && frames[index + 1].fraction < t) index += 1
        val from = frames[index]
        val to = frames[index + 1]
        val span = to.fraction - from.fraction
        val local = if (span <= 0.0) 1.0 else (t - from.fraction) / span
        return interpolator.interpolate(from.value, to.value, to.curve.transform(local))
    }

    /**
     * Value at [elapsedMs] of a track lasting [durationMs].
     */
    public fun valueAtTime(
        elapsedMs: Long,
        durationMs: Long,
    ): T = valueAt(if (durationMs <= 0L) 1.0 else elapsedMs.toDouble() / durationMs)

    /**
     * Fractions at which keyframes sit.
     */
    public fun fractions(): List<Double> = frames.map { it.fraction }

    public companion object {
        /**
         * Evenly spaced track from values.
         */
        public fun <T> even(
            values: List<T>,
            interpolator: DpInterpolator<T>,
            curve: DpCurve = DpCurve.SineInOut,
        ): DpKeyframeTrack<T> {
            val frames =
                values.mapIndexed { index, value ->
                    val fraction =
                        if (values.size <= 1) {
                            0.0
                        } else {
                            index.toDouble() / (values.size - 1)
                        }
                    DpKeyframe(fraction, value, curve)
                }
            return DpKeyframeTrack(frames, interpolator)
        }

        /**
         * Hold track: value jumps at each keyframe (sprite frames).
         */
        public fun <T> hold(
            values: List<T>,
            interpolator: DpInterpolator<T>,
        ): DpKeyframeTrack<T> {
            val frames = mutableListOf<DpKeyframe<T>>()
            values.forEachIndexed { index, value ->
                val start = index.toDouble() / values.size
                frames += DpKeyframe(start, value, DpCurve.QuadIn)
                val end = (index + 1).toDouble() / values.size
                if (index < values.size - 1) {
                    frames += DpKeyframe(end - 0.0001, value, DpCurve.QuadIn)
                }
            }
            return DpKeyframeTrack(frames, DpInterpolators.discrete(1.0))
        }
    }
}

/**
 * A scheduled animation on a timeline.
 */
public data class DpTimelineEntry(
    public val id: String,
    public val startMs: Long,
    public val durationMs: Long,
    public val track: String = "main",
    public val label: String? = null,
) {
    /**
     * End time.
     */
    public val endMs: Long get() = startMs + durationMs

    /**
     * Progress at [timestampMs] in the unit interval.
     */
    public fun progressAt(timestampMs: Long): Double =
        if (durationMs <= 0L) {
            if (timestampMs >= startMs) 1.0 else 0.0
        } else {
            ((timestampMs - startMs).toDouble() / durationMs).coerceIn(0.0, 1.0)
        }

    /**
     * True while running at [timestampMs].
     */
    public fun isActiveAt(timestampMs: Long): Boolean =
        timestampMs in startMs until endMs || (durationMs == 0L && timestampMs == startMs)
}

/**
 * Deterministic timeline scheduler: entries on named tracks,
 * labels, sequencing helpers (after, with, stagger), seeking, and
 * active-entry queries. Playback state is a pure function of the
 * playhead; the host advances time.
 */
public class DpTimeline {
    private val entries = mutableListOf<DpTimelineEntry>()
    private val labels = mutableMapOf<String, Long>()

    /**
     * Playhead position in milliseconds.
     */
    public var playheadMs: Long = 0L
        private set

    /**
     * Playback rate multiplier.
     */
    public var rate: Double = 1.0

    /**
     * True while playing (host-driven).
     */
    public var playing: Boolean = false
        private set

    /**
     * Total duration: the latest entry end.
     */
    public val durationMs: Long
        get() = entries.maxOfOrNull { it.endMs } ?: 0L

    /**
     * Adds an entry at an absolute start time.
     */
    public fun add(entry: DpTimelineEntry): DpTimeline {
        entries += entry
        entry.label?.let { labels[it] = entry.startMs }
        return this
    }

    /**
     * Adds an entry starting when the timeline currently ends.
     */
    public fun append(
        id: String,
        durationMs: Long,
        track: String = "main",
        gapMs: Long = 0L,
    ): DpTimeline =
        add(
            DpTimelineEntry(id, durationMs = durationMs, startMs = this.durationMs + gapMs, track = track),
        )

    /**
     * Adds an entry starting together with the previous entry.
     */
    public fun withPrevious(
        id: String,
        durationMs: Long,
        track: String = "main",
        offsetMs: Long = 0L,
    ): DpTimeline {
        val previous = entries.lastOrNull()
        val start = (previous?.startMs ?: 0L) + offsetMs
        return add(DpTimelineEntry(id, start, durationMs, track))
    }

    /**
     * Adds staggered entries: [count] items each offset by
     * [staggerMs], optionally from the center outward or reversed.
     */
    public fun stagger(
        idPrefix: String,
        count: Int,
        durationMs: Long,
        staggerMs: Long,
        startMs: Long = 0L,
        fromCenter: Boolean = false,
        reverse: Boolean = false,
        track: String = "main",
    ): DpTimeline {
        val order = (0 until count).toList()
        val offsets =
            order.map { index ->
                val rank =
                    when {
                        fromCenter -> kotlin.math.abs(index - (count - 1) / 2.0)
                        reverse -> (count - 1 - index).toDouble()
                        else -> index.toDouble()
                    }
                rank * staggerMs
            }
        for (index in order) {
            add(
                DpTimelineEntry(
                    id = idPrefix + index,
                    startMs = startMs + offsets[index].toLong(),
                    durationMs = durationMs,
                    track = track,
                ),
            )
        }
        return this
    }

    /**
     * Marks a label at [timestampMs] (default: current end).
     */
    public fun label(
        name: String,
        timestampMs: Long? = null,
    ): DpTimeline {
        labels[name] = timestampMs ?: durationMs
        return this
    }

    /**
     * Time of a label, or null.
     */
    public fun labelTime(name: String): Long? = labels[name]

    /**
     * Entries active at [timestampMs], optionally on one track.
     */
    public fun activeAt(
        timestampMs: Long,
        track: String? = null,
    ): List<DpTimelineEntry> =
        entries.filter {
            it.isActiveAt(timestampMs) && (track == null || it.track == track)
        }

    /**
     * Progress of one entry at [timestampMs], or null.
     */
    public fun progressOf(
        id: String,
        timestampMs: Long,
    ): Double? = entries.firstOrNull { it.id == id }?.progressAt(timestampMs)

    /**
     * Entry by id.
     */
    public fun entry(id: String): DpTimelineEntry? = entries.firstOrNull { it.id == id }

    /**
     * All entries sorted by start.
     */
    public fun entries(): List<DpTimelineEntry> = entries.sortedBy { it.startMs }

    /**
     * Track names present.
     */
    public fun tracks(): Set<String> = entries.map { it.track }.toSet()

    /**
     * Starts playback from the playhead.
     */
    public fun play() {
        playing = true
    }

    /**
     * Pauses playback.
     */
    public fun pause() {
        playing = false
    }

    /**
     * Seeks to an absolute time, clamped to the timeline.
     */
    public fun seek(timestampMs: Long) {
        playheadMs = timestampMs.coerceIn(0L, maxOf(0L, durationMs))
    }

    /**
     * Seeks to a label; returns false when unknown.
     */
    public fun seekToLabel(name: String): Boolean {
        val time = labels[name] ?: return false
        seek(time)
        return true
    }

    /**
     * Advances the playhead by wall-clock [deltaMs] scaled by rate
     * when playing. Returns true when the end was reached.
     */
    public fun advance(deltaMs: Long): Boolean {
        if (!playing) return playheadMs >= durationMs
        val next = playheadMs + (deltaMs * rate).toLong()
        playheadMs = next.coerceIn(0L, maxOf(0L, durationMs))
        if (playheadMs >= durationMs) playing = false
        return playheadMs >= durationMs
    }

    /**
     * Restarts from zero and plays.
     */
    public fun restart() {
        playheadMs = 0L
        playing = true
    }

    /**
     * Overall progress in the unit interval.
     */
    public val progress: Double
        get() = if (durationMs <= 0L) 1.0 else playheadMs.toDouble() / durationMs

    /**
     * Entries that start or end between two times, for firing
     * callbacks deterministically during playback.
     */
    public fun eventsBetween(
        fromMs: Long,
        toMs: Long,
    ): List<Pair<Long, String>> {
        val events = mutableListOf<Pair<Long, String>>()
        for (entry in entries) {
            if (entry.startMs in (fromMs + 1)..toMs) {
                events += entry.startMs to (entry.id + ":start")
            }
            if (entry.endMs in (fromMs + 1)..toMs) {
                events += entry.endMs to (entry.id + ":end")
            }
        }
        return events.sortedBy { it.first }
    }
}

/**
 * Choreography helpers building common multi-element patterns.
 */
public object DpChoreography {
    /**
     * Entrance stagger timeline for [count] list items.
     */
    public fun listEntrance(
        count: Int,
        itemDurationMs: Long = 350L,
        staggerMs: Long = 45L,
    ): DpTimeline =
        DpTimeline().stagger(
            idPrefix = "item",
            count = count,
            durationMs = itemDurationMs,
            staggerMs = staggerMs,
        )

    /**
     * Crossfade timeline: out entry then in entry overlapping by
     * [overlapMs].
     */
    public fun crossfade(
        outDurationMs: Long = 200L,
        inDurationMs: Long = 250L,
        overlapMs: Long = 80L,
    ): DpTimeline {
        val timeline = DpTimeline()
        timeline.add(DpTimelineEntry("out", 0L, outDurationMs))
        timeline.add(
            DpTimelineEntry("in", maxOf(0L, outDurationMs - overlapMs), inDurationMs),
        )
        return timeline
    }

    /**
     * Container-transform timeline: bounds, fade and content phases.
     */
    public fun containerTransform(durationMs: Long = 400L): DpTimeline {
        val timeline = DpTimeline()
        timeline.add(DpTimelineEntry("bounds", 0L, durationMs))
        timeline.add(DpTimelineEntry("fadeOut", 0L, durationMs / 3))
        timeline.add(
            DpTimelineEntry("fadeIn", durationMs * 2 / 3, durationMs / 3),
        )
        timeline.label("midpoint", durationMs / 2)
        return timeline
    }
}
