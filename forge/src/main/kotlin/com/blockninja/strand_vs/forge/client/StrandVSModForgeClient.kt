package com.blockninja.strand_vs.forge.client

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import com.blockninja.strand_vs.client.StrandVSModClient

class StrandVSModForgeClient {
    companion object {
        @JvmStatic
        fun clientInit(event: FMLClientSetupEvent) {
            // Put anything initialized on forge-side client here.
            StrandVSModClient.initClient()
        }
    }
}
