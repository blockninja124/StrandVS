package com.blockninja.strand_vs.block.be

import com.blockninja.strand_vs.networking.Network.PACKET_MAPPER
import com.blockninja.strand_vs.storage.SplineStorage
import com.blockninja.strand_vs.util.BezierUtil
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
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
    var splineIndex: Int? = null
    var curve: BezierUtil.BezierCurve3D? = null
        private set

    fun setCurve(level: ServerLevel?, newCurve: BezierUtil.BezierCurve3D) {
        curve = newCurve
        if (level != null) {
            val storage = SplineStorage.get(level)
            val existingSpline = storage.splines[splineId] ?: return

            // Make sure our curve exists
            existingSpline.curves.getOrNull(splineIndex ?: -1) ?: return

            existingSpline.curves[splineIndex!!] = newCurve
            storage.updateSpline(splineId!!, existingSpline)
        }
    }

    override fun saveAdditional(tag: CompoundTag) {
        splineId?.let { tag.putInt("splineId", it) }
        splineIndex?.let { tag.putInt("splineIndex", it) }
        curve?.let {
            tag.putByteArray("curve", PACKET_MAPPER.writeValueAsBytes(it))
        }
    }

    override fun load(tag: CompoundTag) {
        if (tag.contains("splineId")) splineId = tag.getInt("splineId")
        if (tag.contains("splineIndex")) splineIndex = tag.getInt("splineIndex")
        if (tag.contains("curve")) {
            val curveBytes = tag.getByteArray("curve")
            curve = PACKET_MAPPER.readValue(curveBytes, BezierUtil.BezierCurve3D::class.java)
        }
    }

    override fun getUpdateTag(): CompoundTag {
        val tag = super.getUpdateTag()
        saveAdditional(tag)
        return tag
    }

    override fun getUpdatePacket(): Packet<ClientGamePacketListener> {
        return ClientboundBlockEntityDataPacket.create(this)
    }

    companion object {
        lateinit var TYPE: BlockEntityType<BezierBlockEntity>

        @JvmStatic
        fun tick(level: Level, pos: BlockPos, state: BlockState, blockEntity: BezierBlockEntity) {
            //println(level is ServerLevel)
            //println(blockEntity.curve)
            if (level !is ServerLevel) return

            //println(SplineStorage.get(level).splines[blockEntity.splineId])
        }
    }
}