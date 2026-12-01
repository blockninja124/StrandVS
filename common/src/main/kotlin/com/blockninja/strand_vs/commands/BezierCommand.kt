package com.blockninja.strand_vs.commands

import com.blockninja.strand_vs.TickScheduler
import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.util.BezierUtil
import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.blocks.BlockStateArgument
import net.minecraft.commands.arguments.coordinates.Vec3Argument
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
import org.valkyrienskies.mod.common.command.arguments.ShipArgument
import org.valkyrienskies.mod.common.dimensionId
import org.valkyrienskies.mod.common.executeOrSchedule
import org.valkyrienskies.mod.common.shipObjectWorld
import org.valkyrienskies.mod.common.util.toBlockPos
import org.valkyrienskies.mod.common.util.toJOML
import org.valkyrienskies.mod.common.yRange
import kotlin.math.PI
import kotlin.math.floor

class BezierCommand {
    companion object {
        fun register(dispatcher: CommandDispatcher<CommandSourceStack>, commandBuildContext: CommandBuildContext) {
            dispatcher.register(literal("bezier")
                .then(literal("add")
                    .then(argument("p0", Vec3Argument.vec3(false))
                        .then(argument("p1", Vec3Argument.vec3(false))
                            .then(argument("p2", Vec3Argument.vec3(false))
                                .then(argument("p3", Vec3Argument.vec3(false))
                                    .then(argument("r0", Vec3Argument.vec3(false))
                                        .then(argument("r1", Vec3Argument.vec3(false))
                                            .then(argument("r2", Vec3Argument.vec3(false))
                                                .then(argument("r3", Vec3Argument.vec3(false))
                                                    .executes {
                                                        val p0 = Vec3Argument.getVec3(it, "p0").toJOML()
                                                        val p1 = Vec3Argument.getVec3(it, "p1").toJOML()
                                                        val p2 = Vec3Argument.getVec3(it, "p2").toJOML()
                                                        val p3 = Vec3Argument.getVec3(it, "p3").toJOML()

                                                        val r0 = Vec3Argument.getVec3(it, "r0").toJOML()
                                                        val r1 = Vec3Argument.getVec3(it, "r1").toJOML()
                                                        val r2 = Vec3Argument.getVec3(it, "r2").toJOML()
                                                        val r3 = Vec3Argument.getVec3(it, "r3").toJOML()

                                                        val a = BezierUtil.ControlPoint(p0, r0)
                                                        val b = BezierUtil.ControlPoint(p1, r1)
                                                        val c = BezierUtil.ControlPoint(p2, r2)
                                                        val d = BezierUtil.ControlPoint(p3, r3)

                                                        val curve = BezierUtil.BezierCurve3D(a, b, c, d)
                                                        BezierTest.curve.addCurve(curve)

                                                        1
                                                    }
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
                .then(literal("clear")
                    .executes {
                        BezierTest.curve.clear()
                        1
                    }
                )
                .then(literal("pop")
                    .executes {
                        BezierTest.curve.pop()
                        1
                    }
                )
                .then(literal("ship")
                    .then(argument("ship", ShipArgument.ships())
                        .executes {
                            val ships = ShipArgument.getShips(it, "ship")
                            BezierTest.shipIds = ships.map { s -> s.id }
                            1
                        }
                    )
                )
            )
        }
    }
}