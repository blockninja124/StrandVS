package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierItem
import net.fabricmc.fabric.api.item.v1.FabricItemSettings
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item


object FabricItems {

    @JvmStatic
    val BEZIER_ITEM: Item =
        register(
            BezierItem(FabricItemSettings()),
            "bezier_item"
        )

    fun register(item: Item, id: String): Item {
        val itemID = ResourceLocation(StrandVSMod.MOD_ID, id)

        val registeredItem = Registry.register(BuiltInRegistries.ITEM, itemID, item)

        return registeredItem
    }

    fun initialize() {

    }
}