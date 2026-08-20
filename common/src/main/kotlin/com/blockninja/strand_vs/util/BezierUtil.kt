package com.blockninja.strand_vs.util

import org.joml.Vector3d
import org.joml.Vector3dc

object BezierUtil {
    data class ControlPoint(val position: Vector3dc, val up: Vector3dc)
    data class CurvePoint(val position: Vector3d, val t: Double)

    data class BezierCurve3D(val p0: ControlPoint, val p1: ControlPoint, val p2: ControlPoint, val p3: ControlPoint) {

        fun interpolate(t: Double): Vector3d {
            val t = t.coerceIn(0.0..1.0)
            val oneMinusT = 1.0 - t

            val b0 = oneMinusT * oneMinusT * oneMinusT
            val b1 = 3.0 * oneMinusT * oneMinusT * t
            val b2 = 3.0 * oneMinusT * t * t
            val b3 = t * t * t

            return Vector3d(p0.position).mul(b0)
                .add(Vector3d(p1.position).mul(b1))
                .add(Vector3d(p2.position).mul(b2))
                .add(Vector3d(p3.position).mul(b3))
        }

        fun interpolateRoll(t: Double): Vector3d {
            val t = t.coerceIn(0.0..1.0)
            val oneMinusT = 1.0 - t

            val b0 = oneMinusT * oneMinusT * oneMinusT
            val b1 = 3.0 * oneMinusT * oneMinusT * t
            val b2 = 3.0 * oneMinusT * t * t
            val b3 = t * t * t

            return Vector3d(p0.up).mul(b0)
                .add(Vector3d(p1.up).mul(b1))
                .add(Vector3d(p2.up).mul(b2))
                .add(Vector3d(p3.up).mul(b3))
        }

        fun closestPoint(point: Vector3dc): CurvePoint {
            // We sample a few to prevent local maxima on S shaped curves
            // TODO: Analyse performance
            val samples = 32
            var bestT = 0.0
            var bestD = Double.MAX_VALUE
            for (i in 0..samples) {
                val t = i.toDouble() / samples
                val d = interpolate(t).distanceSquared(point)
                if (d < bestD) {
                    bestD = d
                    bestT = t
                }
            }

            val step = 1.0 / samples
            var minT = (bestT - step).coerceAtLeast(0.0)
            var maxT = (bestT + step).coerceAtMost(1.0)

            repeat(30) {
                val t1 = minT + (maxT - minT) / 3.0
                val t2 = maxT - (maxT - minT) / 3.0

                val d1 = interpolate(t1).distanceSquared(point)
                val d2 = interpolate(t2).distanceSquared(point)

                if (d1 < d2) {
                    maxT = t2
                } else {
                    minT = t1
                }
            }

            val t = (minT + maxT) / 2.0
            return CurvePoint(interpolate(t), t)
        }

        fun forEachControlPoint(f: (ControlPoint) -> Unit) {
            f.invoke(p0)
            f.invoke(p1)
            f.invoke(p2)
            f.invoke(p3)
        }

        fun tangent(t: Double): Vector3d {
            val t = t.coerceIn(0.0, 1.0)
            val oneMinusT = 1.0 - t

            return Vector3d(p1.position)
                .sub(p0.position)
                .mul(3.0 * oneMinusT * oneMinusT)
                .add(
                    Vector3d(p2.position)
                        .sub(p1.position)
                        .mul(6.0 * oneMinusT * t)
                )
                .add(
                    Vector3d(p3.position)
                        .sub(p2.position)
                        .mul(3.0 * t * t)
                )
        }
    }
}