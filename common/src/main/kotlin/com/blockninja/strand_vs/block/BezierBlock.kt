package com.blockninja.strand_vs.block

import com.blockninja.strand_vs.block.be.BezierBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

class BezierBlock: Block(Properties.copy(Blocks.IRON_BLOCK)), EntityBlock {
    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
        return BezierBlockEntity(pos, state)
    }

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        if (level.isClientSide || blockEntityType != BezierBlockEntity.TYPE) {
            return null
        }

        val ticker = BlockEntityTicker<BezierBlockEntity> { lvl, pos, blockState, blockEntity ->
            BezierBlockEntity.tick(lvl, pos, blockState, blockEntity)
        }

        @Suppress("UNCHECKED_CAST")
        return ticker as BlockEntityTicker<T>
    }
}
