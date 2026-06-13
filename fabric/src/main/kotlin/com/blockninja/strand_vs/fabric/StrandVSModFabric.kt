package com.blockninja.strand_vs.fabric

import com.blockninja.strand_vs.StrandVSMod
import net.fabricmc.api.ModInitializer

/**
 * The fabric-side initializer for the mod. Used for fabric-platform-specific code.
 */
class StrandVSModFabric : ModInitializer {
    override fun onInitialize() {
        // Put anything initialized on fabric-side here, such as platform-specific registries.
        StrandVSMod.init()
    }
}
