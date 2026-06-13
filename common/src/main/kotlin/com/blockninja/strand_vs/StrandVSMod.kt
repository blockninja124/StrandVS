package com.blockninja.strand_vs

import com.blockninja.strand_vs.commands.StrandCommand
import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.CommandSourceStack


/**
 * The common static object that represents the mod. Referenced by both fabric and forge for initialization.
 */
object StrandVSMod {
    const val MOD_ID = "strand_vs"

    @JvmStatic
    fun init() {
        // Write common init code here.
    }

    fun registerCommands(dispatcher: CommandDispatcher<CommandSourceStack>) {
        StrandCommand.register(dispatcher)
    }
}
