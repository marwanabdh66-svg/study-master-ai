package com.studymaster.ai.learning

import kotlin.math.abs

/**
 * Geometry rules for a single-sided page rotating around its vertical spine.
 * The back face is mirrored by a Y rotation, so horizontal scale is inverted
 * after the page crosses edge-on to keep text readable.
 */
object BookPageFlipGeometry {
    const val TURN_ANGLE_DEGREES = 180f
    const val EDGE_ON_ANGLE_DEGREES = 90f

    fun horizontalScale(rotationYDegrees: Float): Float {
        require(rotationYDegrees.isFinite())
        return if (abs(rotationYDegrees) > EDGE_ON_ANGLE_DEGREES) -1f else 1f
    }
}
