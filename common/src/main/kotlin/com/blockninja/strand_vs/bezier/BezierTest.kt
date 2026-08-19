package com.blockninja.strand_vs.bezier

import com.blockninja.strand_vs.util.SplineUtil
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import org.joml.Quaterniond
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel
import org.valkyrienskies.core.internal.joints.VSD6Joint
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.world.VsiPhysLevel
import org.valkyrienskies.mod.api.toJOML
import java.util.*

object BezierTest {
    val curve = SplineUtil.Spline()
    var u = 0.0

    @Volatile
    var shipId: ShipId? = null

    fun onLevelTick(level: ServerLevel) {
        u = curve.incrementU(u)

        val pos = curve.interpolate(u)
        level.sendParticles(
            ParticleTypes.SOUL,
            pos.x,
            pos.y,
            pos.z,
            1,
            0.0,
            0.0,
            0.0,
            0.0
        )

        curve.forEachControlPoint { point ->
            level.sendParticles(
                ParticleTypes.ANGRY_VILLAGER,
                point.position.x(),
                point.position.y(),
                point.position.z(),
                1,
                0.0,
                0.0,
                0.0,
                0.0
            )
        }

        for (j in level.players().indices) {
            val serverplayer = level.players()[j] as ServerPlayer
            val point = curve.closestPoint(serverplayer.position().toJOML())
            val pos = point.position
            level.sendParticles(
                ParticleTypes.GLOW,
                pos.x,
                pos.y,
                pos.z,
                1,
                0.0,
                0.0,
                0.0,
                0.0
            )

            val direction = curve.tangent(point.t).normalize()
            for (i in 1..10) {
                val d = i * 0.2

                level.sendParticles(
                    ParticleTypes.SMALL_FLAME,
                    pos.x + direction.x * d,
                    pos.y + direction.y * d,
                    pos.z + direction.z * d,
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0
                )
            }

            val roll = curve.interpolateRoll(point.t).normalize()
            for (i in 1..10) {
                val d = i * 0.2

                level.sendParticles(
                    ParticleTypes.CRIT,
                    pos.x + roll.x * d,
                    pos.y + roll.y * d,
                    pos.z + roll.z * d,
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0
                )
            }
        }
    }

    @OptIn(PhysTickOnly::class)
    fun onPhysTick(physLevel: PhysLevel) {
        shipId ?: return
        physLevel as VsiPhysLevel

        val ship = physLevel.getShipById(shipId!!) ?: return

        val point = curve.closestPoint(ship.transform.positionInWorld)
        val direction = curve.tangent(point.t).normalize()
        val up = curve.interpolateRoll(point.t).normalize()

        val curveRotation = Quaterniond()
            .lookAlong(direction, up)
            .conjugate()

        val motions = EnumMap(mapOf(
            Pair(VSD6Joint.D6Axis.X, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.Y, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.Z, VSD6Joint.D6Motion.FREE),
            Pair(VSD6Joint.D6Axis.TWIST, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.SWING1, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.SWING2, VSD6Joint.D6Motion.LOCKED),
        ))


        val joint = VSD6Joint(
            shipId0 = null,          // world
            pose0 = VSJointPose(
                point.position,
                curveRotation
            ),
            shipId1 = ship.id,
            pose1 = VSJointPose(
                ship.transform.positionInShip,
                Quaterniond()
            ),
            motions = motions
        )

        val existingJoint = physLevel.getJointsFromShip(ship.id).firstOrNull()
        if (existingJoint != null) {
            physLevel.updateJoint(existingJoint, joint)
        } else {
            physLevel.addJoint(joint)
        }
    }
}