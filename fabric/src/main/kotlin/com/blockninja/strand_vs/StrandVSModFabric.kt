package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.util.BezierUtil
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.world.level.block.LevelEvent

class StrandVSModFabric : ModInitializer {
    override fun onInitialize() {
        // This method is invoked by the Fabric mod loader when it is ready
        // to load your mod. You can access Fabric and Common code in this
        // project.

        // Use Fabric to bootstrap the Common mod.
        CommandRegistrationCallback.EVENT.register({ dispatcher, registryAccess, environment ->
            StrandVSMod.registerCommands(dispatcher, registryAccess)
        })

        ServerTickEvents.START_SERVER_TICK.register {
            TickScheduler.onServerTick()
        }

        ServerTickEvents.START_WORLD_TICK.register {
            BezierTest.onLevelTick(it.level)
        }

        FabricBlocks.initialize()
        FabricItems.initialize()
        FabricBlockEntities.initialize()

        StrandVSMod.init()
    }
}