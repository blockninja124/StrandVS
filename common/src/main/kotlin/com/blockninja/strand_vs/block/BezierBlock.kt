package com.blockninja.strand_vs.block

import com.blockninja.strand_vs.StrandVSMod.spline
import com.blockninja.strand_vs.block.be.BezierBlockEntity
import com.blockninja.strand_vs.items.BezierItem
import com.blockninja.strand_vs.storage.SplineStorage
import com.blockninja.strand_vs.util.BezierUtil
import com.blockninja.strand_vs.util.SplineUtil
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import org.joml.Vector3d

class BezierBlock: Block(Properties.copy(Blocks.IRON_BLOCK)), EntityBlock {

    override fun use(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hit: BlockHitResult
    ): InteractionResult {
        val be = level.getBlockEntity(pos) as? BezierBlockEntity ?: return InteractionResult.FAIL
        if (player.getItemInHand(hand).item is BezierItem) return InteractionResult.PASS
        if (level !is ServerLevel) return InteractionResult.SUCCESS

        if (be.splineId == null) {
            val newId = SplineStorage.get(level).splines.keys.size
            SplineStorage.get(level).updateSpline(newId, SplineUtil.Spline())

            be.splineId = newId
            return InteractionResult.SUCCESS
        }
        return InteractionResult.FAIL
    }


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
