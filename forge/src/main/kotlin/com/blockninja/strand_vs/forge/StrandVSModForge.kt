package com.blockninja.strand_vs.forge

import com.blockninja.strand_vs.StrandVSMod
import com.blockninja.strand_vs.forge.client.StrandVSModForgeClient
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.fml.loading.FMLEnvironment
import thedarkcolour.kotlinforforge.KotlinModLoadingContext
import thedarkcolour.kotlinforforge.forge.MOD_BUS


@Mod(StrandVSMod.MOD_ID)
class StrandVSModForge {

    init {
        val modEventBus = FMLJavaModLoadingContext.get().modEventBus

        MinecraftForge.EVENT_BUS.register(this.javaClass)

        if (FMLEnvironment.dist.isClient) {
            modEventBus.addListener(StrandVSModForgeClient.Companion::clientInit)
        }

        StrandVSMod.init();
    }

    companion object {
        @JvmStatic
        @SubscribeEvent
        fun onRegisterCommands(event: RegisterCommandsEvent) {
            StrandVSMod.registerCommands(event.dispatcher, event.buildContext)
        }
    }

}
