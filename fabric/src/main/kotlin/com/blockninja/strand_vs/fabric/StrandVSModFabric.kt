package com.blockninja.strand_vs.fabric

import com.blockninja.strand_vs.StrandVSMod
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback

/**
 * The fabric-side initializer for the mod. Used for fabric-platform-specific code.
 */
class StrandVSModFabric : ModInitializer {
    override fun onInitialize() {
        // Put anything initialized on fabric-side here, such as platform-specific registries.

        CommandRegistrationCallback.EVENT.register({ dispatcher, registryAccess, environment ->
            StrandVSMod.registerCommands(dispatcher, registryAccess)
        })

        StrandVSMod.init()
    }
}
