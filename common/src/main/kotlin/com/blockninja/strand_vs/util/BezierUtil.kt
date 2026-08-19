package com.blockninja.strand_vs.util

import org.joml.Vector3d
import org.joml.Vector3dc

object BezierUtil {
    data class ControlPoint(val position: Vector3dc, val up: Vector3dc)
    data class CurvePoint(val position: Vector3d, val t: Double)

    data class BezierCurve3D(val p0: ControlPoint, val p1: ControlPoint, val p2: ControlPoint, val p3: ControlPoint) {

        // TODO: use bernstien to be faster
        fun interpolate(t: Double): Vector3d {
            val t = t.coerceIn(0.0..1.0)
            val line00 = p0.position.lerp(p1.position, t, Vector3d())
            val line01 = p1.position.lerp(p2.position, t, Vector3d())
            val line02 = p2.position.lerp(p3.position, t, Vector3d())

            val line10 = line00.lerp(line01, t, Vector3d())
            val line11 = line01.lerp(line02, t, Vector3d())

            val line20 = line10.lerp(line11, t, Vector3d())

            return line20
        }

        fun interpolateRoll(t: Double): Vector3d {
            val t = t.coerceIn(0.0..1.0)
            val line00 = p0.up.lerp(p1.up, t, Vector3d())
            val line01 = p1.up.lerp(p2.up, t, Vector3d())
            val line02 = p2.up.lerp(p3.up, t, Vector3d())

            val line10 = line00.lerp(line01, t, Vector3d())
            val line11 = line01.lerp(line02, t, Vector3d())

            val line20 = line10.lerp(line11, t, Vector3d())

            return line20
        }

        fun closestPoint(point: Vector3dc): CurvePoint {
            var minT = 0.0
            var maxT = 1.0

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