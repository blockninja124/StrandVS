package com.blockninja.strand_vs

import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod(StrandVSMod.MOD_ID)
class StrandVSModForge {
    init {
        // This method is invoked by the Forge mod loader when it is ready
        // to load your mod. You can access Forge and Common code in this
        // project.
        MinecraftForge.EVENT_BUS.register(this.javaClass)

        // Use Forge to bootstrap the Common mod.
        StrandVSMod.LOG.info("Hello Forge world!")
        StrandVSMod.init()
    }

    companion object {
        @JvmStatic
        @SubscribeEvent
        fun onRegisterCommands(event: RegisterCommandsEvent) {
            StrandVSMod.registerCommands(event.dispatcher, event.buildContext)
        }

        @JvmStatic
        @SubscribeEvent
        fun onServerTick(event: TickEvent.ServerTickEvent) {
            TickScheduler.onServerTick()
        }
    }
}