package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the tool routing scoring model. */
class DeepMcpRoutingScorerTest {
    /** Criteria and candidates pass structural validation. */
    @Test
    fun dataValid() {
        assertTrue(DeepMcpRoutingScorer.validate().isEmpty(), DeepMcpRoutingScorer.validate().joinToString())
    }

    /** Declared criteria and candidate counts hold. */
    @Test
    fun counts() {
        assertEquals(7, DeepMcpRoutingScorer.criteria.size)
        assertEquals(14, DeepMcpRoutingScorer.candidates.size)
    }

    /** Ranking covers every candidate exactly once. */
    @Test
    fun rankCoversAll() {
        val ranked = DeepMcpRoutingScorer.rank()
        assertEquals(DeepMcpRoutingScorer.candidates.size, ranked.size)
        assertEquals(ranked.size, ranked.map { it.candidate.id }.distinct().size)
        for (index in 1 until ranked.size) {
            assertTrue(ranked[index - 1].score >= ranked[index].score)
        }
    }

    /** Scores and contributions stay in range and add up. */
    @Test
    fun scoresInRange() {
        for (scored in DeepMcpRoutingScorer.rank()) {
            assertTrue(scored.score in 0.0..100.0)
            val sum = scored.contributions.sumOf { it.points }
            assertTrue(kotlin.math.abs(sum - scored.score) < 0.000001)
            assertTrue(scored.contributions.all { it.normalized in 0.0..1.0 })
        }
    }

    /** Grade bands follow the declared thresholds. */
    @Test
    fun grades() {
        assertEquals("A", DeepMcpRoutingScorer.gradeFor(90.0))
        assertEquals("B", DeepMcpRoutingScorer.gradeFor(70.0))
        assertEquals("E", DeepMcpRoutingScorer.gradeFor(10.0))
    }

    /** Normalization respects criterion direction and clamps. */
    @Test
    fun normalizationDirection() {
        for (criterion in DeepMcpRoutingScorer.criteria) {
            val atMin = DeepMcpRoutingScorer.normalized(criterion, criterion.minValue)
            val atMax = DeepMcpRoutingScorer.normalized(criterion, criterion.maxValue)
            if (criterion.higherIsBetter) {
                assertEquals(0.0, atMin)
                assertEquals(1.0, atMax)
            } else {
                assertEquals(1.0, atMin)
                assertEquals(0.0, atMax)
            }
            assertTrue(DeepMcpRoutingScorer.normalized(criterion, criterion.maxValue + 1000.0) in 0.0..1.0)
        }
    }

    /** Top and minimum score filters behave. */
    @Test
    fun topAndMinScore() {
        assertEquals(3, DeepMcpRoutingScorer.top(3).size)
        assertTrue(DeepMcpRoutingScorer.top(0).isEmpty())
        assertTrue(DeepMcpRoutingScorer.rank(minScore = 101.0).isEmpty())
        assertEquals(
            DeepMcpRoutingScorer
                .rank()
                .first()
                .candidate.id,
            DeepMcpRoutingScorer
                .top(1)
                .single()
                .candidate.id,
        )
    }

    /** Explanation names the candidate and weakest area. */
    @Test
    fun explainMentionsCandidate() {
        val text = DeepMcpRoutingScorer.explain("list-documents")
        assertTrue(text.contains("List Documents"))
        assertTrue(text.contains("Weakest:"))
        assertTrue(DeepMcpRoutingScorer.explain("no-such").contains("Unknown"))
    }

    /** Pareto frontier members are not dominated. */
    @Test
    fun paretoFrontier() {
        val frontier = DeepMcpRoutingScorer.paretoFrontier()
        assertTrue(frontier.isNotEmpty())
        for (member in frontier) {
            assertTrue(
                DeepMcpRoutingScorer.candidates.none { other ->
                    other.id != member.id && DeepMcpRoutingScorer.dominates(other, member)
                },
            )
        }
        assertFalse(
            DeepMcpRoutingScorer.dominates(
                DeepMcpRoutingScorer.candidates.first(),
                DeepMcpRoutingScorer.candidates.first(),
            ),
        )
    }

    /** Comparison covers every criterion plus the score. */
    @Test
    fun compareLines() {
        val lines = DeepMcpRoutingScorer.compare("list-documents", "read-document")
        assertEquals(9, lines.size)
        assertTrue(lines.last().startsWith("Score:"))
    }

    /** Sensitivity and averages are well formed. */
    @Test
    fun sensitivityAndAverages() {
        val criterion = DeepMcpRoutingScorer.criteria.first()
        val changes = DeepMcpRoutingScorer.sensitivity(criterion.id, 2.0)
        assertTrue(changes.all { it.contains("rank") })
        assertEquals(listOf("Unknown criterion: nope"), DeepMcpRoutingScorer.sensitivity("nope", 2.0))
        val averages = DeepMcpRoutingScorer.criterionAverages()
        assertEquals(DeepMcpRoutingScorer.criteria.size, averages.size)
        assertTrue(averages.values.all { it in 0.0..1.0 })
    }

    /** Tag ranking only returns tagged candidates. */
    @Test
    fun tagRanking() {
        val tagged = DeepMcpRoutingScorer.rankedWithTag("read")
        assertTrue(tagged.isNotEmpty())
        assertTrue(tagged.all { it.candidate.hasTag("read") })
    }

    /** Zeroing weights removes their influence. */
    @Test
    fun weightOverrideChangesScore() {
        val candidate = DeepMcpRoutingScorer.candidates.first()
        val zeroed = DeepMcpRoutingScorer.criteria.associate { it.id to 0.0 }
        assertEquals(0.0, DeepMcpRoutingScorer.score(candidate, zeroed).score)
    }
}
