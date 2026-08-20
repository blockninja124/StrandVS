package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.bezier.FollowSplineAttachment
import com.blockninja.strand_vs.commands.BezierCommand
import com.blockninja.strand_vs.commands.StrandCommand
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Items
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import com.blockninja.strand_vs.platform.PlatformHelper
import com.blockninja.strand_vs.util.BezierUtil
import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.mod.common.ValkyrienSkiesMod

// This class is part of the common project meaning it is shared between all supported loaders. Code written here can only
// import and access the vanilla codebase, libraries used by vanilla, and optionally third party libraries that provide
// common compatible binaries. This means common code can not directly use loader specific concepts such as Forge events
// however it will be compatible with all supported mod loaders.
object StrandVSMod {
    const val MOD_ID = "strand_vs"

    @OptIn(VsBeta::class)
    @JvmStatic
    fun init() {
        ValkyrienSkiesMod.vsCore.registerAttachment(FollowSplineAttachment::class.java)
    }

    fun registerCommands(dispatcher: CommandDispatcher<CommandSourceStack>, commandBuildContext: CommandBuildContext) {
        StrandCommand.register(dispatcher, commandBuildContext)
        BezierCommand.register(dispatcher, commandBuildContext)
    }

}