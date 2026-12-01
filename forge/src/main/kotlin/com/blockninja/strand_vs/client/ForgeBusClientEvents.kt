package com.blockninja.strand_vs.client

import com.blockninja.strand_vs.CommonEvents
import com.blockninja.strand_vs.StrandVSMod
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Suppress("unused")
@Mod.EventBusSubscriber(modid = StrandVSMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = [Dist.CLIENT])
object ForgeBusClientEvents {
    @SubscribeEvent
    fun onRenderLevel(event: RenderLevelStageEvent) {
        if (event.stage !== RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return

        val mc = Minecraft.getInstance()
        val poseStack = event.poseStack
        val cam = event.camera
        val buffers = mc.renderBuffers().bufferSource()

        CommonEvents.renderAfterTranslucent(poseStack, cam, buffers)
    }

    @SubscribeEvent
    fun onClientTickEnd(event: TickEvent.ClientTickEvent) {
        if (event.phase !== TickEvent.Phase.END) return
        CommonEvents.onClientTickEnd()
    }
}