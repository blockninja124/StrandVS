package com.blockninja.strand_vs

import com.blockninja.strand_vs.block.BezierBlock
import net.minecraft.world.level.block.Block
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object ForgeBlocks {
    @JvmStatic
    private val BLOCKS: DeferredRegister<Block> = DeferredRegister.create(ForgeRegistries.BLOCKS, StrandVSMod.MOD_ID);

    @JvmStatic
    val BEZIER_BLOCK: RegistryObject<Block> = BLOCKS.register("bezier_block") { BezierBlock() };

    fun register(context: FMLJavaModLoadingContext) {
        BLOCKS.register(context.modEventBus)
    }
}