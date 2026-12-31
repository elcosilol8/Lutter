package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId

/**
 * A numeric interval with possibly open ends.
 */
public data class DeepInterval(
    val min: Double,
    val max: Double,
) {
    /**
     * True when the interval contains no value.
     */
    val isEmpty: Boolean get() = min > max

    /**
     * Width of the interval.
     */
    val width: Double get() = if (isEmpty) 0.0 else max - min

    /**
     * True when a value lies inside.
     */
    public fun contains(value: Double): Boolean = value in min..max

    /**
     * Intersection with another interval.
     */
    public fun intersect(other: DeepInterval): DeepInterval = DeepInterval(maxOf(min, other.min), minOf(max, other.max))

    /**
     * Smallest interval covering both.
     */
    public fun union(other: DeepInterval): DeepInterval = DeepInterval(minOf(min, other.min), maxOf(max, other.max))

    /**
     * Clamps a value into the interval.
     */
    public fun clamp(value: Double): Double = value.coerceIn(min, max)

    public companion object {
        /**
         * The unrestricted interval.
         */
        public val ANY: DeepInterval = DeepInterval(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)
    }
}

/**
 * One linear constraint over named variables: sum of coefficients times variables compared to a bound.
 */
public data class DeepLinearConstraint(
    val name: String,
    val coefficients: Map<String, Double>,
    val op: DeepCompareOp,
    val bound: Double,
) {
    /**
     * Left hand side value under an assignment, missing variables count as zero.
     */
    public fun evaluate(assignment: Map<String, Double>): Double =
        coefficients.entries.sumOf { (variable, coefficient) -> coefficient * (assignment[variable] ?: 0.0) }

    /**
     * True when the assignment satisfies the constraint.
     */
    public fun isSatisfiedBy(assignment: Map<String, Double>): Boolean {
        val value = evaluate(assignment)
        return when (op) {
            DeepCompareOp.LT -> value < bound
            DeepCompareOp.LTE -> value <= bound + 1e-9
            DeepCompareOp.GT -> value > bound
            DeepCompareOp.GTE -> value >= bound - 1e-9
            DeepCompareOp.EQ -> kotlin.math.abs(value - bound) <= 1e-9
            else -> value != bound
        }
    }

    /**
     * Amount by which an assignment violates the constraint, zero when satisfied.
     */
    public fun violation(assignment: Map<String, Double>): Double {
        val value = evaluate(assignment)
        return when (op) {
            DeepCompareOp.LTE, DeepCompareOp.LT -> maxOf(0.0, value - bound)
            DeepCompareOp.GTE, DeepCompareOp.GT -> maxOf(0.0, bound - value)
            DeepCompareOp.EQ -> kotlin.math.abs(value - bound)
            else -> if (value == bound) 1.0 else 0.0
        }
    }
}

/**
 * Interval propagation solver for layout-style constraint systems.
 */
public class DeepConstraintSolver {
    private val domains = mutableMapOf<String, DeepInterval>()
    private val constraints = mutableListOf<DeepLinearConstraint>()

    /**
     * Declares a variable with an initial domain.
     */
    public fun variable(
        name: String,
        domain: DeepInterval = DeepInterval.ANY,
    ): DeepConstraintSolver {
        domains[name] = (domains[name] ?: DeepInterval.ANY).intersect(domain)
        return this
    }

    /**
     * Adds a constraint, declaring its variables as needed.
     */
    public fun add(constraint: DeepLinearConstraint): DeepConstraintSolver {
        constraints.add(constraint)
        for (variable in constraint.coefficients.keys) {
            if (variable !in domains) domains[variable] = DeepInterval.ANY
        }
        return this
    }

    /**
     * Convenience for a simple bound on one variable.
     */
    public fun bound(
        name: String,
        variable: String,
        op: DeepCompareOp,
        value: Double,
    ): DeepConstraintSolver = add(DeepLinearConstraint(name, mapOf(variable to 1.0), op, value))

    /**
     * Propagates intervals until fixpoint or contradiction; returns success.
     */
    public fun propagate(maxRounds: Int = 100): Boolean {
        repeat(maxRounds) {
            var changed = false
            for (constraint in constraints) {
                if (constraint.coefficients.size != 1) continue
                val (variable, coefficient) = constraint.coefficients.entries.first()
                if (coefficient == 0.0) continue
                val limit = constraint.bound / coefficient
                val current = domains.getValue(variable)
                val upperBound = constraint.op == DeepCompareOp.LTE || constraint.op == DeepCompareOp.LT
                val lowerBound = constraint.op == DeepCompareOp.GTE || constraint.op == DeepCompareOp.GT
                val narrowed =
                    when {
                        coefficient > 0 && upperBound -> {
                            current.intersect(DeepInterval(Double.NEGATIVE_INFINITY, limit))
                        }

                        coefficient > 0 && lowerBound -> {
                            current.intersect(DeepInterval(limit, Double.POSITIVE_INFINITY))
                        }

                        coefficient < 0 && upperBound -> {
                            current.intersect(DeepInterval(limit, Double.POSITIVE_INFINITY))
                        }

                        coefficient < 0 && lowerBound -> {
                            current.intersect(DeepInterval(Double.NEGATIVE_INFINITY, limit))
                        }

                        constraint.op == DeepCompareOp.EQ -> {
                            current.intersect(DeepInterval(limit, limit))
                        }

                        else -> {
                            current
                        }
                    }
                if (narrowed != current) {
                    domains[variable] = narrowed
                    changed = true
                }
                if (narrowed.isEmpty) return false
            }
            if (!changed) return domains.values.none { it.isEmpty }
        }
        return domains.values.none { it.isEmpty }
    }

    /**
     * Current domain of a variable.
     */
    public fun domain(variable: String): DeepInterval = domains[variable] ?: DeepInterval.ANY

    /**
     * All variable domains after propagation.
     */
    public fun domains(): Map<String, DeepInterval> = domains.toMap()

    /**
     * Picks a concrete assignment inside propagated domains, preferring midpoints.
     */
    public fun solve(): Map<String, Double>? {
        if (!propagate()) return null
        val assignment = mutableMapOf<String, Double>()
        for ((variable, domain) in domains) {
            assignment[variable] =
                when {
                    domain.min.isFinite() && domain.max.isFinite() -> (domain.min + domain.max) / 2
                    domain.min.isFinite() -> domain.min
                    domain.max.isFinite() -> domain.max
                    else -> 0.0
                }
        }
        val violated = constraints.filter { !it.isSatisfiedBy(assignment) }
        if (violated.isEmpty()) return assignment
        return repair(assignment, violated)
    }

    private fun repair(
        assignment: MutableMap<String, Double>,
        violated: List<DeepLinearConstraint>,
    ): Map<String, Double>? {
        var current = violated
        repeat(200) {
            if (current.isEmpty()) return assignment
            for (constraint in current) {
                val delta = constraint.bound - constraint.evaluate(assignment)
                val adjustable =
                    constraint.coefficients.entries
                        .firstOrNull { it.value != 0.0 } ?: continue
                val variable = adjustable.key
                val proposed = (assignment[variable] ?: 0.0) + delta / adjustable.value
                assignment[variable] = domain(variable).clamp(proposed)
            }
            current = constraints.filter { !it.isSatisfiedBy(assignment) }
        }
        return if (current.isEmpty()) assignment else null
    }

    /**
     * Constraints violated by a candidate assignment.
     */
    public fun violations(assignment: Map<String, Double>): List<DeepLinearConstraint> =
        constraints.filter { !it.isSatisfiedBy(assignment) }

    /**
     * Total violation magnitude of an assignment.
     */
    public fun totalViolation(assignment: Map<String, Double>): Double = constraints.sumOf { it.violation(assignment) }
}

/**
 * One layout constraint finding for a node.
 */
public data class DeepLayoutIssue(
    val nodeId: MtId,
    val kind: String,
    val message: String,
    val measured: Double,
    val limit: Double,
)

/**
 * Constraint checks derived from layout semantics of a document.
 */
public object DeepLayoutConstraints {
    /**
     * Spacing values that sit off the given scale grid.
     */
    public fun offGridSpacing(
        document: MtDocument,
        scale: Double = 4.0,
    ): List<DeepLayoutIssue> {
        val issues = mutableListOf<DeepLayoutIssue>()
        for (ctx in DeepTree.documentContexts(document)) {
            for (prop in listOf("padding", "margin", "gap")) {
                val value = DeepCheck.number(ctx.node, prop) ?: continue
                val remainder = value % scale
                if (remainder != 0.0 && value != 0.0) {
                    issues.add(
                        DeepLayoutIssue(
                            ctx.node.id,
                            ctx.node.kind,
                            prop + "=" + value + " is off the " + scale + "dp grid",
                            value,
                            scale,
                        ),
                    )
                }
            }
        }
        return issues
    }

    /**
     * Nodes whose fixed width plus margins exceed a viewport width.
     */
    public fun overflowingWidths(
        document: MtDocument,
        viewportWidth: Double,
    ): List<DeepLayoutIssue> {
        val issues = mutableListOf<DeepLayoutIssue>()
        for (ctx in DeepTree.documentContexts(document)) {
            val width = DeepCheck.number(ctx.node, "width") ?: continue
            val margin = DeepCheck.number(ctx.node, "margin") ?: 0.0
            val total = width + margin * 2
            if (total > viewportWidth) {
                issues.add(
                    DeepLayoutIssue(
                        ctx.node.id,
                        ctx.node.kind,
                        "width " + width + " plus margins exceeds viewport " + viewportWidth,
                        total,
                        viewportWidth,
                    ),
                )
            }
        }
        return issues
    }

    /**
     * Rows whose fixed child widths plus gaps exceed the row width budget.
     */
    public fun rowOverflow(
        document: MtDocument,
        budget: Double,
    ): List<DeepLayoutIssue> {
        val issues = mutableListOf<DeepLayoutIssue>()
        for (ctx in DeepCheck.ofKind(document, "Row")) {
            val gap = DeepCheck.number(ctx.node, "gap") ?: 0.0
            val padding = DeepCheck.number(ctx.node, "padding") ?: 0.0
            val childWidths = ctx.node.children.mapNotNull { DeepCheck.number(it, "width") }
            if (childWidths.size != ctx.node.children.size) continue
            val total = childWidths.sum() + gap * maxOf(0, childWidths.size - 1) + padding * 2
            if (total > budget) {
                issues.add(
                    DeepLayoutIssue(
                        ctx.node.id,
                        "Row",
                        "children total " + total + " over budget " + budget,
                        total,
                        budget,
                    ),
                )
            }
        }
        return issues
    }

    /**
     * Columns whose fixed child heights exceed a height budget.
     */
    public fun columnOverflow(
        document: MtDocument,
        budget: Double,
    ): List<DeepLayoutIssue> {
        val issues = mutableListOf<DeepLayoutIssue>()
        for (ctx in DeepCheck.ofKind(document, "Column")) {
            val gap = DeepCheck.number(ctx.node, "gap") ?: 0.0
            val padding = DeepCheck.number(ctx.node, "padding") ?: 0.0
            val childHeights = ctx.node.children.mapNotNull { DeepCheck.number(it, "height") }
            if (childHeights.isEmpty()) continue
            val total = childHeights.sum() + gap * maxOf(0, childHeights.size - 1) + padding * 2
            if (total > budget) {
                issues.add(
                    DeepLayoutIssue(
                        ctx.node.id,
                        "Column",
                        "children total " + total + " over budget " + budget,
                        total,
                        budget,
                    ),
                )
            }
        }
        return issues
    }

    /**
     * Aspect ratio props inconsistent with fixed width and height.
     */
    public fun aspectRatioMismatch(
        document: MtDocument,
        tolerance: Double = 0.01,
    ): List<DeepLayoutIssue> {
        val issues = mutableListOf<DeepLayoutIssue>()
        for (ctx in DeepTree.documentContexts(document)) {
            val ratio = DeepCheck.number(ctx.node, "aspectRatio") ?: continue
            val width = DeepCheck.number(ctx.node, "width") ?: continue
            val height = DeepCheck.number(ctx.node, "height") ?: continue
            if (height == 0.0) continue
            val actual = width / height
            if (kotlin.math.abs(actual - ratio) > tolerance) {
                issues.add(
                    DeepLayoutIssue(
                        ctx.node.id,
                        ctx.node.kind,
                        "aspectRatio " + ratio + " but width/height is " + actual,
                        actual,
                        ratio,
                    ),
                )
            }
        }
        return issues
    }

    /**
     * Grid column counts that leave a mostly empty last row.
     */
    public fun gridRaggedRows(document: MtDocument): List<DeepLayoutIssue> {
        val issues = mutableListOf<DeepLayoutIssue>()
        for (ctx in DeepCheck.ofKind(document, "Grid")) {
            val columns = DeepCheck.number(ctx.node, "columns")?.toInt() ?: continue
            if (columns <= 0) continue
            val remainder = ctx.node.children.size % columns
            if (remainder == 1 && ctx.node.children.size > columns) {
                issues.add(
                    DeepLayoutIssue(
                        ctx.node.id,
                        "Grid",
                        "last row has a single item across " + columns + " columns",
                        remainder.toDouble(),
                        columns.toDouble(),
                    ),
                )
            }
        }
        return issues
    }

    /**
     * Solves equal distribution of a total width across weighted children.
     */
    public fun distribute(
        total: Double,
        weights: List<Double>,
        gap: Double = 0.0,
    ): List<Double> {
        if (weights.isEmpty()) return emptyList()
        val available = total - gap * (weights.size - 1)
        val weightSum = weights.sum()
        if (weightSum <= 0) return weights.map { available / weights.size }
        return weights.map { available * it / weightSum }
    }

    /**
     * Distributes with per-child min and max clamps, redistributing the rest.
     */
    public fun distributeClamped(
        total: Double,
        weights: List<Double>,
        mins: List<Double>,
        maxs: List<Double>,
        gap: Double = 0.0,
    ): List<Double> {
        val count = weights.size
        if (count == 0) return emptyList()
        val available = total - gap * (count - 1)
        val result = DoubleArray(count) { Double.NaN }
        var remaining = available
        var free = (0 until count).toMutableList()
        var guard = 0
        while (free.isNotEmpty() && guard < count + 2) {
            guard++
            val weightSum = free.sumOf { weights[it] }
            var clampedAny = false
            for (index in free.toList()) {
                val share =
                    if (weightSum > 0) {
                        remaining * weights[index] / weightSum
                    } else {
                        remaining / free.size
                    }
                when {
                    share < mins[index] -> {
                        result[index] = mins[index]
                        remaining -= mins[index]
                        free.remove(index)
                        clampedAny = true
                    }

                    share > maxs[index] -> {
                        result[index] = maxs[index]
                        remaining -= maxs[index]
                        free.remove(index)
                        clampedAny = true
                    }
                }
            }
            if (!clampedAny) {
                for (index in free) {
                    result[index] =
                        if (weightSum > 0) {
                            remaining * weights[index] / weightSum
                        } else {
                            remaining / free.size
                        }
                }
                free = mutableListOf()
            }
        }
        return result.toList()
    }

    /**
     * Builds a solver for a row of weighted children inside a viewport.
     */
    public fun rowSolver(
        viewportWidth: Double,
        childIds: List<String>,
        minWidth: Double = 48.0,
    ): DeepConstraintSolver {
        val solver = DeepConstraintSolver()
        for (id in childIds) {
            solver.variable(id, DeepInterval(minWidth, viewportWidth))
        }
        solver.add(
            DeepLinearConstraint(
                "row-fits",
                childIds.associateWith { 1.0 },
                DeepCompareOp.LTE,
                viewportWidth,
            ),
        )
        return solver
    }
}
