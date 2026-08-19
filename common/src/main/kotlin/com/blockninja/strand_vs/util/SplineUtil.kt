package com.blockninja.strand_vs.util

import com.blockninja.strand_vs.util.BezierUtil.ControlPoint
import com.blockninja.strand_vs.util.BezierUtil.CurvePoint
import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.core.impl.shadow.cu
import kotlin.math.floor

class SplineUtil {
    class Spline() {
        private var u = 0.0
        private val curves = mutableListOf<BezierUtil.BezierCurve3D>()

        fun clear() {
            curves.clear()
        }

        fun pop() {
            curves.removeLastOrNull()
        }

        fun addCurve(curve: BezierUtil.BezierCurve3D) {
            if (curves.isEmpty()) {
                curves.add(curve)
                return
            }

            val lastCurve = curves.last()

            val difference = lastCurve.p3.position
                .sub(lastCurve.p2.position, Vector3d())

            val newPoint = lastCurve.p3.position
                .add(difference, Vector3d())

            val adjustedCurve = curve.copy(
                p0 = lastCurve.p3,
                p1 = BezierUtil.ControlPoint(
                    newPoint,
                    lastCurve.p3.up
                )
            )

            curves.add(adjustedCurve)
        }

        fun interpolate(u: Double): Vector3d {
            u.coerceIn(0.0, curves.size.toDouble())
            val i = floor(u).toInt()
            val t = u % 1

            val curve = curves.getOrNull(i) ?: return Vector3d()

            return curve.interpolate(t)
        }

        fun interpolateRoll(u: Double): Vector3d {
            u.coerceIn(0.0, curves.size.toDouble())
            val i = floor(u).toInt()
            val t = u % 1

            val curve = curves.getOrNull(i) ?: return Vector3d()

            return curve.interpolateRoll(t)
        }

        fun tangent(u: Double): Vector3d {
            u.coerceIn(0.0, curves.size.toDouble())
            val i = floor(u).toInt()
            val t = u % 1

            val curve = curves.getOrNull(i) ?: return Vector3d()

            return curve.tangent(t)
        }

        fun closestPoint(point: Vector3dc): CurvePoint {
            var minT = 0.0
            var maxT = curves.size.toDouble()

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
            curves.forEach { curve ->
                curve.forEachControlPoint(f)
            }
        }

        fun incrementU(u: Double, change: Double = 0.1): Double {
            var u = u
            if (!u.isFinite()) {
                u = 0.0
            }
            return (u + change) % curves.size
        }
    }
}