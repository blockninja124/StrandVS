package com.blockninja.strand_vs

import com.blockninja.strand_vs.bezier.BezierBlock
import com.blockninja.strand_vs.bezier.BezierItem
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object ForgeItems {
    @JvmStatic
    private val ITEMS: DeferredRegister<Item> = DeferredRegister.create(ForgeRegistries.ITEMS, StrandVSMod.MOD_ID);

    @JvmStatic
    val BEZIER_ITEM: RegistryObject<Item> = ITEMS.register("bezier_item") { BezierItem(Item.Properties()) };

    @JvmStatic
    val BEZIER_BLOCK_ITEM: RegistryObject<Item> = ITEMS.register("bezier_block_item") { BlockItem(ForgeBlocks.BEZIER_BLOCK.get(), Item.Properties()) };

    fun register(context: FMLJavaModLoadingContext) {
        ITEMS.register(context.modEventBus)
    }
}