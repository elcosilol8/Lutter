package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the target fit scoring model. */
class DeepCliTargetFitScorerTest {
    /** Criteria and candidates pass structural validation. */
    @Test
    fun dataValid() {
        assertTrue(DeepCliTargetFitScorer.validate().isEmpty(), DeepCliTargetFitScorer.validate().joinToString())
    }

    /** Declared criteria and candidate counts hold. */
    @Test
    fun counts() {
        assertEquals(8, DeepCliTargetFitScorer.criteria.size)
        assertEquals(12, DeepCliTargetFitScorer.candidates.size)
    }

    /** Ranking covers every candidate exactly once. */
    @Test
    fun rankCoversAll() {
        val ranked = DeepCliTargetFitScorer.rank()
        assertEquals(DeepCliTargetFitScorer.candidates.size, ranked.size)
        assertEquals(ranked.size, ranked.map { it.candidate.id }.distinct().size)
        for (index in 1 until ranked.size) {
            assertTrue(ranked[index - 1].score >= ranked[index].score)
        }
    }

    /** Scores and contributions stay in range and add up. */
    @Test
    fun scoresInRange() {
        for (scored in DeepCliTargetFitScorer.rank()) {
            assertTrue(scored.score in 0.0..100.0)
            val sum = scored.contributions.sumOf { it.points }
            assertTrue(kotlin.math.abs(sum - scored.score) < 0.000001)
            assertTrue(scored.contributions.all { it.normalized in 0.0..1.0 })
        }
    }

    /** Grade bands follow the declared thresholds. */
    @Test
    fun grades() {
        assertEquals("A", DeepCliTargetFitScorer.gradeFor(90.0))
        assertEquals("B", DeepCliTargetFitScorer.gradeFor(70.0))
        assertEquals("E", DeepCliTargetFitScorer.gradeFor(10.0))
    }

    /** Normalization respects criterion direction and clamps. */
    @Test
    fun normalizationDirection() {
        for (criterion in DeepCliTargetFitScorer.criteria) {
            val atMin = DeepCliTargetFitScorer.normalized(criterion, criterion.minValue)
            val atMax = DeepCliTargetFitScorer.normalized(criterion, criterion.maxValue)
            if (criterion.higherIsBetter) {
                assertEquals(0.0, atMin)
                assertEquals(1.0, atMax)
            } else {
                assertEquals(1.0, atMin)
                assertEquals(0.0, atMax)
            }
            assertTrue(DeepCliTargetFitScorer.normalized(criterion, criterion.maxValue + 1000.0) in 0.0..1.0)
        }
    }

    /** Top and minimum score filters behave. */
    @Test
    fun topAndMinScore() {
        assertEquals(3, DeepCliTargetFitScorer.top(3).size)
        assertTrue(DeepCliTargetFitScorer.top(0).isEmpty())
        assertTrue(DeepCliTargetFitScorer.rank(minScore = 101.0).isEmpty())
        assertEquals(
            DeepCliTargetFitScorer
                .rank()
                .first()
                .candidate.id,
            DeepCliTargetFitScorer
                .top(1)
                .single()
                .candidate.id,
        )
    }

    /** Explanation names the candidate and weakest area. */
    @Test
    fun explainMentionsCandidate() {
        val text = DeepCliTargetFitScorer.explain("compose-mp")
        assertTrue(text.contains("Compose Multiplatform"))
        assertTrue(text.contains("Weakest:"))
        assertTrue(DeepCliTargetFitScorer.explain("no-such").contains("Unknown"))
    }

    /** Pareto frontier members are not dominated. */
    @Test
    fun paretoFrontier() {
        val frontier = DeepCliTargetFitScorer.paretoFrontier()
        assertTrue(frontier.isNotEmpty())
        for (member in frontier) {
            assertTrue(
                DeepCliTargetFitScorer.candidates.none { other ->
                    other.id != member.id && DeepCliTargetFitScorer.dominates(other, member)
                },
            )
        }
        assertFalse(
            DeepCliTargetFitScorer.dominates(
                DeepCliTargetFitScorer.candidates.first(),
                DeepCliTargetFitScorer.candidates.first(),
            ),
        )
    }

    /** Comparison covers every criterion plus the score. */
    @Test
    fun compareLines() {
        val lines = DeepCliTargetFitScorer.compare("compose-mp", "flutter")
        assertEquals(10, lines.size)
        assertTrue(lines.last().startsWith("Score:"))
    }

    /** Sensitivity and averages are well formed. */
    @Test
    fun sensitivityAndAverages() {
        val criterion = DeepCliTargetFitScorer.criteria.first()
        val changes = DeepCliTargetFitScorer.sensitivity(criterion.id, 2.0)
        assertTrue(changes.all { it.contains("rank") })
        assertEquals(listOf("Unknown criterion: nope"), DeepCliTargetFitScorer.sensitivity("nope", 2.0))
        val averages = DeepCliTargetFitScorer.criterionAverages()
        assertEquals(DeepCliTargetFitScorer.criteria.size, averages.size)
        assertTrue(averages.values.all { it in 0.0..1.0 })
    }

    /** Tag ranking only returns tagged candidates. */
    @Test
    fun tagRanking() {
        val tagged = DeepCliTargetFitScorer.rankedWithTag("kotlin")
        assertTrue(tagged.isNotEmpty())
        assertTrue(tagged.all { it.candidate.hasTag("kotlin") })
    }

    /** Zeroing weights removes their influence. */
    @Test
    fun weightOverrideChangesScore() {
        val candidate = DeepCliTargetFitScorer.candidates.first()
        val zeroed = DeepCliTargetFitScorer.criteria.associate { it.id to 0.0 }
        assertEquals(0.0, DeepCliTargetFitScorer.score(candidate, zeroed).score)
    }
}
