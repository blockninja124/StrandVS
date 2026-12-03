package com.blockninja.strand_vs.block.be

import com.blockninja.strand_vs.storage.SplineStorage
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

class BezierBlockEntity(
    pos: BlockPos,
    state: BlockState
) : BlockEntity(TYPE, pos, state) {

    var splineId: Int? = null

    override fun saveAdditional(tag: CompoundTag) {
        tag.putInt("splineId", splineId ?: -1)
    }

    override fun load(tag: CompoundTag) {
        if (tag.contains("splineId")) {
            splineId = tag.getInt("splineId")
            if (splineId == -1) splineId = null
        }
    }

    companion object {
        lateinit var TYPE: BlockEntityType<BezierBlockEntity>

        @JvmStatic
        fun tick(level: Level, pos: BlockPos, state: BlockState, blockEntity: BezierBlockEntity) {
            if (level !is ServerLevel) return

            println(SplineStorage.get(level).splines[blockEntity.splineId])
        }
    }
}