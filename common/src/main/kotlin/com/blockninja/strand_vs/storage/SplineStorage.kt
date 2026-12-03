package com.blockninja.strand_vs.storage

import com.blockninja.strand_vs.StrandVSMod
import com.blockninja.strand_vs.networking.Network.PACKET_MAPPER
import com.blockninja.strand_vs.util.SplineUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.saveddata.SavedData

class SplineStorage(
    var splines: MutableMap<Int, SplineUtil.Spline> = mutableMapOf()
) : SavedData() {

    fun updateSplines(splines: MutableMap<Int, SplineUtil.Spline>) {
        this.splines = splines
        setDirty()
    }

    fun updateSpline(index: Int, spline: SplineUtil.Spline) {
        splines[index] = spline
        setDirty()
    }

    override fun save(tag: CompoundTag): CompoundTag {
        tag.putByteArray("bytes", PACKET_MAPPER.writeValueAsBytes(WrappedData(splines)))
        return tag
    }

    companion object {
        fun get(level: ServerLevel): SplineStorage =
            level.dataStorage.computeIfAbsent(::read, { SplineStorage() }, "${StrandVSMod.MOD_ID}_splines")

        private fun read(tag: CompoundTag): SplineStorage {
            val splines = tag.getByteArray("bytes")
            try {
                val splinesMap = PACKET_MAPPER.readValue(splines, WrappedData::class.java)
                val splinesTypedMap = splinesMap.data
                return SplineStorage(splinesTypedMap.toMutableMap())
            } catch (e: Exception) {
                return SplineStorage()
            }
        }
    }

    /**
     * Need a wrapper class otherwise jackson loses the type data of the map
     */
    data class WrappedData(val data: MutableMap<Int, SplineUtil.Spline> = mutableMapOf())
}