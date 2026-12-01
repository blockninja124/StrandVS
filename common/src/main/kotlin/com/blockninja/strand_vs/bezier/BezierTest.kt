package com.blockninja.strand_vs.bezier

import com.blockninja.strand_vs.util.SplineUtil
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.api.util.GameTickOnly
import org.valkyrienskies.mod.api.shipWorld
import org.valkyrienskies.mod.api.toJOML

object BezierTest {
    var curve = SplineUtil.Spline()
    var u = 0.0

    @Volatile
    var shipIds: List<ShipId>? = null

    @OptIn(GameTickOnly::class)
    fun onLevelTick(level: ServerLevel) {
        //u = curve.incrementU(u)

        shipIds?.forEach { shipId ->
            val ship = (level.shipWorld?.loadedShips?.getById(shipId ?: -1) as? LoadedServerShip)
            ship?.let {
                val a = it.getAttachment(FollowSplineAttachment::class.java) ?: FollowSplineAttachment()
                a.curve = curve
                it.setAttachment(a)
            }
        }

        /*val pos = curve.interpolate(u)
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
        }*/
    }
}