package com.blockninja.strand_vs.bezier.client

import com.blockninja.strand_vs.StrandVSMod
import com.blockninja.strand_vs.util.SplineUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.phys.Vec3
import org.joml.Matrix3f
import org.joml.Matrix4f
import org.joml.Quaternionf
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector3f
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object BezierRenderer {
    // Someone find a way to bake this I beg you
    fun renderSpline(ps: PoseStack, buffer: MultiBufferSource.BufferSource, spline: SplineUtil.Spline, cameraRotation: Quaternionf) {
        val matrix4f: Matrix4f = ps.last().pose()
        val matrix3f: Matrix3f = ps.last().normal()
        val lines = buffer.getBuffer(RenderType.lines())

        var controlPointIndex = 0
        var previousPos: Vector3dc = Vector3d()
        StrandVSMod.spline.forEachControlPoint { p ->
            if (controlPointIndex == 1 || controlPointIndex == 3) {
                val normal = p.position.sub(previousPos, Vector3d()).normalize()
                lines
                    .vertex(matrix4f, previousPos.x().toFloat(), previousPos.y().toFloat(), previousPos.z().toFloat())
                    .color(0.4f, 0.4f, 0.4f, 1f)
                    .normal(matrix3f, normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat())
                    .endVertex()
                lines
                    .vertex(matrix4f, p.position.x().toFloat(), p.position.y().toFloat(), p.position.z().toFloat())
                    .color(0.4f, 0.4f, 0.4f, 1f)
                    .normal(matrix3f, normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat())
                    .endVertex()
            }

            // Render line "up"
            val vec = p.position.add(p.up, Vector3d())
            lines
                .vertex(matrix4f, p.position.x().toFloat(), p.position.y().toFloat(), p.position.z().toFloat())
                .color(0.4f, 0.4f, 0.4f, 1f)
                .normal(matrix3f, p.up.x().toFloat(), p.up.y().toFloat(), p.up.z().toFloat())
                .endVertex()
            lines
                .vertex(matrix4f, vec.x().toFloat(), vec.y().toFloat(), vec.z().toFloat())
                .color(0.4f, 0.4f, 0.4f, 1f)
                .normal(matrix3f, p.up.x().toFloat(), p.up.y().toFloat(), p.up.z().toFloat())
                .endVertex()


            controlPointIndex = (controlPointIndex + 1) % 4
            previousPos = p.position
        }

        var prevPosition: Vector3d? = null
        for (u in 0..<(100*StrandVSMod.spline.curves.size)) {
            val i = u/100.0
            val newPos = StrandVSMod.spline.interpolate(i)
            if (prevPosition == null) {
                prevPosition = newPos
                continue
            }
            val normal = newPos.sub(prevPosition, Vector3d()).normalize()
            lines
                .vertex(matrix4f, prevPosition.x.toFloat(), prevPosition.y.toFloat(), prevPosition.z.toFloat())
                .color(1f, 1f, 0f, 1f)
                .normal(matrix3f, normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat())
                .endVertex()
            lines
                .vertex(matrix4f, newPos.x.toFloat(), newPos.y.toFloat(), newPos.z.toFloat())
                .color(1f, 1f, 0f, 1f)
                .normal(matrix3f, normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat())
                .endVertex()

            prevPosition = newPos
        }
        //LevelRenderer.renderLineBox(ps, lines, AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0), 1f, 0f, 0f, 1f)

        buffer.endBatch(RenderType.lines()) // flush, otherwise nothing shows up until later

        val discs = buffer.getBuffer(RenderType.debugQuads())

        controlPointIndex = 0
        StrandVSMod.spline.forEachControlPoint { p ->
            var translate = Vector3d(p.position.x(), p.position.y(), p.position.z())
            ps.pushPose()
            ps.translate(translate.x, translate.y, translate.z)
            ps.mulPose(cameraRotation)
            val rgb: Vector3f = if (controlPointIndex == 1 || controlPointIndex == 2) Vector3f(1f, 0.5f, 0f) else Vector3f(1f, 1f, 0f)
            drawDisc(ps, discs, 0.1f, 32, rgb.x, rgb.y, rgb.z)
            ps.popPose()
            translate = translate.add(p.up)
            ps.pushPose()
            ps.translate(translate.x, translate.y, translate.z)
            ps.mulPose(cameraRotation)
            drawDisc(ps, discs, 0.08f, 32, 0.8f, 0.0f, 0.0f)
            ps.popPose()
            controlPointIndex = (controlPointIndex + 1) % 4

        }

        buffer.endBatch(RenderType.debugQuads())
    }

    fun drawDisc(
        ps: PoseStack, vc: VertexConsumer,
        radius: Float, segments: Int = 32,
        r: Float = 1f, g: Float = 1f, b: Float = 0f, a: Float = 1f
    ) {
        val m = ps.last().pose()
        for (i in 0 until segments) {
            val t0 = 2 * PI * i / segments
            val t1 = 2 * PI * (i + 1) / segments
            val x0 = (cos(t0) * radius).toFloat(); val y0 = (sin(t0) * radius).toFloat()
            val x1 = (cos(t1) * radius).toFloat(); val y1 = (sin(t1) * radius).toFloat()

            // quad = center, edge0, edge1, edge1 (last vertex repeated -> a triangle)
            vc.vertex(m, 0f, 0f, 0f).color(r, g, b, a).endVertex()
            vc.vertex(m, x0, y0, 0f).color(r, g, b, a).endVertex()
            vc.vertex(m, x1, y1, 0f).color(r, g, b, a).endVertex()
            vc.vertex(m, x1, y1, 0f).color(r, g, b, a).endVertex()
        }
    }
}