package com.blockninja.strand_vs.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.blocks.BlockStateArgument
import net.minecraft.network.chat.Component

class StrandCommand {
    companion object {
        fun register(dispatcher: CommandDispatcher<CommandSourceStack>, commandBuildContext: CommandBuildContext) {
            dispatcher.register(literal("strand")
                .then(literal("stick")
                    .then(argument("length", IntegerArgumentType.integer(1))
                        .then(argument("block", BlockStateArgument.block(commandBuildContext))
                            .executes {

                                1
                            }
                        )
                    )
                )
            )
        }
    }
}