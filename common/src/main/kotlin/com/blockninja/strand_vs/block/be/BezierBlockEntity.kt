package com.blockninja.strand_vs.block.be

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

class BezierBlockEntity(
    pos: BlockPos,
    state: BlockState
) : BlockEntity(TYPE, pos, state) {
    companion object {
        lateinit var TYPE: BlockEntityType<BezierBlockEntity>

        @JvmStatic
        fun tick(level: Level, pos: BlockPos, state: BlockState, blockEntity: BezierBlockEntity) {
            println("tick")
        }
    }
}