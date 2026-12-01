package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.bezier.FollowSplineAttachment
import com.blockninja.strand_vs.bezier.networking.Network
import com.blockninja.strand_vs.commands.BezierCommand
import com.blockninja.strand_vs.commands.StrandCommand
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Items
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import com.blockninja.strand_vs.platform.PlatformHelper
import com.blockninja.strand_vs.util.BezierUtil
import com.blockninja.strand_vs.util.SplineUtil
import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import org.joml.Vector3d
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.mod.common.ValkyrienSkiesMod

// This class is part of the common project meaning it is shared between all supported loaders. Code written here can only
// import and access the vanilla codebase, libraries used by vanilla, and optionally third party libraries that provide
// common compatible binaries. This means common code can not directly use loader specific concepts such as Forge events
// however it will be compatible with all supported mod loaders.
object StrandVSMod {
    const val MOD_ID = "strand_vs"
    val spline = SplineUtil.Spline()

    @OptIn(VsBeta::class)
    @JvmStatic
    fun init() {
        ValkyrienSkiesMod.vsCore.registerAttachment(FollowSplineAttachment::class.java)

        val p0 = Vector3d(0.0, 64.0, 0.0)
        val p1 = Vector3d(10.0, 64.0, 0.0)
        val p2 = Vector3d(11.0, 64.0, 1.0)
        val p3 = Vector3d(11.0, 64.0, 11.0)

        val r0 = Vector3d(0.0, 1.0, 0.0)
        val r1 = Vector3d(0.0, 1.0, 0.0)
        val r2 = Vector3d(0.0, 1.0, 0.0)
        val r3 = Vector3d(0.0, 1.0, 0.0)

        val a = BezierUtil.ControlPoint(p0, r0)
        val b = BezierUtil.ControlPoint(p1, r1)
        val c = BezierUtil.ControlPoint(p2, r2)
        val d = BezierUtil.ControlPoint(p3, r3)

        val curve = BezierUtil.BezierCurve3D(a, b, c, d)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)
        spline.addCurve(curve)

        Network.register()
    }

    fun registerCommands(dispatcher: CommandDispatcher<CommandSourceStack>, commandBuildContext: CommandBuildContext) {
        StrandCommand.register(dispatcher, commandBuildContext)
        BezierCommand.register(dispatcher, commandBuildContext)
    }

}