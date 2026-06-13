package com.blockninja.strand_vs.fabric.client

import com.blockninja.strand_vs.client.StrandVSModClient
import net.fabricmc.api.ClientModInitializer

/**
 * The fabric-side client initializer for the mod. Used for fabric-platform-specific code that runs on the client exclusively.
 */
class StrandVSModFabricClient : ClientModInitializer {
    override fun onInitializeClient() {
        // Put anything initialized on fabric-side client here.
        StrandVSModClient.initClient()
    }
}
