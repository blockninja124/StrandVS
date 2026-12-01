package com.blockninja.strand_vs.client

import com.blockninja.strand_vs.CommonEvents
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AfterTranslucent
import net.minecraft.client.renderer.MultiBufferSource

class StrandVSModFabricClient : ClientModInitializer {
    override fun onInitializeClient() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(AfterTranslucent { context: WorldRenderContext? ->
            val poseStack = context!!.matrixStack()
            val cam = context.camera()
            val consumers = context.consumers()

            CommonEvents.renderAfterTranslucent(poseStack, cam, consumers as? MultiBufferSource.BufferSource ?: return@AfterTranslucent)
        })

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            CommonEvents.onClientTickEnd()
        }
    }
}