package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Tests for the target comparison scoring model. */
class DeepEditorCompareScorerTest {
    /** Criteria and candidates pass structural validation. */
    @Test
    fun dataValid() {
        assertTrue(DeepEditorCompareScorer.validate().isEmpty(), DeepEditorCompareScorer.validate().joinToString())
    }

    /** Declared criteria and candidate counts hold. */
    @Test
    fun counts() {
        assertEquals(6, DeepEditorCompareScorer.criteria.size)
        assertEquals(7, DeepEditorCompareScorer.candidates.size)
    }

    /** Ranking covers every candidate exactly once. */
    @Test
    fun rankCoversAll() {
        val ranked = DeepEditorCompareScorer.rank()
        assertEquals(DeepEditorCompareScorer.candidates.size, ranked.size)
        assertEquals(ranked.size, ranked.map { it.candidate.id }.distinct().size)
        for (index in 1 until ranked.size) {
            assertTrue(ranked[index - 1].score >= ranked[index].score)
        }
    }

    /** Scores and contributions stay in range and add up. */
    @Test
    fun scoresInRange() {
        for (scored in DeepEditorCompareScorer.rank()) {
            assertTrue(scored.score in 0.0..100.0)
            val sum = scored.contributions.sumOf { it.points }
            assertTrue(kotlin.math.abs(sum - scored.score) < 0.000001)
            assertTrue(scored.contributions.all { it.normalized in 0.0..1.0 })
        }
    }

    /** Grade bands follow the declared thresholds. */
    @Test
    fun grades() {
        assertEquals("A", DeepEditorCompareScorer.gradeFor(90.0))
        assertEquals("B", DeepEditorCompareScorer.gradeFor(70.0))
        assertEquals("E", DeepEditorCompareScorer.gradeFor(10.0))
    }

    /** Normalization respects criterion direction and clamps. */
    @Test
    fun normalizationDirection() {
        for (criterion in DeepEditorCompareScorer.criteria) {
            val atMin = DeepEditorCompareScorer.normalized(criterion, criterion.minValue)
            val atMax = DeepEditorCompareScorer.normalized(criterion, criterion.maxValue)
            if (criterion.higherIsBetter) {
                assertEquals(0.0, atMin)
                assertEquals(1.0, atMax)
            } else {
                assertEquals(1.0, atMin)
                assertEquals(0.0, atMax)
            }
            assertTrue(DeepEditorCompareScorer.normalized(criterion, criterion.maxValue + 1000.0) in 0.0..1.0)
        }
    }

    /** Top and minimum score filters behave. */
    @Test
    fun topAndMinScore() {
        assertEquals(3, DeepEditorCompareScorer.top(3).size)
        assertTrue(DeepEditorCompareScorer.top(0).isEmpty())
        assertTrue(DeepEditorCompareScorer.rank(minScore = 101.0).isEmpty())
        assertEquals(
            DeepEditorCompareScorer
                .rank()
                .first()
                .candidate.id,
            DeepEditorCompareScorer
                .top(1)
                .single()
                .candidate.id,
        )
    }

    /** Explanation names the candidate and weakest area. */
    @Test
    fun explainMentionsCandidate() {
        val text = DeepEditorCompareScorer.explain("compose-mp")
        assertTrue(text.contains("Compose Multiplatform"))
        assertTrue(text.contains("Weakest:"))
        assertTrue(DeepEditorCompareScorer.explain("no-such").contains("Unknown"))
    }

    /** Pareto frontier members are not dominated. */
    @Test
    fun paretoFrontier() {
        val frontier = DeepEditorCompareScorer.paretoFrontier()
        assertTrue(frontier.isNotEmpty())
        for (member in frontier) {
            assertTrue(
                DeepEditorCompareScorer.candidates.none { other ->
                    other.id != member.id && DeepEditorCompareScorer.dominates(other, member)
                },
            )
        }
        assertFalse(
            DeepEditorCompareScorer.dominates(
                DeepEditorCompareScorer.candidates.first(),
                DeepEditorCompareScorer.candidates.first(),
            ),
        )
    }

    /** Comparison covers every criterion plus the score. */
    @Test
    fun compareLines() {
        val lines = DeepEditorCompareScorer.compare("compose-mp", "flutter")
        assertEquals(8, lines.size)
        assertTrue(lines.last().startsWith("Score:"))
    }

    /** Sensitivity and averages are well formed. */
    @Test
    fun sensitivityAndAverages() {
        val criterion = DeepEditorCompareScorer.criteria.first()
        val changes = DeepEditorCompareScorer.sensitivity(criterion.id, 2.0)
        assertTrue(changes.all { it.contains("rank") })
        assertEquals(listOf("Unknown criterion: nope"), DeepEditorCompareScorer.sensitivity("nope", 2.0))
        val averages = DeepEditorCompareScorer.criterionAverages()
        assertEquals(DeepEditorCompareScorer.criteria.size, averages.size)
        assertTrue(averages.values.all { it in 0.0..1.0 })
    }

    /** Tag ranking only returns tagged candidates. */
    @Test
    fun tagRanking() {
        val tagged = DeepEditorCompareScorer.rankedWithTag("kotlin")
        assertTrue(tagged.isNotEmpty())
        assertTrue(tagged.all { it.candidate.hasTag("kotlin") })
    }

    /** Zeroing weights removes their influence. */
    @Test
    fun weightOverrideChangesScore() {
        val candidate = DeepEditorCompareScorer.candidates.first()
        val zeroed = DeepEditorCompareScorer.criteria.associate { it.id to 0.0 }
        assertEquals(0.0, DeepEditorCompareScorer.score(candidate, zeroed).score)
    }
}
