package com.blockninja.strand_vs.commands

import com.blockninja.strand_vs.TickScheduler
import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.blocks.BlockStateArgument
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import org.joml.Quaterniond
import org.joml.Vector3d
import org.joml.Vector3i
import org.joml.Vector3ic
import org.valkyrienskies.core.api.ships.ServerShip
import org.valkyrienskies.core.impl.shadow.In
import org.valkyrienskies.core.internal.joints.VSDistanceJoint
import org.valkyrienskies.core.internal.joints.VSFixedJoint
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.dimensionId
import org.valkyrienskies.mod.common.executeOrSchedule
import org.valkyrienskies.mod.common.shipObjectWorld
import org.valkyrienskies.mod.common.util.toBlockPos
import org.valkyrienskies.mod.common.util.toJOML
import org.valkyrienskies.mod.common.yRange
import kotlin.math.PI
import kotlin.math.floor

class StrandCommand {
    companion object {
        fun register(dispatcher: CommandDispatcher<CommandSourceStack>, commandBuildContext: CommandBuildContext) {
            dispatcher.register(literal("strand")
                .then(literal("stick")
                    .then(argument("length", DoubleArgumentType.doubleArg(0.0))
                        .then(argument("block", BlockStateArgument.block(commandBuildContext))
                            .executes {
                                stick(
                                    it.source.level,
                                    it.source.position.toJOML(),
                                    BlockStateArgument.getBlock(it, "block").state,
                                DoubleArgumentType.getDouble(it, "length")
                                )
                            }
                        ).executes {
                            stick(
                                it.source.level,
                                it.source.position.toJOML(),
                                Blocks.OAK_PLANKS.defaultBlockState(),
                                DoubleArgumentType.getDouble(it, "length")
                            )
                        }
                    )
                ).then(literal("cog")
                    .then(argument("radius", IntegerArgumentType.integer(1))
                        .then(argument("teeth", IntegerArgumentType.integer(1))
                            .then(argument("block",BlockStateArgument.block(commandBuildContext))
                                .then(argument("vertical", BoolArgumentType.bool()).executes {
                                    cog(
                                        it.source.level,
                                        it.source.position.toJOML(),
                                        IntegerArgumentType.getInteger(it, "radius"),
                                        IntegerArgumentType.getInteger(it, "teeth"),
                                         BlockStateArgument.getBlock(it, "block").state,
                                        BoolArgumentType.getBool(it, "vertical")
                                    )
                                })
                                .executes {
                                    cog(
                                        it.source.level,
                                        it.source.position.toJOML(),
                                        IntegerArgumentType.getInteger(it, "radius"),
                                        IntegerArgumentType.getInteger(it, "teeth"),
                                        BlockStateArgument.getBlock(it, "block").state,
                                        false
                                    )
                                }
                            ).executes {
                                cog(
                                    it.source.level,
                                    it.source.position.toJOML(),
                                    IntegerArgumentType.getInteger(it, "radius"),
                                    IntegerArgumentType.getInteger(it, "teeth"),
                                    Blocks.OAK_PLANKS.defaultBlockState(),
                                    false
                                )
                            }
                        )
                    )
                )
            )

        }

        private fun cog(level: ServerLevel, position: Vector3d, radius: Int, teeth: Int, state: BlockState, vertical: Boolean): Int {

            val intPos = Vector3i(position.x.toInt(), position.y.toInt(), position.z.toInt())

            val gtpa = ValkyrienSkiesMod.getOrCreateGTPA(level.dimensionId)

            val pair = spawnShipStick(level, intPos, 1, Blocks.OAK_PLANKS.defaultBlockState())
            val firstCenter = pair.first
            val firstShip = pair.second

            firstShip.isStatic = true

            val pose0 = VSJointPose(
                firstCenter.center.toJOML(),
                Quaterniond()
            )

            var angle = 0.0

            var shipsToDisableCollisions = mutableListOf<ServerShip>()
            shipsToDisableCollisions.add(firstShip)

            for (i in 0..teeth) {
                val tempPair = spawnShipStick(level, intPos, radius+1, state)
                level.setBlockAndUpdate(tempPair.first, Blocks.AIR.defaultBlockState())
                shipsToDisableCollisions.add(tempPair.second)
                val thisAngle = angle
                // Sussy capturing of locals here but whatever

                TickScheduler.schedule(10) {
                    val rotation = Quaterniond()
                    if (vertical) {
                        rotation.rotateZ(thisAngle)
                    } else {
                        rotation.rotateY(thisAngle)
                    }

                    val pose1 = VSJointPose(
                        tempPair.first.center.toJOML(),
                        rotation
                    )

                    val joint = VSFixedJoint(
                        firstShip.id,
                        pose0,
                        tempPair.second.id,
                        pose1
                    )

                    gtpa.addJoint(joint) {}
                }
                angle += (2*PI)/teeth

            }

            TickScheduler.schedule(15) {
                shipsToDisableCollisions.forEach { ship ->
                    shipsToDisableCollisions.forEach { ship2 ->
                        gtpa.disableCollisionBetween(ship.id, ship2.id)
                    }
                }
            }

            return 1
        }

        private fun stick(level: ServerLevel, position: Vector3d, state: BlockState, length: Double): Int {
            val dimensionId = level.dimensionId

            val intPos = Vector3i(position.x.toInt(), position.y.toInt(), position.z.toInt())
            val serverShip =
                level.shipObjectWorld.createNewShipAtBlock(intPos, false, 1.0, dimensionId)

            val centerPos = serverShip.chunkClaim.getCenterBlockCoordinates(level.yRange).toBlockPos()

            if (length == 0.0) return 0

            // Simple int length
            if (length.toInt().toDouble() == length) {
                spawnStick(level, centerPos, length.toInt(), state)
                return 1
            }

            val lengthInt = floor(length).toInt()
            val a = lengthInt / 2
            val b = lengthInt - a
            val decimal = length - (a+b).toDouble()

            val serverShip2 =
                level.shipObjectWorld.createNewShipAtBlock(intPos, false, 1.0, dimensionId)
            val centerPos2 = serverShip2.chunkClaim.getCenterBlockCoordinates(level.yRange).toBlockPos()

            spawnStick(level, centerPos, a, state)
            spawnStick(level, centerPos2, b, state)

            level.setBlockAndUpdate(centerPos, Blocks.DIAMOND_BLOCK.defaultBlockState())
            level.setBlockAndUpdate(centerPos2, Blocks.DIAMOND_BLOCK.defaultBlockState())

            val pose0 = VSJointPose(
                centerPos.center.toJOML().sub(1.0 + decimal, 0.0, 0.0),
                Quaterniond()
            )

            val pose1 = VSJointPose(
                centerPos2.center.toJOML(),
                Quaterniond().rotateY(Math.PI)
            )

            val fixedJoint = VSFixedJoint(
                serverShip.id,
                pose0,
                serverShip2.id,
                pose1
            )
            val gtpa = ValkyrienSkiesMod.getOrCreateGTPA(level.dimensionId)

            serverShip.isStatic = true

            level.server.execute {
                gtpa.addJoint(fixedJoint) {}
                gtpa.disableCollisionBetween(serverShip.id, serverShip2.id)
            }

            return 1
        }

        private fun spawnShipStick(level: ServerLevel, start: Vector3ic, length: Int, state: BlockState): Pair<BlockPos, ServerShip> {
            val serverShip =
                level.shipObjectWorld.createNewShipAtBlock(start, false, 1.0, level.dimensionId)
            val centerPos = serverShip.chunkClaim.getCenterBlockCoordinates(level.yRange).toBlockPos()

            spawnStick(level, centerPos, length, state)

            return Pair(centerPos, serverShip)
        }

        private fun spawnStick(level: ServerLevel, start: BlockPos, length: Int, state: BlockState) {
            for (x in 0..<length) {
                val tempPos = start.offset(x, 0, 0)
                level.setBlockAndUpdate(tempPos, state)
            }
        }
    }
}