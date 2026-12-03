package com.blockninja.strand_vs

import com.blockninja.strand_vs.StrandVSMod.spline
import com.blockninja.strand_vs.block.be.BezierBlockEntity
import com.blockninja.strand_vs.client.BezierRenderer.renderSpline
import com.blockninja.strand_vs.items.BezierItem
import com.blockninja.strand_vs.networking.Network.CURVE_UPDATE
import com.blockninja.strand_vs.networking.packets.CurveUpdatePacket
import com.blockninja.strand_vs.util.BezierUtil
import com.blockninja.strand_vs.util.SplineUtil
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import org.joml.Vector3d
import org.valkyrienskies.mod.api.toJOML
import kotlin.math.max
import kotlin.math.min

object CommonEvents {

    var hoveredIndex = -1
    var hoveredCurveIndex = -1
    var hoveredOnUp = false
    var dragY = 0.0

    // Someone whos better at render code for the love of god please fix this
    fun renderAfterTranslucent(ps: PoseStack, cam: Camera, buffer: MultiBufferSource.BufferSource) {

        val item = Minecraft.getInstance().player?.getItemInHand(InteractionHand.MAIN_HAND)?.item ?: return
        if (item !is BezierItem) return

        val editingPos = item.editingPos ?: return
        val level = Minecraft.getInstance().level ?: return

        val be= level.getBlockEntity(editingPos) as? BezierBlockEntity ?: return
        val curve = be.curve ?: return

        // Too lazy to change my code to handling individual curves instead of splines
        val dummySpline = SplineUtil.Spline()
        dummySpline.addCurve(curve)

        val camPos = cam.position

        val pos = BlockPos(0, 0, 0) // whatever you're highlightin

        ps.pushPose()
        ps.translate(pos.x - camPos.x, pos.y - camPos.y, pos.z - camPos.z)

        renderSpline(ps, buffer, dummySpline, cam.rotation())
        ps.popPose()
    }

    fun onClientTickEnd() {
        val player = Minecraft.getInstance().player ?: return
        val camPos = player.eyePosition.toJOML()

        // ray in world space
        val origin = Vector3d(camPos.x, camPos.y, camPos.z)
        val dir = player.lookAngle.toJOML()

        if (hoveredIndex == -1) {
            val discRadius = 0.1f
            val hitRadius = discRadius * 1.5

            var bestT = Double.MAX_VALUE
            var curveIndex = 0
            spline.curves.forEach { curve ->
                var index = 0
                curve.forEachControlPoint { p ->
                    var cx = p.position.x() - origin.x
                    var cy = p.position.y() - origin.y
                    var cz = p.position.z() - origin.z

                    var t = cx * dir.x + cy * dir.y + cz * dir.z
                    if (t > 0.0) {
                        val distSq = (cx * cx + cy * cy + cz * cz) - t * t
                        if (distSq <= hitRadius * hitRadius && t < bestT) {
                            bestT = t
                            hoveredIndex = index
                            hoveredCurveIndex = curveIndex
                            hoveredOnUp = false
                            dragY = p.position.y()
                        }
                    }


                    // Same calculation but for the normal
                    cx = (p.position.x() + p.up.x()) - origin.x
                    cy = (p.position.y() + p.up.y()) - origin.y
                    cz = (p.position.z() + p.up.z()) - origin.z

                    t = cx * dir.x + cy * dir.y + cz * dir.z
                    if (t > 0.0) {
                        val distSq = (cx * cx + cy * cy + cz * cz) - t * t
                        if (distSq <= hitRadius * hitRadius && t < bestT) {
                            bestT = t
                            hoveredIndex = index
                            hoveredCurveIndex = curveIndex
                            hoveredOnUp = true
                            dragY = p.position.y()
                        }
                    }

                    index++
                }
                curveIndex++
            }

            if (hoveredIndex != -1) {
                if (!Minecraft.getInstance().options.keyUse.isDown) {
                    hoveredIndex = -1
                    hoveredCurveIndex = -1
                }
            }
        } else {
            if (!Minecraft.getInstance().options.keyUse.isDown) {
                hoveredIndex = -1
                hoveredCurveIndex = -1
                CURVE_UPDATE.sendToServer(CurveUpdatePacket(spline))

                return
            }

            val selectedCurve = spline.curves[hoveredCurveIndex]
            val points = mutableListOf<BezierUtil.ControlPoint>()
            selectedCurve.forEachControlPoint { points.add(it) }

            if (!hoveredOnUp) {
                if (kotlin.math.abs(dir.y) < 1e-6) return
                val t = (dragY - origin.y) / dir.y
                if (t < 0.0) return

                val hit = Vector3d(
                    origin.x + dir.x * t,
                    dragY,
                    origin.z + dir.z * t
                )

                points[hoveredIndex] = BezierUtil.ControlPoint(
                    hit,
                    Vector3d(0.0, 1.0,0.0)
                )
            } else {
                val controlPos = points[hoveredIndex].position
                val nearestPoint = spline.closestPoint(controlPos)
                val radial = controlPos.sub(nearestPoint.position, Vector3d())
                var circleNormal = points[hoveredIndex].up.cross(radial, Vector3d()).normalize()
                if (radial.length() < 1e-5) {
                    circleNormal = spline.tangent(nearestPoint.t).normalize()
                }
                val toTarget = origin.add(dir.mul(origin.distance(controlPos.add(points[hoveredIndex].up, Vector3d()))), Vector3d()).sub(controlPos)
                val inPlane = toTarget.sub(circleNormal.mul(toTarget.dot(circleNormal)))

                val onCircle = controlPos.add(inPlane.normalize(), Vector3d())
                val newUpVec = onCircle.sub(controlPos, Vector3d())
                points[hoveredIndex] = BezierUtil.ControlPoint(
                    points[hoveredIndex].position,
                    newUpVec
                )
            }


            //region make the bezier continuous
            if (hoveredIndex == 0 || hoveredIndex == 1) {
                val newIndex = max((hoveredCurveIndex-1), 0)
                val newCurve = spline.curves[newIndex]

                val difference = points[0].position
                    .sub(points[1].position, Vector3d())

                val newPoint = points[0].position
                    .add(difference, Vector3d())

                spline.curves[newIndex] = newCurve.copy(
                    p0 = newCurve.p0, p1 = newCurve.p1, p2 = BezierUtil.ControlPoint(newPoint, points[1].up), p3 = points[0]
                )
            }

            if (hoveredIndex == 2 || hoveredIndex == 3) {
                val newIndex = min((hoveredCurveIndex+1), spline.curves.size-1)
                val newCurve = spline.curves[newIndex]

                val difference = points[3].position
                    .sub(points[2].position, Vector3d())

                val newPoint = points[3].position
                    .add(difference, Vector3d())

                spline.curves[newIndex] = newCurve.copy(
                    p0 = points[3], p1 = BezierUtil.ControlPoint(newPoint, points[2].up), p2 = newCurve.p2, p3 = newCurve.p3
                )
            }
            //endregion

            spline.curves[hoveredCurveIndex] = selectedCurve.copy(
                p0 = points[0], p1 = points[1], p2 = points[2], p3 = points[3]
            )
        }
    }
}