package com.blockninja.strand_vs.util

import com.blockninja.strand_vs.util.BezierUtil.ControlPoint
import com.blockninja.strand_vs.util.BezierUtil.CurvePoint
import org.joml.Vector3d
import org.joml.Vector3dc
import kotlin.math.floor

class SplineUtil {
    class Spline() {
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
                p1 = ControlPoint(
                    newPoint,
                    lastCurve.p3.up
                )
            )

            curves.add(adjustedCurve)
        }

        fun interpolate(u: Double): Vector3d {
            val u = u.coerceIn(0.0, curves.size.toDouble())
            val i = floor(u).toInt()
            val t = u.mod(1.0)

            val curve = curves.getOrNull(i) ?: return Vector3d()

            return curve.interpolate(t)
        }

        fun interpolateRoll(u: Double): Vector3d {
            val u = u.coerceIn(0.0, curves.size.toDouble())
            val i = floor(u).toInt()
            val t = u % 1

            val curve = curves.getOrNull(i) ?: return Vector3d()

            return curve.interpolateRoll(t)
        }

        fun tangent(u: Double): Vector3d {
            val u = u.coerceIn(0.0, curves.size.toDouble())
            val i = floor(u).toInt()
            val t = u % 1

            val curve = curves.getOrNull(i) ?: return Vector3d()

            return curve.tangent(t)
        }

        fun closestPoint(point: Vector3dc): CurvePoint {
            // Search every segment for its closest point,
            // then search those points for the closest to us
            // TODO: Analyse performance
            var best: CurvePoint? = null
            var bestD = Double.MAX_VALUE

            curves.forEachIndexed { i, curve ->
                val candidate = curve.closestPoint(point)
                val d = candidate.position.distanceSquared(point)
                if (d < bestD) {
                    bestD = d
                    best = CurvePoint(candidate.position, i + candidate.t)
                }
            }

            return best ?: CurvePoint(Vector3d(), 0.0)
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