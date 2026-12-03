package com.blockninja.strand_vs

import com.blockninja.strand_vs.block.be.BezierBlockEntity
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

object FabricBlockEntities {

    @JvmStatic
    val BEZIER_BLOCK_ENTITY_TYPE: BlockEntityType<BezierBlockEntity> =
        register(
            "bezier_block_entity",
            BlockEntityType.Builder.of(
                { pos, state -> BezierBlockEntity(pos, state) },
                FabricBlocks.BEZIER_BLOCK
            ).build(null)
        ).also { BezierBlockEntity.TYPE = it }

    fun <T : BlockEntity> register(id: String, type: BlockEntityType<T>): BlockEntityType<T> {
        val blockEntityID = ResourceLocation(StrandVSMod.MOD_ID, id)

        @Suppress("UNCHECKED_CAST")
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, blockEntityID, type) as BlockEntityType<T>
    }

    fun initialize() {

    }
}
