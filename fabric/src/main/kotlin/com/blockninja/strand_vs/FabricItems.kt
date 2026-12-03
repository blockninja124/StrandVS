package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierBlock
import com.blockninja.strand_vs.bezier.BezierItem
import net.fabricmc.fabric.api.item.v1.FabricItemSettings
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item


object FabricItems {

    @JvmStatic
    val BEZIER_ITEM: Item =
        register(
            BezierItem(FabricItemSettings()),
            "bezier_item"
        )

    @JvmStatic
    val BEZIER_BLOCK_ITEM: Item =
        register(
            BlockItem(FabricBlocks.BEZIER_BLOCK, Item.Properties()),
            "bezier_block_item"
        )

    fun register(item: Item, id: String): Item {
        val itemID = ResourceLocation(StrandVSMod.MOD_ID, id)

        val registeredItem = Registry.register(BuiltInRegistries.ITEM, itemID, item)

        return registeredItem
    }

    fun initialize() {

    }
}