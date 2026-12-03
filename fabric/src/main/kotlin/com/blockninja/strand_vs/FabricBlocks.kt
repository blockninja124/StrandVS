package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierBlock
import com.blockninja.strand_vs.bezier.BezierItem
import net.fabricmc.fabric.api.item.v1.FabricItemSettings
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block


object FabricBlocks {

    @JvmStatic
    val BEZIER_BLOCK: Block =
        register(
            BezierBlock(),
            "bezier_block"
        )

    fun register(block: Block, id: String): Block {
        val blockID = ResourceLocation(StrandVSMod.MOD_ID, id)

        val registeredItem = Registry.register(BuiltInRegistries.BLOCK, blockID, block)

        return registeredItem
    }

    fun initialize() {

    }
}