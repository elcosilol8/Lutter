package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * 2D affine transform matrix:
 *   | a c tx |
 *   | b d ty |
 * Used for hit testing through scaled/rotated subtrees and for
 * composing nested transforms.
 */
public data class DpMatrix(
    public val a: Double = 1.0,
    public val b: Double = 0.0,
    public val c: Double = 0.0,
    public val d: Double = 1.0,
    public val tx: Double = 0.0,
    public val ty: Double = 0.0,
) {
    /**
     * Transforms a point.
     */
    public fun apply(point: MtOffset): MtOffset =
        MtOffset(
            a * point.x + c * point.y + tx,
            b * point.x + d * point.y + ty,
        )

    /**
     * Transforms a size (no translation).
     */
    public fun applySize(size: MtSize): MtSize =
        MtSize(
            kotlin.math.abs(a * size.width + c * size.height),
            kotlin.math.abs(b * size.width + d * size.height),
        )

    /**
     * Axis-aligned bounds of a transformed rect.
     */
    public fun applyRect(rect: MtRect): MtRect {
        val corners =
            listOf(
                apply(MtOffset(rect.left, rect.top)),
                apply(MtOffset(rect.right, rect.top)),
                apply(MtOffset(rect.left, rect.bottom)),
                apply(MtOffset(rect.right, rect.bottom)),
            )
        return MtRect(
            left = corners.minOf { it.x },
            top = corners.minOf { it.y },
            right = corners.maxOf { it.x },
            bottom = corners.maxOf { it.y },
        )
    }

    /**
     * Composition: this transform applied after [other].
     */
    public operator fun times(other: DpMatrix): DpMatrix =
        DpMatrix(
            a = a * other.a + c * other.b,
            b = b * other.a + d * other.b,
            c = a * other.c + c * other.d,
            d = b * other.c + d * other.d,
            tx = a * other.tx + c * other.ty + tx,
            ty = b * other.tx + d * other.ty + ty,
        )

    /**
     * Determinant; zero means the transform collapses space.
     */
    public val determinant: Double get() = a * d - b * c

    /**
     * Inverse transform, or null when singular.
     */
    public fun inverse(): DpMatrix? {
        val det = determinant
        if (kotlin.math.abs(det) < 1.0e-12) return null
        val invA = d / det
        val invB = -b / det
        val invC = -c / det
        val invD = a / det
        return DpMatrix(
            a = invA,
            b = invB,
            c = invC,
            d = invD,
            tx = -(invA * tx + invC * ty),
            ty = -(invB * tx + invD * ty),
        )
    }

    /**
     * True when this is the identity transform.
     */
    public val isIdentity: Boolean
        get() = a == 1.0 && b == 0.0 && c == 0.0 && d == 1.0 && tx == 0.0 && ty == 0.0

    /**
     * Horizontal scale factor magnitude.
     */
    public val scaleX: Double get() = kotlin.math.sqrt(a * a + b * b)

    /**
     * Vertical scale factor magnitude.
     */
    public val scaleY: Double get() = kotlin.math.sqrt(c * c + d * d)

    /**
     * Rotation angle in radians (from the x axis).
     */
    public val rotation: Double get() = kotlin.math.atan2(b, a)

    /**
     * Interpolates toward [other] component-wise.
     */
    public fun lerpTo(
        other: DpMatrix,
        fraction: Double,
    ): DpMatrix =
        DpMatrix(
            a = DpMath.lerp(a, other.a, fraction),
            b = DpMath.lerp(b, other.b, fraction),
            c = DpMath.lerp(c, other.c, fraction),
            d = DpMath.lerp(d, other.d, fraction),
            tx = DpMath.lerp(tx, other.tx, fraction),
            ty = DpMath.lerp(ty, other.ty, fraction),
        )

    public companion object {
        /**
         * Identity transform.
         */
        public val Identity: DpMatrix = DpMatrix()

        /**
         * Translation.
         */
        public fun translate(
            x: Double,
            y: Double,
        ): DpMatrix = DpMatrix(tx = x, ty = y)

        /**
         * Scale about the origin.
         */
        public fun scale(
            sx: Double,
            sy: Double = sx,
        ): DpMatrix = DpMatrix(a = sx, d = sy)

        /**
         * Scale about a pivot point.
         */
        public fun scaleAbout(
            sx: Double,
            sy: Double,
            pivot: MtOffset,
        ): DpMatrix = translate(pivot.x, pivot.y) * scale(sx, sy) * translate(-pivot.x, -pivot.y)

        /**
         * Rotation in radians about the origin.
         */
        public fun rotate(radians: Double): DpMatrix {
            val cos = kotlin.math.cos(radians)
            val sin = kotlin.math.sin(radians)
            return DpMatrix(a = cos, b = sin, c = -sin, d = cos)
        }

        /**
         * Rotation about a pivot point.
         */
        public fun rotateAbout(
            radians: Double,
            pivot: MtOffset,
        ): DpMatrix = translate(pivot.x, pivot.y) * rotate(radians) * translate(-pivot.x, -pivot.y)

        /**
         * Skew by tangents of the given angles.
         */
        public fun skew(
            xRadians: Double,
            yRadians: Double,
        ): DpMatrix = DpMatrix(c = kotlin.math.tan(xRadians), b = kotlin.math.tan(yRadians))

        /**
         * Builds from translation, rotation, scale and pivot, the
         * usual UI transform property set, in that order.
         */
        public fun fromProperties(
            translation: MtOffset = MtOffset.Zero,
            rotationRadians: Double = 0.0,
            scaleX: Double = 1.0,
            scaleY: Double = 1.0,
            pivot: MtOffset = MtOffset.Zero,
        ): DpMatrix =
            translate(translation.x, translation.y) *
                translate(pivot.x, pivot.y) *
                rotate(rotationRadians) *
                scale(scaleX, scaleY) *
                translate(-pivot.x, -pivot.y)
    }
}

/**
 * Node in a hit-test tree with a local transform and clip.
 */
public data class DpHitNode(
    public val id: String,
    public val rect: MtRect,
    public val transform: DpMatrix = DpMatrix.Identity,
    public val children: List<DpHitNode> = emptyList(),
    public val hitTestable: Boolean = true,
    public val clips: Boolean = false,
    public val cornerRadius: Double = 0.0,
)

/**
 * Hit testing through transform trees: points are mapped into each
 * node's local space with inverse transforms, clips prune
 * subtrees, rounded corners reject corner points, and children are
 * tested in reverse paint order.
 */
public object DpHitTester {
    /**
     * Deepest hit node id at [point], or null.
     */
    public fun hitTest(
        root: DpHitNode,
        point: MtOffset,
    ): String? = hitPath(root, point).firstOrNull()

    /**
     * Hit path from deepest node up to the root.
     */
    public fun hitPath(
        root: DpHitNode,
        point: MtOffset,
    ): List<String> {
        val path = mutableListOf<String>()

        fun walk(
            node: DpHitNode,
            parentTransform: DpMatrix,
        ): Boolean {
            val world = parentTransform * node.transform
            val inverse = world.inverse() ?: return false
            val local = inverse.apply(point)
            if (node.clips && !containsLocal(node, local)) return false
            for (child in node.children.asReversed()) {
                if (walk(child, world)) {
                    path += node.id
                    return true
                }
            }
            if (node.hitTestable && containsLocal(node, local)) {
                path += node.id
                return true
            }
            return false
        }
        walk(root, DpMatrix.Identity)
        return path
    }

    private fun containsLocal(
        node: DpHitNode,
        local: MtOffset,
    ): Boolean {
        if (!node.rect.contains(local)) return false
        val radius = node.cornerRadius
        if (radius <= 0.0) return true
        val rect = node.rect
        val cx =
            when {
                local.x < rect.left + radius -> rect.left + radius
                local.x > rect.right - radius -> rect.right - radius
                else -> return true
            }
        val cy =
            when {
                local.y < rect.top + radius -> rect.top + radius
                local.y > rect.bottom - radius -> rect.bottom - radius
                else -> return true
            }
        val dx = local.x - cx
        val dy = local.y - cy
        return dx * dx + dy * dy <= radius * radius
    }

    /**
     * World-space bounds of the node with [id] in the tree.
     */
    public fun worldBounds(
        root: DpHitNode,
        id: String,
    ): MtRect? {
        fun walk(
            node: DpHitNode,
            parentTransform: DpMatrix,
        ): MtRect? {
            val world = parentTransform * node.transform
            if (node.id == id) return world.applyRect(node.rect)
            for (child in node.children) {
                walk(child, world)?.let { return it }
            }
            return null
        }
        return walk(root, DpMatrix.Identity)
    }

    /**
     * Converts a world point into the local space of node [id].
     */
    public fun toLocal(
        root: DpHitNode,
        id: String,
        point: MtOffset,
    ): MtOffset? {
        fun walk(
            node: DpHitNode,
            parentTransform: DpMatrix,
        ): MtOffset? {
            val world = parentTransform * node.transform
            if (node.id == id) return world.inverse()?.apply(point)
            for (child in node.children) {
                walk(child, world)?.let { return it }
            }
            return null
        }
        return walk(root, DpMatrix.Identity)
    }

    /**
     * Nodes intersecting [region] in world space, in paint order.
     */
    public fun nodesInRegion(
        root: DpHitNode,
        region: MtRect,
    ): List<String> {
        val result = mutableListOf<String>()

        fun walk(
            node: DpHitNode,
            parentTransform: DpMatrix,
        ) {
            val world = parentTransform * node.transform
            val bounds = world.applyRect(node.rect)
            if (node.hitTestable && bounds.overlaps(region)) result += node.id
            for (child in node.children) walk(child, world)
        }
        walk(root, DpMatrix.Identity)
        return result
    }
}

/**
 * Pointer capture and hover tracking over a hit tree.
 */
public class DpPointerTracker {
    private val captured = mutableMapOf<Int, String>()
    private val hovered = mutableSetOf<String>()

    /**
     * Captures [pointerId] to [nodeId] until release.
     */
    public fun capture(
        pointerId: Int,
        nodeId: String,
    ) {
        captured[pointerId] = nodeId
    }

    /**
     * Node capturing [pointerId], or null.
     */
    public fun capturedBy(pointerId: Int): String? = captured[pointerId]

    /**
     * Releases capture for [pointerId].
     */
    public fun release(pointerId: Int): String? = captured.remove(pointerId)

    /**
     * Updates hover from a hit path; returns entered and exited ids.
     */
    public fun updateHover(hitPath: List<String>): Pair<Set<String>, Set<String>> {
        val now = hitPath.toSet()
        val entered = now - hovered
        val exited = hovered - now
        hovered.clear()
        hovered += now
        return entered to exited
    }

    /**
     * Currently hovered node ids.
     */
    public fun hoveredIds(): Set<String> = hovered.toSet()

    /**
     * Clears capture and hover state.
     */
    public fun clear() {
        captured.clear()
        hovered.clear()
    }
}
