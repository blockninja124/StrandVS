package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.util.BezierUtil
import net.minecraft.server.level.ServerLevel
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.LogicalSide
import net.minecraftforge.fml.ModLoadingContext
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import thedarkcolour.kotlinforforge.forge.MOD_CONTEXT

@Mod(StrandVSMod.MOD_ID)
class StrandVSModForge {
    init {
        // This method is invoked by the Forge mod loader when it is ready
        // to load your mod. You can access Forge and Common code in this
        // project.
        MinecraftForge.EVENT_BUS.register(this.javaClass)

        ForgeItems.register(FMLJavaModLoadingContext.get())
        ForgeBlocks.register(FMLJavaModLoadingContext.get())
        ForgeBlockEntities.register(FMLJavaModLoadingContext.get())

        // Use Forge to bootstrap the Common mod.
        //StrandVSMod.LOG.info("Hello Forge world!")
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

        @JvmStatic
        @SubscribeEvent
        fun onLevelTick(event: TickEvent.LevelTickEvent) {
            if (event.side == LogicalSide.SERVER) {
                BezierTest.onLevelTick(event.level as ServerLevel)
            }
        }
    }
}